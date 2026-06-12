package ConcreteCommands;

import ClientManagers.Context;

/**
 * Represents an executable action within the application.
 * Follows the Command design pattern.
 */
public interface Command {

    /** @return The standard string name of the command. */
    String getName();

    /** @return A brief description of what the command does. */
    String getDescription();

    /**
     * Executes the specific logic of the command.
     *
     * @param args    Any arguments provided with the command.
     * @param context The application context holding state and managers.
     */
    void execute(String[] args, Context context);

}
