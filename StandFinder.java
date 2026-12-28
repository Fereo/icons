package dev.fereo.standlink.stand;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;

import java.util.UUID;

public final class StandFinder {
    private StandFinder() {}

    public static ArmorStand aimedAt(Minecraft client) {
        if (client.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof ArmorStand stand) return stand;
        return null;
    }

    public static ArmorStand find(Minecraft client, UUID uuid) {
        if (client.level == null) return null;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof ArmorStand stand && stand.getUUID().equals(uuid)) return stand;
        }
        return null;
    }
}
