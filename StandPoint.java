package dev.fereo.standlink.data;

import net.minecraft.nbt.CompoundTag;
import java.util.UUID;
import net.minecraft.nbt.TagParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;


public final class StandPoint {
    public String id;
    public String name;
    public String uuid;
    public String dimension;
    public double x;
    public double y;
    public double z;
    /** NBT-строка с позой стойки на момент добавления. null у старых точек. */
    public String pose;

    public StandPoint() {}

    public StandPoint(String name, UUID uuid, String dimension, double x, double y, double z) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.uuid = uuid.toString();
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public UUID entityUuid() { return UUID.fromString(uuid); }



    public CompoundTag poseTag() {
        if (pose == null || pose.isEmpty()) return null;
        try {
            return TagParser.parseCompoundFully(pose);
        } catch (CommandSyntaxException e) {
            return null;
        }
    }
}