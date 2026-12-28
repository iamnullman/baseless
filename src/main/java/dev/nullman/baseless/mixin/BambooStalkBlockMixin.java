package dev.nullman.baseless.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.nullman.baseless.Disguise;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BambooStalkBlock.class)
abstract class BambooStalkBlockMixin {

    @ModifyReturnValue(method = "getCollisionShape", at = @At("RETURN"))
    private VoxelShape baseless$solid(VoxelShape shown, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Disguise.solid(state, pos, shown);
    }
}
