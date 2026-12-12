package com.example.komendylogger.mixin;

import com.example.komendylogger.KomendyLogger;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public class ServerPlayNetworkHandlerMixin {

    @Inject(method = "onCommandExecution", at = @At("HEAD"), require = 0)
    private void komendylogger$zapisz(CommandExecutionC2SPacket packet, CallbackInfo ci) {
        ServerPlayNetworkHandler self = (ServerPlayNetworkHandler) (Object) this;
        KomendyLogger.zarejestrujKomende(self.getPlayer().getName().getString(), packet.command());
    }
}
