package dev.nullman.baseless.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nullman.baseless.Disguise;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WeatherEffectRenderer.class)
abstract class WeatherEffectRendererMixin {

    @Inject(method = {"createRainColumnInstance", "createSnowColumnInstance"}, at = @At("HEAD"))
    private void baseless$column(RandomSource random, long time, int x, int bottom, int top, int z, int light, float partialTick, CallbackInfoReturnable<?> info) {
        Disguise.column(random, x, z);
    }

    // Rain takes a second number straight from the coordinates.
    @Expression("? & 255")
    @ModifyExpressionValue(method = "createRainColumnInstance", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int baseless$rain(int real, RandomSource random, long time, int x, int bottom, int top, int z) {
        return Disguise.rain(real, x, z);
    }
}
