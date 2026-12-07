package io.github.andriyko69.dynamicfov;

import java.io.File;
import net.minecraftforge.common.Configuration;
import net.minecraftforge.common.Property;

public class DynamicFovConfig {

    private static Configuration config;
    private static boolean dynamicFovEnabled = true;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        config.load();
        Property prop = config.get(Configuration.CATEGORY_GENERAL, "dynamicFov", true);
        prop.comment = "Enable or disable Dynamic FOV effects during gameplay (sprinting, potions, flying, bow draw).";
        dynamicFovEnabled = prop.getBoolean(true);
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static boolean isDynamicFovEnabled() {
        return dynamicFovEnabled;
    }

    public static void setDynamicFovEnabled(boolean enabled) {
        dynamicFovEnabled = enabled;
        if (config != null) {
            Property prop = config.get(Configuration.CATEGORY_GENERAL, "dynamicFov", true);
            prop.set(enabled);
            config.save();
        }
    }

    public static void toggle() {
        setDynamicFovEnabled(!dynamicFovEnabled);
    }
}
