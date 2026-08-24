package com.figurean_creations.byt3.mixin;

import com.figurean_creations.byt3.Byt3Plugin;
import com.figurean_creations.byt3.lua.Byt3API;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class BlockMixin {
    @Inject(method = "getFriction", at = @At("HEAD"), cancellable = true)
    public void getFrictionMixin(CallbackInfoReturnable<Float> cir) {
        if (Byt3Plugin.hostInstance != null) {
            if (AvatarManager.panic) return;
            Byt3API api = Byt3Plugin.hostInstance;
            if (!api.cheatsEnabled()) return;
            if (!api.frictionValue.isOverridden()) return;
            cir.setReturnValue(api.frictionValue.getValue());
        }
    }
}
