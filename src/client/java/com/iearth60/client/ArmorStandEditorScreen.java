package com.iearth60.client;

import com.iearth60.ArmorStandDyeFeature;
import com.iearth60.ArmorStandRotationNetworking;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.Rotations;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;

import java.util.EnumMap;
import java.util.Map;

public final class ArmorStandEditorScreen extends Screen {

    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 278;

    private final ArmorStand target;
    private final ArmorStand preview;

    private final Map<Part, Rotation> rotations =
            new EnumMap<>(Part.class);

    private final Map<Part, Button> partButtons =
            new EnumMap<>(Part.class);

    private final Map<Axis, RotationSlider> sliders =
            new EnumMap<>(Axis.class);

    private Part selectedPart = Part.HEAD;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    private int leftX;
    private int rightX;
    private int leftWidth;
    private int rightWidth;

    private int previewX;
    private int previewY;
    private int previewWidth;
    private int previewHeight;

    private String errorMessage = "";

    private ArmorStandEditorScreen(ArmorStand target) {
        super(Component.literal("Armour Stand Editor"));

        this.target = target;
        this.preview = createPreview(target);

        for (Part part : Part.values()) {
            rotations.put(part, readRotation(target, part));
        }

        updatePreview();
    }

    public static void open(ArmorStand stand) {
        Minecraft.getInstance().setScreen(
                new ArmorStandEditorScreen(stand)
        );
    }

    private static ArmorStand createPreview(ArmorStand source) {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            throw new IllegalStateException("World unavailable.");
        }

        ArmorStand copy = EntityType.ARMOR_STAND.create(minecraft.level);

        if (copy == null) {
            throw new IllegalStateException("Could not create preview.");
        }

        copy.setPos(0, 0, 0);
        copy.setNoGravity(true);
        copy.setShowArms(source.isShowArms());
        copy.setNoBasePlate(source.isNoBasePlate());

        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET,
                EquipmentSlot.MAINHAND,
                EquipmentSlot.OFFHAND
        };

        for (EquipmentSlot slot : slots) {
            copy.setItemSlot(
                    slot,
                    source.getItemBySlot(slot).copy()
            );
        }

        int dye = source.getAttachedOrElse(
                ArmorStandDyeFeature.DYE_COLOR,
                -1
        );

        if (dye >= 0) {
            copy.setAttached(
                    ArmorStandDyeFeature.DYE_COLOR,
                    dye
            );
        }

        return copy;
    }

    @Override
    protected void init() {
        super.init();

        panelWidth = Math.min(PANEL_WIDTH, width - 24);
        panelHeight = Math.min(PANEL_HEIGHT, height - 24);

        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;

        int padding = 14;
        int gap = 12;

        int contentWidth = panelWidth - padding * 2 - gap;

        leftWidth = Math.min(145, contentWidth / 2);
        rightWidth = contentWidth - leftWidth;

        leftX = panelX + padding;
        rightX = leftX + leftWidth + gap;

        previewX = leftX;
        previewY = panelY + 57;
        previewWidth = leftWidth;
        previewHeight = panelHeight - 76;

        createPartButtons();
        createSliders();
        createActionButtons();
    }

    private void createPartButtons() {

        partButtons.clear();

        int gap = 6;
        int buttonWidth = (rightWidth - gap) / 2;

        for (Part part : Part.values()) {

            int index = part.ordinal();

            int column = index % 2;
            int row = index / 2;

            int x = rightX + column * (buttonWidth + gap);
            int y = panelY + 53 + row * 24;

            Button button = Button.builder(
                    Component.literal(part.name),
                    b -> selectPart(part)
            ).bounds(
                    x, y,
                    buttonWidth,
                    21
            ).build();

            partButtons.put(part, addRenderableWidget(button));
        }

        updatePartButtons();
    }

    private void createSliders() {

        sliders.clear();

        int sliderX = rightX + 17;
        int sliderWidth = rightWidth - 64;

        Rotation rotation = getRotation();

        addSlider(Axis.X, sliderX, panelY + 157, sliderWidth, rotation.x);
        addSlider(Axis.Y, sliderX, panelY + 180, sliderWidth, rotation.y);
        addSlider(Axis.Z, sliderX, panelY + 203, sliderWidth, rotation.z);
    }

    private void addSlider(
            Axis axis,
            int x,
            int y,
            int sliderWidth,
            float degrees
    ) {

        RotationSlider slider = new RotationSlider(
                x, y, sliderWidth,
                axis, degrees, this
        );

        sliders.put(axis, addRenderableWidget(slider));
    }

    private void createActionButtons() {

        int gap = 6;
        int buttonWidth = (rightWidth - gap) / 2;

        int resetY = panelY + 230;
        int footerY = panelY + 254;

        addRenderableWidget(Button.builder(
                Component.literal("Reset Part"),
                b -> resetPart()
        ).bounds(
                rightX, resetY,
                buttonWidth, 19
        ).build());

        addRenderableWidget(Button.builder(
                Component.literal("Reset All"),
                b -> resetAll()
        ).bounds(
                rightX + buttonWidth + gap,
                resetY,
                buttonWidth, 19
        ).build());

        addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                b -> onClose()
        ).bounds(
                rightX, footerY,
                buttonWidth, 19
        ).build());

        addRenderableWidget(Button.builder(
                Component.literal("Confirm"),
                b -> applyChanges()
        ).bounds(
                rightX + buttonWidth + gap,
                footerY,
                buttonWidth, 19
        ).build());
    }

    private void selectPart(Part part) {

        selectedPart = part;

        updatePartButtons();
        updateSliders();

        errorMessage = "";
    }

    private void updatePartButtons() {

        for (Part part : Part.values()) {

            Button button = partButtons.get(part);

            if (button != null) {
                button.setMessage(Component.literal(
                        (selectedPart == part ? "> " : "") + part.name
                ));
            }
        }
    }

    private Rotation getRotation() {
        return rotations.get(selectedPart);
    }

    private void updateSliders() {

        Rotation r = getRotation();

        sliders.get(Axis.X).setDegrees(r.x);
        sliders.get(Axis.Y).setDegrees(r.y);
        sliders.get(Axis.Z).setDegrees(r.z);
    }

    private void updateAxis(Axis axis, float degrees) {

        Rotation old = getRotation();

        Rotation updated = switch (axis) {
            case X -> new Rotation(degrees, old.y, old.z);
            case Y -> new Rotation(old.x, degrees, old.z);
            case Z -> new Rotation(old.x, old.y, degrees);
        };

        rotations.put(selectedPart, updated);

        updatePreview();
    }

    private void updatePreview() {

        for (Part part : Part.values()) {

            Rotation r = rotations.get(part);

            Rotations value = new Rotations(
                    r.x,
                    r.y,
                    r.z
            );

            switch (part) {
                case HEAD -> preview.setHeadPose(value);
                case BODY -> preview.setBodyPose(value);
                case LEFT_ARM -> preview.setLeftArmPose(value);
                case RIGHT_ARM -> preview.setRightArmPose(value);
                case LEFT_LEG -> preview.setLeftLegPose(value);
                case RIGHT_LEG -> preview.setRightLegPose(value);
            }
        }
    }

    private static Rotation readRotation(
            ArmorStand stand,
            Part part
    ) {

        Rotations r = switch (part) {
            case HEAD -> stand.getHeadPose();
            case BODY -> stand.getBodyPose();
            case LEFT_ARM -> stand.getLeftArmPose();
            case RIGHT_ARM -> stand.getRightArmPose();
            case LEFT_LEG -> stand.getLeftLegPose();
            case RIGHT_LEG -> stand.getRightLegPose();
        };

        return new Rotation(
                r.getX(),
                r.getY(),
                r.getZ()
        );
    }

    private void resetPart()
    {
        rotations.put(selectedPart, new Rotation(0, 0, 0));

        updateSliders();
        updatePreview();
    }

    private void resetAll()
    {
        for (Part part : Part.values())
        {
            rotations.put(part, new Rotation(0, 0, 0));
        }

        updateSliders();
        updatePreview();
    }

    private void applyChanges()
    {
        if (target.isRemoved())
        {
            errorMessage = "Armour stand no longer exists.";
            return;
        }

        if (!ClientPlayNetworking.canSend(ArmorStandRotationNetworking.ApplyRotationsPayload.TYPE))
        {
            errorMessage = "Server does not support the editor.";
            return;
        }

        ClientPlayNetworking.send(new ArmorStandRotationNetworking.ApplyRotationsPayload(target.getId(), toNetwork(Part.HEAD), toNetwork(Part.BODY), toNetwork(Part.LEFT_ARM), toNetwork(Part.RIGHT_ARM), toNetwork(Part.LEFT_LEG), toNetwork(Part.RIGHT_LEG)));

        Minecraft.getInstance().setScreen(null);
    }

    private ArmorStandRotationNetworking.Rotation toNetwork(Part part)
    {
        Rotation r = rotations.get(part);

        return new ArmorStandRotationNetworking.Rotation(r.x, r.y, r.z);
    }


    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) { }


    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        graphics.drawString(font, "ARMOUR STAND EDITOR", panelX + 4, panelY + 12, 0xFFFFFFFF, true);

        graphics.fill(panelX, panelY + 31, panelX + panelWidth, panelY + 32, 0xFF777777);

        graphics.drawString(font, "LIVE PREVIEW", leftX, panelY + 43, 0xFFFFFFFF, true);

        drawPreview(graphics, mouseX, mouseY);
        drawControls(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawPreview(GuiGraphics graphics, int mouseX, int mouseY)
    {

        graphics.enableScissor(previewX, previewY, previewX + previewWidth, previewY + previewHeight);

        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, previewX, previewY, previewX + previewWidth, previewY + previewHeight, 88, 0.0F, mouseX, mouseY, preview);

        graphics.disableScissor();
    }

    private void drawControls(GuiGraphics graphics)
    {
        graphics.drawString(font, "BODY PART", rightX, panelY + 43, 0xFFFFFFFF, true);

        graphics.drawString(font, "ROTATION", rightX, panelY + 137, 0xFFFFFFFF, true);

        graphics.drawString(font, "X", rightX, panelY + 163, 0xFFFFFFFF, true);

        graphics.drawString(font, "Y", rightX, panelY + 186, 0xFFFFFFFF, true);

        graphics.drawString(font, "Z", rightX, panelY + 209, 0xFFFFFFFF, true);

        Rotation r = getRotation();

        int valueX = rightX + rightWidth - 36;

        graphics.drawString(font, angle(r.x), valueX, panelY + 163, 0xFFFFFFFF, true);

        graphics.drawString(font, angle(r.y), valueX, panelY + 186, 0xFFFFFFFF, true);

        graphics.drawString(font, angle(r.z), valueX, panelY + 209, 0xFFFFFFFF, true);

        if (!errorMessage.isEmpty())
        {
            graphics.drawString(font, errorMessage, rightX, panelY + 253, 0xFFFF5555, true);
        }
    }

    private static String angle(float value)
    {
        return String.format("%+.0f°", value);
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    private enum Part
    {
        HEAD("Head"),
        BODY("Body"),
        LEFT_ARM("Left Arm"),
        RIGHT_ARM("Right Arm"),
        LEFT_LEG("Left Leg"),
        RIGHT_LEG("Right Leg");

        private final String name;

        Part(String name)
        {
            this.name = name;
        }
    }

    private enum Axis {X, Y, Z}

    private record Rotation(float x, float y, float z) { }

    private static final class RotationSlider extends AbstractSliderButton
    {
        private final Axis axis;
        private final ArmorStandEditorScreen screen;

        RotationSlider(int x, int y, int width, Axis axis, float degrees, ArmorStandEditorScreen screen)
        {
            super(x, y, width, 20, Component.empty(), normalize(degrees));

            this.axis = axis;
            this.screen = screen;
        }

        private static double normalize(float degrees)
        {
            return Math.max(0.0, Math.min(1.0, (degrees + 180.0) / 360.0));
        }

        private float getDegrees()
        {
            return (float) Math.round(value * 360.0 - 180.0);
        }

        void setDegrees(float degrees)
        {
            value = normalize(degrees);
            updateMessage();
        }

        @Override
        protected void updateMessage()
        {
            setMessage(Component.empty());
        }

        @Override
        protected void applyValue()
        {
            screen.updateAxis(axis, getDegrees());
        }
    }
}
