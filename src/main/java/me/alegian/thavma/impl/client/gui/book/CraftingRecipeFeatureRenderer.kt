package me.alegian.thavma.impl.client.gui.book

import me.alegian.thavma.impl.client.ClientHelper
import me.alegian.thavma.impl.client.gui.layout.*
import me.alegian.thavma.impl.client.texture.Texture
import me.alegian.thavma.impl.client.util.drawCenteredString
import me.alegian.thavma.impl.common.book.CraftingRecipeFeature
import me.alegian.thavma.impl.common.recipe.translationId
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.Renderable
import net.minecraft.network.chat.Component
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.ShapedRecipe

object CraftingRecipeFeatureRenderer : PageFeatureRenderer<CraftingRecipeFeature> {
  private val GRID = Texture("gui/book/crafting", 96, 96, 96, 96)
  private val RESULT = Texture("gui/book/result", 32, 32, 32, 32)
  private val TITLE = Component.translatable(RecipeType.CRAFTING.translationId)
  private const val GAP = 12
  private const val ITEM_SIZE = 16
  private val SLOT_WIDTH = GRID.width / 3
  private val SLOT_HEIGHT = GRID.height / 3
  private val GRID_PADDING_X = (SLOT_WIDTH - ITEM_SIZE) / 2
  private val GRID_PADDING_Y = (SLOT_HEIGHT - ITEM_SIZE) / 2
  private val RESULT_PADDING_X = (RESULT.width - ITEM_SIZE) / 2
  private val RESULT_PADDING_Y = (RESULT.height - ITEM_SIZE) / 2

  override fun initPageFeature(screen: EntryScreen, feature: CraftingRecipeFeature) {
    val minecraft = Minecraft.getInstance()
    val level = minecraft.level ?: return
    val recipe = feature.craftingRecipe
    val result = recipe.getResultItem(level.registryAccess())
    val ingredients = recipe.ingredients
    val recipeWidth = if (recipe is ShapedRecipe) recipe.width else 3
    val recipeHeight = if (recipe is ShapedRecipe) recipe.height else 3

    Column({
      alignCross = Alignment.CENTER
      size = grow()
      gap = GAP
    }) {
      title()

      TextureBox(RESULT) {
        draw {
          Renderable { guiGraphics, _, _, _ ->
            guiGraphics.renderItem(result, RESULT_PADDING_X, RESULT_PADDING_Y)
            guiGraphics.renderItemDecorations(minecraft.font, result, RESULT_PADDING_X, RESULT_PADDING_Y)
          }
        }
      }

      TextureBox(GRID) {
        draw {
          Renderable { guiGraphics, _, _, _ ->
            for (y in 0 until recipeHeight) {
              for (x in 0 until recipeWidth) {
                val items = ingredients.getOrNull(y * recipeWidth + x)?.items ?: continue
                if (items.isEmpty()) continue
                val stack = items[((ClientHelper.ticks() / 20) % items.size).toInt()]
                val itemX = x * SLOT_WIDTH + GRID_PADDING_X
                val itemY = y * SLOT_HEIGHT + GRID_PADDING_Y
                guiGraphics.renderItem(stack, itemX, itemY)
                guiGraphics.renderItemDecorations(minecraft.font, stack, itemX, itemY)
              }
            }
          }
        }
      }
    }
  }

  private fun title() {
    val font = Minecraft.getInstance().font

    Row({
      height = fixed(font.lineHeight)
    }) {
      draw {
        Renderable { guiGraphics, _, _, _ ->
          guiGraphics.drawCenteredString(font, TITLE, size.x / 2)
        }
      }
    }
  }
}
