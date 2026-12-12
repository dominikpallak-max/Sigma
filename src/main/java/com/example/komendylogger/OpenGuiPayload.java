package com.example.komendylogger;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenGuiPayload() implements CustomPayload {
    public static final CustomPayload.Id<OpenGuiPayload> ID =
            new CustomPayload.Id<>(Identifier.of("komendylogger", "open_gui"));
    public static final PacketCodec<RegistryByteBuf, OpenGuiPayload> CODEC =
            PacketCodec.unit(new OpenGuiPayload());

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
