package com.figurean_creations.byt3.not_a_mixin;

import com.figurean_creations.byt3.lua.Byt3API;
import com.figurean_creations.byt3.lua.Byt3Profiler;

public interface AvatarExtensions {
    Byt3API byt3$getByt3();
    Byt3API byt3$setByt3(Byt3API instance);
    Object byt3$setUserData(Class<?> clazz, Object instance);
    Object byt3$getUserData(Class<?> clazz);

    Byt3Profiler byt3$getProfiler();
    Byt3Profiler byt3$setProfiler(Byt3Profiler instance);
}
