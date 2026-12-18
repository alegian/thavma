package me.alegian.thavma.impl.client.renderer.blockentity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import me.alegian.thavma.impl.client.renderer.geo.layer.ItemRenderLayer
import me.alegian.thavma.impl.client.renderer.renderFlyingAspects
import me.alegian.thavma.impl.client.util.translate
import me.alegian.thavma.impl.common.block.entity.MatrixBE
import me.alegian.thavma.impl.common.infusion.trajectoryLength
import me.alegian.thavma.impl.common.util.unaryMinus
import me.alegian.thavma.impl.common.util.use
import me.alegian.thavma.impl.init.registries.deferred.Aspects
import me.alegian.thavma.impl.init.registries.deferred.T7DataComponents.INFUSION_STATE
import me.alegian.thavma.impl.rl
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.phys.AABB
import org.joml.Vector3f
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.cache.`object`.GeoBone
import software.bernie.geckolib.model.DefaultedBlockGeoModel
import software.bernie.geckolib.renderer.GeoBlockRenderer
import software.bernie.geckolib.renderer.layer.GeoRenderLayer
import software.bernie.geckolib.util.RenderUtil

class MatrixBER : GeoBlockRenderer<MatrixBE>(DefaultedBlockGeoModel(rl("infusion_matrix"))) {
  init {
    addRenderLayer(MatrixTextureRenderLayer(this))
    addRenderLayer(MatrixAspectRenderLayer(this))
    addRenderLayer(ItemRenderLayer(this, 0.375f))
    addRenderLayer(FlyingAspectsRenderLayer(this))
  }

  override fun getRenderBoundingBox(blockEntity: MatrixBE) = AABB.INFINITE

  override fun renderRecursively(poseStack: PoseStack, animatable: MatrixBE, bone: GeoBone, renderType: RenderType, bufferSource: MultiBufferSource, buffer: VertexConsumer, isReRender: Boolean, partialTick: Float, packedLight: Int, packedOverlay: Int, colour: Int) {
    if (bone.name == "bone" && !animatable.hasRing) return
    super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour)
  }
}


private class MatrixTextureRenderLayer(renderer: MatrixBER) : GeoRenderLayer<MatrixBE>(renderer) {
  private val texture = rl("textures/block/infusion_matrix_overlay.png")

  override fun render(poseStack: PoseStack, be: MatrixBE, bakedModel: BakedGeoModel, renderType: RenderType?, bufferSource: MultiBufferSource, buffer: VertexConsumer?, partialTick: Float, packedLight: Int, packedOverlay: Int) {
    val layerRenderType = RenderType.entityTranslucent(texture)
    getRenderer().reRender(
      bakedModel, poseStack, bufferSource, be, layerRenderType,
      bufferSource.getBuffer(layerRenderType), partialTick, packedLight, packedOverlay, 0x40FFFFFF
    )
  }
}


private class MatrixAspectRenderLayer(renderer: MatrixBER) : GeoRenderLayer<MatrixBE>(renderer) {
  private val texture = rl("textures/aspect/ignis.png")

  override fun renderForBone(poseStack: PoseStack, be: MatrixBE, bone: GeoBone, renderType: RenderType, bufferSource: MultiBufferSource, buffer: VertexConsumer, partialTick: Float, packedLight: Int, packedOverlay: Int) {
    if (bone.isHidden || bone.cubes.isEmpty()) return

    val aspectBuffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture))
    val color = Aspects.IGNIS.get().color
    for (cube in bone.cubes) {
      poseStack.use {
        // The per-bone hook already includes all animated parent transforms.
        RenderUtil.translateToPivotPoint(this, cube)
        RenderUtil.rotateMatrixAroundCube(this, cube)
        RenderUtil.translateAwayFromPivotPoint(this, cube)

        val pose = last()
        for (quad in cube.quads()) {
          if (quad == null) continue

          val vertices = quad.vertices()
          val center = Vector3f()
          for (vertex in vertices) center.add(vertex.position())
          center.div(4f)
          val normal = pose.normal().transform(Vector3f(quad.normal())).normalize()

          for ((index, vertex) in vertices.withIndex()) {
            // Inset the icon to 4/7 of the face, independent of the model's UVs.
            val position = Vector3f(vertex.position()).sub(center).mul(4f / 7f).add(center)
              .fma(0.0005f, quad.normal())
            pose.pose().transformPosition(position)
            val u = if (index == 0 || index == 3) 1f else 0f
            val v = if (index < 2) 0f else 1f
            aspectBuffer.addVertex(
              position.x, position.y, position.z, color, u, v,
              packedOverlay, packedLight, normal.x, normal.y, normal.z
            )
          }
        }
      }
    }
  }
}


private class FlyingAspectsRenderLayer(renderer: MatrixBER) : GeoRenderLayer<MatrixBE>(renderer) {
  override fun render(poseStack: PoseStack, be: MatrixBE, bakedModel: BakedGeoModel, renderType: RenderType?, bufferSource: MultiBufferSource, buffer: VertexConsumer?, partialTick: Float, packedLight: Int, packedOverlay: Int) {
    val flyingAspects = be.get(INFUSION_STATE)?.flyingAspects
    if (flyingAspects?.isEmpty() ?: true) return

    poseStack.use {
      translate(-be.blockPos.center)
      val flyingStream = flyingAspects.filterNotNull().associate {
        Pair(
          it.blockPos.center,
          trajectoryLength(it.blockPos.center, be.drainPos)
        )
      }
      val ticks = Minecraft.getInstance().levelRenderer.ticks + partialTick
      for (f in flyingStream) {
        val firstIndex = flyingAspects.indexOfFirst { f.key == it?.blockPos?.center }
        val head = f.value - 1 - firstIndex
        val length = 1 + flyingAspects.indexOfLast { f.key == it?.blockPos?.center } - firstIndex
        val aspect = flyingAspects[firstIndex]?.aspectStack?.aspect ?: continue
        val colorWithAlpha = 0x44000000 or (aspect.color and 0xffffff)
        if (head < 0) continue
        renderFlyingAspects(f.key, be.drainPos, 1.2, head, length, poseStack, Minecraft.getInstance().renderBuffers().bufferSource(), ticks, colorWithAlpha, 0.12)
      }
    }
  }
}
