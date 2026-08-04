package com.chunkbiome.permission;

import net.fabricmc.fabric.api.permission.v1.PermissionNode;

public final class ChunkBiomePermissions {
    public static final PermissionNode<Boolean> SET = PermissionNode.of("chunkbiome", "set");
    public static final PermissionNode<Boolean> RESET = PermissionNode.of("chunkbiome", "reset");
    public static final PermissionNode<Boolean> QUERY = PermissionNode.of("chunkbiome", "query");

    private ChunkBiomePermissions() {
    }
}
