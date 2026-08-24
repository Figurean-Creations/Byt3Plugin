//? if fabric {
package com.figurean_creations.byt3.loaders.fabric;

import com.figurean_creations.byt3.Byt3Plugin;
import com.mojang.logging.LogUtils;
import com.figurean_creations.byt3.loaders.IByt3Loader;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import org.slf4j.Logger;

import java.util.Optional;

public class FabricEntrypoint implements ModInitializer, IByt3Loader {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        Byt3Plugin.initialize(this);
    }

    @Override
    public boolean isModLoaded(String mod_id) {
        return FabricLoader.getInstance().isModLoaded(mod_id);
    }

    @Override
    public String getModVersion(String mod_id) {
        Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(mod_id);
        return container.map(modContainer -> modContainer.getMetadata().getVersion().getFriendlyString()).orElse(null);
    }
}
//?}
