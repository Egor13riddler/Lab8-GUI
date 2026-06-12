package GUIModules;

import Model.Movie;
import javafx.animation.ScaleTransition;
import javafx.collections.ObservableList;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class MapVisualizer {

    private static final double OFFSET = 2000.0;
    private static final double MIN_PANE_SIZE = 4000.0;
    private static final double BOUNDS_PADDING = 500.0;
    private static final double MIN_RADIUS = 10.0;
    private static final double MAX_RADIUS = 50.0;

    private final Map<String, Color> userColors = new HashMap<>();

    public Color getColorForUser(String owner) {
        return userColors.computeIfAbsent(owner, this::generateColor);
    }

    private Color generateColor(String owner) {
        int hash = owner.hashCode();
        double r = 0.5 + Math.abs((hash & 0xFF0000) >> 16) / 510.0;
        double g = 0.5 + Math.abs((hash & 0x00FF00) >> 8) / 510.0;
        double b = 0.5 + Math.abs(hash & 0x0000FF) / 510.0;
        return Color.color(r, g, b);
    }

    public void drawMovies(Pane pane, ObservableList<Movie> movies, String currentUser, ResourceBundle bundle) {
        pane.getChildren().clear();

        double maxX = MIN_PANE_SIZE;
        double maxY = MIN_PANE_SIZE;

        for (Movie movie : movies) {
            double x = movie.getCoordinates().getX() + OFFSET;
            double y = movie.getCoordinates().getY() + OFFSET;

            maxX = Math.max(maxX, x + BOUNDS_PADDING);
            maxY = Math.max(maxY, y + BOUNDS_PADDING);

            pane.getChildren().add(createMovieNode(movie, x, y, bundle));
        }

        pane.setPrefSize(maxX, maxY);
    }

    private Circle createMovieNode(Movie movie, double x, double y, ResourceBundle bundle) {
        double radius = Math.min(MAX_RADIUS, Math.max(MIN_RADIUS, movie.getOscarsCount() * 5));

        Circle circle = new Circle(x, y, radius);
        circle.setUserData(movie);
        circle.setFill(getColorForUser(movie.getOwner()));
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(2);

        applyAnimation(circle);
        attachTooltip(circle, movie, bundle);

        return circle;
    }

    private void applyAnimation(Circle circle) {
        ScaleTransition scale = new ScaleTransition(Duration.seconds(1), circle);
        scale.setFromX(0); scale.setFromY(0);
        scale.setToX(1); scale.setToY(1);
        scale.play();
    }

    private void attachTooltip(Circle circle, Movie movie, ResourceBundle bundle) {
        String text = String.format("%s %s\n%s %s",
                bundle.getString("map.movie"), movie.getName(),
                bundle.getString("map.owner"), movie.getOwner());
        Tooltip tooltip = new Tooltip(text);
        Tooltip.install(circle, tooltip);
    }
}