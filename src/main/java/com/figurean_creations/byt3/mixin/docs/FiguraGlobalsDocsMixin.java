package com.figurean_creations.byt3.mixin.docs;

import com.figurean_creations.byt3.lua.Byt3API;
import org.figuramc.figura.lua.docs.FiguraGlobalsDocs;
import org.figuramc.figura.lua.docs.LuaFieldDoc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = FiguraGlobalsDocs.class, remap = false)
public class FiguraGlobalsDocsMixin {
    @Unique
    @LuaFieldDoc("globals.byt3")
    public Byt3API byt3;
}
