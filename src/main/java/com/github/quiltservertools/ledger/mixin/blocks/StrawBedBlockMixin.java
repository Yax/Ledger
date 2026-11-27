package com.github.quiltservertools.ledger.mixin.blocks;

import com.github.quiltservertools.ledger.callbacks.BlockBreakCallback;
import com.github.quiltservertools.ledger.utility.Sources;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StrawBedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// 26.4 removed StrawBedBlock.destroyBed; both methods call Level.destroyBlock now.
@Mixin(StrawBedBlock.class)
public abstract class StrawBedBlockMixin {
    @WrapOperation(method = "destroyOnUse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean logStrawBedUse(Level world, BlockPos pos, boolean drop, Operation<Boolean> original,
                                   @Local(argsOnly = true) Player player) {
        return ledgerLogStrawBedBreak(world, pos, drop, original, player);
    }

    @WrapOperation(method = "destroyOnLeave", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean logStrawBedLeave(Level world, BlockPos pos, boolean drop, Operation<Boolean> original) {
        return ledgerLogStrawBedBreak(world, pos, drop, original, null);
    }

    @Unique
    private boolean ledgerLogStrawBedBreak(Level world, BlockPos pos, boolean drop, Operation<Boolean> original,
                                           @Nullable Player player) {
        BlockState state = world.getBlockState(pos);
        BlockEntity blockEntity = world.getBlockEntity(pos);
        boolean result = original.call(world, pos, drop);
        if (!state.isAir() && world.getBlockState(pos).isAir()) {
            BlockBreakCallback.EVENT.invoker().breakBlock(world, pos, state, blockEntity, Sources.INTERACT, player);
        }
        return result;
    }
}
