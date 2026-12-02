package com.paralel.smoothcam.mixin;

import com.paralel.smoothcam.ModConfig;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Unique
    private double smoothDX = 0.0;

    @Unique
    private double smoothDY = 0.0;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void onTurnPlayer(double movementTime, CallbackInfo ci) {
        if (!ModConfig.antiJitterEnabled) {
            smoothDX = 0.0;
            smoothDY = 0.0;
            return;
        }

        double rawX = this.accumulatedDX * ModConfig.customSensitivity;
        double rawY = this.accumulatedDY * ModConfig.customSensitivity;

        double alpha = 1.0 - ModConfig.smoothingStrength;
        smoothDX = smoothDX + alpha * (rawX - smoothDX);
        smoothDY = smoothDY + alpha * (rawY - smoothDY);

        if (Math.abs(smoothDX) < 0.001 && Math.abs(rawX) == 0.0) {
            smoothDX = 0.0;
        }
        if (Math.abs(smoothDY) < 0.001 && Math.abs(rawY) == 0.0) {
            smoothDY = 0.0;
        }

        this.accumulatedDX = smoothDX;
        this.accumulatedDY = smoothDY;
    }
}
