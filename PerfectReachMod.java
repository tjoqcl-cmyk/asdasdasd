package com.example.perfectreach;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "perfectreachhud", name = "Perfect Reach Trainer", version = "1.0", clientSideOnly = true)
public class PerfectReachMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new PerfectReachHud());
    }
}
