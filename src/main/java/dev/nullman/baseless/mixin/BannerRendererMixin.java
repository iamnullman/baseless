package dev.nullman.baseless.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nullman.baseless.Disguise;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BannerRenderer.class)
abstract class BannerRendererMixin {

    @ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/BannerRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BannerBlockEntity;getBlockPos()Lnet/minecraft/core/BlockPos;"))
    private BlockPos baseless$wave(BlockPos real) {
        return Disguise.wave(real);
    }
}
