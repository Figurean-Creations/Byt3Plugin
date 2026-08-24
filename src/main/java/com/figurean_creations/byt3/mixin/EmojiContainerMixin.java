package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.figurean_creations.byt3.Byt3Plugin;
import com.figurean_creations.byt3.Byt3Settings;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.figuramc.figura.font.EmojiContainer;
import org.figuramc.figura.font.EmojiUnicodeLookup;
import org.figuramc.figura.utils.TextUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = EmojiContainer.class, remap = false)
public abstract class EmojiContainerMixin {
    @Unique
    private static final Map<String, String[]> byt3$whitelist = new HashMap<>() {{
        put("symbol", new String[] {"x", "volume_3"});
    }};

    @Shadow
    @Final
    private String blacklist;

    @Shadow
    @Final
    public String name;

    @Shadow
    @Final
    private EmojiUnicodeLookup lookup;

    @Shadow
    @Final
    private ResourceLocation font;

    @Unique
    private String byt3$blacklistWhitelist(String blacklist) {
        var whitelist = byt3$whitelist.get(this.name);
        if (whitelist != null) {
            for (var emoji : whitelist) {
                var unicode = this.lookup.getUnicode(emoji);
                if (unicode != null)
                    blacklist = blacklist.replace(unicode, "");
            }
        }
        return blacklist;
    }

    @WrapMethod(method = "blacklist")
    public Component byt3$yesSymbols4U(Component text, Operation<Component> original) {
        if (!Byt3Settings.LOOSEN_NB4U.getBool()) return original.call(text);
        if (blacklist.isBlank())
            return text;
        return TextUtils.replaceInText(text, "[" + byt3$blacklistWhitelist(blacklist) + "]", TextUtils.UNKNOWN, (s, style) -> style.getFont().equals(this.font), Integer.MAX_VALUE);

    }
}
