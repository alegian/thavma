package me.alegian.thavma.impl.common.book

import com.mojang.serialization.codecs.RecordCodecBuilder
import me.alegian.thavma.impl.init.registries.deferred.PageFeatureTypes
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.crafting.CraftingRecipe
import kotlin.jvm.optionals.getOrNull

class CraftingRecipeFeature(val recipeId: ResourceLocation) : PageFeature {
  val craftingRecipe: CraftingRecipe
    get() {
      val recipe = Minecraft
        .getInstance()
        .level
        ?.recipeManager
        ?.byKey(recipeId)
        ?.getOrNull()
        ?.value()
      require(recipe is CraftingRecipe) { "Recipe $recipeId is not a crafting recipe" }
      return recipe
    }

  override val type: PageFeatureType<*>
    get() = PageFeatureTypes.CRAFTING_RECIPE.get()

  companion object {
    val CODEC = RecordCodecBuilder.mapCodec { builder ->
      builder
        .group(
          ResourceLocation.CODEC.fieldOf("recipe_id").forGetter(CraftingRecipeFeature::recipeId),
        ).apply(builder, ::CraftingRecipeFeature)
    }
  }
}
