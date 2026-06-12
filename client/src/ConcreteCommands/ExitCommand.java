package ConcreteCommands;

import ClientManagers.Context;

/** Command to safely shut down the application without saving. */
public class ExitCommand extends AbstractCommand {

    public ExitCommand() {
        super("exit", "finish program without saving to file");
    }

    @Override
    public void execute(String[] args, Context context) {
        context.getOutputProvider().println("Shutting down...");
        System.exit(0);
    }
}
