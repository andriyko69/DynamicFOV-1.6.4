package io.github.andriyko69.dynamicfov;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

public class GuiButtonDynamicFov extends GuiButton {

    public static final int BUTTON_ID = 9050;

    public GuiButtonDynamicFov(int x, int y, int width, int height) {
        super(BUTTON_ID, x, y, width, height, getLabel());
    }

    public static String getLabel() {
        String state = DynamicFovConfig.isDynamicFovEnabled()
                ? I18n.getString("options.on")
                : I18n.getString("options.off");
        return "Dynamic FOV: " + state;
    }

    public void syncLabel() {
        this.displayString = getLabel();
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            DynamicFovConfig.toggle();
            syncLabel();
            return true;
        }
        return false;
    }
}
