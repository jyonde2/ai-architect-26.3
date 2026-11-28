package com.architect;

import com.architect.api.GeminiClient;
import com.architect.config.ArchitectConfig;
import com.architect.schematic.BlueprintExecutor;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public class AiArchitectClient implements ClientModInitializer {

    private static <S> LiteralArgumentBuilder<S> literal(CommandDispatcher<S> d, String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    private static <S, T> RequiredArgumentBuilder<S, T> argument(CommandDispatcher<S> d, String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    @Override
    public void onInitializeClient() {
        ArchitectConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal(dispatcher, "mimar")
                .then(literal(dispatcher, "key")
                    .then(argument(dispatcher, "apikey", StringArgumentType.greedyString())
                        .executes(context -> {
                            String key = StringArgumentType.getString(context, "apikey").trim();
                            ArchitectConfig.apiKey = key;
                            ArchitectConfig.save();
                            context.getSource().sendFeedback(Component.literal("§a[AI Mimar] Gemini API anahtari kaydedildi!"));
                            return 1;
                        })
                    )
                )
                .then(argument(dispatcher, "istek", StringArgumentType.greedyString())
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
