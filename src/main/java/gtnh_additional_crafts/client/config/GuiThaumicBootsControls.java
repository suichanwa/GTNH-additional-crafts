package gtnh_additional_crafts.client.config;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.client.config.GuiSlider;
import gtnh_additional_crafts.MyMod;
import gtnh_additional_crafts.network.BootsControlMessage;
import gtnh_additional_crafts.patches.thaumicboots.ThaumicBootsTuningPatch;
import gtnh_additional_crafts.patches.thaumicboots.VoidwalkerSashTuningPatch;
import thaumicboots.api.IBoots;
import thaumicboots.api.ITBootJumpable;
import thaumicboots.api.ITBootSpeed;

public class GuiThaumicBootsControls extends GuiScreen implements GuiSlider.ISlider {

    private static final int ID_SPEED = 1;
    private static final int ID_JUMP = 2;
    private static final int ID_TOGGLE_OMNI = 10;
    private static final int ID_TOGGLE_STEP = 11;
    private static final int ID_TOGGLE_INERTIA = 12;
    private static final int ID_DEFAULTS = 13;
    private static final int ID_DONE = 14;
    private static final int ID_TOGGLE_SASH_SPEED = 15;
    private static final int ID_TOGGLE_VOIDWALKER_TRAVELER = 16;
    private static final int ID_AXIS_FORWARD = 20;
    private static final int ID_AXIS_STRAFE = 21;
    private static final long SEND_COOLDOWN_MS = 75L;

    private static final int PANEL_WIDTH = 368;
    private static final int PANEL_HEIGHT = 194;
    private static final int PANEL_PADDING = 12;
    private static final int COL_GAP = 12;
    private static final int COL_WIDTH = (PANEL_WIDTH - PANEL_PADDING * 2 - COL_GAP) / 2; // 166px
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_STEP = 24;

    private int panelLeft;
    private int panelTop;
    private int leftColX;
    private int rightColX;
    private int controlsTopY;
    private int footerTopY;

    private GuiSlider speedSlider;
    private GuiSlider jumpSlider;
    private GuiSlider forwardAxisSlider;
    private GuiSlider strafeAxisSlider;
    private GuiButton omniButton;
    private GuiButton stepButton;
    private GuiButton inertiaButton;
    private GuiButton sashSpeedButton;
    private GuiButton voidwalkerTravelerButton;
    private GuiButton defaultsButton;
    private GuiButton doneButton;

    private boolean omniEnabled;
    private boolean stepEnabled;
    private boolean inertiaEnabled;
    private boolean hasBootsEquipped;
    private boolean hasQuantumVoidwalkerBootsEquipped;
    private boolean hasVoidwalkerSashEquipped;
    private String equippedBootsName = "";
    private String equippedSashName = "";
    private double baseBootSpeedModifier;
    private double baseBootJumpModifier;
    private double speedModeMultiplier = 1.0D;
    private double jumpModeMultiplier = 1.0D;
    private boolean voidwalkerSashSpeedEnabled = true;
    private boolean voidwalkerTravelerMovementEnabled;
    private long lastSentAtMs;
    private boolean pendingSync;

    @Override
    public void initGui() {
        buttonList.clear();
        loadStateFromEquippedBoots();

        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = Math.max(8, (height - PANEL_HEIGHT) / 2);
        leftColX = panelLeft + PANEL_PADDING;
        rightColX = leftColX + COL_WIDTH + COL_GAP;
        controlsTopY = panelTop + 62;
        footerTopY = panelTop + PANEL_HEIGHT - 30;

        // Left column: Movement sliders (4 x 20px rows)
        speedSlider = new GuiSlider(
            ID_SPEED,
            leftColX,
            controlsTopY,
            COL_WIDTH,
            ROW_HEIGHT,
            "Speed: ",
            "%",
            0.0D,
            100.0D,
            getSpeedPercent(),
            false,
            true,
            this);
        jumpSlider = new GuiSlider(
            ID_JUMP,
            leftColX,
            controlsTopY + ROW_STEP,
            COL_WIDTH,
            ROW_HEIGHT,
            "Jump: ",
            "%",
            0.0D,
            100.0D,
            getJumpPercent(),
            false,
            true,
            this);
        forwardAxisSlider = new GuiSlider(
            ID_AXIS_FORWARD,
            leftColX,
            controlsTopY + ROW_STEP * 2,
            COL_WIDTH,
            ROW_HEIGHT,
            "Forward Axis: ",
            "%",
            0.0D,
            100.0D,
            getForwardAxisPercent(),
            false,
            true,
            this);
        strafeAxisSlider = new GuiSlider(
            ID_AXIS_STRAFE,
            leftColX,
            controlsTopY + ROW_STEP * 3,
            COL_WIDTH,
            ROW_HEIGHT,
            "Strafe Axis: ",
            "%",
            0.0D,
            100.0D,
            getStrafeAxisPercent(),
            false,
            true,
            this);

        buttonList.add(speedSlider);
        buttonList.add(jumpSlider);
        buttonList.add(forwardAxisSlider);
        buttonList.add(strafeAxisSlider);

        // Right column: Feature toggles (4 x 20px rows, aligned with sliders)
        int halfWidth = (COL_WIDTH - 4) / 2; // 81px
        omniButton = new GuiButton(ID_TOGGLE_OMNI, rightColX, controlsTopY, halfWidth, ROW_HEIGHT, "");
        stepButton = new GuiButton(
            ID_TOGGLE_STEP,
            rightColX + halfWidth + 4,
            controlsTopY,
            COL_WIDTH - halfWidth - 4,
            ROW_HEIGHT,
            "");
        inertiaButton = new GuiButton(ID_TOGGLE_INERTIA, rightColX, controlsTopY + ROW_STEP, COL_WIDTH, ROW_HEIGHT, "");
        sashSpeedButton = new GuiButton(
            ID_TOGGLE_SASH_SPEED,
            rightColX,
            controlsTopY + ROW_STEP * 2,
            COL_WIDTH,
            ROW_HEIGHT,
            "");
        voidwalkerTravelerButton = new GuiButton(
            ID_TOGGLE_VOIDWALKER_TRAVELER,
            rightColX,
            controlsTopY + ROW_STEP * 3,
            COL_WIDTH,
            ROW_HEIGHT,
            "");

        // Footer right-aligned action buttons
        int doneWidth = 62;
        int defaultsWidth = 68;
        int doneX = panelLeft + PANEL_WIDTH - PANEL_PADDING - doneWidth;
        int defaultsX = doneX - 6 - defaultsWidth;
        defaultsButton = new GuiButton(ID_DEFAULTS, defaultsX, footerTopY + 4, defaultsWidth, ROW_HEIGHT, "Defaults");
        doneButton = new GuiButton(ID_DONE, doneX, footerTopY + 4, doneWidth, ROW_HEIGHT, "Done");

        buttonList.add(omniButton);
        buttonList.add(stepButton);
        buttonList.add(inertiaButton);
        buttonList.add(sashSpeedButton);
        buttonList.add(voidwalkerTravelerButton);
        buttonList.add(defaultsButton);
        buttonList.add(doneButton);

        updateToggleButtonLabels();
        updateControlState();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case ID_TOGGLE_OMNI:
                omniEnabled = !omniEnabled;
                updateToggleButtonLabels();
                pushStateToServer(true);
                break;
            case ID_TOGGLE_STEP:
                stepEnabled = !stepEnabled;
                updateToggleButtonLabels();
                pushStateToServer(true);
                break;
            case ID_TOGGLE_INERTIA:
                inertiaEnabled = !inertiaEnabled;
                updateToggleButtonLabels();
                pushStateToServer(true);
                break;
            case ID_DEFAULTS:
                speedSlider.setValue(100.0D);
                speedSlider.updateSlider();
                jumpSlider.setValue(100.0D);
                jumpSlider.updateSlider();
                forwardAxisSlider.setValue(100.0D);
                forwardAxisSlider.updateSlider();
                strafeAxisSlider.setValue(100.0D);
                strafeAxisSlider.updateSlider();
                omniEnabled = true;
                stepEnabled = true;
                inertiaEnabled = false;
                voidwalkerSashSpeedEnabled = true;
                voidwalkerTravelerMovementEnabled = false;
                updateToggleButtonLabels();
                pushStateToServer(true);
                break;
            case ID_TOGGLE_SASH_SPEED:
                voidwalkerSashSpeedEnabled = !voidwalkerSashSpeedEnabled;
                updateToggleButtonLabels();
                pushStateToServer(true);
                break;
            case ID_TOGGLE_VOIDWALKER_TRAVELER:
                voidwalkerTravelerMovementEnabled = !voidwalkerTravelerMovementEnabled;
                updateToggleButtonLabels();
                pushStateToServer(true);
                break;
            case ID_DONE:
                mc.displayGuiScreen(null);
                break;
            default:
                break;
        }
    }

    @Override
    public void onChangeSliderValue(GuiSlider slider) {
        pendingSync = true;
        pushStateToServer(false);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        super.mouseMovedOrUp(mouseX, mouseY, state);
        if (state == 0 && pendingSync) {
            pushStateToServer(true);
        }
    }

    @Override
    public void onGuiClosed() {
        if (pendingSync) {
            pushStateToServer(true);
        }
        super.onGuiClosed();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 1) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawPanelFrame();
        drawHeaderInfo();
        drawSectionHeaders();
        super.drawScreen(mouseX, mouseY, partialTicks);
        drawFooterHint(mouseX, mouseY);
    }

    private void drawPanelFrame() {
        int right = panelLeft + PANEL_WIDTH;
        int bottom = panelTop + PANEL_HEIGHT;

        // Outer border (subtle Thaumic violet)
        drawRect(panelLeft - 1, panelTop - 1, right + 1, bottom + 1, 0xFF5D448A);
        // Panel body background
        drawRect(panelLeft, panelTop, right, bottom, 0xDC13131E);
        // Header strip
        drawRect(panelLeft, panelTop, right, panelTop + 44, 0xCC1D1830);
        // Divider under header
        drawRect(panelLeft + 6, panelTop + 44, right - 6, panelTop + 45, 0xFF3E3160);
        // Subtle vertical column divider
        int midX = leftColX + COL_WIDTH + COL_GAP / 2;
        drawRect(midX, panelTop + 50, midX + 1, footerTopY - 4, 0x66403460);
        // Divider above footer
        drawRect(panelLeft + 6, footerTopY - 1, right - 6, footerTopY, 0xFF3E3160);
    }

    private void drawHeaderInfo() {
        int innerLeft = panelLeft + PANEL_PADDING;
        int innerRight = panelLeft + PANEL_WIDTH - PANEL_PADDING;

        // Title + compact live boots multiplier badge on top row
        fontRendererObj.drawStringWithShadow(
            EnumChatFormatting.LIGHT_PURPLE + "Thaumic Boots " + EnumChatFormatting.WHITE + "Live Controls",
            innerLeft,
            panelTop + 8,
            0xFFFFFF);

        String baseStats = hasBootsEquipped ? String.format(
            EnumChatFormatting.GRAY + "Base: "
                + EnumChatFormatting.AQUA
                + "+%.0f%% Spd"
                + EnumChatFormatting.GRAY
                + " | "
                + EnumChatFormatting.AQUA
                + "+%.2f Jmp",
            baseBootSpeedModifier * 100.0D,
            baseBootJumpModifier) : EnumChatFormatting.DARK_GRAY + "No boots equipped";
        int statsWidth = fontRendererObj.getStringWidth(baseStats);
        fontRendererObj.drawStringWithShadow(baseStats, innerRight - statsWidth, panelTop + 8, 0xFFFFFF);

        // Second header row: Equipped boots (left) + Voidwalker Sash status (right)
        String bootsLabel = hasBootsEquipped
            ? EnumChatFormatting.GREEN + "Boots: " + EnumChatFormatting.RESET + trimToWidth(equippedBootsName, 175)
            : EnumChatFormatting.RED + "Boots: None equipped";
        fontRendererObj.drawStringWithShadow(bootsLabel, innerLeft, panelTop + 21, 0xFFFFFF);

        String sashLabel = hasVoidwalkerSashEquipped
            ? EnumChatFormatting.LIGHT_PURPLE + "Sash: "
                + (voidwalkerSashSpeedEnabled ? EnumChatFormatting.GREEN + "Active" : EnumChatFormatting.RED + "Off")
            : EnumChatFormatting.DARK_GRAY + "Sash: None";
        int sashWidth = fontRendererObj.getStringWidth(sashLabel);
        fontRendererObj.drawStringWithShadow(sashLabel, innerRight - sashWidth, panelTop + 21, 0xFFFFFF);

        // Third subtle row: active multipliers summary
        String activeSummary = hasBootsEquipped ? String.format(
            EnumChatFormatting.DARK_GRAY + "Active scale: "
                + EnumChatFormatting.GRAY
                + "Spd x%.2f  Jmp x%.2f  Fwd %.0f%%  Str %.0f%%",
            speedModeMultiplier,
            jumpModeMultiplier,
            forwardAxisSlider != null ? forwardAxisSlider.getValue() : 100.0D,
            strafeAxisSlider != null ? strafeAxisSlider.getValue() : 100.0D)
            : EnumChatFormatting.DARK_GRAY + "Equip any Thaumic Boots to enable movement sliders";
        fontRendererObj.drawStringWithShadow(activeSummary, innerLeft, panelTop + 33, 0xA0A0A0);
    }

    private void drawSectionHeaders() {
        fontRendererObj
            .drawStringWithShadow(EnumChatFormatting.GOLD + "Movement Tuning", leftColX, panelTop + 50, 0xFFFFFF);
        fontRendererObj
            .drawStringWithShadow(EnumChatFormatting.GOLD + "Abilities & Gear", rightColX, panelTop + 50, 0xFFFFFF);
    }

    private void drawFooterHint(int mouseX, int mouseY) {
        String hint = getHoveredHint(mouseX, mouseY);
        int maxHintWidth = defaultsButton.xPosition - leftColX - 8;
        fontRendererObj
            .drawStringWithShadow(trimToWidth(hint, maxHintWidth), leftColX, footerTopY + 10, 0xB0B0C0);
    }

    private String getHoveredHint(int mouseX, int mouseY) {
        if (isHovered(speedSlider, mouseX, mouseY)) {
            return "Scales Thaumic Boots movement speed bonus";
        }
        if (isHovered(jumpSlider, mouseX, mouseY)) {
            return "Scales Thaumic Boots jump height bonus";
        }
        if (isHovered(forwardAxisSlider, mouseX, mouseY)) {
            return "Caps forward/backward velocity independently";
        }
        if (isHovered(strafeAxisSlider, mouseX, mouseY)) {
            return "Caps left/right strafing speed independently";
        }
        if (isHovered(omniButton, mouseX, mouseY)) {
            return "Applies speed boost in all movement directions";
        }
        if (isHovered(stepButton, mouseX, mouseY)) {
            return "Auto-steps up 1-block ledges without jumping";
        }
        if (isHovered(inertiaButton, mouseX, mouseY)) {
            return "Stops horizontal drift instantly on key release";
        }
        if (isHovered(sashSpeedButton, mouseX, mouseY)) {
            return hasVoidwalkerSashEquipped ? "Toggles speed bonus on " + equippedSashName
                : "Requires Voidwalker Sash in Baubles slot";
        }
        if (isHovered(voidwalkerTravelerButton, mouseX, mouseY)) {
            return hasQuantumVoidwalkerBootsEquipped ? "EMT Traveler dampens water/sneak & aerial omni"
                : "Requires Quantum Boots of the Voidwalker";
        }
        if (isHovered(defaultsButton, mouseX, mouseY)) {
            return "Reset all sliders & toggles to defaults";
        }
        return "Changes apply live to equipped boots & sash";
    }

    private static boolean isHovered(GuiButton button, int mouseX, int mouseY) {
        return button != null && mouseX >= button.xPosition
            && mouseX < button.xPosition + button.width
            && mouseY >= button.yPosition
            && mouseY < button.yPosition + button.height;
    }

    private String trimToWidth(String text, int maxWidth) {
        if (text == null || maxWidth <= 0 || fontRendererObj.getStringWidth(text) <= maxWidth) {
            return text == null ? "" : text;
        }
        String ellipsis = "...";
        int ellipsisWidth = fontRendererObj.getStringWidth(ellipsis);
        return fontRendererObj.trimStringToWidth(text, Math.max(0, maxWidth - ellipsisWidth)) + ellipsis;
    }

    private void loadStateFromEquippedBoots() {
        ItemStack bootsStack = getEquippedBoots();
        hasBootsEquipped = bootsStack != null;
        if (!hasBootsEquipped) {
            equippedBootsName = "";
            omniEnabled = false;
            stepEnabled = false;
            inertiaEnabled = false;
            baseBootSpeedModifier = 0.0D;
            baseBootJumpModifier = 0.0D;
            speedModeMultiplier = 1.0D;
            jumpModeMultiplier = 1.0D;
            hasQuantumVoidwalkerBootsEquipped = false;
            voidwalkerTravelerMovementEnabled = false;
        } else {
            equippedBootsName = bootsStack.getDisplayName();
            hasQuantumVoidwalkerBootsEquipped = ThaumicBootsTuningPatch.isQuantumVoidwalkerBoots(bootsStack);
            Item bootsItemRaw = bootsStack.getItem();
            IBoots bootsItem = (IBoots) bootsItemRaw;
            baseBootSpeedModifier = bootsItemRaw instanceof ITBootSpeed
                ? ((ITBootSpeed) bootsItemRaw).getSpeedModifier()
                : 0.0D;
            baseBootJumpModifier = bootsItemRaw instanceof ITBootJumpable
                ? ((ITBootJumpable) bootsItemRaw).getJumpModifier()
                : 0.0D;
            speedModeMultiplier = bootsItem.isSpeedEnabled(bootsStack);
            jumpModeMultiplier = IBoots.isJumpEnabled(bootsStack);
            omniEnabled = bootsItem.isOmniEnabled(bootsStack);
            stepEnabled = bootsItem.isStepEnabled(bootsStack);
            inertiaEnabled = bootsItem.isInertiaCanceled(bootsStack);
            voidwalkerTravelerMovementEnabled = ThaumicBootsTuningPatch.isVoidwalkerTravelerMovementEnabled(bootsStack);
        }

        ItemStack sashStack = mc != null && mc.thePlayer != null
            ? VoidwalkerSashTuningPatch.getEquippedVoidwalkerSash(mc.thePlayer)
            : null;
        hasVoidwalkerSashEquipped = sashStack != null;
        if (hasVoidwalkerSashEquipped) {
            equippedSashName = sashStack.getDisplayName();
            voidwalkerSashSpeedEnabled = VoidwalkerSashTuningPatch.hasSpeedBoostEnabled(sashStack);
        } else {
            equippedSashName = "";
            voidwalkerSashSpeedEnabled = true;
        }
    }

    private void updateToggleButtonLabels() {
        omniButton.displayString = labelForToggle("Omni", omniEnabled, hasBootsEquipped);
        stepButton.displayString = labelForToggle("Step", stepEnabled, hasBootsEquipped);
        inertiaButton.displayString = labelForToggle("Inertia Cancel", inertiaEnabled, hasBootsEquipped);
        sashSpeedButton.displayString = hasVoidwalkerSashEquipped
            ? labelForToggle("Sash Speed", voidwalkerSashSpeedEnabled, true)
            : "Sash Speed: N/A";
        if (hasQuantumVoidwalkerBootsEquipped) {
            voidwalkerTravelerButton.displayString = "Voidwalker: "
                + (voidwalkerTravelerMovementEnabled ? EnumChatFormatting.AQUA + "EMT Traveler"
                    : EnumChatFormatting.YELLOW + "Default");
        } else {
            voidwalkerTravelerButton.displayString = "Voidwalker Mode: N/A";
        }
    }

    private void updateControlState() {
        speedSlider.enabled = hasBootsEquipped;
        jumpSlider.enabled = hasBootsEquipped;
        forwardAxisSlider.enabled = hasBootsEquipped;
        strafeAxisSlider.enabled = hasBootsEquipped;
        omniButton.enabled = hasBootsEquipped;
        stepButton.enabled = hasBootsEquipped;
        inertiaButton.enabled = hasBootsEquipped;
        sashSpeedButton.enabled = hasVoidwalkerSashEquipped;
        voidwalkerTravelerButton.enabled = hasQuantumVoidwalkerBootsEquipped;
        defaultsButton.enabled = hasBootsEquipped || hasVoidwalkerSashEquipped;
    }

    private static String labelForToggle(String name, boolean enabled, boolean active) {
        if (!active) {
            return name + ": N/A";
        }
        return name + ": " + (enabled ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF");
    }

    private int getSpeedPercent() {
        ItemStack bootsStack = getEquippedBoots();
        if (bootsStack == null) {
            return 100;
        }
        IBoots bootsItem = (IBoots) bootsStack.getItem();
        return (int) Math.round(clamp01(bootsItem.isSpeedEnabled(bootsStack)) * 100.0D);
    }

    private int getJumpPercent() {
        ItemStack bootsStack = getEquippedBoots();
        if (bootsStack == null) {
            return 100;
        }
        return (int) Math.round(clamp01(IBoots.isJumpEnabled(bootsStack)) * 100.0D);
    }

    private int getForwardAxisPercent() {
        ItemStack bootsStack = getEquippedBoots();
        if (bootsStack == null) {
            return 100;
        }
        return (int) Math.round(ThaumicBootsTuningPatch.getForwardMultiplier(bootsStack) * 100.0D);
    }

    private int getStrafeAxisPercent() {
        ItemStack bootsStack = getEquippedBoots();
        if (bootsStack == null) {
            return 100;
        }
        return (int) Math.round(ThaumicBootsTuningPatch.getStrafeMultiplier(bootsStack) * 100.0D);
    }

    private ItemStack getEquippedBoots() {
        if (mc == null || mc.thePlayer == null) {
            return null;
        }
        return IBoots.getBoots(mc.thePlayer);
    }

    private void pushStateToServer(boolean force) {
        if (!hasBootsEquipped && !hasVoidwalkerSashEquipped) {
            pendingSync = false;
            return;
        }
        long now = System.currentTimeMillis();
        if (!force && now - lastSentAtMs < SEND_COOLDOWN_MS) {
            return;
        }
        lastSentAtMs = now;
        pendingSync = false;

        double speed = clamp01(speedSlider.getValue() / 100.0D);
        double jump = clamp01(jumpSlider.getValue() / 100.0D);
        double forwardAxis = ThaumicBootsTuningPatch.clampAxisMultiplier(forwardAxisSlider.getValue() / 100.0D);
        double strafeAxis = ThaumicBootsTuningPatch.clampAxisMultiplier(strafeAxisSlider.getValue() / 100.0D);
        applyStateToLocalBoots(speed, jump, forwardAxis, strafeAxis);
        speedModeMultiplier = speed;
        jumpModeMultiplier = jump;
        MyMod.NETWORK.sendToServer(
            new BootsControlMessage(
                speed,
                jump,
                omniEnabled,
                stepEnabled,
                inertiaEnabled,
                forwardAxis,
                strafeAxis,
                hasVoidwalkerSashEquipped,
                voidwalkerSashSpeedEnabled,
                hasQuantumVoidwalkerBootsEquipped,
                voidwalkerTravelerMovementEnabled));
    }

    private void applyStateToLocalBoots(double speed, double jump, double forwardAxis, double strafeAxis) {
        ItemStack bootsStack = getEquippedBoots();
        if (bootsStack != null) {
            Item bootsItemRaw = bootsStack.getItem();
            if (bootsItemRaw instanceof IBoots) {
                IBoots bootsItem = (IBoots) bootsItemRaw;
                bootsItem.setModeSpeed(bootsStack, speed);
                bootsItem.setModeJump(bootsStack, jump);
                bootsItem.setModeOmni(bootsStack, omniEnabled);
                bootsItem.setModeStep(bootsStack, stepEnabled);
                bootsItem.setIsInertiaCanceling(bootsStack, inertiaEnabled);
                ThaumicBootsTuningPatch.setForwardMultiplier(bootsStack, forwardAxis);
                ThaumicBootsTuningPatch.setStrafeMultiplier(bootsStack, strafeAxis);
                ThaumicBootsTuningPatch
                    .setVoidwalkerTravelerMovementEnabled(bootsStack, voidwalkerTravelerMovementEnabled);
            }
        }

        if (mc == null || mc.thePlayer == null) {
            return;
        }
        ItemStack sashStack = VoidwalkerSashTuningPatch.getEquippedVoidwalkerSash(mc.thePlayer);
        if (sashStack != null) {
            VoidwalkerSashTuningPatch.setSpeedBoostEnabled(sashStack, voidwalkerSashSpeedEnabled);
        }
    }

    private static double clamp01(double value) {
        if (value < 0.0D) {
            return 0.0D;
        }
        if (value > 1.0D) {
            return 1.0D;
        }
        return value;
    }
}
