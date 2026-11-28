package com.architect;

import com.architect.api.GeminiClient;
import com.architect.config.ArchitectConfig;
import com.architect.schematic.BlueprintExecutor;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public class AiArchitectClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ArchitectConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("mimar")
                .then(ClientCommandManager.literal("key")
                    .then(ClientCommandManager.argument("apikey", StringArgumentType.greedyString())
                        .executes(context -> {
                            String key = StringArgumentType.getString(context, "apikey").trim();
                            ArchitectConfig.apiKey = key;
                            ArchitectConfig.save();
                            context.getSource().sendFeedback(Component.literal("§a[AI Mimar] Gemini API anahtari kaydedildi!"));
                            return 1;
                        })
                    )
                )
                .then(ClientCommandManager.argument("istek", StringArgumentType.greedyString())
                    .executes(context -> {
                        String prompt = StringArgumentType.getString(context, "istek").trim();
                        if (ArchitectConfig.apiKey.isEmpty()) {
                            context.getSource().sendFeedback(Component.literal("§c[AI Mimar] Once '/mimar key API_ANAHTARIN' komutuyla anahtarini kaydet!"));
                            return 0;
                        }
                        context.getSource().sendFeedback(Component.literal("§e[AI Mimar] Yapi tasarlanıyor: " + prompt));
                        var client = context.getSource().getClient();
                        new GeminiClient().generateBlueprint(prompt).thenAccept(blueprintJson -> {
                            client.execute(() -> {
                                String msg = BlueprintExecutor.buildFromJson(client, blueprintJson);
                                context.getSource().sendFeedback(Component.literal(msg));
                            });
                        }).exceptionally(ex -> {
                            client.execute(() ->
                                context.getSource().sendFeedback(Component.literal("§c[AI Mimar] Hata: " + ex.getMessage()))
                            );
                            return null;
                        });
                        return 1;
                    })
                )
            );
        });
    }
}