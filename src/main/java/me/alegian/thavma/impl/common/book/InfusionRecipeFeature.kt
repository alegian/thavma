package me.alegian.thavma.impl.common.book

import com.mojang.serialization.codecs.RecordCodecBuilder
import me.alegian.thavma.impl.common.recipe.InfusionRecipe
import me.alegian.thavma.impl.init.registries.deferred.PageFeatureTypes
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import kotlin.jvm.optionals.getOrNull

class InfusionRecipeFeature(val recipeId: ResourceLocation) : PageFeature {
  val infusionRecipe: InfusionRecipe
    get() {
      val recipe = Minecraft
        .getInstance()
        .level
        ?.recipeManager
        ?.byKey(recipeId)
        ?.getOrNull()
        ?.value()
      require(recipe is InfusionRecipe) { "Recipe $recipeId is not an infusion recipe" }
      return recipe
    }

  override val type: PageFeatureType<*>
    get() = PageFeatureTypes.INFUSION_RECIPE.get()

  companion object {
    val CODEC = RecordCodecBuilder.mapCodec { builder ->
      builder
        .group(
          ResourceLocation.CODEC.fieldOf("recipe_id").forGetter(InfusionRecipeFeature::recipeId),
        ).apply(builder, ::InfusionRecipeFeature)
    }
  }
}
