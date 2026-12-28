package com.example.smartwaypoints;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.BlockPos;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class WaypointData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("smartwaypoints.json").toFile();

    public boolean hudEnabled = true;
    public String targetName = "Нет цели";
    public Integer targetX = null;
    public Integer targetY = null;
    public Integer targetZ = null;

    public BlockPos getTargetPos() {
        if (targetX == null || targetY == null || targetZ == null) return null;
        return new BlockPos(targetX, targetY, targetZ);
    }

    public void setTarget(String name, BlockPos pos) {
        this.targetName = name;
        if (pos == null) {
            this.targetX = null;
            this.targetY = null;
            this.targetZ = null;
        } else {
            this.targetX = pos.getX();
            this.targetY = pos.getY();
            this.targetZ = pos.getZ();
        }
        save();
    }

    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static WaypointData load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                WaypointData data = GSON.fromJson(reader, WaypointData.class);
                if (data != null) return data;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        WaypointData defaultData = new WaypointData();
        defaultData.save();
        return defaultData;
    }
}
