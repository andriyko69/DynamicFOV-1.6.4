package io.github.andriyko69.dynamicfov;

import cpw.mods.fml.common.registry.TickRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {

    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.register(new FovEventHandler());
        TickRegistry.registerTickHandler(new VideoSettingsTickHandler(), Side.CLIENT);
    }
}
