package me.alegian.thavma.impl.client.gui.book

import me.alegian.thavma.impl.client.ClientHelper
import me.alegian.thavma.impl.client.gui.layout.*
import me.alegian.thavma.impl.client.renderer.AspectRenderer
import me.alegian.thavma.impl.client.texture.Texture
import me.alegian.thavma.impl.client.util.drawCenteredString
import me.alegian.thavma.impl.common.book.WorkbenchRecipeFeature
import me.alegian.thavma.impl.common.recipe.translationId
import me.alegian.thavma.impl.init.registries.deferred.T7RecipeTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.Renderable
import net.minecraft.network.chat.Component

object WorkbenchRecipeFeatureRenderer : PageFeatureRenderer<WorkbenchRecipeFeature> {
  private val GRID = Texture("gui/book/workbench", 120, 120, 120, 120)
  private val RESULT = Texture("gui/book/result", 32, 32, 32, 32)
  private val TITLE = Component.translatable(T7RecipeTypes.WORKBENCH.get().translationId)
  private const val GAP = 8
  private const val ITEM_SIZE = 16
  private const val ASPECT_SIZE = 16
  private const val ASPECT_GAP = 4
  private val SLOT_WIDTH = GRID.width / 3
  private val SLOT_HEIGHT = GRID.height / 3
  private val GRID_PADDING_X = (SLOT_WIDTH - ITEM_SIZE) / 2
  private val GRID_PADDING_Y = (SLOT_HEIGHT - ITEM_SIZE) / 2
  private val RESULT_PADDING_X = (RESULT.width - ITEM_SIZE) / 2
  private val RESULT_PADDING_Y = (RESULT.height - ITEM_SIZE) / 2

  override fun initPageFeature(screen: EntryScreen, feature: WorkbenchRecipeFeature) {
    val minecraft = Minecraft.getInstance()
    val level = minecraft.level ?: return
    val recipe = feature.workbenchRecipe
    val result = recipe.getResultItem(level.registryAccess())
    val ingredients = recipe.ingredients
    val recipeWidth = recipe.pattern.width()
    val recipeHeight = recipe.pattern.height()
    val aspects = recipe.aspects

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
                val isCorner = x != 1 && y != 1
                val inset = if (isCorner) 12 else 4
                val itemX = x * SLOT_WIDTH + GRID_PADDING_X + inwardOffset(x, inset)
                val itemY = y * SLOT_HEIGHT + GRID_PADDING_Y + inwardOffset(y, inset)
                guiGraphics.renderItem(stack, itemX, itemY)
                guiGraphics.renderItemDecorations(minecraft.font, stack, itemX, itemY)
              }
            }
          }
        }
      }

      if (!aspects.isEmpty) {
        Row({ gap = ASPECT_GAP }) {
          for (aspectStack in aspects) {
            Box({ size = fixed(ASPECT_SIZE) }) {
              draw {
                Renderable { guiGraphics, _, _, _ ->
                  AspectRenderer.renderAspect(guiGraphics, aspectStack)
                }
              }
            }
          }
        }
      }
    }
  }

  private fun inwardOffset(index: Int, amount: Int) = when (index) {
    0 -> amount
    2 -> -amount
    else -> 0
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
