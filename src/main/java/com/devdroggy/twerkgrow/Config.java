package com.devdroggy.twerkgrow;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.Arrays;
import java.util.List;

@Mod.EventBusSubscriber(modid = TwerkGrowMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue SHOW_PARTICLES;
    public static final ForgeConfigSpec.DoubleValue CHANCE;
    public static final ForgeConfigSpec.IntValue RADIUS;

    // เพิ่ม List สำหรับ Blacklist และ Whitelist
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> WHITELIST;

    static {
        BUILDER.push("General Settings");

        CHANCE = BUILDER.comment("Chance for the crop to grow per sneak (0.0 to 1.0)")
                .defineInRange("growthChance", 0.5, 0.0, 1.0);

        RADIUS = BUILDER.comment("Radius checking for crops around the player")
                .defineInRange("growthRadius", 3, 1, 10);

        SHOW_PARTICLES = BUILDER.comment("Show green bonemeal particles when successful.")
                .define("showParticles", true);

        // --- ส่วนที่เพิ่มใหม่ ---
        BUILDER.push("Filters");

        BLACKLIST = BUILDER.comment("List of blocks that should NEVER grow (Registry Names). Ex: minecraft:grass_block")
                .defineList("blacklist", Arrays.asList(
                        "minecraft:grass_block",
                        "minecraft:grass",
                        "minecraft:tall_grass",
                        "minecraft:fern",
                        "minecraft:dead_bush"
                ), o -> o instanceof String);

        WHITELIST = BUILDER.comment("List of extra blocks to force enable (Registry Names).")
                .defineList("whitelist", Arrays.asList(), o -> o instanceof String); // เริ่มต้นเป็นลิสต์ว่าง

        BUILDER.pop(); // Pop Filters
        BUILDER.pop(); // Pop General Settings
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
    }
}