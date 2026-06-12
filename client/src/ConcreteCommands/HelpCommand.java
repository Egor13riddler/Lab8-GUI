package ConcreteCommands;

import ClientManagers.CommandManager;
import ClientManagers.Context;
import OutputtingMessages.OutputProvider;

import java.util.Map;

/** Command to print a manual of all available commands. */
public class HelpCommand extends AbstractCommand implements Command{

    public HelpCommand(){
        super("help", "prints description for available commands");
    }

    @Override
    public void execute(String[] args, Context context){
        OutputProvider op = context.getOutputProvider();
        CommandManager cm = context.getCommandManager();

        if (args.length != 0){
            op.println("This command doesn't take arguments.");
            return;
        }

        Map<String, Command> allCommands = cm.getCommandMap();

        for (Command c : allCommands.values()) {
            op.println(c.getName() + ": " + c.getDescription());
        }
    }
}
