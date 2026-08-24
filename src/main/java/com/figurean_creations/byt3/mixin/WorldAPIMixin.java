package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.lib.apache.commons.tuple.Pair;
import com.figurean_creations.byt3.Byt3Util;
import com.figurean_creations.byt3.helper.CallerContext;
import com.figurean_creations.byt3.lua.BackportsAPI;
import org.figuramc.figura.lua.ReadOnlyLuaTable;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.luaj.vm2.*;
import org.luaj.vm2.lib.VarArgFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(value = WorldAPI.class, remap = false)
public class WorldAPIMixin {
    @Inject(method = "avatarVars", at = @At(value = "RETURN"), cancellable = true)
    private static void avatarVarsMixin(CallbackInfoReturnable<Map<String, LuaTable>> cir) {
        Map<String, LuaTable> val = cir.getReturnValue();
        Map<String, LuaTable> ret = new HashMap<>();
        Pair<UUID, String> caller = BackportsAPI.callerStack.get().peek();
        if (caller == null) throw new IllegalStateException("Caller stack peek gave null (?!?!?!?)");
        for (Map.Entry<String, LuaTable> e : val.entrySet()) {
            ret.put(e.getKey(), Byt3Util.createReadOnlyLuaTable(byt3$transformTable(e.getValue(), caller.getLeft(), UUID.fromString(e.getKey()))));
        }
        cir.setReturnValue(ret);
    }


    @Unique
    private static LuaTable byt3$transformTable(LuaTable table, UUID caller, UUID owner) {
        LuaTable ret = new LuaTable();

        for (LuaValue key : table.keys()) {
            LuaValue value = table.rawget(key);
            if (value.isfunction()) {
                ret.rawset(key, byt3$transformFunction(value.checkfunction(), caller, owner));
            } else if (value.istable()) {
                ret.rawset(key, byt3$transformTable(value.checktable(), caller, owner));
            } else {
                ret.rawset(key, value);
            }
        }
        return ret;
    }

    @Unique
    private static LuaValue byt3$transformFunction(LuaFunction func, UUID caller, UUID owner) {
        return new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                try(CallerContext ctx = BackportsAPI.openCallerContext(caller, owner, "TransformedFunction/" + func.hashCode())) {
                    return func.invoke(args);
                }
            }
        };
    }
}
