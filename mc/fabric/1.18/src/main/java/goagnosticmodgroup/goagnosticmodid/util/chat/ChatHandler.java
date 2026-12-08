package goagnosticmodgroup.goagnosticmodid.util.chat;

import computer.heather.goagnostic.api.util.chat.ChatManager;
import goagnosticmodgroup.goagnosticmodid.goagnosticmodid;
import net.minecraft.Util;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.TextComponent;

public class ChatHandler {
    

    public ChatHandler() {
        ChatManager.internal_setSystemSender(this::sendMessage);
    }


    public void sendMessage(String message) {
        goagnosticmodid.server.getPlayerList().broadcastMessage(new TextComponent(message), ChatType.CHAT, Util.NIL_UUID);
    }


}