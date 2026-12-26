package goagnosticmodgroup.goagnosticmodid.util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import computer.heather.goagnostic.api.command.CommandContext;
import net.minecraft.Util;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class CommandHandler implements Command<CommandSourceStack> {

    private static final Field ARGUMENTS = getArgumentsField();

    private final Consumer<CommandContext> runner;

    public CommandHandler(Consumer<CommandContext> runner) {
        this.runner = runner;
    }

    @Override
    public int run(com.mojang.brigadier.context.CommandContext<CommandSourceStack> in)
            throws CommandSyntaxException {
        

        CommandSourceStack source = in.getSource();
        
        Map<String, Object> args = new HashMap<>();
        try {
			Map<String, ParsedArgument> args2 = getArgs(in);
            for (String key : args2.keySet()) {
                //Convert special arg types - such as players - to their Go!Agnostic comparison
                args.put(key, convertArgument(args2.get(key).getResult(), source));
            }
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
            return 1;
		}

        CommandContext ctx;
        try {
            Player player = new Player(source.getPlayerOrException());
            ctx = new CommandContext(player, args, player::sendMessage);
        } catch (Exception e) {
            ctx = new CommandContext(new Server(), args, (msg) -> source.sendSuccess(() -> Component.literal(msg), false)); 
        }
        runner.accept(ctx);

        return 0;

    }

    //This isn't copied across by default, which lets our commandgen nicely sort it whilst also adding modification
    public static class Registrar {

        //This function is what our commandgen injects into
        public static Class<?>[] getCommands() {
            return new Class<?>[] {
            };
        }

        public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) throws IllegalAccessException, InvocationTargetException, NoSuchMethodException  {
            for (Class<?> clasz : getCommands()) {
                clasz.getMethod("register", CommandDispatcher.class).invoke(null, dispatcher);
            }
        }

    }

    public static class RequireChecker implements Predicate<CommandSourceStack> {

        private final Function<CommandContext, Boolean> checker;

        public RequireChecker(Function<CommandContext, Boolean> checker) {
            this.checker = checker;
        }

        @Override
        public boolean test(CommandSourceStack source) { 
            CommandContext ctx;
        try {
            Player player = new Player(source.getPlayerOrException());
            ctx = new CommandContext(player, null, player::sendMessage);
        } catch (Exception e) {
            ctx = new CommandContext(new Server(), null, (msg) -> source.sendSuccess(() -> Component.literal(msg), false)); 
        }
            return checker.apply(ctx).booleanValue();
        }

    }


    private static Object convertArgument(Object in, CommandSourceStack source) throws CommandSyntaxException {
        
        if (in instanceof EntitySelector) {
            EntitySelector selector = (EntitySelector) in;
            ServerPlayer player = selector.findSinglePlayer(source);
            return new Player(player);
        }

        return in;

    }


    private static Field getArgumentsField() {
        try {
            Field field = com.mojang.brigadier.context.CommandContext.class.getDeclaredField("arguments");
            field.setAccessible(true);
            return field;
        } catch (Exception e) {
            throw new RuntimeException("Cannot access field", e);
        }
    }

	private static Map<String, ParsedArgument> getArgs(com.mojang.brigadier.context.CommandContext<CommandSourceStack> in) throws Exception {
        return (Map<String, ParsedArgument>) ARGUMENTS.get(in);
    }

}