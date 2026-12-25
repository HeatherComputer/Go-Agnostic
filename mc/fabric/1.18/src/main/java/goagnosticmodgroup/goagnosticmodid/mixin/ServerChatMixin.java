package goagnosticmodgroup.goagnosticmodid.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import computer.heather.goagnostic.api.util.chat.ChatManager;
import goagnosticmodgroup.goagnosticmodid.util.Player;
import goagnosticmodgroup.goagnosticmodid.util.chat.Message;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.TextFilter;


//HOLY FUCK WHY DOES FABRIC 1.18 NOT HAVE A CHAT EVENT. 

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerChatMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(
        method = "handleChat(Lnet/minecraft/server/network/TextFilter$FilteredText;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onPlayerChat(TextFilter.FilteredText msg, CallbackInfo ci) {
        String text = msg.getFiltered();
        // Ignore commands
        if (text.startsWith("/")) {
            return;
        }
        Message message = new Message(new Player(player), text, ci);

        ChatManager.internal_onChat(message);
    }

}