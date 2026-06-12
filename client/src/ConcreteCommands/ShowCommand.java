package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import Model.Movie;
import OutputtingMessages.OutputProvider;

import java.util.List;

/** ConcreteCommands.Command to print all elements currently in the collection. */
public class ShowCommand extends AbstractCommand{

    public ShowCommand(){
        super("show", "print all elements of a collection to standard output in string form");
    }

    @Override
    public void execute(String[] args, Context context) {
        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

//        if(cm.isEmptyCollection()) {
//            op.println("The collection is empty.");
//            return;
//        }

        List<Movie> movies = cm.show();
        if (movies.isEmpty()) op.println("Collection is empty.");
        else {for (Movie movie: movies){
            op.println(movie.toString());
        }}
    }
}
