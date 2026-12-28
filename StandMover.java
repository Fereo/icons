package dev.fereo.standlink.stand;

import dev.fereo.standlink.StandLinkClient;
import dev.fereo.standlink.data.StandPoint;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.Rotations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.InvocationTargetException;
import java.util.UUID;

/** Отправляет sync_packet Armor Poser напрямую по UUID, без поиска сущности в мире. */
public final class StandMover {
    private static final String BASE = "com.mrbysco.armorposer.";
    private static final Identifier SYNC_PACKET = Identifier.fromNamespaceAndPath("armorposer", "sync_packet/v1");
    private static final String[] PARTS = {"Head", "Body", "LeftArm", "RightArm", "LeftLeg", "RightLeg"};

    private StandMover() {}

    public static boolean available() {
        return ClientPlayNetworking.canSend(SYNC_PACKET);
    }

    /** Снимок позы стойки (для сохранения в StandPoint при добавлении). */
    public static CompoundTag snapshotPose(ArmorStand stand) {
        Rotations[] parts = {stand.getHeadPose(), stand.getBodyPose(), stand.getLeftArmPose(),
                stand.getRightArmPose(), stand.getLeftLegPose(), stand.getRightLegPose()};
        CompoundTag pose = new CompoundTag();
        for (int i = 0; i < PARTS.length; i++) pose.store(PARTS[i], Rotations.CODEC, parts[i]);
        return pose;
    }

    /** Стандартная поза — на случай, если в StandPoint нет сохранённой. */
    public static CompoundTag defaultPose() {
        CompoundTag pose = new CompoundTag();
        pose.store("Head", Rotations.CODEC, new Rotations(0.0f, 0.0f, 0.0f));
        pose.store("Body", Rotations.CODEC, new Rotations(0.0f, 0.0f, 0.0f));
        pose.store("LeftArm", Rotations.CODEC, new Rotations(-10.0f, 0.0f, -10.0f));
        pose.store("RightArm", Rotations.CODEC, new Rotations(-15.0f, 0.0f, 10.0f));
        pose.store("LeftLeg", Rotations.CODEC, new Rotations(-1.0f, 0.0f, -1.0f));
        pose.store("RightLeg", Rotations.CODEC, new Rotations(1.0f, 0.0f, 1.0f));
        return pose;
    }

    /** Поднять стойку на 2.5 блока: пакет по UUID, без поиска сущности. */
    public static boolean raiseOneBlock(StandPoint point) {
        if (!available()) return false;

        CompoundTag snapshot = point.poseTag();
        if (snapshot == null) snapshot = defaultPose();

        CompoundTag changes = new CompoundTag();
        changes.store("Move", Vec3.CODEC, new Vec3(0.0, 2.5, 0.0));

        return sendUnseen(point.entityUuid(), snapshot, changes);
    }

    /** Стойка клиенту не видна: пакет собирается по снимку и UUID. */
    private static boolean sendUnseen(UUID id, CompoundTag snapshot, CompoundTag changes) {
        if (!available()) return false;
        CompoundTag tag = snapshot.copy();
        tag.merge(changes);
        try {
            Class<?> data = Class.forName(BASE + "data.SyncData");
            Object sync = data.getConstructor(UUID.class, CompoundTag.class).newInstance(id, tag);
            Object payload = Class.forName(BASE + "packets.v1.ArmorStandSyncPayload")
                    .getConstructor(data).newInstance(sync);
            ClientPlayNetworking.send((CustomPacketPayload) payload);
            return true;
        } catch (InvocationTargetException e) {
            StandLinkClient.LOG.error("Armor Poser rejected the sync packet", e.getCause());
        } catch (ReflectiveOperationException e) {
            StandLinkClient.LOG.error("Incompatible Armor Poser 16.0.2 API", e);
        }
        return false;
    }
}