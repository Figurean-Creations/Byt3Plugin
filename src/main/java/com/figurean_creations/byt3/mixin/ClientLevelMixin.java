package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.figurean_creations.byt3.helper.Byt3BlockHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelHeightAccessor.class)
public interface ClientLevelMixin {
//    @WrapMethod(method = "isOutsideBuildHeight(I)Z")
//    default boolean byt3$unlock(int i, Operation<Boolean> original) {
//        if (Byt3BlockHandler.UNLOCK_HEIGHT)
//            return false;
//        return original.call(i);
//    }
}
