package com.hitanimation;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

@Mod(modid = HitAnimationMod.MODID, name = HitAnimationMod.NAME, version = HitAnimationMod.VERSION, clientSideOnly = true)
public class HitAnimationMod {
    public static final String MODID = "hitanimation";
    public static final String NAME = "HitAnimation";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static HitAnimationMod instance;

    private HitAnimationConfig config;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configDir = new File(event.getModConfigurationDirectory(), MODID);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        config = new HitAnimationConfig(configDir);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(HitIndicatorRenderer.INSTANCE);
        LOGGER.info("HitAnimation loaded");
    }

    public HitAnimationConfig getConfig() {
        return config;
    }
}
