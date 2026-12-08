package goagnosticmodgroup.goagnosticmodid.util.chat;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import computer.heather.goagnostic.api.util.chat.ChatMessage;
import computer.heather.goagnostic.api.util.player.Player;

public class Message implements ChatMessage {

    private final Player sender;
    private String text;
    private CallbackInfo ci; //oh my god fabric


    public Message(Player sender, String text, CallbackInfo ci) {
        this.sender = sender;
        this.text = text;
        this.ci = ci;
    }

    @Override
    public Player getSender() {
        return sender;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public void setText(String in) {
        this.text = in;
    }

    @Override
    public void blockMessage() {
        ci.cancel();
    }
    
}