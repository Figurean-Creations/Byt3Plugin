//? if neoforge {
/*package com.figurean_creations.byt3.loaders.neoforge;

import com.figurean_creations.byt3.Byt3Plugin;
import com.mojang.logging.LogUtils;
import com.figurean_creations.byt3.loaders.IByt3Loader;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Byt3Plugin.MOD_ID)
public class NeoforgeEntrypoint implements IByt3Loader {
    private static final Logger LOGGER = LogUtils.getLogger();

    public NeoforgeEntrypoint() {
        Byt3Plugin.initialize(this);
    }

    @Override
    public boolean isModLoaded(String mod_id) {
        return ModList.get().isLoaded(mod_id);
    }

    @Override
    public String getModVersion(String mod_id) {
        return ModList.get().getModContainerById(mod_id).map(cont -> cont.getModInfo().getVersion().toString()).orElse(null);
    }
}
*///?}
