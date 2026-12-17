package me.alegian.thavma.impl.client.gui.book

import me.alegian.thavma.impl.client.ClientHelper
import me.alegian.thavma.impl.client.gui.layout.*
import me.alegian.thavma.impl.client.renderer.AspectRenderer
import me.alegian.thavma.impl.client.texture.Texture
import me.alegian.thavma.impl.client.util.blit
import me.alegian.thavma.impl.client.util.drawCenteredString
import me.alegian.thavma.impl.client.util.translateXY
import me.alegian.thavma.impl.client.util.usePose
import me.alegian.thavma.impl.common.book.InfusionRecipeFeature
import me.alegian.thavma.impl.common.recipe.translationId
import me.alegian.thavma.impl.init.registries.deferred.T7RecipeTypes
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Renderable
import net.minecraft.network.chat.Component
import net.minecraft.world.item.crafting.Ingredient
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object InfusionRecipeFeatureRenderer : PageFeatureRenderer<InfusionRecipeFeature> {
  private val CIRCLE = Texture("gui/book/infusion", 96, 96, 96, 96)
  private val SOCKET = Texture("gui/book/infusion_item", 32, 32, 32, 32)
  private val RESULT = Texture("gui/book/result", 32, 32, 32, 32)
  private val TITLE = Component.translatable(T7RecipeTypes.INFUSION.get().translationId)
  private const val GAP = 8
  private const val ITEM_SIZE = 16
  private const val ASPECT_SIZE = 16
  private const val ASPECT_GAP = 4
  private val RESULT_PADDING_X = (RESULT.width - ITEM_SIZE) / 2
  private val RESULT_PADDING_Y = (RESULT.height - ITEM_SIZE) / 2
  private val SOCKET_PADDING_X = (SOCKET.width - ITEM_SIZE) / 2
  private val SOCKET_PADDING_Y = (SOCKET.height - ITEM_SIZE) / 2

  override fun initPageFeature(screen: EntryScreen, feature: InfusionRecipeFeature) {
    val minecraft = Minecraft.getInstance()
    val level = minecraft.level ?: return
    val recipe = feature.infusionRecipe
    val result = recipe.getResultItem(level.registryAccess())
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

      Box({
        width = fixed(CIRCLE.width + SOCKET.width)
        height = fixed(CIRCLE.height + SOCKET.height)
      }) {
        draw {
          Renderable { guiGraphics, _, _, _ ->
            guiGraphics.usePose {
              translateXY(SOCKET.width / 2, SOCKET.height / 2)
              guiGraphics.blit(CIRCLE)
            }
            ingredient(guiGraphics, recipe.base, CIRCLE.width / 2, CIRCLE.height / 2, false)
            for ((i, component) in recipe.components.withIndex()) {
              val angle = 2 * PI * i / recipe.components.size
              val x = ((1 - sin(angle)) * CIRCLE.width / 2).roundToInt()
              val y = ((1 - cos(angle)) * CIRCLE.height / 2).roundToInt()
              ingredient(guiGraphics, component, x, y)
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

  private fun ingredient(guiGraphics: GuiGraphics, ingredient: Ingredient, x: Int, y: Int, drawSocket: Boolean = true) {
    guiGraphics.usePose {
      translateXY(x, y)
      if (drawSocket) guiGraphics.blit(SOCKET)
      val items = ingredient.items
      if (items.isNotEmpty()) {
        val stack = items[((ClientHelper.ticks() / 20) % items.size).toInt()]
        guiGraphics.renderItem(stack, SOCKET_PADDING_X, SOCKET_PADDING_Y)
        guiGraphics.renderItemDecorations(Minecraft.getInstance().font, stack, SOCKET_PADDING_X, SOCKET_PADDING_Y)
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
