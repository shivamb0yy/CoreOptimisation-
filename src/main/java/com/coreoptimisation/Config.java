package com.coreoptimisation;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static boolean cullEntities = true;
    public static boolean cullBlockEntities = true;
    public static int maxDistance = 64;

    static {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("coreoptimisation.properties");
        try {
            if (Files.exists(file)) {
                Properties p = new Properties();
                try (var in = Files.newInputStream(file)) {
                    p.load(in);
                }
                cullEntities = Boolean.parseBoolean(p.getProperty("cullEntities", "true").trim());
                cullBlockEntities = Boolean.parseBoolean(p.getProperty("cullBlockEntities", "true").trim());
                maxDistance = Integer.parseInt(p.getProperty("maxDistance", "64").trim());
            } else {
                Files.writeString(file, "cullEntities=true\ncullBlockEntities=true\nmaxDistance=64\n");
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[CoreOptimisation] Config load nahi hua, defaults use ho rahe hain: " + e);
        }
    }
}
