package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import Model.Movie;
import OutputtingMessages.OutputProvider;

import java.util.List;

/** Command to display all elements sorted by natural ascending order. */
public class PrintAscendingCommand extends AbstractCommand{

    public PrintAscendingCommand(){
        super("printAscending", "display collection elements in ascending order");
    }

    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length != 0){
            op.println("This command doesn't take arguments.");
            return;
        }

        try{
            List<Movie> movies = cm.printAscending();
            if (movies.isEmpty()) {
                op.println("The collection is empty.");
            } else {
                for (Movie movie: movies) op.println(movie.toString());
            }
        }catch (RuntimeException re) {
            op.println(re.getMessage());
        }
    }

}
