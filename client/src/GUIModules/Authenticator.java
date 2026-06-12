package GUIModules;

import ClientManagers.ClientRouter;
import ClientManagers.ProxyCollectionManager;
import Model.Movie;
import network.Request;
import network.Response;
import network.ResponseStatus;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.event.EventHandler;
import javafx.event.ActionEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class Authenticator {

    public interface AuthSuccessListener {
        void onSuccess(String username, String password, Locale locale, List<Movie> movies);
    }

    public static void show(Stage primaryStage, ClientRouter clientRouter, ProxyCollectionManager pcm, AuthSuccessListener onSuccessListener) {
        ComboBox<Locale> languageBox = createLanguageBox(new Locale("ru", "RU"));
        Label titleLabel = new Label();

        TextField usernameField = new TextField();
        usernameField.setMaxWidth(200);

        PasswordField passwordField = new PasswordField();
        TextField visiblePasswordField = new TextField();

        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        passwordField.setStyle("-fx-padding: 4 30 4 7;");
        visiblePasswordField.setStyle("-fx-padding: 4 30 4 7;");

        ToggleButton eyeButton = new ToggleButton("\uD83D\uDC41");
        eyeButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-text-fill: #666666;");
        eyeButton.setFocusTraversable(false);

        eyeButton.setOnAction(e -> {
            boolean showPassword = eyeButton.isSelected();
            visiblePasswordField.setVisible(showPassword);
            visiblePasswordField.setManaged(showPassword);
            passwordField.setVisible(!showPassword);
            passwordField.setManaged(!showPassword);

            eyeButton.setStyle(showPassword
                    ? "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-text-fill: #000000;"
                    : "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-text-fill: #666666;");
        });

        StackPane passwordStack = new StackPane(passwordField, visiblePasswordField, eyeButton);
        passwordStack.setMaxWidth(200);

        StackPane.setAlignment(eyeButton, Pos.CENTER_RIGHT);

        Button loginButton = new Button();
        Button registerButton = new Button();

        loginButton.setDefaultButton(true);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Runnable updateTexts = () -> {
            ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue());
            primaryStage.setTitle(bundle.getString("app.title"));
            titleLabel.setText(bundle.getString("auth.language"));
            loginButton.setText(bundle.getString("auth.loginButton"));
            registerButton.setText(bundle.getString("auth.registerButton"));
            usernameField.setPromptText(bundle.getString("auth.username"));
            passwordField.setPromptText(bundle.getString("auth.password"));
            visiblePasswordField.setPromptText(bundle.getString("auth.password"));
        };

        languageBox.valueProperty().addListener((obs, old, newVal) -> updateTexts.run());
        updateTexts.run();

        EventHandler<ActionEvent> authHandler = event -> {
            String user = usernameField.getText().trim();
            String pass = passwordField.getText().trim();

            String command = (event.getSource() == loginButton) ? "login" : "register";
            ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue());

            if (user.isEmpty() || pass.isEmpty()) {
                errorLabel.setText(bundle.getString("error.authEmpty"));
                return;
            }

            try {
                List<Movie> loadedMovies = authenticateAndFetch(command, user, pass, clientRouter);
                pcm.setCredentials(user, pass);
                onSuccessListener.onSuccess(user, pass, languageBox.getValue(), loadedMovies);
            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
            } catch (Exception ex) {
                errorLabel.setText(bundle.getString("error.network"));
            }
        };

        loginButton.setOnAction(authHandler);
        registerButton.setOnAction(authHandler);

        VBox root = new VBox(15, titleLabel, languageBox, usernameField, passwordStack, loginButton, registerButton, errorLabel);
        root.setAlignment(Pos.CENTER);
        primaryStage.setScene(new Scene(root, 400, 300));
        primaryStage.show();
    }

    private static List<Movie> authenticateAndFetch(String command, String user, String pass, ClientRouter clientRouter) throws Exception {
        Request authRequest = new Request(command, null);
        authRequest.setCredentials(user, pass);
        Response response = clientRouter.sendAndReceive(authRequest);

        if (response.getStatus() != ResponseStatus.OK) {
            throw new IllegalArgumentException(response.getMessage());
        }

        Request showRequest = new Request("show", null);
        showRequest.setCredentials(user, pass);
        Response showResponse = clientRouter.sendAndReceive(showRequest);

        if (showResponse.getStatus() == ResponseStatus.OK) {
            return (List<Movie>) showResponse.getArgument();
        }

        return new ArrayList<>();
    }

    public static ComboBox<Locale> createLanguageBox(Locale defaultLocale) {
        ComboBox<Locale> languageBox = new ComboBox<>();
        languageBox.getItems().addAll(
                new Locale("ru", "RU"), new Locale("sr", "RS"),
                new Locale("ca", "ES"), new Locale("es", "HN")
        );
        languageBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Locale locale) {
                return switch (locale.getLanguage()) {
                    case "ru" -> "Русский";
                    case "sr" -> "Српски";
                    case "ca" -> "Català";
                    case "es" -> "Español (HN)";
                    default -> locale.toString();
                };
            }
            @Override
            public Locale fromString(String string) {
                return null;
            }
        });
        languageBox.setValue(defaultLocale);
        return languageBox;
    }
}