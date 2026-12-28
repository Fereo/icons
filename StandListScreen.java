package dev.fereo.standlink.gui;

import dev.fereo.standlink.StandLinkClient;
import dev.fereo.standlink.data.StandPoint;
import dev.fereo.standlink.stand.StandMover;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class StandListScreen extends Screen {
    private static final int WHITE = 0xFFFFFFFF;
    private String status = "";

    public StandListScreen() { super(Component.literal("StandLink — стойки")); }

    @Override
    protected void init() {
        int left = width / 2 - 190;
        int y = 42;
        int row = 30;
        int visible = Math.min(StandLinkClient.STORAGE.all().size(), Math.max(1, (height - 130) / row));
        for (int i = 0; i < visible; i++) {
            StandPoint point = StandLinkClient.STORAGE.all().get(i);
            int yy = y + i * row;
            addRenderableWidget(Button.builder(Component.literal("↑ " + point.name), b -> activate(point))
                    .bounds(left, yy, 178, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Переименовать"), b -> minecraft.setScreenAndShow(new EditStandScreen(this, point)))
                    .bounds(left + 182, yy, 104, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Удалить"), b -> {
                StandLinkClient.STORAGE.remove(point);
                status = "Точка удалена";
                rebuildWidgets();
            }).bounds(left + 290, yy, 72, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Добавить стойку"), b -> StandLinkClient.beginAddFromScreen())
                .bounds(width / 2 - 150, height - 52, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(width / 2 + 5, height - 52, 145, 20).build());
    }

    private void activate(StandPoint point) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { status = "Нет активного мира"; return; }
        if (!StandMover.available()) { status = "Armor Poser не подключён к серверному каналу"; return; }
        if (StandMover.raiseOneBlock(point)) status = "Сигнал отправлен: " + point.name;
        else status = "Не удалось отправить изменение. Подробности в latest.log";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.centeredText(font, title, width / 2, 12, WHITE);
        if (StandLinkClient.STORAGE.all().isEmpty()) {
            graphics.centeredText(font, Component.literal("Список пуст. Наведись на стойку и нажми бинд добавления."), width / 2, 58, WHITE);
        }
        graphics.centeredText(font, Component.literal(status), width / 2, height - 78, WHITE);
        if (StandLinkClient.STORAGE.all().size() > Math.max(1, (height - 130) / 30)) {
            graphics.centeredText(font, Component.literal("Показаны первые точки. Удали лишние или увеличь окно."), width / 2, height - 96, WHITE);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}