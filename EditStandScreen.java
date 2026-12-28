package dev.fereo.standlink.gui;

import dev.fereo.standlink.StandLinkClient;
import dev.fereo.standlink.data.StandPoint;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class EditStandScreen extends Screen {
    private final Screen parent;
    private final StandPoint point;
    private EditBox name;

    public EditStandScreen(Screen parent, StandPoint point) {
        super(Component.literal("Переименовать точку"));
        this.parent = parent;
        this.point = point;
    }

    @Override
    protected void init() {
        name = new EditBox(font, width / 2 - 100, height / 2 - 10, 200, 20, Component.literal("Название"));
        name.setMaxLength(48);
        name.setValue(point.name);
        addRenderableWidget(name);
        setInitialFocus(name);
        addRenderableWidget(Button.builder(Component.literal("Сохранить"), b -> {
            String value = name.getValue().trim();
            if (!value.isEmpty()) { point.name = value; StandLinkClient.STORAGE.changed(); }
            minecraft.setScreenAndShow(parent);
        }).bounds(width / 2 - 102, height / 2 + 24, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), b -> minecraft.setScreenAndShow(parent))
                .bounds(width / 2 + 2, height / 2 + 24, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.centeredText(font, title, width / 2, height / 2 - 42, 0xFFFFFFFF);
    }

    @Override public boolean isPauseScreen() { return false; }
}
