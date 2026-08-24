package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.figurean_creations.byt3.Byt3Settings;
import net.minecraft.world.item.ItemStack;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaError;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = LuaUtils.class, remap = false)
public class LuaUtilsMixin {
    //? if >=1.20.5 {
    @WrapMethod(method = "parseItemStackMap")
    private static ItemStackAPI byt3$lenientMode(String methodName, Object item, Operation<ItemStackAPI> original) {
    //?} else {
    /*@WrapMethod(method = "parseItemStack")
    private static ItemStack byt3$lenientMode(String methodName, Object item, Operation<ItemStack> original) {
    *///?}
        try {
            return original.call(methodName, item);
        } catch (LuaError e) {
            if (Byt3Settings.LENIENT_MODE.getBool() && e.getMessage().contains("Could not parse"))
                //? if >=1.20.5 {
                return new ItemStackAPI(ItemStack.EMPTY);
                //?} else {
                /*return ItemStack.EMPTY;
                *///?}

            throw e;
        }
    }
}
