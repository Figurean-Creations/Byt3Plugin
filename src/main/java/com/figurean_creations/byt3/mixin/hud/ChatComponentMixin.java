package com.figurean_creations.byt3.mixin.hud;

import com.figurean_creations.byt3.Byt3Enums;
import com.figurean_creations.byt3.Byt3Plugin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    //? if >=1.21 {
    public void renderMixin(GuiGraphics guiGraphics, int i, int j, int k, boolean bl, CallbackInfo ci) {
    //?} else {
    /*public void renderMixin(GuiGraphics guiGraphics, int i, int j, int k, CallbackInfo ci) {
     *///?}
        if (Byt3Plugin.shouldHide(Byt3Enums.GUI_ELEMENT.CHAT)) ci.cancel();
    }
}
