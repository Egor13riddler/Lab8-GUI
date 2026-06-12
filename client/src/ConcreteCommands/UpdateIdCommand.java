package ConcreteCommands;

import ClientManagers.ProxyCollectionManager;
import Managers.CollectionManager;
import ClientManagers.Context;
import MovieCreation.MovieDescriptionProvider;
import OutputtingMessages.OutputProvider;
import Model.Movie;

/** * Command to update an existing movie while maintaining its original ID. */
public class UpdateIdCommand extends AbstractMovieMakerCommand {

    public UpdateIdCommand(){
        super("updateId", "update the value of the collection element whose id is equal to the given one");
    }

    /**
     * Builds a new Movie utilizing the Builder pattern while injecting a pre-existing ID.
     *
     * @param provider The input provider.
     * @param id       The existing ID to persist into the new Movie.
     * @return The updated Movie object.
     */
    protected Movie createMovie(MovieDescriptionProvider provider, Long id){
        return new Movie.Builder()
                .id(id)
                .name(provider.askName())
                .coordinates(provider.askCoordinates())
                .oscars(provider.askOscarsCount())
                .length(provider.askLength())
                .genre(provider.askMovieGenre())
                .rating(provider.askMpaaRating())
                .operator(provider.askPerson())
                .creationDate()
                .build();
    }

    @Override
    public void execute(String[] args, Context context){
        long targetId;
        OutputProvider op = context.getOutputProvider();
        ProxyCollectionManager cm = (ProxyCollectionManager) context.getCollectionManager();

        try {
            targetId = Long.parseLong(args[0]);

            if (!cm.checkId(targetId)) {
                op.println("Error: Movie with ID " + targetId + " does not exist on the server.");
                return;
            }

            if (!cm.checkAccess(targetId)){
                op.println("Error: Movie with ID " + targetId + "does not belong to you.");
            }

            op.println("Enter new details for movie ID " + targetId + ":");
            Movie updatedMovie = createMovie(context.getMovieDescriptionProvider(), targetId);

            cm.update(updatedMovie);

            op.println("Movie with ID " + targetId + " was successfully updated!");

        } catch (NumberFormatException e) {
            op.println("Provide a valid id.");
        } catch (ArrayIndexOutOfBoundsException e) {
            op.println("Provide a required id.");
        } catch (RuntimeException e) {
            op.println(e.getMessage());
        }

    }
}
