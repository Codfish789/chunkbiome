package com.chunkbiome.command;

import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;

import com.chunkbiome.permission.ChunkBiomePermissions;

public final class ChunkBiomeCommand {
    private static final int MAX_CHUNK_RADIUS = 8;

    private ChunkBiomeCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection selection) {
        dispatcher.register(Commands.literal("chunkbiome")
                .executes(ChunkBiomeCommand::help)
                .then(Commands.literal("set")
                        .requires(PermissionPredicates.require(ChunkBiomePermissions.SET, PermissionLevel.GAMEMASTERS))
                        .then(Commands.argument("biome", ResourceArgument.resource(buildContext, Registries.BIOME))
                                .executes(context -> set(context, 0))
                                .then(Commands.argument("chunkRadius", IntegerArgumentType.integer(0, MAX_CHUNK_RADIUS))
                                        .executes(context -> set(context, IntegerArgumentType.getInteger(context, "chunkRadius"))))))
                .then(Commands.literal("reset")
                        .requires(PermissionPredicates.require(ChunkBiomePermissions.RESET, PermissionLevel.GAMEMASTERS))
                        .executes(context -> reset(context, 0))
                        .then(Commands.argument("chunkRadius", IntegerArgumentType.integer(0, MAX_CHUNK_RADIUS))
                                .executes(context -> reset(context, IntegerArgumentType.getInteger(context, "chunkRadius")))))
                .then(Commands.literal("query")
                        .requires(PermissionPredicates.require(ChunkBiomePermissions.QUERY, PermissionLevel.ALL))
                        .executes(ChunkBiomeCommand::query)));
    }

    private static int set(CommandContext<CommandSourceStack> context, int chunkRadius) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        ServerPlayer player = source.getPlayerOrException();
        Holder.Reference<Biome> biome = ResourceArgument.getResource(context, "biome", Registries.BIOME);

        List<ChunkPos> chunks = BiomeChunkEditor.aroundPlayer(player, chunkRadius);
        int changed = 0;
        for (ChunkPos chunkPos : chunks) {
            changed += BiomeChunkEditor.setBiome(level, chunkPos, biome);
        }

        final int totalChanged = changed;
        source.sendSuccess(() -> Component.translatable(
                "commands.chunkbiome.set.success",
                biomeName(biome),
                chunks.size(),
                totalChanged,
                chunkRadius), true);
        return changed;
    }

    private static int reset(CommandContext<CommandSourceStack> context, int chunkRadius) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        ServerPlayer player = source.getPlayerOrException();

        List<ChunkPos> chunks = BiomeChunkEditor.aroundPlayer(player, chunkRadius);
        int changed = 0;
        for (ChunkPos chunkPos : chunks) {
            changed += BiomeChunkEditor.resetBiome(level, chunkPos);
        }

        final int totalChanged = changed;
        source.sendSuccess(() -> Component.translatable(
                "commands.chunkbiome.reset.success",
                chunks.size(),
                totalChanged,
                chunkRadius), true);
        return changed;
    }

    private static int query(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        Holder<Biome> biome = source.getLevel().getBiome(player.blockPosition());

        source.sendSuccess(() -> Component.translatable(
                "commands.chunkbiome.query.success",
                biomeName(biome)), false);
        return 1;
    }

    private static int help(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> Component.translatable("commands.chunkbiome.help.line1"), false);
        source.sendSuccess(() -> Component.translatable("commands.chunkbiome.help.line2"), false);
        source.sendSuccess(() -> Component.translatable("commands.chunkbiome.help.line3"), false);
        source.sendSuccess(() -> Component.translatable("commands.chunkbiome.help.line4"), false);
        return 1;
    }

    private static String biomeName(Holder<Biome> biome) {
        return biome.unwrapKey()
                .map(key -> key.identifier().toString())
                .orElse("unknown");
    }
}
