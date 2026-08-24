package com.figurean_creations.byt3.mixin;

import org.figuramc.figura.avatar.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = Avatar.class, remap = false)
public interface AvatarAccessor {
    @Invoker("getFileSize")
    public int byt3$getFileSize();
}
