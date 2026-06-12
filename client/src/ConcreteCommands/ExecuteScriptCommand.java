package ConcreteCommands;

import ClientManagers.Context;
import MovieCreation.MovieDescriptionProvider;
import MovieCreation.ScriptMovieDescription;
import MovieValidation.ValidationException;
import OutputtingMessages.DampenOutput;
import OutputtingMessages.OutputProvider;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

/** * Command to execute a series of instructions from a text script.
 * Features built-in protection against infinite recursion loops.
 */
public class ExecuteScriptCommand extends AbstractCommand {

    public ExecuteScriptCommand(){
        super("executeScript", "read through a file and execute script");
    }

    private static final Set<String> activeScripts = new HashSet<>();

    @Override
    public void execute(String[] args, Context context){

        if (args.length != 1) {
            System.out.println("Provide a single file to execute.");
            return;
        }

        MovieDescriptionProvider initialMovieProvider = context.getMovieDescriptionProvider();
        OutputProvider initialOutputProvider = context.getOutputProvider();

        File scriptFile = new File(args[0]);

        String absolutePath = scriptFile.getAbsolutePath();

        if (activeScripts.contains(absolutePath)) {
            initialOutputProvider.printErr("CRITICAL ERROR: Infinite recursion detected! The script '" +
                    scriptFile.getName() + "' is already running. Stopping execution.");
            return;
        }

        activeScripts.add(absolutePath);
        //initialOutputProvider.println("Executing script: " + scriptFile.getName() + "...");

        int mistakeCounter = 0;

        try (Scanner sc = new Scanner(scriptFile)) {

            context.setOutputProvider(new DampenOutput());
            context.setMovieDescriptionProvider(new ScriptMovieDescription(sc));

            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] lineSections = line.split("\\s+");
                String commandName = lineSections[0];
                String[] arguments = Arrays.copyOfRange(lineSections, 1, lineSections.length);

                try {
                    Map<String, Command> commandMap = context.getCommandManager().getCommandMap();
                    if (!commandMap.containsKey(commandName)) throw new IllegalArgumentException();
                    context.getCommandManager().executeCommand(commandName, arguments, context);
                } catch (ValidationException | IllegalArgumentException iae) {
                    mistakeCounter++;
                } catch (NoSuchElementException e) {
                initialOutputProvider.println("CRITICAL: Script ran out of lines while trying to execute '" + commandName + "'. Check your script formatting!");
                mistakeCounter++;
                break;
            }
            }
            initialOutputProvider.println("Script finished with " + mistakeCounter + " total mistakes.");

        } catch (FileNotFoundException e) {
            initialOutputProvider.println("Script wasn't executed.");
        } finally {
            context.setMovieDescriptionProvider(initialMovieProvider);
            context.setOutputProvider(initialOutputProvider);
            activeScripts.remove(absolutePath);
        }
    }

}
