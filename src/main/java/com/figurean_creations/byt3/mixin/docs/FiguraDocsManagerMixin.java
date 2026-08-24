package com.figurean_creations.byt3.mixin.docs;

import com.figurean_creations.byt3.Byt3Enums;
import com.figurean_creations.byt3.lua.LuaGraphicsAPI;
import com.figurean_creations.byt3.lua.BackportsAPI;
import com.figurean_creations.byt3.lua.CollectionAPI;
import com.figurean_creations.byt3.lua.Byt3API;
import com.figurean_creations.byt3.lua.Byt3CompatsAPI;
import com.figurean_creations.byt3.lua.Byt3Profiler;
import org.figuramc.figura.lua.docs.FiguraDocsManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mixin(value = FiguraDocsManager.class, remap = false)
public class FiguraDocsManagerMixin {
    @Shadow
    @Final
    private static Map<String, Collection<Class<?>>> GLOBAL_CHILDREN;

    @Shadow
    @Final
    private static Map<Class<?>, String> NAME_MAP;

    static {
        var byt3Children = new ArrayList<Class<?>>();
        byt3Children.addAll(List.of(Byt3API.class, BackportsAPI.class, Byt3API.Byt3VehicleAPI.class, Byt3Profiler.class, LuaGraphicsAPI.class, CollectionAPI.class, Byt3CompatsAPI.class));
        byt3Children.addAll(Byt3CompatsAPI.getLoaded());
        GLOBAL_CHILDREN.put("byt3", byt3Children);

        NAME_MAP.put(Byt3Enums.GUI_ELEMENT.class, "Byt3GUIElement");
        NAME_MAP.put(Byt3Enums.FORMAT_LEVEL.class, "Byt3FormatLevel");
        NAME_MAP.put(Byt3Enums.VR_BODY_PART.class, "Byt3VRBodyPart");
    }
}
