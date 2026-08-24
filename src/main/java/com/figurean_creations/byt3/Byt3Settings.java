package com.figurean_creations.byt3;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.figuramc.figura.config.ConfigType;

public class Byt3Settings {
    public static void classload(){}
    private static ConfigType.Category category(String name) {
        return new ConfigType.Category(name) {{
            this.name = Component.literal("\uE000")
                    .withStyle(Style.EMPTY.withFont(Byt3Util.location("figura", "emoji_byt3"))
                    .withColor(Byt3Plugin.COLOR.getRGB()))
                    .append(Component.literal(" ").withStyle(Style.EMPTY.withFont(Style.DEFAULT_FONT)))
                    .append(this.name.copy().withStyle(Style.EMPTY.withFont(Style.DEFAULT_FONT)));
        }};
    }
    public static ConfigType.Category MAIN_CATEGORY = category("byt3plugin");

    public static Byt3Setting BYT3_ON_HOST = new Byt3BooleanSetting("byt3_on_host", true);
    public static Byt3Setting BYT3_ON_NONHOST = new Byt3BooleanSetting("byt3_on_nonhost", true);
    public static Byt3Setting CHEATS = new Byt3BooleanSetting("cheats", true);
    public static Byt3Setting DEV_LOGS;

    static {
        if (Byt3Util.DEV_MODE)
            DEV_LOGS = new Byt3BooleanSetting("dev_logs", true);
    }

    public static ConfigType.Category TWEAKS_CATEGORY = category("byt3plugin_tweaks");
    public static Byt3Setting TOAST_ON_STEREO = new Byt3BooleanSetting("toast_on_stereo", false, TWEAKS_CATEGORY);
    public static Byt3Setting LENIENT_MODE = new Byt3BooleanSetting("lenient_mode", false, TWEAKS_CATEGORY);
    public static Byt3Setting LOOSEN_NB4U = new Byt3BooleanSetting("loosen_nb4u", false, TWEAKS_CATEGORY);


    public static class Byt3Setting {
        public String name;

        public Byt3Setting(String name) {
            this.name = name;
        }

        public Boolean getBool() {
            throw new RuntimeException("Cannot get a setting of type " + this.getClass().getSimpleName() + " as a boolean!");
        }
        public void setBool(Boolean val) {
            throw new RuntimeException("Cannot set a setting of type " + this.getClass().getSimpleName() + " as a boolean!");
        }
        public String getString() {
            throw new RuntimeException("Cannot get a setting of type " + this.getClass().getSimpleName() + " as a string!");
        }
        public void setString(String val) {
            throw new RuntimeException("Cannot set a setting of type " + this.getClass().getSimpleName() + " as a string!");
        }
    }

    public static class Byt3BooleanSetting extends Byt3Setting {
        private final ConfigType.BoolConfig figconf;
        public Byt3BooleanSetting(String name, Boolean def, ConfigType.Category category) {
            super(name);
            figconf = new ConfigType.BoolConfig(name, category, def);
        }

        public Byt3BooleanSetting(String name, Boolean def) {
            this(name, def, MAIN_CATEGORY);
        }

        @Override
        public Boolean getBool() {
            return figconf.value;
        }

        @Override
        public void setBool(Boolean val) {
            figconf.setValue(String.valueOf(val));
        }
    }

}
