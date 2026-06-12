package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import OutputtingMessages.OutputProvider;
import Model.Movie;

/** Command to remove all movies logically greater than a generated comparison movie. */
public class RemoveGreaterCommand extends AbstractMovieMakerCommand{

    public RemoveGreaterCommand(){
        super("removeGreater", "remove all elements from a collection that are bigger than provided element");
    }

    @Override
    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        Movie movie = createMovie(context.getMovieDescriptionProvider());

        try{
            op.println(cm.removeGreater(movie) + " elements have been removed.");
        }catch (RuntimeException re){
            op.println(re.getMessage());
        }


    }
}
