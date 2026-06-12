package GUIModules;

import ClientManagers.ClientRouter;
import Model.*;
import network.Request;
import network.Response;
import network.ResponseStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.*;

public class DialogWindowManager {

    public static void showMovieDialog(Stage parentStage, String username, String password,
                                       ClientRouter clientRouter, Movie movieToEdit,
                                       Locale currentLocale, String commandName) {

        ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", currentLocale);
        Stage dialog = new Stage();
        dialog.initOwner(parentStage);
        dialog.initModality(Modality.APPLICATION_MODAL);

        boolean isUpdate = commandName.equals("update");
        if (isUpdate) dialog.setTitle(bundle.getString("dialog.updateTitle"));
        else if (commandName.equals("add")) dialog.setTitle(bundle.getString("dialog.addTitle"));
        else dialog.setTitle(bundle.containsKey("cmd." + commandName) ? bundle.getString("cmd." + commandName) : commandName);

        TextField nameField = new TextField();
        TextField xField = new TextField();
        TextField yField = new TextField();
        TextField oscarsField = new TextField();
        TextField lengthField = new TextField();
        ComboBox<MovieGenre> genreBox = new ComboBox<>();
        genreBox.getItems().addAll(null, MovieGenre.ACTION, MovieGenre.DRAMA, MovieGenre.HORROR, MovieGenre.COMEDY, MovieGenre.TRAGEDY);
        ComboBox<MpaaRating> ratingBox = new ComboBox<>(FXCollections.observableArrayList(MpaaRating.values()));
        TextField opNameField = new TextField();
        TextField opPassportField = new TextField();
        ComboBox<EyeColor> eyeColorBox = new ComboBox<>();
        eyeColorBox.getItems().addAll(null, EyeColor.GREEN, EyeColor.BROWN, EyeColor.YELLOW, EyeColor.ORANGE);
        ComboBox<HairColor> hairColorBox = new ComboBox<>();
        hairColorBox.getItems().addAll(null, HairColor.WHITE, HairColor.RED, HairColor.YELLOW);

        if (isUpdate && movieToEdit != null) {
            nameField.setText(movieToEdit.getName());
            xField.setText(String.valueOf(movieToEdit.getCoordinates().getX()));
            yField.setText(String.valueOf(movieToEdit.getCoordinates().getY()));
            oscarsField.setText(String.valueOf(movieToEdit.getOscarsCount()));
            lengthField.setText(String.valueOf(movieToEdit.getLength()));
            genreBox.setValue((MovieGenre) movieToEdit.getGenre());
            ratingBox.setValue((MpaaRating) movieToEdit.getRating());
            Person oldOp = movieToEdit.getOperator();
            opNameField.setText(oldOp.getName());
            opPassportField.setText(oldOp.getPassportId() == null ? "" : oldOp.getPassportId());
            eyeColorBox.setValue(oldOp.getEyeColor());
            hairColorBox.setValue(oldOp.getHairColor());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        grid.add(new Label(bundle.getString("dialog.name")), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label(bundle.getString("dialog.x")), 0, 1); grid.add(xField, 1, 1);
        grid.add(new Label(bundle.getString("dialog.y")), 0, 2); grid.add(yField, 1, 2);
        grid.add(new Label(bundle.getString("dialog.oscars")), 0, 3); grid.add(oscarsField, 1, 3);
        grid.add(new Label(bundle.getString("dialog.length")), 0, 4); grid.add(lengthField, 1, 4);
        grid.add(new Label(bundle.getString("dialog.genre")), 0, 5); grid.add(genreBox, 1, 5);
        grid.add(new Label(bundle.getString("dialog.rating")), 0, 6); grid.add(ratingBox, 1, 6);
        grid.add(new Label(bundle.getString("dialog.operatorHeader")), 0, 7, 2, 1);
        grid.add(new Label(bundle.getString("dialog.opName")), 0, 8); grid.add(opNameField, 1, 8);
        grid.add(new Label(bundle.getString("dialog.opPassport")), 0, 9); grid.add(opPassportField, 1, 9);
        grid.add(new Label(bundle.getString("dialog.eyeColor")), 0, 10); grid.add(eyeColorBox, 1, 10);
        grid.add(new Label(bundle.getString("dialog.hairColor")), 0, 11); grid.add(hairColorBox, 1, 11);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);
        grid.add(errorLabel, 0, 12, 2, 1);

        Button saveButton = new Button(bundle.getString("dialog.saveButton"));
        grid.add(saveButton, 1, 13);

        saveButton.setOnAction(e -> {
            clearStyles(nameField, xField, yField, oscarsField, lengthField, opNameField, ratingBox);
            List<String> errors = new ArrayList<>();

            Movie readyMovie = validateAndBuildMovie(
                    nameField, xField, yField, oscarsField, lengthField, genreBox, ratingBox,
                    opNameField, opPassportField, eyeColorBox, hairColorBox,
                    isUpdate ? movieToEdit : null, bundle, errors
            );

            if (!errors.isEmpty()) {
                errorLabel.setText(String.join("\n", errors));
                return;
            }

            submitMovieCommand(commandName, readyMovie, username, password, clientRouter, dialog, errorLabel, bundle);
        });


        VBox rootPane = new VBox();

        boolean isComparison = commandName.equals("removeGreater") ||
                commandName.equals("removeLower") ||
                commandName.equals("addIfMin");

        if (isComparison) {
            String infoMsg = bundle.containsKey("msg.compareInfo")
                    ? bundle.getString("msg.compareInfo")
                    : "Внимание: Сравнение фильмов (больше/меньше) производится по количеству Оскаров!";

            Label warningLabel = new Label(infoMsg);
                warningLabel.setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404; -fx-padding: 10px; -fx-font-weight: bold;");
            warningLabel.setMaxWidth(Double.MAX_VALUE);
            warningLabel.setWrapText(true);

            rootPane.getChildren().add(warningLabel);

            oscarsField.setStyle("-fx-border-color: #ffaa00; -fx-border-width: 2px; -fx-background-color: #fffcf2;");
        }

        rootPane.getChildren().add(grid);

        dialog.setScene(new Scene(rootPane, 420, 600));
        dialog.showAndWait();
    }

    private static Movie validateAndBuildMovie(
            TextField nameField, TextField xField, TextField yField, TextField oscarsField, TextField lengthField,
            ComboBox<MovieGenre> genreBox, ComboBox<MpaaRating> ratingBox, TextField opNameField, TextField opPassportField,
            ComboBox<EyeColor> eyeColorBox, ComboBox<HairColor> hairColorBox,
            Movie movieToEdit, ResourceBundle bundle, List<String> errors) {

        String name = nameField.getText().trim();
        if (name.isEmpty()) { errors.add(bundle.getString("val.nameEmpty")); nameField.setStyle("-fx-border-color: red;"); }

        int x = 0;
        try { x = Integer.parseInt(xField.getText().trim()); }
        catch (Exception ex) { errors.add(bundle.getString("val.xInt")); xField.setStyle("-fx-border-color: red;"); }

        float y = 0f;
        try { y = Float.parseFloat(yField.getText().trim().replace(",", ".")); }
        catch (Exception ex) { errors.add(bundle.getString("val.yFloat")); yField.setStyle("-fx-border-color: red;"); }

        int oscars = 0;
        try { oscars = Integer.parseInt(oscarsField.getText().trim()); if (oscars <= 0) throw new Exception(); }
        catch (Exception ex) { errors.add(bundle.getString("val.oscarsPositive")); oscarsField.setStyle("-fx-border-color: red;"); }

        int length = 0;
        try { length = Integer.parseInt(lengthField.getText().trim()); if (length <= 0) throw new Exception(); }
        catch (Exception ex) { errors.add(bundle.getString("val.lengthPositive")); lengthField.setStyle("-fx-border-color: red;"); }

        if (ratingBox.getValue() == null) { errors.add(bundle.getString("val.ratingEmpty")); ratingBox.setStyle("-fx-border-color: red;"); }

        String opName = opNameField.getText().trim();
        if (opName.isEmpty()) { errors.add(bundle.getString("val.operatorEmpty")); opNameField.setStyle("-fx-border-color: red;"); }

        if (!errors.isEmpty()) return null;

        String passIdStr = opPassportField.getText().trim();
        Person operator = new Person(opName, passIdStr.isEmpty() ? null : passIdStr, eyeColorBox.getValue(), hairColorBox.getValue());
        Movie.Builder builder = new Movie.Builder()
                .name(name).coordinates(new Coordinates(x, y)).oscars(oscars).length(length)
                .genre(genreBox.getValue()).rating(ratingBox.getValue()).operator(operator);

        if (movieToEdit != null) {
            builder.id(movieToEdit.getId());
            builder.creationDate(movieToEdit.getCreationDate());
        }

        return builder.build();
    }

    private static void submitMovieCommand(String commandName, Movie readyMovie, String username, String password,
                                           ClientRouter clientRouter, Stage dialog, Label errorLabel, ResourceBundle bundle) {
        try {
            Request request = new Request(commandName, readyMovie);
            request.setCredentials(username, password);
            Response response = clientRouter.sendAndReceive(request);

            if (response.getStatus() == ResponseStatus.OK) {
                if (!commandName.equals("add") && !commandName.equals("update")) {
                    Platform.runLater(() -> new Alert(Alert.AlertType.INFORMATION, response.getMessage()).showAndWait());
                }
                Platform.runLater(dialog::close);
            } else {
                Platform.runLater(() -> errorLabel.setText(response.getMessage()));
            }
        } catch (Exception ex) {
            Platform.runLater(() -> errorLabel.setText(bundle.getString("error.network")));
        }
    }

    private static void clearStyles(Control... controls) {
        for (Control control : controls) {
            control.setStyle("");
        }
    }

    public static void showHelpDialog(Stage parentStage, Locale currentLocale) {
        ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", currentLocale);
        Stage dialog = new Stage();
        dialog.initOwner(parentStage);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle(bundle.containsKey("cmd.help") ? bundle.getString("cmd.help") : "Справка");

        TableView<Map.Entry<String, String>> table = new TableView<>();
        TableColumn<Map.Entry<String, String>, String> cmdCol = new TableColumn<>(bundle.getString("help.command"));
        cmdCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getKey()));
        cmdCol.setStyle("-fx-font-weight: bold;");

        TableColumn<Map.Entry<String, String>, String> descCol = new TableColumn<>(bundle.getString("help.description"));
        descCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getValue()));

        table.getColumns().addAll(cmdCol, descCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Map<String, String> commands = new LinkedHashMap<>();
        commands.put("help", bundle.getString("help.desc.help"));
        commands.put("info", bundle.containsKey("cmd.info") ? bundle.getString("cmd.info") : "Info");
        commands.put("show", bundle.getString("help.desc.show"));
        commands.put("add", bundle.getString("help.desc.add"));
        commands.put("update", bundle.containsKey("cmd.update") ? bundle.getString("cmd.update") : "Update");
        commands.put("remove_by_id", bundle.containsKey("cmd.remove") ? bundle.getString("cmd.remove") : "Remove");
        commands.put("clear", bundle.containsKey("cmd.clear") ? bundle.getString("cmd.clear") : "Clear");
        commands.put("execute_script", bundle.getString("help.desc.execute"));
        commands.put("add_if_min", bundle.containsKey("cmd.addIfMin") ? bundle.getString("cmd.addIfMin") : "Add If Min");
        commands.put("remove_greater", bundle.containsKey("cmd.removeGreater") ? bundle.getString("cmd.removeGreater") : "Remove Greater");
        commands.put("remove_lower", bundle.containsKey("cmd.removeLower") ? bundle.getString("cmd.removeLower") : "Remove Lower");
        commands.put("min_by_oscars_count", bundle.containsKey("cmd.minByOscars") ? bundle.getString("cmd.minByOscars") : "Min Oscars");
        commands.put("print_ascending", bundle.containsKey("cmd.printAscending") ? bundle.getString("cmd.printAscending") : "Ascending");

        table.setItems(FXCollections.observableArrayList(commands.entrySet()));
        VBox vbox = new VBox(table);
        vbox.setPadding(new Insets(10));
        javafx.scene.layout.VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
        dialog.setScene(new Scene(vbox, 600, 400));
        dialog.show();
    }
}