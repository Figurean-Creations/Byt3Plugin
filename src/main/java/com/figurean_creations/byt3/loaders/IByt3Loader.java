package com.figurean_creations.byt3.loaders;

public interface IByt3Loader {
    public boolean isModLoaded(String mod_id);

    public String getModVersion(String mod_id);
}
