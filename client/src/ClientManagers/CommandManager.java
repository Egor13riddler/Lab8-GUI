package ClientManagers;

import ConcreteCommands.Command;

import java.util.HashMap;
import java.util.Map;

/**
 * Acts as the Invoker in the ConcreteCommands.Command Pattern.
 * Stores a registry of available commands and handles their execution based on user input.
 */
public class CommandManager {

    private final Map<String, Command> commands = new HashMap<>();

    /**
     * Retrieves and executes a command by its name.
     *
     * @param name    The name of the command to execute.
     * @param args    The arguments passed alongside the command.
     * @param context The application context.
     * @throws IllegalArgumentException If the command name does not exist in the registry.
     */
    public void executeCommand (String name, String[] args, Context context) {
        Command c = commands.get(name);
        if (c == null) throw new IllegalArgumentException("Command not found. Type 'help'.");
        c.execute(args, context);
    }

    /**
     * Registers a new command into the manager's registry.
     * @param command The command to be registered
     */
    public void registerCommand(Command command) {
        commands.put(command.getName(), command);
    }

    /** @return The complete map of registered commands. */
    public Map<String,Command> getCommandMap(){
        return commands;
    }
}
