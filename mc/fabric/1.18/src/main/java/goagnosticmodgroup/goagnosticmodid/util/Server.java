package goagnosticmodgroup.goagnosticmodid.util;

import java.io.File;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import com.mojang.math.Vector3d;

import computer.heather.goagnostic.api.command.CommandResult;
import goagnosticmodgroup.goagnosticmodid.goagnosticmodid;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.Util;

public class Server implements computer.heather.goagnostic.api.util.server.Server {

    @Override
    public void sendMessage(String message) {
        goagnosticmodid.server.sendMessage(new TextComponent(message), Util.NIL_UUID);
    }

    @Override
    public int permissionLevel() {
        return 4;
    }

    @Override
    public boolean isDedicated() {
        return goagnosticmodid.server.isDedicatedServer();
    }

    @Override
    public File getWorldDir() {
        return goagnosticmodid.server.getWorldPath(LevelResource.ROOT).toFile();
    }

    @Override
    public CommandResult executeCommand(String command) {
        StringBuilder builder = new StringBuilder();
        AtomicBoolean success = new AtomicBoolean(); //this is just used to deal with effectively final bs
        ServerLevel serverWorld = goagnosticmodid.server.overworld();
        //ugh
        CommandSource source = new CommandSource() {

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return true;
            }

            @Override
            public void sendMessage(Component component, UUID uuid) {
                builder.append(component.getString() + "\n");
            }
            
        };
        CommandSourceStack stack = new CommandSourceStack(source, Vec3.atLowerCornerOf(serverWorld.getSharedSpawnPos()), Vec2.ZERO, serverWorld, 4, "goagnosticmodid command runner",
         new TextComponent("goagnosticmodid command runner"), goagnosticmodid.server, null)
            .withCallback((ctx, succeeded, result) -> {
                success.set(succeeded);
            });
            
        
        goagnosticmodid.server.getCommands().performCommand(stack, command);

        return new CommandResult(builder.toString(), success.get());
    }

    @Override
    public Player[] getPlayers() {
        return goagnosticmodid.server.getPlayerList()
                .getPlayers()
                .stream()
                .map(Player::new)
                .toArray(Player[]::new);
    }
    
}
