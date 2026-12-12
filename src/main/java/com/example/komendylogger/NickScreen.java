package com.example.komendylogger;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class NickScreen extends Screen {
    private TextFieldWidget nickField;

    public NickScreen() {
        super(Text.literal("Komendy gracza"));
    }

    @Override
    protected void init() {
        nickField = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 20, 200, 20, Text.literal("Nick"));
        nickField.setMaxLength(32);
        nickField.setPlaceholder(Text.literal("Wpisz nick gracza"));
        addDrawableChild(nickField);
        setInitialFocus(nickField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Pokaz komendy"), b -> wyslij())
                .dimensions(width / 2 - 100, height / 2 + 10, 200, 20)
                .build());
    }

    private void wyslij() {
        String nick = nickField.getText().trim();
        if (!nick.isEmpty() && client != null && client.player != null) {
            client.player.networkHandler.sendChatCommand("komendyysiema82820 " + nick);
        }
        close();
    }
}
