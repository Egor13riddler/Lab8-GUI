package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import OutputtingMessages.OutputProvider;

/** Command to display system metadata about the current collection. */
public class InfoCommand extends AbstractCommand{

    public InfoCommand(){
        super("info", "print information about the collection to standard output");
    }

    @Override
    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        try{
            op.println(cm.info());
        }catch (RuntimeException re){
            op.println(re.getMessage());
        }



    }

}
