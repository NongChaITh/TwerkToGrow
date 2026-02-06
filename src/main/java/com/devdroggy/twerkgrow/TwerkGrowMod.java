package com.devdroggy.twerkgrow;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(TwerkGrowMod.MOD_ID)
public class TwerkGrowMod {
    public static final String MOD_ID = "twerkgrow";

    public TwerkGrowMod() {
        // ลงทะเบียนระบบ Config
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // ลงทะเบียน Event Bus หลัก
        MinecraftForge.EVENT_BUS.register(this);
    }
}