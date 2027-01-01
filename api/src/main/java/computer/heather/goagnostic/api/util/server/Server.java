package computer.heather.goagnostic.api.util.server;

import java.io.File;
import java.util.function.Consumer;

import computer.heather.goagnostic.api.command.CommandSource;
import computer.heather.goagnostic.api.util.player.Player;

/**
 * The interface for interacting with the Minecraft server. Some methods require an active server;
 * behaviour outside its lifecycle depends on the target. Mod authors are responsible for thread safety.
 */
public interface Server extends CommandSource {
    
    /**
     * @return false, as this command source is the server.
     */
    default boolean isPlayer() {
        return false;
    }

    /**
     * @return whether this is a dedicated server rather than an integrated server.
     */
    boolean isDedicated();

    /**
     * @return the root directory of the currently loaded world. May be relative to Minecraft's working
     *     directory; use {@link File#getAbsoluteFile()} if an absolute path is required.
     */
    File getWorldDir();

    /**
     * Run a command as a privileged server source, independently of the source that triggered your mod.
     * Don't rely on relative coordinates, as the execution position varies between targets.
     * @param command the command to run, without a leading slash.
     * @param output receives each message the command sends, never null. May be called from ANY thread, and may
     *     still be called after this method has returned! Some mods do their work on another thread and reply later.
     * @return whether Minecraft reported success. This doesn't mean all of the output has arrived, or guarantee the
     *     desired effect was achieved.
     */
    boolean executeCommand(String command, Consumer<String> output);
    
    /**
     * @return a snapshot of the currently connected players, in no guaranteed order.
     *     The array isn't updated as players join or leave.
     */
    Player[] getPlayers();


}
