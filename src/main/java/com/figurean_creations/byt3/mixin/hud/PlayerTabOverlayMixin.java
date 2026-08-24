package com.figurean_creations.byt3.mixin.hud;

import com.figurean_creations.byt3.Byt3Enums;
import com.figurean_creations.byt3.Byt3Plugin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void renderMixin(GuiGraphics guiGraphics, int i, Scoreboard scoreboard, Objective objective, CallbackInfo ci) {
        if (Byt3Plugin.shouldHide(Byt3Enums.GUI_ELEMENT.PLAYER_TAB_OVERLAY)) ci.cancel();
    }
}
