package dev.nullman.baseless.mixin;

import dev.nullman.baseless.Disguise;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Biome.class)
abstract class BiomeMixin {

    @ModifyVariable(method = "getGrassColor", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double baseless$x(double x) {
        return Disguise.grassX(x);
    }

    @ModifyVariable(method = "getGrassColor", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double baseless$z(double z) {
        return Disguise.grassZ(z);
    }
}
