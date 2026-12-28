package dev.fereo.standlink.gui;

import dev.fereo.standlink.StandLinkClient;
import dev.fereo.standlink.data.StandPoint;
import dev.fereo.standlink.stand.StandMover;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ArmorStand;

public final class AddStandScreen extends Screen {
    private final ArmorStand stand;
    private final Screen parent;
    private EditBox name;
    private String error = "";

    public AddStandScreen(ArmorStand stand, Screen parent) {
        super(Component.literal("Добавить стойку"));
        this.stand = stand;
        this.parent = parent;
    }

    @Override
    protected void init() {
        name = new EditBox(font, width / 2 - 100, height / 2 - 12, 200, 20, Component.literal("Название"));
        name.setMaxLength(48);
        name.setValue("Стойка " + (StandLinkClient.STORAGE.all().size() + 1));
        addRenderableWidget(name);
        setInitialFocus(name);
        addRenderableWidget(Button.builder(Component.literal("Добавить"), b -> save())
                .bounds(width / 2 - 102, height / 2 + 24, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), b -> minecraft.setScreenAndShow(parent))
                .bounds(width / 2 + 2, height / 2 + 24, 100, 20).build());
    }

    private void save() {
        if (stand.isRemoved()) { error = "Стойка больше не существует"; return; }
        if (StandLinkClient.STORAGE.containsUuid(stand.getUUID())) { error = "Эта стойка уже зарегистрирована"; return; }
        String value = name.getValue().trim();
        if (value.isEmpty()) { error = "Укажи название"; return; }
        String dimension = minecraft.level.dimension().identifier().toString();
        StandPoint point = new StandPoint(value, stand.getUUID(), dimension, stand.getX(), stand.getY(), stand.getZ());
        point.pose = StandMover.snapshotPose(stand).toString();
        StandLinkClient.STORAGE.add(point);
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.centeredText(font, title, width / 2, height / 2 - 44, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("UUID: " + stand.getUUID()), width / 2, height / 2 + 2, 0xFFAAAAAA);
        graphics.centeredText(font, Component.literal(error), width / 2, height / 2 + 54, 0xFFFF7777);
    }

    @Override public boolean isPauseScreen() { return false; }
}