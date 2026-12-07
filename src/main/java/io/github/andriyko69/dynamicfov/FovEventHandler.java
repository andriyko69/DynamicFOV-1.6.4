package io.github.andriyko69.dynamicfov;

import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.event.EventPriority;
import net.minecraftforge.event.ForgeSubscribe;

public class FovEventHandler {

    @ForgeSubscribe(priority = EventPriority.LOWEST)
    public void onFovUpdate(FOVUpdateEvent event) {
        if (!DynamicFovConfig.isDynamicFovEnabled()) {
            event.newfov = 1.0F;
        }
    }
}
