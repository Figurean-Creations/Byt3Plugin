package com.figurean_creations.byt3.helper.window;

public class NullWindowFetcher implements ActiveWindowFetcher {
    @Override
    public WindowInfo getWindow() {
        return ActiveWindowFetcher.NULL;
    }
}
