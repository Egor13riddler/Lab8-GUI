package Managers;

import Model.Movie;

import java.util.List;

public interface CollectionManager {

    List<Movie> show();

    int removeGreater(Movie movie);

    int removeLower(Movie movie);

    List<Movie> printAscending();

    Movie minByOscarsCount();

    String info();

    List<Movie> filterStartsWithName(String commandName);

    int clear();

    boolean addIfMin(Movie movie);

    void add(Movie movie);

    boolean removeById(long id);

    boolean checkId(long id);

    boolean update(Movie updatedMovie);
}
