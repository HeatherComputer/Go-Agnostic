package goagnosticmodgroup.goagnosticmodid;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import computer.heather.goagnostic.api.annotations.Mod.Target;
import computer.heather.goagnostic.api.baseclasses.GoAgnosticMod;
import computer.heather.goagnostic.api.util.placeholders.GoAgnosticModPlaceholder;
import goagnosticmodgroup.goagnosticmodid.util.CommandHandler;
import goagnosticmodgroup.goagnosticmodid.util.Player;
import goagnosticmodgroup.goagnosticmodid.util.Server;
import goagnosticmodgroup.goagnosticmodid.util.chat.ChatHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

public class goagnosticmodid implements ModInitializer {

	private final GoAgnosticMod goAgnosticMod;

    public static final String MOD_NAME = "goagnosticmodname";
    public static final String MOD_ID = "goagnosticmodid";
    public static final String MOD_GROUP = "goagnosticmodgroup";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static MinecraftServer server;

	private static final Class<? extends GoAgnosticMod> goAgnosticModClass = GoAgnosticModPlaceholder.class; //Placeholder here. AccessTransformer will replace this with the user mod class at compile time!

	public goagnosticmodid() throws NoSuchMethodException, InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		//Reflection's ugly. But this is the only way to instantiate the user mod class without knowing its name at compile time. This class does need to be compilable.
        Constructor<?> constructor = goAgnosticModClass.getDeclaredConstructor(String.class, String.class, GoAgnosticMod.Logger.class);
        goAgnosticMod = (GoAgnosticMod) constructor.newInstance(MOD_NAME, MOD_ID, new GoAgnosticMod.Logger(LOGGER::info, LOGGER::warn, LOGGER::error));
		goAgnosticMod.internal_setServerSupplier(Server::new);
		goAgnosticMod.internal_setTarget(Target.FABRIC_1_18);
		new ChatHandler();
        LOGGER.info("Go!Agnostic Mod {} ({}) has been initialized.", MOD_NAME, MOD_ID);
	}


	@Override
	public void onInitialize() {
		
		//Just.. why...
		
        ServerLifecycleEvents.SERVER_STARTING.register((server) -> {
			goagnosticmodid.server = server;
			goAgnosticMod.onServerStarting();
        });

        ServerLifecycleEvents.SERVER_STARTED.register((server) -> {
			goAgnosticMod.onServerStarted();
        });
        ServerLifecycleEvents.SERVER_STOPPING.register((server) -> {
			goAgnosticMod.onServerStopping();
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			Player player = new Player(handler.getPlayer());
			goAgnosticMod.playerJoin(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			Player player = new Player(handler.getPlayer());
			goAgnosticMod.playerLeave(player);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, isDedicated) -> {
			try {
				CommandHandler.Registrar.registerCommands(dispatcher);
			} catch (IllegalAccessException | InvocationTargetException
					| NoSuchMethodException e) {
				LOGGER.error("Couldn't register commands!!");
				e.printStackTrace();
			}
        });


        ServerTickEvents.START_SERVER_TICK.register((server) -> {
			goAgnosticMod.serverTick();
        });

	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
