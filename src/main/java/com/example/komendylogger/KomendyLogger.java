package com.example.komendylogger;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class KomendyLogger implements ModInitializer {

    public static final String MOD_ID = "komendylogger";

    private static final Map<String, List<String>> LOGS = new ConcurrentHashMap<>();

    private static final Set<String> IGNOROWANE_KOMENDY = Set.of(
            "msg", "tell", "w", "r", "whisper", "emsg", "message", "etell", "reply"
    );

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(OpenGuiPayload.ID, OpenGuiPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            String name = handler.getPlayer().getName().getString().toLowerCase(Locale.ROOT);
            LOGS.put(name, Collections.synchronizedList(new ArrayList<>()));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("komendyysiema82820")
                    .executes(ctx -> {
                        ServerPlayerEntity p = ctx.getSource().getPlayer();
                        if (p != null && ServerPlayNetworking.canSend(p, OpenGuiPayload.ID)) {
                            ServerPlayNetworking.send(p, new OpenGuiPayload());
                        } else {
                            ctx.getSource().sendFeedback(() -> Text.literal("Uzyj: /komendyysiema82820 <nick>"), false);
                        }
                        return 1;
                    })
                    .then(CommandManager.argument("nick", StringArgumentType.word())
                            .executes(ctx -> pokazLog(ctx.getSource(),
                                    StringArgumentType.getString(ctx, "nick")))
                    )
            );
        });
    }

    private int pokazLog(ServerCommandSource source, String nick) {
        String key = nick.toLowerCase(Locale.ROOT);

        boolean online = source.getServer().getPlayerManager().getPlayer(nick) != null;
        if (!online) {
            source.sendError(Text.literal("Gracz '" + nick + "' musi byc online (nie offline), zeby zobaczyc jego komendy."));
            return 0;
        }

        List<String> komendy = LOGS.getOrDefault(key, Collections.emptyList());

        source.sendFeedback(() -> Text.literal("=== Komendy gracza " + nick + " (od wejscia na serwer) ==="), false);
        if (komendy.isEmpty()) {
            source.sendFeedback(() -> Text.literal("Brak zalogowanych komend (poza prywatnymi wiadomosciami, ktore sa pomijane)."), false);
        } else {
            synchronized (komendy) {
                for (String k : komendy) {
                    source.sendFeedback(() -> Text.literal("- " + k), false);
                }
            }
        }
        return 1;
    }

    public static void zarejestrujKomende(String playerName, String fullCommand) {
        if (playerName == null || fullCommand == null || fullCommand.isBlank()) return;

        String cmd = fullCommand.startsWith("/") ? fullCommand.substring(1) : fullCommand;
        String label = cmd.split(" ", 2)[0].toLowerCase(Locale.ROOT);

        if (IGNOROWANE_KOMENDY.contains(label)) {
            return;
        }

        String key = playerName.toLowerCase(Locale.ROOT);
        LOGS.computeIfAbsent(key, k -> Collections.synchronizedList(new ArrayList<>()))
                .add("/" + cmd);
    }
}
