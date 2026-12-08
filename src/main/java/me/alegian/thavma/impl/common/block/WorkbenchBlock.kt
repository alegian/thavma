package me.alegian.thavma.impl.common.block

import me.alegian.thavma.impl.Thavma
import me.alegian.thavma.impl.common.menu.WorkbenchMenu
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult

class WorkbenchBlock : Block(Properties.ofFullCopy(Blocks.STONE).noOcclusion()) {
  override fun useWithoutItem(
    pState: BlockState,
    pLevel: Level,
    pPos: BlockPos,
    pPlayer: Player,
    pHitResult: BlockHitResult
  ): InteractionResult {
    if (pLevel.isClientSide) return InteractionResult.SUCCESS
    else {
      pPlayer.openMenu(pState.getMenuProvider(pLevel, pPos))
      return InteractionResult.CONSUME
    }
  }

  override fun getMenuProvider(pState: BlockState, pLevel: Level, pPos: BlockPos): MenuProvider =
    SimpleMenuProvider(
      {
        pContainerId,
        pPlayerInventory,
        player
        ->
        WorkbenchMenu(pContainerId, pPlayerInventory, ContainerLevelAccess.create(pLevel, pPos))
      },
      Component.translatable(CONTAINER_TITLE)
    )

  companion object {
    const val CONTAINER_TITLE = "container." + Thavma.MODID + ".arcane_workbench"
  }
}
