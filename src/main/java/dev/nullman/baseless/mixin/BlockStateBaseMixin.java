package dev.nullman.baseless.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.nullman.baseless.Disguise;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Every renderer asks here, Sodium included. */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {

    @Shadow
    protected abstract BlockState asState();

    @ModifyReturnValue(method = "getSeed", at = @At("RETURN"))
    private long baseless$turn(long real) {
        return Disguise.seed(real);
    }

    @ModifyReturnValue(method = "getOffset", at = @At("RETURN"))
    private Vec3 baseless$place(Vec3 real, BlockPos pos) {
        return Disguise.offset(asState(), pos, real);
    }
}
