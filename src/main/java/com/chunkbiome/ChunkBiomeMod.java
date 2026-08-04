package com.chunkbiome;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.chunkbiome.command.ChunkBiomeCommand;
import com.chunkbiome.permission.ChunkBiomePermissions;

public final class ChunkBiomeMod implements ModInitializer {
    public static final String MOD_ID = "chunkbiome";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register(ChunkBiomeCommand::register);
    }
}
