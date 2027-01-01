package computer.heather.goagnostictest;

import computer.heather.goagnostic.api.annotations.Command;
import computer.heather.goagnostic.api.annotations.Command.Argument;
import computer.heather.goagnostic.api.annotations.Command.Executes;
import computer.heather.goagnostic.api.baseclasses.GoAgnosticMod;
import computer.heather.goagnostic.api.command.CommandContext;
import computer.heather.goagnostic.api.command.args.ArgumentType;
import computer.heather.goagnostic.api.util.server.Server;

@Command (name = "exec")
public class ExecCommand {
    
    @Argument (name = "cmd", type = ArgumentType.GREEDY_STRING)
    @Executes 
    public static void run(CommandContext ctx) {
        
        Server server = GoAgnosticMod.getInstance().getServer();
        String cmd = ctx.getArgument("cmd");

        server.executeCommand(cmd, ctx.source::sendMessage);

    }

}
