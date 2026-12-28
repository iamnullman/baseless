package dev.nullman.baseless.mixin;

import dev.nullman.baseless.Disguise;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;

/** Dripstone and its like, which use their outline as collision. */
@Mixin(SpeleothemBlock.class)
abstract class SpeleothemBlockMixin extends Block {

    private SpeleothemBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Disguise.solid(state, pos, super.getCollisionShape(state, level, pos, context));
    }
}
