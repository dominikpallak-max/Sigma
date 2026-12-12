package com.example.komendylogger.mixin;

import com.example.komendylogger.KomendyLogger;
import com.mojang.brigadier.ParseResults;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Przechwytuje KAZDA komende wykonana na serwerze (przez dowolnego gracza lub konsole).
 * Jesli w Twojej wersji mapowan ta metoda nazywa sie inaczej (np. po aktualizacji
 * Minecrafta/Yarn), zajrzyj do dekompilowanego CommandManager i popraw nazwe metody
 * execute(...) ponizej - sygnatura (ParseResults<ServerCommandSource>, String) jest
 * dosc stabilna miedzy wersjami.
 */
@Mixin(CommandManager.class)
public class ServerPlayNetworkHandlerMixin {

    @Inject(method = "execute(Lcom/mojang/brigadier/ParseResults;Ljava/lang/String;)I", at = @At("HEAD"))
    private void komendylogger$naPoczatkuWykonania(ParseResults<ServerCommandSource> parseResults, String command, CallbackInfoReturnable<Integer> cir) {
        ServerCommandSource source = parseResults.getContext().getSource();
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            return; // komenda z konsoli - pomijamy
        }
        KomendyLogger.zarejestrujKomende(player.getName().getString(), command);
    }
}
