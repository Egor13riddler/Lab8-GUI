package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import Model.Movie;
import OutputtingMessages.OutputProvider;

import java.util.List;

/** Command to filter and display movies matching a specific name prefix. */
public class FilterStartsWithNameCommand extends AbstractCommand{

    public FilterStartsWithNameCommand(){
        super("filterStartsWithName", "display elements whose name value begins with the specified substring");
    }

    @Override
    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length==0) {
            op.println("Provide a name to execute this command.");
            return;
        }

        String commandName = String.join(" ", args);

        try{
            List<Movie> movies = cm.filterStartsWithName(commandName);

            if (movies.isEmpty()) op.println("No movies start with this prefix.");
            else {
                for (Movie movie: movies) op.println(movie.toString());
            }
        } catch (RuntimeException re) {
            op.println(re.getMessage());
        }

    }
}
