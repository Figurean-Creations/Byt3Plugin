package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.lib.apache.commons.tuple.Pair;
import com.figurean_creations.byt3.Byt3Permissions;
import com.figurean_creations.byt3.Byt3Plugin;
import com.figurean_creations.byt3.helper.AutoProfile;
import com.figurean_creations.byt3.lua.BackportsAPI;
import com.figurean_creations.byt3.helper.CallerContext;
import com.figurean_creations.byt3.lua.Byt3API;
import com.figurean_creations.byt3.lua.Byt3Profiler;
import com.figurean_creations.byt3.not_a_mixin.AvatarExtensions;
import com.figurean_creations.byt3.not_a_mixin.EventsAccessor;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.figuramc.figura.lua.api.event.LuaEvent;
import org.luaj.vm2.*;
import org.luaj.vm2.lib.VarArgFunction;
import org.luaj.vm2.lib.ZeroArgFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@Mixin(value = FiguraLuaRuntime.class, remap = false)
public abstract class FiguraLuaRuntimeMixin {
    @Unique
    public boolean injectIntoError = true;
    @Shadow
    @Final
    public Avatar owner;

    @Shadow
    public abstract void error(Throwable e);

    @Shadow
    @Final
    private Globals userGlobals;
    @Unique
    private ThreadLocal<Instant> endTime = new ThreadLocal<>();

    @Unique
    private LuaFunction byt3$getHookFunction;

    @Inject(method = "setupFiguraSandbox", at = @At("HEAD"))
    public void byt3$extractGetHook(CallbackInfo ci) {
        byt3$getHookFunction = userGlobals.get("debug").checktable().get("gethook").checkfunction();
    }

    @Unique
    private Function<Pair<LuaFunction, Pair<LuaNumber, LuaNumber>>, ZeroArgFunction> byt3$executiousInterruptus = (hook) -> new ZeroArgFunction() {
        private Integer callsRemaining = hook.getRight().getLeft().toint();
        private Integer callSteps = hook.getRight().getRight().toint();
        @Override
            public LuaValue call() {
                if (endTime.get() != null && endTime.get().isBefore(Instant.now()))
                    error("Execution timed out!");
                callsRemaining -= callSteps;
                if (callsRemaining <= 0) hook.getLeft().call();
                return null;
            }
    };

    @Unique
    public void byt3$injectExecTimeHook() {
        if (this.owner.permissions.get(Byt3Permissions.EXEC_TIME) != Integer.MAX_VALUE) {
            Varargs hook = byt3$getHookFunction.call().checkfunction();
            LuaFunction hookFunc = hook.arg(1).checkfunction();
            LuaValue mask = hook.arg(2);
            LuaNumber count;
            if (hook.arg(3).isnumber())
                count = hook.arg(3).checknumber();
            else
                count = LuaValue.valueOf(Integer.MAX_VALUE);
            var sethook = ((RuntimeAccessor)this).getSetHookFunction();
            sethook.call(byt3$executiousInterruptus.apply(Pair.of(hookFunc, Pair.of(count, LuaValue.valueOf(Integer.min(count.checkint(), 10000))))), mask, LuaValue.valueOf(Integer.min(count.checkint(), 10000)));
        }
    }

    @WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lorg/figuramc/figura/lua/FiguraLuaRuntime;setInstructionLimit(I)V"))
    public void byt3$cancelHookIfScriptExecTime(FiguraLuaRuntime instance, int limit, Operation<Void> original) {
        original.call(instance, limit);
        byt3$injectExecTimeHook();
    }

    @WrapMethod(method = "run")
    public Varargs runMixin(Object toRun, Avatar.Instructions limit, Object[] args, Operation<Varargs> original) {
        if (owner.permissions.get(Byt3Permissions.SCRIPT_EXEC) > 1 || Objects.equals(toRun, "ENTITY_INIT")) {
            boolean removeEndTime = true;
            if (endTime.get() == null)
                endTime.set(Instant.now().plusMillis(this.owner.permissions.get(Byt3Permissions.EXEC_TIME)));
            else
                removeEndTime = false;
            try(CallerContext ctx = BackportsAPI.openCallerContext(owner.owner, null, "avatarRun")) {
                if (Objects.equals(toRun, "RENDER")) {
                    Byt3Profiler prf = ((AvatarExtensions)owner).byt3$getProfiler();
                        if (prf == null) {
                            return original.call(toRun, limit, args);
                        }
                        try (AutoProfile profiler = AutoProfile.start(prf.lastRenderEventTimes::push)) {
                            return original.call(toRun, limit, args);
                        }
                } else {
                    return original.call(toRun, limit, args);
                }
            } finally {
                if (removeEndTime)
                    endTime.remove();
            }
        } else {
            owner.noPermissions.add(Byt3Permissions.SCRIPT_EXEC);
        }
        return null;
    }

    @WrapOperation(method = "init", at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z"))
    public boolean initMixin(Map<String, String> instance, Operation<Boolean> original) {
        boolean isEmpty = original.call(instance);
        if (!isEmpty) {
            boolean shouldBeEmptyAnyway = owner.permissions.get(Byt3Permissions.SCRIPT_EXEC) == 0;
            if (shouldBeEmptyAnyway) {
                owner.noPermissions.add(Byt3Permissions.SCRIPT_EXEC);
                return true;
            }
        }
        return isEmpty;
    }

    @WrapMethod(method = "load")
    public LuaValue load(String name, String src, Operation<LuaValue> original) {
        var ret = original.call(name, src);
        return new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                boolean removeEndTime = true;
                try {
                    byt3$injectExecTimeHook();
                    if (endTime.get() == null)
                        endTime.set(Instant.now().plusMillis(owner.permissions.get(Byt3Permissions.EXEC_TIME)));
                    else
                        removeEndTime = false;
                    return ret.invoke(args);
                } finally {
                    if (removeEndTime)
                        endTime.remove();
                }
            }
        };
    }

    @WrapMethod(method = "initializeScript")
    public Varargs initScriptEnter(String str, Operation<Varargs> original) {
        boolean removeEndTime = true;
        try(CallerContext ctx = BackportsAPI.openCallerContext(owner.owner, null, "initScript/" + str)) {
            byt3$injectExecTimeHook();
            if (endTime.get() == null)
                endTime.set(Instant.now().plusMillis(this.owner.permissions.get(Byt3Permissions.EXEC_TIME)));
            else
                removeEndTime = false;
            return original.call(str);
        } finally {
            if (removeEndTime)
                endTime.remove();
        }
    }

    @Inject(method="error", at = @At("HEAD"), cancellable = true)
    public void errorMixin(Throwable e, CallbackInfo ci) {
        if (owner.luaRuntime == null) return;
        LuaEvent ev = ((EventsAccessor)owner.luaRuntime.events).byt3$getErrorEvent();
        if (ev == null) return;
        if (ev.__len() > 0) {
            if (injectIntoError) {
                injectIntoError = false;
                Varargs res = owner.luaRuntime.run("ERROR", owner.tick, e.getMessage());
                if (res == null) return;
                if (res.arg(1).isboolean() && res.arg(1).checkboolean()) {
                    injectIntoError = true;
                    ci.cancel();
                    return;
                } else if (res.arg(1).isstring()) {
                    String val = res.arg(1).checkjstring();
                    ev.clear();
                    ci.cancel();
                    error(new LuaError(val));
                    return;
                }
            } else {
                ev.clear();
                ci.cancel();
                error(new LuaError("Error occurred during error event: " + e.getMessage()));
                return;
            }
        }
        Byt3API byt3 = ((AvatarExtensions)owner).byt3$getByt3();
        if (byt3 != null) byt3.cleanup();
    }
}
