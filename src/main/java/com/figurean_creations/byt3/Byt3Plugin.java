package com.figurean_creations.byt3;

import com.figurean_creations.byt3.helper.Byt3BlockHandler;
import com.figurean_creations.byt3.loaders.IByt3Loader;
import com.figurean_creations.byt3.lua.Byt3API;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.font.Emojis;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.permissions.Permissions;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Byt3Plugin {
    public static final String MOD_ID = "byt3plugin";
    public static final Color COLOR = new Color(151,79,219);
    public static Logger LOGGER = LoggerFactory.getLogger("Byt3Plugin");
    public static IByt3Loader Loader;
    @Nullable
    public static Byt3API hostInstance;

    public static boolean shouldHide(Byt3Enums.GUI_ELEMENT el) {
        if (hostInstance == null) return false;
        if (AvatarManager.panic) return false;
        return hostInstance.disabledElements.contains(el);
    }

    public static boolean fakeExistsAt(BlockPos pos) {
        synchronized (Byt3BlockHandler.BLOCKS) {
            return Byt3BlockHandler.BLOCKS.containsKey(pos);
        }
    }

    public static boolean shouldNoclip(Entity entity) {
        if (hostInstance == null) return false;
        if (AvatarManager.panic) return false;
        if (entity instanceof Player plr) {
            if (plr.isLocalPlayer() || (plr.getServer() != null && !plr.getServer().isDedicatedServer()))
                return hostInstance.noclip && hostInstance.cheatsEnabled();
        }
        return false;
    }

    public static void initialize(IByt3Loader loader) {
        Loader = loader;
        Byt3Settings.classload();
    }
}
