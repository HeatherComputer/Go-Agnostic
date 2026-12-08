package goagnosticmodgroup.goagnosticmodid;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;


public class goagnosticcommandnamecommand {


    public static void register(CommandDispatcher<CommandSourceStack> stack) {
        stack.register(Commands.literal("goagnosticcommandname"));
    }

}