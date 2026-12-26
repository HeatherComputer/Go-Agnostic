package goagnosticmodgroup.goagnosticmodid.util.chat;

import computer.heather.goagnostic.api.util.chat.ChatManager;
import goagnosticmodgroup.goagnosticmodid.goagnosticmodid;
import goagnosticmodgroup.goagnosticmodid.util.Player;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ChatHandler {
    

    public ChatHandler() {
        ChatManager.internal_setSystemSender(this::sendMessage);
    }


    public void sendMessage(String message) {
        goagnosticmodid.server.getPlayerList().broadcastSystemMessage(Component.literal(message), false);
    }


    @SubscribeEvent
    public void onChat(ServerChatEvent.Submitted event) {
        Player player = new Player(event.getPlayer());
        Message message = new Message(player, event.getMessage().getString(), event);
        ChatManager.internal_onChat(message);
    }


}