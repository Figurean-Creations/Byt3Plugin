package com.figurean_creations.byt3.plugin;


import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.voice.common.MicPacket;
import com.figurean_creations.byt3.Byt3Util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

//? if neoforge {
/*import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
@ForgeVoicechatPlugin
*///?}
public class Byt3VoicechatPlugin implements VoicechatPlugin {
    public static VoicechatApi API;
    public static Map<UUID, Byt3VoiceData> AUDIO = new ConcurrentHashMap<>();

    @Override
    public String getPluginId() {
        return "byt3";
    }

    @Override
    public void initialize(VoicechatApi api) {
        Byt3Util.Devlog("Byt3VCPlugin Initialized!");
        API = api;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        Byt3Util.Devlog("Byt3VCPlugin events registered");
        registration.registerEvent(ClientSoundEvent.class, (ev) -> {
            var voiceData = new Byt3VoiceData(Byt3Util.clientUUID(), ev.getRawAudio(), System.currentTimeMillis());
            AUDIO.put(voiceData.owner, voiceData);
        });
        registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, (ev) -> {
            var voiceData = new Byt3VoiceData(ev.getEntityId(), ev.getRawAudio(), System.currentTimeMillis());
            AUDIO.put(voiceData.owner, voiceData);
        });
    }

    public static Byt3VoiceData emptyData(UUID owner) {
        return new Byt3VoiceData(owner, new short[0], 0L);
    }

    public record Byt3VoiceData(UUID owner, short[] pcm, long timestamp) {
    }
}
