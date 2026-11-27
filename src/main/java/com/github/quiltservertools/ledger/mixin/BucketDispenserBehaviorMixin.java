package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.BlockBreakCallback;
import com.github.quiltservertools.ledger.callbacks.BlockChangeCallback;
import com.github.quiltservertools.ledger.utility.Sources;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.FillBucketDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// 26.4 replaced the dispenser behaviours with data-driven DispenseBehavior classes.
// An empty bucket in a dispenser is FillBucketDispenseBehavior now.
@Mixin(FillBucketDispenseBehavior.class)
public abstract class BucketDispenserBehaviorMixin {

    @ModifyExpressionValue(
            method = "execute",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/BucketPickup;pickupBlock(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private ItemStack logFluidPickup(ItemStack pickup, @Local(argsOnly = true) BlockSource pointer, @Local BlockPos pos, @Local BlockState blockState) {
        var world = pointer.level();
        if (!pickup.isEmpty()) {
            if (!blockState.getFluidState().isEmpty() || blockState.is(Blocks.POWDER_SNOW)) {
                BlockBreakCallback.EVENT.invoker().breakBlock(world, pos, blockState, world.getBlockEntity(pos), Sources.REDSTONE);
            } else {
                BlockChangeCallback.EVENT.invoker().changeBlock(
                        world,
                        pos,
                        blockState,
                        world.getBlockState(pos),
                        world.getBlockEntity(pos),
                        world.getBlockEntity(pos),
                        Sources.REDSTONE
                );
            }
        }
        return pickup;
    }

}
