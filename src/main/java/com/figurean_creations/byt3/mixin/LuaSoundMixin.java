package com.figurean_creations.byt3.mixin;

import com.mojang.blaze3d.audio.SoundBuffer;
import com.figurean_creations.byt3.Byt3Permissions;
import com.figurean_creations.byt3.Byt3Settings;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.ChannelAccess;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.lua.api.sound.LuaSound;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LuaSound.class, remap = false)
public class LuaSoundMixin {
    @Shadow
    private ChannelAccess.ChannelHandle handle;

    @Shadow
    @Final
    private Avatar owner;

    @Shadow
    @Final
    private SoundBuffer buffer;

    @Shadow
    @Final
    private Sound sound;

    @Unique
    private boolean byt3$shouldCancelStereoSound() {
        if (owner.permissions.get(Byt3Permissions.STEREO_SOUNDS) == 0) {
            owner.noPermissions.add(Byt3Permissions.STEREO_SOUNDS);
            return true;
        } else {
            owner.noPermissions.remove(Byt3Permissions.STEREO_SOUNDS);
            if (Byt3Settings.TOAST_ON_STEREO.getBool())
                FiguraToast.sendToast("Stereo sound", "By " + owner.entityName);
        }
        return false;
    }

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    public void byt3$stereoPermission(CallbackInfoReturnable<LuaSound> cir) {
        var buf = this.buffer;
        if (buf != null) {
            var format = ((SoundBufferAccessor)buf).byt3$getFormat();
            if (format.getChannels() > 1) {
                if (byt3$shouldCancelStereoSound())
                    cir.setReturnValue((LuaSound)(Object)this);
            }
        }
    }

    @Inject(method = "lambda$play$4", at = @At("HEAD"), cancellable = true)
    public void byt3$stereoPermissionVanillaSoundNormal(SoundBuffer buffer, CallbackInfo ci) {
        var format = ((SoundBufferAccessor)buffer).byt3$getFormat();
        if (format.getChannels() > 1) {
            if (byt3$shouldCancelStereoSound())
                ci.cancel();
        }
    }

    @Inject(method = "lambda$play$6", at = @At("HEAD"), cancellable = true)
    public void byt3$stereoPermissionVanillaSoundStream(AudioStream stream, CallbackInfo ci) {
        var format = stream.getFormat();
        if (format.getChannels() > 1) {
            if (byt3$shouldCancelStereoSound())
                ci.cancel();
        }
    }
}
