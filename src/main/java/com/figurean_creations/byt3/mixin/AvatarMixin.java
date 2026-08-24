package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.figurean_creations.byt3.helper.AutoProfile;
import com.figurean_creations.byt3.lua.BackportsAPI;
import com.figurean_creations.byt3.lua.Byt3API;
import com.figurean_creations.byt3.lua.Byt3Profiler;
import com.figurean_creations.byt3.not_a_mixin.AvatarExtensions;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.figuramc.figura.model.rendering.PartFilterScheme;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.Varargs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = Avatar.class, remap = false)
public class AvatarMixin implements AvatarExtensions {
    @Shadow
    public FiguraLuaRuntime luaRuntime;
    @Unique
    public Byt3API byt3;

    @Unique
    public Byt3Profiler profiler;

    @Unique
    public Map<Class<?>, Object> byt3$userdata = new HashMap<>();

    @Override
    public Byt3API byt3$getByt3() {
        return byt3;
    }

    @Override
    public Byt3API byt3$setByt3(Byt3API instance) {
        byt3 = instance;
        byt3$setUserData(Byt3API.class, instance);
        byt3$setUserData(BackportsAPI.class, instance.backports);
        byt3$setUserData(Byt3Profiler.class, instance.profiler);
        byt3$setUserData(Byt3API.Byt3VehicleAPI.class, instance.vehicle);
        return byt3;
    }

    @Override
    public Object byt3$setUserData(Class<?> clazz, Object instance) {
        return byt3$userdata.put(clazz, instance);
    }

    @Override
    public @Nullable Object byt3$getUserData(Class<?> clazz) {
        return byt3$userdata.get(clazz);
    }

    @Override
    public Byt3Profiler byt3$getProfiler() {
        return profiler;
    }

    @Override
    public Byt3Profiler byt3$setProfiler(Byt3Profiler instance) {
        profiler = instance;
        return profiler;
    }

    @WrapMethod(method = "render(F)V")
    public void byt3$profileWorldRender(float delta, Operation<Void> original) {
        Byt3Profiler prf = ((AvatarExtensions)(Avatar)(Object)this).byt3$getProfiler();
        if (prf == null) {
            original.call(delta);
            return;
        }
        try (AutoProfile profiler = AutoProfile.start(prf.lastWorldRenderTimes::push)) {
            original.call(delta);
        }
    }

    @WrapMethod(method = "render(Lnet/minecraft/world/entity/Entity;FFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/renderer/entity/LivingEntityRenderer;Lorg/figuramc/figura/model/rendering/PartFilterScheme;ZZ)V", remap = true)
    //? if >=1.21.4 {
    public void byt3$profileRender(Entity entity, float yaw, float delta, float alpha, PoseStack stack, MultiBufferSource bufferSource, int light, int overlay, LivingEntityRenderer<?, ?, ?> entityRenderer, PartFilterScheme filter, boolean translucent, boolean glowing, Operation<Void> original) {
    //?} else {
    /*public void byt3$profileRender(Entity entity, float yaw, float delta, float alpha, PoseStack stack, MultiBufferSource bufferSource, int light, int overlay, LivingEntityRenderer<?, ?> entityRenderer, PartFilterScheme filter, boolean translucent, boolean glowing, Operation<Void> original) {
    *///?}
        Byt3Profiler prf = this.byt3$getProfiler();
        if (prf == null) {
            original.call(entity, yaw, delta, alpha, stack, bufferSource, light, overlay, entityRenderer, filter, translucent, glowing);
            return;
        }
        try (AutoProfile profiler = AutoProfile.start(prf.lastRenderTimes::push)) {
            original.call(entity, yaw, delta, alpha, stack, bufferSource, light, overlay, entityRenderer, filter, translucent, glowing);
        }
    }

    @WrapMethod(method = "tickEvent")
    public void tickWrap(Operation<Void> original) {
        Byt3Profiler prf = ((AvatarExtensions)(Avatar)(Object)this).byt3$getProfiler();
        if (prf == null) {
            original.call();
            return;
        }
        try (AutoProfile profiler = AutoProfile.start(prf.lastTickEventTimes::push)) {
            original.call();
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lorg/figuramc/figura/avatar/Avatar;run(Ljava/lang/Object;Lorg/figuramc/figura/avatar/Avatar$Instructions;[Ljava/lang/Object;)Lorg/luaj/vm2/Varargs;"))
    public Varargs byt3$profileWorldTick(Avatar instance, Object toRun, Avatar.Instructions limit, Object[] args, Operation<Varargs> original) {
        Byt3Profiler prf = ((AvatarExtensions)(Avatar)(Object)this).byt3$getProfiler();
        if (prf == null) {
            original.call(instance, toRun, limit, args);
            return null;
        }
        try (AutoProfile profiler = AutoProfile.start(prf.lastWorldTickTimes::push)) {
            original.call(instance, toRun, limit, args);
        }
        return null;
    }

    @Inject(method = "clean", at = @At("TAIL"))
    public void cleanMixin(CallbackInfo ci) {
        Byt3API byt3 = byt3$getByt3();
        if (byt3 != null) byt3.cleanup();
    }
}
