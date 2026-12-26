package computer.heather.goagnostic.api.util.chat;

import java.util.function.Consumer;

/**
 * Listen to player chat and send system messages.
 */
public class ChatManager {
    
    private static Consumer<ChatMessage> chatListener = (msg) -> {};
    private static Consumer<String> systemSender;

    //Mods use this if they're interested in listening to chat.
    /**
     * Set the chat listener for this mod, replacing any previous listener.
     * The listener receives player-authored public chat, not system messages, typed commands, command output or private messages.
     * @param consumer the listener, or null to remove it. Prefer an empty consumer when no handling is needed.
     */
    public static void setChatListener(Consumer<ChatMessage> consumer) {
        if (consumer == null) {
            chatListener = (msg) -> {};
        }
        else {
            chatListener = consumer;
        }
    }


    //Send a message.
    /**
     * Broadcast a system message to all online players.
     * @param message the message to send.
     */
    public static void sendSystemMessage(String message) {
        systemSender.accept(message);
    }


    //Go!Agnostic's version-specific impl uses this. If a mod uses this, it'll just fire its own chat listener...
    /**
     * Internal! Not intended for use by mod authors. Pass an incoming chat message to the registered listener.
     * @param message the message received.
     */
    public static void internal_onChat(ChatMessage message) {

        chatListener.accept(message);

    }

    /**
     * Internal! Not intended for use by mod authors. Set the target-specific system message sender.
     * @param sender the function used to send system messages.
     */
    public static void internal_setSystemSender(Consumer<String> sender) {
        systemSender = sender;
    }

}
