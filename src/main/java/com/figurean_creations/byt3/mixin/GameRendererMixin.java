package com.figurean_creations.byt3.mixin;

import com.figurean_creations.byt3.lua.Byt3API;
import com.figurean_creations.byt3.not_a_mixin.AvatarExtensions;
//? if >1.21 {
import net.minecraft.client.DeltaTracker;
//?}

import net.minecraft.client.renderer.GameRenderer;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "render", at = @At("HEAD"))
    //? if >1.21 {
    private void byt3$prerenderEvent(DeltaTracker deltaTracker, boolean bl, CallbackInfo ci) {
    //?} else {
    /*private void byt3$prerenderEvent(float f, long l, boolean bl, CallbackInfo ci) {
    *///?}
        if (AvatarManager.panic) return;
        AvatarManager.executeAll("preRenderBackport", a -> {
            Byt3API byt3 = ((AvatarExtensions)a).byt3$getByt3();
            if (byt3 == null) return;
            if (a.luaRuntime == null) return;
            if (a.luaRuntime.getUser() == null) return;
            //? if >1.21 {
            a.run(byt3.backports.PRE_RENDER, a.render, deltaTracker.getGameTimeDeltaPartialTick(bl), a.renderMode.name());
            //?} else {
            /*a.run(byt3.backports.PRE_RENDER, a.render, f, a.renderMode.name());
            *///?}

        });
    }
}
