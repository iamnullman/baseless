package dev.nullman.baseless;

import java.nio.file.Path;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class Baseless implements ClientModInitializer {

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("baseless.json");

    @Override
    public void onInitializeClient() {
        Disguise.look(Settings.load(FILE));
    }

    static void change(Look look) {
        if (look == Disguise.look()) {
            return;
        }
        Disguise.look(look);
        Settings.save(FILE, look);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            minecraft.levelExtractor.allChanged();
        }
    }
}
