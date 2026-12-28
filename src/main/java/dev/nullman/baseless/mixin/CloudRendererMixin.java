package dev.nullman.baseless.mixin;

import dev.nullman.baseless.Disguise;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CloudRenderer.class)
abstract class CloudRendererMixin {

    @ModifyVariable(method = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V",
            at = @At("HEAD"), argsOnly = true)
    private Vec3 baseless$move(Vec3 camera) {
        return Disguise.clouds(camera);
    }
}
