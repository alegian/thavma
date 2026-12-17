package me.alegian.thavma.impl.common.book

import com.mojang.serialization.codecs.RecordCodecBuilder
import me.alegian.thavma.impl.common.recipe.WorkbenchRecipe
import me.alegian.thavma.impl.init.registries.deferred.PageFeatureTypes
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import kotlin.jvm.optionals.getOrNull

class WorkbenchRecipeFeature(val recipeId: ResourceLocation) : PageFeature {
  val workbenchRecipe: WorkbenchRecipe
    get() {
      val recipe = Minecraft
        .getInstance()
        .level
        ?.recipeManager
        ?.byKey(recipeId)
        ?.getOrNull()
        ?.value()
      require(recipe is WorkbenchRecipe) { "Recipe $recipeId is not a workbench recipe" }
      return recipe
    }

  override val type: PageFeatureType<*>
    get() = PageFeatureTypes.WORKBENCH_RECIPE.get()

  companion object {
    val CODEC = RecordCodecBuilder.mapCodec { builder ->
      builder
        .group(
          ResourceLocation.CODEC.fieldOf("recipe_id").forGetter(WorkbenchRecipeFeature::recipeId),
        ).apply(builder, ::WorkbenchRecipeFeature)
    }
  }
}
