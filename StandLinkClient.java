package dev.fereo.standlink;

import dev.fereo.standlink.data.StandStorage;
import dev.fereo.standlink.gui.AddStandScreen;
import dev.fereo.standlink.gui.StandListScreen;
import dev.fereo.standlink.stand.StandFinder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class StandLinkClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("standlink");
    public static final StandStorage STORAGE = new StandStorage();
    private static KeyMapping openList;
    private static KeyMapping addStand;

    @Override
    public void onInitializeClient() {
        STORAGE.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("standlink", "general"));
        openList = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.standlink.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));
        addStand = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.standlink.add", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openList.consumeClick()) {
                if (client.player != null) client.setScreenAndShow(new StandListScreen());
            }
            while (addStand.consumeClick()) addStand(client);
        });
        LOG.info("StandLink initialized; loaded {} points", STORAGE.all().size());
    }

    private static void addStand(Minecraft client) {
        if (client.player == null || client.level == null) return;
        var stand = StandFinder.aimedAt(client);
        if (stand == null) {
            client.player.sendSystemMessage(Component.literal("[StandLink] Наведись на стойку для брони"));
            return;
        }
        if (STORAGE.containsUuid(stand.getUUID())) {
            client.player.sendSystemMessage(Component.literal("[StandLink] Эта стойка уже зарегистрирована"));
            return;
        }
        client.setScreenAndShow(new AddStandScreen(stand, new StandListScreen()));
    }

    public static void beginAddFromScreen() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        var stand = StandFinder.aimedAt(client);
        if (stand == null) {
            client.player.sendSystemMessage(Component.literal("[StandLink] Наведись на стойку и нажми бинд добавления"));
            return;
        }
        if (STORAGE.containsUuid(stand.getUUID())) {
            client.player.sendSystemMessage(Component.literal("[StandLink] Эта стойка уже зарегистрирована"));
            return;
        }
        client.setScreenAndShow(new AddStandScreen(stand, new StandListScreen()));
    }
}
