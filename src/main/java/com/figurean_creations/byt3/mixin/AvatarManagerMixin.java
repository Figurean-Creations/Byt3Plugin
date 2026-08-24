package com.figurean_creations.byt3.mixin;

import com.figurean_creations.byt3.Byt3Plugin;
import com.figurean_creations.byt3.helper.Byt3BlockHandler;
import com.figurean_creations.byt3.lua.Byt3API;
import com.figurean_creations.byt3.not_a_mixin.AvatarExtensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = AvatarManager.class, remap = false)
public abstract class AvatarManagerMixin {
    @Shadow
    public static boolean panic;

    @Inject(method="reloadAvatar", at = @At("HEAD"))
    private static void reloadAvatarMixin(UUID id, CallbackInfo ci) {
        Avatar av = AvatarManager.getLoadedAvatar(id);
        if (av != null) {
            Byt3API byt3 = ((AvatarExtensions)av).byt3$getByt3();
            if (byt3 != null) byt3.cleanup();
        }
    }

    @Inject(method = "togglePanic", at = @At("TAIL"))
    private static void togglePanicMixin(CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Byt3BlockHandler.panic(level, panic);
        if (Byt3Plugin.hostInstance != null) Byt3Plugin.hostInstance.onPanic(panic);
    }
}
