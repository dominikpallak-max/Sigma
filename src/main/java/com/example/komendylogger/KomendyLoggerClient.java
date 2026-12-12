package com.example.komendylogger;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KomendyLoggerClient implements ClientModInitializer {

    private static final List<String> CZAT = new ArrayList<>();
    private static final int MAX = 2000;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) zapisz(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, ts) ->
                zapisz(message.getString()));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("komendyysiema82820")
                        .executes(ctx -> {
                            MinecraftClient c = ctx.getSource().getClient();
                            c.send(() -> c.setScreen(new NickScreen()));
                            return 1;
                        })
                        .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                                .executes(ctx -> {
                                    pokaz(StringArgumentType.getString(ctx, "nick"));
                                    return 1;
                                }))));
    }

    private static void zapisz(String linia) {
        if (linia == null || linia.isBlank()) return;
        synchronized (CZAT) {
            CZAT.add(linia);
            if (CZAT.size() > MAX) CZAT.remove(0);
        }
    }

    public static void pokaz(String nick) {
        String n = nick.toLowerCase(Locale.ROOT);
        List<String> trafione = new ArrayList<>();
        synchronized (CZAT) {
            for (String l : CZAT) {
                if (l.toLowerCase(Locale.ROOT).contains(n)) trafione.add(l);
            }
        }
        var chat = MinecraftClient.getInstance().inGameHud.getChatHud();
        chat.addMessage(Text.literal("=== Czat z nickiem " + nick + " ==="));
        if (trafione.isEmpty()) {
            chat.addMessage(Text.literal("Brak linii z tym nickiem."));
            return;
        }
        int od = Math.max(0, trafione.size() - 20);
        for (int i = od; i < trafione.size(); i++) {
            chat.addMessage(Text.literal("- " + trafione.get(i)));
        }
    }
}
