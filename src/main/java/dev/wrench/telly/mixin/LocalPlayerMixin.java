package dev.wrench.telly.mixin;

import dev.wrench.telly.SilentRotation;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swaps the silent rotation in only while the movement packet is being built. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Unique private float telly$realYaw;
    @Unique private float telly$realPitch;
    @Unique private boolean telly$swapped;

    @Inject(method = "sendPosition", at = @At("HEAD"))
    private void telly$swapIn(CallbackInfo ci) {
        if (!SilentRotation.active()) return;
        LocalPlayer self = (LocalPlayer) (Object) this;
        telly$realYaw = self.getYRot();
        telly$realPitch = self.getXRot();
        telly$swapped = true;
        self.setYRot(SilentRotation.yaw());
        self.setXRot(SilentRotation.pitch());
    }

    @Inject(method = "sendPosition", at = @At("RETURN"))
    private void telly$swapOut(CallbackInfo ci) {
        if (!telly$swapped) return;
        LocalPlayer self = (LocalPlayer) (Object) this;
        self.setYRot(telly$realYaw);
        self.setXRot(telly$realPitch);
        telly$swapped = false;
    }
}
