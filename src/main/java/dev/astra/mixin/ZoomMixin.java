package dev.astra.mixin;

import dev.astra.Astra;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void astra$zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Float> cir) {
        if (Astra.zoom != null && Astra.zoom.isPressed()) cir.setReturnValue(cir.getReturnValue() / 4f);
    }
}
