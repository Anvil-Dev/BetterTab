package dev.anvilcraft.rg.bettertab;

import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.server.RGServerRules;

@RGServerRules(value = "bettertab", languages = {"zh_cn", "en_us"})
public class BetterTabServerRules {
    @Rule(
        allowed = {"true", "false"},
        categories = BetterTab.MODID,
        validator = RGValidator.BooleanValidator.class
    )
    public static boolean showTps = true;

    @Rule(
        allowed = {"true", "false"},
        categories = BetterTab.MODID,
        validator = RGValidator.BooleanValidator.class
    )
    public static boolean showMobcaps = false;

    @Rule(
        allowed = {"true", "false"},
        categories = BetterTab.MODID,
        validator = RGValidator.BooleanValidator.class
    )
    public static boolean showLocalMobcaps = false;

    @Rule(
        allowed = {"true", "false"},
        categories = BetterTab.MODID,
        validator = RGValidator.BooleanValidator.class
    )
    public static boolean mobcapsDisplayIgnoreMisc = true;

    @Rule(
        allowed = {"true", "false"},
        categories = BetterTab.MODID,
        validator = RGValidator.BooleanValidator.class
    )
    public static boolean showMemory = false;

    @Rule(
        allowed = {"true", "false"},
        categories = BetterTab.MODID,
        validator = RGValidator.BooleanValidator.class
    )
    public static boolean showPackets = false;

    @Rule(
        categories = BetterTab.MODID,
        min = "1",
        max = "1200"
    )
    public static int hudLoggerUpdateInterval = 20;

    @Rule(
        allowed = {"none", "custom"},
        categories = BetterTab.MODID,
        validator = RGValidator.StringValidator.class
    )
    public static String customTabLine = "none";
}
