package com.architect.schematic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class BlueprintExecutor {

    private static Block findBlock(String blockName) {
        for (Block b : BuiltInRegistries.BLOCK) {
            if (BuiltInRegistries.BLOCK.getKey(b).toString().equals(blockName)) {
                return b;
            }
        }
        return Blocks.STONE;
    }

    public static String buildFromJson(Minecraft client, JsonObject blueprint) {
        if (client.player == null || client.getSingleplayerServer() == null) {
            return "§c[AI Mimar] Bu surum yalnizca Tek Oyunculu (Singleplayer) dunyalarda calisir.";
        }

        var serverLevel = client.getSingleplayerServer().overworld();
        BlockPos origin = client.player.blockPosition().relative(client.player.getDirection(), 4);
        JsonArray commands = blueprint.getAsJsonArray("commands");

        for (JsonElement el : commands) {
            JsonObject cmd = el.getAsJsonObject();
            String type = cmd.get("type").getAsString();
            Block block = findBlock(cmd.get("block").getAsString());

            if (type.equals("place")) {
                BlockPos pos = origin.offset(cmd.get("x").getAsInt(), cmd.get("y").getAsInt(), cmd.get("z").getAsInt());
                serverLevel.setBlockAndUpdate(pos, block.defaultBlockState());
            } else if (type.equals("fill") || type.equals("hollow_box")) {
                int x1 = cmd.get("x1").getAsInt(), y1 = cmd.get("y1").getAsInt(), z1 = cmd.get("z1").getAsInt();
                int x2 = cmd.get("x2").getAsInt(), y2 = cmd.get("y2").getAsInt(), z2 = cmd.get("z2").getAsInt();

                int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
                int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
                int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);

                for (int x = minX; x <= maxX; x++) {
                    for (int y = minY; y <= maxY; y++) {
                        for (int z = minZ; z <= maxZ; z++) {
                            boolean isEdge = (x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ);
                            if (type.equals("fill") || isEdge) {
                                serverLevel.setBlockAndUpdate(origin.offset(x, y, z), block.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
        return "§a[AI Mimar] Yapi tamamlandi!";
    }
}