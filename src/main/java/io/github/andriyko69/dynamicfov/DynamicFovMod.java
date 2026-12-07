package io.github.andriyko69.dynamicfov;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkMod;

@Mod(
    modid = DynamicFovMod.MODID,
    name = DynamicFovMod.NAME,
    version = DynamicFovMod.VERSION
)
@NetworkMod(clientSideRequired = false, serverSideRequired = false)
public class DynamicFovMod {

    public static final String MODID = "dynamicfov";
    public static final String NAME = "Dynamic FOV";
    public static final String VERSION = "1.0.0";

    @SidedProxy(
        clientSide = "io.github.andriyko69.dynamicfov.ClientProxy",
        serverSide = "io.github.andriyko69.dynamicfov.CommonProxy"
    )
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DynamicFovConfig.init(event.getSuggestedConfigurationFile());
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
