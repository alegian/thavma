package me.alegian.thavma.impl.common.book

import com.mojang.serialization.codecs.RecordCodecBuilder
import me.alegian.thavma.impl.common.recipe.CrucibleRecipe
import me.alegian.thavma.impl.init.registries.deferred.PageFeatureTypes
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import kotlin.jvm.optionals.getOrNull

class CrucibleRecipeFeature(val recipeId: ResourceLocation) : PageFeature {
  val crucibleRecipe: CrucibleRecipe
    get() {
      val recipe = Minecraft
        .getInstance()
        .level
        ?.recipeManager
        ?.byKey(recipeId)
        ?.getOrNull()
        ?.value()
      require(recipe is CrucibleRecipe) { "Recipe $recipeId is not a crucible recipe" }
      return recipe
    }

  override val type: PageFeatureType<*>
    get() = PageFeatureTypes.CRUCIBLE_RECIPE.get()

  companion object {
    val CODEC = RecordCodecBuilder.mapCodec { builder ->
      builder
        .group(
          ResourceLocation.CODEC.fieldOf("recipe_id").forGetter(CrucibleRecipeFeature::recipeId),
        ).apply(builder, ::CrucibleRecipeFeature)
    }
  }
}
