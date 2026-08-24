package com.figurean_creations.byt3.mixin;

import com.figurean_creations.byt3.Byt3Settings;
import com.figurean_creations.byt3.Byt3Util;
import com.figurean_creations.byt3.lua.LuaGraphicsAPI;
import com.figurean_creations.byt3.lua.*;
import com.figurean_creations.byt3.not_a_mixin.AvatarExtensions;
import org.figuramc.figura.lua.FiguraAPIManager;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@Mixin(value = FiguraAPIManager.class, remap = false)
public class FiguraAPIManagerMixin {


    @Shadow
    @Final
    public static Set<Class<?>> WHITELISTED_CLASSES;

    @Shadow
    @Final
    public static Map<String, Function<FiguraLuaRuntime, Object>> API_GETTERS;

    static {
        WHITELISTED_CLASSES.add(Byt3API.class);
        WHITELISTED_CLASSES.add(BackportsAPI.class);
        WHITELISTED_CLASSES.add(LuaGraphicsAPI.class);
        WHITELISTED_CLASSES.add(Byt3Profiler.class);
        WHITELISTED_CLASSES.add(Byt3API.Byt3VehicleAPI.class);
        WHITELISTED_CLASSES.add(CollectionAPI.class);
        WHITELISTED_CLASSES.add(Byt3CompatsAPI.class);
        WHITELISTED_CLASSES.addAll(Byt3CompatsAPI.getLoaded());

        if (Byt3Util.DEV_MODE) {
            WHITELISTED_CLASSES.add(DevAPI.class);
            API_GETTERS.put("byt3_dev", r -> r.owner.isHost ? new DevAPI(r) : null);
        }

        API_GETTERS.put("byt3", r -> {
            var should_add = r.owner.isHost ? Byt3Settings.BYT3_ON_HOST.getBool() : Byt3Settings.BYT3_ON_NONHOST.getBool();

            // has to be initialized regardless, for stuff like the profiler.
            var byt3 = ((AvatarExtensions)r.owner).byt3$setByt3(new Byt3API(r));

            return should_add ? byt3 : null;
        });

        // backward compat w/ 1.1.1
        // technically deprecated
        API_GETTERS.put("byt3_backports", r -> {
            var should_add = r.owner.isHost ? Byt3Settings.BYT3_ON_HOST.getBool() : Byt3Settings.BYT3_ON_NONHOST.getBool();
            return should_add ? ((AvatarExtensions)r.owner).byt3$getByt3().backports : null;
        });
    }
}
