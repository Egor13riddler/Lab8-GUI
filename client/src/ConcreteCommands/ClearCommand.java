package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import OutputtingMessages.OutputProvider;

/** Command to completely clear the collection. */
public class ClearCommand extends AbstractCommand{

    public ClearCommand(){
        super("clear", "clear collection");
    }

    @Override
    public void execute(String[] args,  Context context) {
        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        try{
            op.println("Movie collection cleared. Removed " + cm.clear() + " of your movies.");
        }catch (RuntimeException re){
            op.println(re.getMessage());
        }

    }
}
