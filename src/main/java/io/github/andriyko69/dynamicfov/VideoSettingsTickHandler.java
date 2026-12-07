package io.github.andriyko69.dynamicfov;

import cpw.mods.fml.common.ITickHandler;
import cpw.mods.fml.common.TickType;
import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSmallButton;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.settings.EnumOptions;

public class VideoSettingsTickHandler implements ITickHandler {

    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;

    private static Field buttonListField;
    private static boolean fieldLookupAttempted = false;

    @Override
    public void tickStart(EnumSet<TickType> type, Object... tickData) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !(mc.currentScreen instanceof GuiVideoSettings)) {
            return;
        }

        GuiScreen screen = mc.currentScreen;
        List buttons = getButtonList(screen);
        if (buttons == null || buttons.isEmpty()) {
            return;
        }

        // Check if our button is already present (e.g., before any resize/initGui rebuild).
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (obj instanceof GuiButtonDynamicFov) {
                ((GuiButtonDynamicFov) obj).syncLabel();
                return;
            }
        }

        injectDynamicFovButton(screen, buttons);
    }

    @Override
    public void tickEnd(EnumSet<TickType> type, Object... tickData) {
    }

    @Override
    public EnumSet<TickType> ticks() {
        return EnumSet.of(TickType.RENDER, TickType.CLIENT);
    }

    @Override
    public String getLabel() {
        return "DynamicFovVideoSettingsHandler";
    }

    @SuppressWarnings("unchecked")
    private void injectDynamicFovButton(GuiScreen screen, List buttons) {
        GuiButton viewBobbingBtn = findViewBobbingButton(buttons);
        if (viewBobbingBtn == null) {
            return;
        }

        GuiButton doneBtn = findButtonById(buttons, 200);
        int rowStep = measureRowStep(buttons, viewBobbingBtn, doneBtn);

        // Measure current bounds before shifting.
        int minTop = Integer.MAX_VALUE;
        int originalMaxBottom = Integer.MIN_VALUE;
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (!(obj instanceof GuiButton)) {
                continue;
            }
            GuiButton b = (GuiButton) obj;
            if (b == doneBtn) {
                continue;
            }
            if (b.yPosition < minTop) {
                minTop = b.yPosition;
            }
            if (b.yPosition + BUTTON_HEIGHT > originalMaxBottom) {
                originalMaxBottom = b.yPosition + BUTTON_HEIGHT;
            }
        }

        int targetX = viewBobbingBtn.xPosition;
        int targetY = viewBobbingBtn.yPosition + rowStep;

        // Shift all buttons below View Bobbing in the same column down by one row.
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (!(obj instanceof GuiButton)) {
                continue;
            }
            GuiButton b = (GuiButton) obj;
            if (b == doneBtn) {
                continue;
            }
            if (Math.abs(b.xPosition - targetX) <= 4 && b.yPosition >= targetY) {
                b.yPosition += rowStep;
            }
        }

        // Insert Dynamic FOV toggle button right below View Bobbing.
        buttons.add(new GuiButtonDynamicFov(targetX, targetY, BUTTON_WIDTH, BUTTON_HEIGHT));

        // Check if shifting made the column taller than before and overlapping the Done button
        // (e.g. Vanilla 1.6.4 without OptiFine).
        int newMaxBottom = Integer.MIN_VALUE;
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (!(obj instanceof GuiButton)) {
                continue;
            }
            GuiButton b = (GuiButton) obj;
            if (b == doneBtn) {
                continue;
            }
            if (b.yPosition + BUTTON_HEIGHT > newMaxBottom) {
                newMaxBottom = b.yPosition + BUTTON_HEIGHT;
            }
        }

        if (doneBtn != null && newMaxBottom > originalMaxBottom && newMaxBottom + 2 > doneBtn.yPosition) {
            int desiredDoneY = newMaxBottom + 6;
            if (desiredDoneY + BUTTON_HEIGHT <= screen.height - 2) {
                doneBtn.yPosition = desiredDoneY;
            } else {
                // Compact vertical spacing slightly (from 24px to 21px) so all buttons fit on small screens.
                int compactedTop = Math.max(24, minTop - 10);
                int compactedMaxBottom = Integer.MIN_VALUE;
                for (int i = 0; i < buttons.size(); i++) {
                    Object obj = buttons.get(i);
                    if (!(obj instanceof GuiButton)) {
                        continue;
                    }
                    GuiButton b = (GuiButton) obj;
                    if (b == doneBtn) {
                        continue;
                    }
                    int rowIndex = Math.round((float) (b.yPosition - minTop) / (float) rowStep);
                    b.yPosition = compactedTop + rowIndex * 21;
                    if (b.yPosition + BUTTON_HEIGHT > compactedMaxBottom) {
                        compactedMaxBottom = b.yPosition + BUTTON_HEIGHT;
                    }
                }
                doneBtn.yPosition = Math.min(compactedMaxBottom + 6, screen.height - BUTTON_HEIGHT - 2);
            }
        }
    }

    private GuiButton findViewBobbingButton(List buttons) {
        // Primary match: exact EnumOptions.VIEW_BOBBING on GuiSmallButton (works in any language and with OptiFine).
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (obj instanceof GuiSmallButton) {
                GuiSmallButton smallBtn = (GuiSmallButton) obj;
                if (smallBtn.returnEnumOptions() == EnumOptions.VIEW_BOBBING) {
                    return smallBtn;
                }
            }
        }
        // Fallback match: View Bobbing enum ordinal ID.
        int vbId = EnumOptions.VIEW_BOBBING.returnEnumOrdinal();
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (obj instanceof GuiButton && ((GuiButton) obj).id == vbId) {
                return (GuiButton) obj;
            }
        }
        return null;
    }

    private GuiButton findButtonById(List buttons, int id) {
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (obj instanceof GuiButton && ((GuiButton) obj).id == id) {
                return (GuiButton) obj;
            }
        }
        return null;
    }

    private int measureRowStep(List buttons, GuiButton referenceBtn, GuiButton doneBtn) {
        int bestStep = Integer.MAX_VALUE;
        for (int i = 0; i < buttons.size(); i++) {
            Object obj = buttons.get(i);
            if (!(obj instanceof GuiButton)) {
                continue;
            }
            GuiButton b = (GuiButton) obj;
            if (b == doneBtn || b == referenceBtn) {
                continue;
            }
            if (Math.abs(b.xPosition - referenceBtn.xPosition) <= 4 && b.yPosition > referenceBtn.yPosition) {
                int diff = b.yPosition - referenceBtn.yPosition;
                if (diff < bestStep) {
                    bestStep = diff;
                }
            }
        }
        return (bestStep != Integer.MAX_VALUE && bestStep >= BUTTON_HEIGHT) ? bestStep : 24;
    }

    private static List getButtonList(GuiScreen screen) {
        if (!fieldLookupAttempted) {
            fieldLookupAttempted = true;
            buttonListField = findButtonListField();
        }
        if (buttonListField == null) {
            return null;
        }
        try {
            return (List) buttonListField.get(screen);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private static Field findButtonListField() {
        String[] names = new String[] { "buttonList", "field_73887_h", "controlList" };
        for (int i = 0; i < names.length; i++) {
            try {
                Field f = GuiScreen.class.getDeclaredField(names[i]);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // Try next candidate name.
            }
        }
        // Fallback: GuiScreen in 1.6.4 has a single List field (buttonList).
        Field[] fields = GuiScreen.class.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            if (List.class.isAssignableFrom(fields[i].getType())) {
                fields[i].setAccessible(true);
                return fields[i];
            }
        }
        return null;
    }
}
