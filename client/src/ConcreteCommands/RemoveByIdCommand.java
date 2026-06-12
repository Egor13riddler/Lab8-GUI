package ConcreteCommands;

import Managers.CollectionManager;
import ClientManagers.Context;
import OutputtingMessages.OutputProvider;

/** Command to remove a movie from the collection based on its unique ID. */
public class RemoveByIdCommand extends AbstractCommand {

    public RemoveByIdCommand(){
        super("removeById", "remove an element from a collection by its id");
    }

    @Override
    public void execute(String[] args, Context context) {
        long id;
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        try {
            id = Long.parseLong(args[0]);

            cm.removeById(id);

            op.println("Movie with id: " + id + " was successfully removed.");

        } catch (NumberFormatException e) {
            op.println("Provide a correct id (must be a number).");
        } catch (ArrayIndexOutOfBoundsException e) {
            op.println("Provide a required id.");
        } catch (RuntimeException e) {
            op.println(e.getMessage());
        }

    }

}
