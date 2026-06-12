package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import Model.Movie;
import OutputtingMessages.OutputProvider;

/** Command to print the movie with the fewest Oscars. */
public class MinByOscarsCountCommand extends AbstractCommand{

    public MinByOscarsCountCommand(){
        super("minByOscarsCount", "display any object from the collection whose oscarsCount value is minimal");
    }

    @Override
    public void execute(String [] args, Context context){

        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        try{
            Movie minMovie = cm.minByOscarsCount();
            op.println("Movie with the minimum number of Oscars:" + "\n");
            op.println(minMovie.toString());
        }catch (RuntimeException re){
            op.println(re.getMessage());
        }
    }

}
