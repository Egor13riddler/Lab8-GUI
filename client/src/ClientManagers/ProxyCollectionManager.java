package ClientManagers;

import Managers.CollectionManager;
import Model.Movie;
import network.Request;
import network.Response;
import network.ResponseStatus;

import java.util.ArrayList;
import java.util.List;

public class ProxyCollectionManager implements CollectionManager {

    private final ClientRouter clientRouter;
    private String username;
    private String password;

    public ProxyCollectionManager(ClientRouter clientRouter){
        this.clientRouter = clientRouter;
    }

    public void setCredentials(String username, String password){
        this.username = username;
        this.password = password;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Movie> show() {
        try{
            Request req = new Request("show");
            req.setCredentials(username, password); // can i move this to a dedicated class/method?

            Response response = clientRouter.sendAndReceive(req);

            if (response.getArgument() != null) {
                return (List<Movie>) response.getArgument();
            } else {
                return new ArrayList<>();
            }
        }catch (Exception e){
            System.out.println("Network error");
            return new ArrayList<>();
        }
    }

    @Override
    public int removeGreater(Movie movie) {
        try {
            Request req = new Request("removeGreater", movie);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException("Server error: " + response.getMessage());
            }

            return (int) response.getArgument();

        } catch (Exception e) {
            throw new RuntimeException("Network error during removeGreater: " + e.getMessage());
        }
    }

    @Override
    public int removeLower(Movie movie) {
        try {
            Request req = new Request("removeLower", movie);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException("Server error: " + response.getMessage());
            }

            return (int) response.getArgument();

        } catch (Exception e) {
            throw new RuntimeException("Network error during removeLower: " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Movie> printAscending() {
        try {
            Request req = new Request("printAscending");
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException("Server error: " + response.getMessage());
            }
            return (List<Movie>) response.getArgument();
        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage());
        }
    }

    @Override
    public Movie minByOscarsCount() {
        try {
            Request req = new Request("minByOscarsCount");
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException(response.getMessage());
            }
            return (Movie) response.getArgument();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public String info() {
        try {
            Request req = new Request("info");
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException("Server error: " + response.getMessage());
            }
            return (String) response.getArgument();
        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Movie> filterStartsWithName(String prefix) {
        try{
            Request req = new Request("filterStartsWithName", prefix);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK){
                throw new RuntimeException("Server error: ");
            }
            return (List<Movie>) response.getArgument();
        }catch (Exception e){
            throw new RuntimeException("Network error: " + e.getMessage());
        }
    }

    @Override
    public int clear() {
        try{
            Request req = new Request("clear");
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK){
                throw new RuntimeException("Server error: " + response.getMessage());
            }
            return (int) response.getArgument();

        } catch (Exception e) {
            throw new RuntimeException("Network error during clear: " + e.getMessage());
        }
    }

    @Override
    public boolean addIfMin(Movie movie) {
        try{
            Request req = new Request("addIfMin", movie);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK){
                throw new RuntimeException("Server error: " + response.getMessage());
            }

            return (boolean) response.getArgument();
        }catch (Exception e){
            throw new RuntimeException("Network error during addIfMin: " + e.getMessage());
        }
    }

    @Override
    public void add(Movie movie) {
        try {
            Request req = new Request("add", movie);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);
            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException("Server rejected the movie: " + response.getMessage());
            }
        } catch (Exception e){
            throw new RuntimeException("Network failed while adding Movie: " + e.getMessage());
        }
    }

    @Override
    public boolean removeById(long id) {
        try {
            Request req = new Request("removeById", id);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException(response.getMessage());
            }

            return true;

        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage());
        }
    }

    @Override
    public boolean checkId(long id) {
        try {
            Request req = new Request("check_id", id);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            return response.getStatus() == ResponseStatus.OK;

        } catch (Exception e) {
            throw new RuntimeException("Network error while checking ID: " + e.getMessage());
        }
    }

    public boolean checkAccess(long id) {
        try {
            Request req = new Request("check_access", id);
            req.setCredentials(username, password);
            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK) {
                throw new RuntimeException(response.getMessage());
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Network error: " + e.getMessage());
        }
    }

    @Override
    public boolean update(Movie updatedMovie) {
        try {
            Request req = new Request("update", updatedMovie);
            req.setCredentials(username, password);

            Response response = clientRouter.sendAndReceive(req);

            if (response.getStatus() != ResponseStatus.OK){
                throw new RuntimeException("Server rejected updating: " + response.getMessage());
            }
            return true;

        } catch (Exception e) {
            throw new RuntimeException("Network error during update: " + e.getMessage());
        }
    }
}
