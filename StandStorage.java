package dev.fereo.standlink.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.fereo.standlink.StandLinkClient;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class StandStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("standlink.json");
    private final List<StandPoint> points = new ArrayList<>();

    public void load() {
        points.clear();
        try {
            if (!Files.exists(FILE)) { save(); return; }
            Stored stored = GSON.fromJson(Files.readString(FILE), Stored.class);
            if (stored != null && stored.points != null) {
                for (StandPoint p : stored.points) {
                    if (p == null || p.uuid == null || p.name == null || p.dimension == null) continue;
                    try { UUID.fromString(p.uuid); points.add(p); }
                    catch (IllegalArgumentException ignored) {}
                }
            }
        } catch (Exception e) {
            StandLinkClient.LOG.error("Could not load standlink.json", e);
        }
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Stored stored = new Stored();
            stored.points = points;
            Files.writeString(FILE, GSON.toJson(stored));
        } catch (Exception e) {
            StandLinkClient.LOG.error("Could not save standlink.json", e);
        }
    }

    public List<StandPoint> all() { return points; }
    public boolean containsUuid(UUID uuid) {
        return points.stream().anyMatch(p -> uuid.toString().equalsIgnoreCase(p.uuid));
    }
    public void add(StandPoint point) { points.add(point); save(); }
    public void remove(StandPoint point) { points.remove(point); save(); }
    public void changed() { save(); }

    private static final class Stored { List<StandPoint> points = new ArrayList<>(); }
}