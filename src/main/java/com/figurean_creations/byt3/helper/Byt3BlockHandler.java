package com.figurean_creations.byt3.helper;

import com.figurean_creations.byt3.Byt3Permissions;
import com.figurean_creations.byt3.Byt3Plugin;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.permissions.Permissions;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Byt3BlockHandler {
    public final static Map<BlockPos, Byt3BlockContainer> BLOCKS = new ConcurrentHashMap<>();
    public final static Map<BlockPos, Byt3BlockContainer> REAL_BLOCKS = new ConcurrentHashMap<>();
    private static final Permissions PERM = Byt3Permissions.FAKE_BLOCKS;

    public static void panic(ClientLevel level, boolean state) {
        if (Byt3Plugin.hostInstance != null && Byt3Plugin.hostInstance.fakeBlocksDisabled)
            state = true;
        setBlocks(level, state ? REAL_BLOCKS : BLOCKS);
    }

    public static void apply(ClientLevel level) {
        if (Byt3Plugin.hostInstance != null && Byt3Plugin.hostInstance.fakeBlocksDisabled)
            return;
        setBlocks(level, BLOCKS);
    }

    public static void revert(ClientLevel level) {
        setBlocks(level, REAL_BLOCKS);
    }

    public static void setBlocks(ClientLevel level, Map<BlockPos, Byt3BlockContainer> blocks) {
        for (var entry : blocks.values()) {
            setBlock(entry, level);
        }
    }

    public static void removeOf(UUID owner, ClientLevel lvl) {
        for (var key : BLOCKS.keySet()) {
            var entry = BLOCKS.get(key);
            if (Objects.equals(entry.owner, owner)) {
                BLOCKS.remove(key);
                setBlock(REAL_BLOCKS.get(key), lvl);
                REAL_BLOCKS.remove(key);
            }
        }
    }

    public static boolean setBlock(Byt3BlockContainer container, ClientLevel level) {
        if (container.owner != null) {
            var owner = AvatarManager.getAvatarForPlayer(container.owner);
            if (owner.permissions.get(PERM) == 0) {
                owner.noPermissions.add(PERM);
                return false;
            } else
                owner.noPermissions.remove(PERM);
        }

        level.setBlock(container.coordinates, container.state, 2);
        if (container.entity != null) {
            level.setBlockEntity(container.entity);
        }
        return true;
    }
}
