package com.example.komendylogger;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class KomendyLoggerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(OpenGuiPayload.ID,
                (payload, context) -> context.client().setScreen(new NickScreen()));
    }
}
