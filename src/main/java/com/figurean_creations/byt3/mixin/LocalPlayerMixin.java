package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import com.figurean_creations.byt3.Byt3Plugin;
import com.figurean_creations.byt3.lua.Byt3API;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.figuramc.figura.avatar.AvatarManager;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends Player {
    public LocalPlayerMixin(Level level, BlockPos blockPos, float f, GameProfile gameProfile) {
        super(level, blockPos, f, gameProfile);
    }

    //? if neoforge && >=1.21 {
    /*@WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;mayFly()Z"))
    public boolean mayFlyMixin(LocalPlayer instance, Operation<Boolean> original) {
        boolean orig = original.call(instance);
        Byt3API byt3 = Byt3Plugin.hostInstance;
        if (byt3 == null) return orig;
        if (!byt3.mayFly.isOverridden()) return orig;
        if (!byt3.cheatsEnabled()) return orig;
        if (AvatarManager.panic) return orig;
        return byt3.mayFly.getValue();
    }
    *///?} else {
    @WrapOperation(
            method = "aiStep",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/player/Abilities;mayfly:Z",
                    opcode = Opcodes.GETFIELD
            )
    )
    public boolean getAbilitiesMixin(Abilities instance, Operation<Boolean> original) {
        boolean orig = original.call(instance);
        Byt3API byt3 = Byt3Plugin.hostInstance;
        if (byt3 == null) return orig;
        if (!byt3.mayFly.isOverridden()) return orig;
        if (!byt3.cheatsEnabled()) return orig;
        if (AvatarManager.panic) return orig;
        return byt3.mayFly.getValue();
    }
    //?}
}
