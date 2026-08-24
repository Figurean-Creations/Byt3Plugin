package com.figurean_creations.byt3.lua;

import com.llamalad7.mixinextras.lib.apache.commons.tuple.Pair;
import com.figurean_creations.byt3.Byt3Util;
import com.figurean_creations.byt3.mixin.RuntimeAccessor;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.figuramc.figura.lua.LuaWhitelist;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;

import java.util.UUID;

// lua functions to aid in debugging Byt3Plugin.
// enable by going to Byt3Util and setting DEV_MODE to true.
@LuaWhitelist
public class DevAPI {
    public Avatar owner;
    public FiguraLuaRuntime runtime;
    public static boolean throw_on_bad_call_stack = true;
    public DevAPI(FiguraLuaRuntime runtime) {
        this.runtime = runtime;
        this.owner = runtime.owner;
    }

    // ...maybe not super useful, since it'd (theoretically) only run
    // while its your turn on the stack
    @LuaWhitelist
    public LuaValue get_caller_stack() {
        LuaTable ret = new LuaTable();
        int index = 1;
        for (Pair<UUID, String> stackValue : BackportsAPI.callerStack.get()) {
            LuaTable value = new LuaTable();
            value.set(1, stackValue.getLeft().toString());
            value.set(2, stackValue.getRight());
            ret.set(index, value);
            index++;
        }

        return ret;
    }

    @LuaWhitelist
    public LuaTable get_stack_ops() {
        LuaTable ret = new LuaTable();
        int i = 1;
        for (String op : BackportsAPI.ops.get()) {
            ret.set(i, op);
            i++;
        }
        return ret;
    }

    @LuaWhitelist
    public void disable_throw_on_bad_call_stack() {
        throw_on_bad_call_stack = false;
    }

    @LuaWhitelist
    public void error(String name) {
        Byt3Util.getAvatar(name).luaRuntime.error(new LuaError("MEOOOOOOOW :3"));
    }

    @LuaWhitelist
    public void printAs(String name, String val) {
        Avatar av = Byt3Util.getAvatar(name);
        Globals g = ((RuntimeAccessor)av.luaRuntime).getGlobals();
        g.get("print").call(val);
    }
}
