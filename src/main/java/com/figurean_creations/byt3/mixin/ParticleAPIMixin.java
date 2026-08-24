package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.figurean_creations.byt3.Byt3Settings;
import net.minecraft.core.particles.ParticleOptions;
import org.figuramc.figura.lua.api.particle.LuaParticle;
import org.figuramc.figura.lua.api.particle.ParticleAPI;
import org.luaj.vm2.LuaError;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ParticleAPI.class, remap = false)
public class ParticleAPIMixin {
    @WrapMethod(method = "generate")
    public <T extends ParticleOptions> LuaParticle byt3$lenientMode(String id, double x, double y, double z, double w, double t, double h, Operation<LuaParticle> original) {
        try {
            return original.call(id, x, y, z, w, t, h);
        } catch (LuaError e) {
            if (Byt3Settings.LENIENT_MODE.getBool() &&
                    (e.getMessage().contains("Could not parse") || e.getMessage().contains("Unknown particle"))
                ) {
                return original.call("end_rod", x, y, z, w, t, h);
            }
            throw e;
        }
    }
}
