package me.alegian.thavma.impl.init.registries.deferred

import me.alegian.thavma.impl.Thavma
import me.alegian.thavma.impl.common.book.*
import me.alegian.thavma.impl.init.registries.T7Registries
import me.alegian.thavma.impl.rl
import net.neoforged.neoforge.registries.DeferredRegister

object PageFeatureTypes {
  val REGISTRAR = DeferredRegister.create(T7Registries.PAGE_FEATURE_TYPE.key(), Thavma.MODID)

  val PARAGRAPH =
    REGISTRAR.register("paragraph") { -> PageFeatureType<ParagraphFeature>(rl("paragraph"), ParagraphFeature.CODEC) }
  val TITLE = REGISTRAR.register("title") { -> PageFeatureType<TitleFeature>(rl("title"), TitleFeature.CODEC) }
  val FIGURE = REGISTRAR.register("figure") { -> PageFeatureType<FigureFeature>(rl("figure"), FigureFeature.CODEC) }
  val CRAFTING_RECIPE = REGISTRAR.register("crafting_recipe") { ->
    PageFeatureType<CraftingRecipeFeature>(rl("crafting_recipe"), CraftingRecipeFeature.CODEC)
  }
  val WORKBENCH_RECIPE = REGISTRAR.register("workbench_recipe") { ->
    PageFeatureType<WorkbenchRecipeFeature>(rl("workbench_recipe"), WorkbenchRecipeFeature.CODEC)
  }
  val INFUSION_RECIPE = REGISTRAR.register("infusion_recipe") { ->
    PageFeatureType<InfusionRecipeFeature>(rl("infusion_recipe"), InfusionRecipeFeature.CODEC)
  }
  val CRUCIBLE_RECIPE = REGISTRAR.register("crucible_recipe") { ->
    PageFeatureType<CrucibleRecipeFeature>(rl("crucible_recipe"), CrucibleRecipeFeature.CODEC)
  }
  val BREAK = REGISTRAR.register("break") { -> PageFeatureType(rl("break"), PageBreakFeature.CODEC) }
}
