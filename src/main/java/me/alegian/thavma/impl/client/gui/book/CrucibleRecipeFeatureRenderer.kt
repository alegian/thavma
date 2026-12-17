package me.alegian.thavma.impl.client.gui.book

import me.alegian.thavma.impl.client.ClientHelper
import me.alegian.thavma.impl.client.gui.layout.*
import me.alegian.thavma.impl.client.renderer.AspectRenderer
import me.alegian.thavma.impl.client.texture.Texture
import me.alegian.thavma.impl.client.util.drawCenteredString
import me.alegian.thavma.impl.common.book.CrucibleRecipeFeature
import me.alegian.thavma.impl.common.recipe.translationId
import me.alegian.thavma.impl.init.registries.deferred.T7RecipeTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.Renderable
import net.minecraft.network.chat.Component

object CrucibleRecipeFeatureRenderer : PageFeatureRenderer<CrucibleRecipeFeature> {
  private val CRUCIBLE = Texture("gui/book/crucible", 96, 96, 96, 96)
  private val RESULT = Texture("gui/book/result", 32, 32, 32, 32)
  private val TITLE = Component.translatable(T7RecipeTypes.CRUCIBLE.get().translationId)
  private const val GAP = 8
  private const val ITEM_SIZE = 16
  private const val ASPECT_SIZE = 16
  private const val ASPECT_GAP = 4
  private val RESULT_PADDING_X = (RESULT.width - ITEM_SIZE) / 2
  private val RESULT_PADDING_Y = (RESULT.height - ITEM_SIZE) / 2
  private val CATALYST_PADDING_X = (CRUCIBLE.width - ITEM_SIZE) / 2
  private val CATALYST_PADDING_Y = (CRUCIBLE.height - ITEM_SIZE) / 2

  override fun initPageFeature(screen: EntryScreen, feature: CrucibleRecipeFeature) {
    val minecraft = Minecraft.getInstance()
    val level = minecraft.level ?: return
    val recipe = feature.crucibleRecipe
    val result = recipe.getResultItem(level.registryAccess())
    val catalystItems = recipe.catalyst.items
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

      TextureBox(CRUCIBLE) {
        draw {
          Renderable { guiGraphics, _, _, _ ->
            if (catalystItems.isNotEmpty()) {
              val stack = catalystItems[((ClientHelper.ticks() / 20) % catalystItems.size).toInt()]
              guiGraphics.renderItem(stack, CATALYST_PADDING_X, CATALYST_PADDING_Y)
              guiGraphics.renderItemDecorations(minecraft.font, stack, CATALYST_PADDING_X, CATALYST_PADDING_Y)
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
