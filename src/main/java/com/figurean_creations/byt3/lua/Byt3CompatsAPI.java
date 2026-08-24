package com.figurean_creations.byt3.lua;

import com.figurean_creations.byt3.Byt3Plugin;
import com.figurean_creations.byt3.lua.compat.BaseCompatAPI;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.docs.LuaFieldDoc;
import org.figuramc.figura.lua.docs.LuaTypeDoc;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@LuaWhitelist
@LuaTypeDoc(name = "Byt3CompatsAPI", value = "byt3.compats")
public class Byt3CompatsAPI {
    private static final Map<String, Byt3CompatDefinition> compats = new HashMap<>() {{
       put("voicechat", new Byt3CompatDefinition("voicechat", "svc", "com.figurean_creations.byt3.lua.compat.VoicechatCompatAPI"));
       put("vivecraft", new Byt3CompatDefinition("vivecraft", "vivecraft", "com.figurean_creations.byt3.lua.compat.VivecraftCompatAPI"));
    }};
    private final Avatar avatar;
    private final FiguraLuaRuntime runtime;
    private final Map<String, BaseCompatAPI> instances = new HashMap<>();
    @LuaWhitelist
    @LuaFieldDoc("byt3.compats.svc")
    public BaseCompatAPI svc; // for print()
    @LuaWhitelist
    @LuaFieldDoc("byt3.compats.vivecraft")
    public BaseCompatAPI vivecraft; // for print()

    public static List<Class<?>> getLoaded() {
        var list = new ArrayList<Class<?>>();
        list.add(BaseCompatAPI.class);
        for (var entry : compats.entrySet()) {
            if (Byt3Plugin.Loader.isModLoaded(entry.getKey())) {
                try {
                    list.add(Class.forName(entry.getValue().classPath));
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return list;
    }

    public Byt3CompatsAPI(FiguraLuaRuntime runtime) {
        this.avatar = runtime.owner;
        this.runtime = runtime;
        for (var entry : compats.entrySet()) {
            if (Byt3Plugin.Loader.isModLoaded(entry.getKey())) {
                try {
                    Class<? extends BaseCompatAPI> clazz = (Class<? extends BaseCompatAPI>) Class.forName(entry.getValue().classPath);
                    instances.put(entry.getValue().name, clazz.getConstructor(FiguraLuaRuntime.class).newInstance(runtime));
                } catch (ClassNotFoundException | ClassCastException | InvocationTargetException |
                         InstantiationException | IllegalAccessException | NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    @LuaWhitelist
    public Object __index(String key) {
        if (instances.containsKey(key)) {
            return instances.get(key);
        }
        return null;
    }

    public record Byt3CompatDefinition(String modId, String name, String classPath) {
    }
}
