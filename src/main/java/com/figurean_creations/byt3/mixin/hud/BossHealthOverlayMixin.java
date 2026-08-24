package com.figurean_creations.byt3.mixin.hud;

import com.figurean_creations.byt3.Byt3Enums;
import com.figurean_creations.byt3.Byt3Plugin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void renderMixin(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (Byt3Plugin.shouldHide(Byt3Enums.GUI_ELEMENT.BOSS_HEALTH_OVERLAY)) ci.cancel();
    }
}
