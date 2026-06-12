package GUIModules;

import ClientManagers.ClientRouter;
import ClientManagers.CommandManager;
import ClientManagers.Context;
import ClientManagers.ProxyCollectionManager;
import Model.*;
import javafx.animation.Timeline;
import javafx.stage.FileChooser;
import network.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.*;
import java.util.stream.Collectors;

public class GUIMain extends Application {

    private SocketChannel sc;
    private ClientRouter clientRouter;
    private ProxyCollectionManager pcm;
    private CommandManager commandManager;
    private Context context;
    public final StringBuilder scriptOutputBuffer = new StringBuilder();
    private final MapVisualizer mapVisualizer = new MapVisualizer();

    @Override
    public void init() throws Exception {
        sc = connectToServer();
        if (sc != null) {
            clientRouter = new ClientRouter(sc);
            pcm = new ProxyCollectionManager(clientRouter);
            commandManager = new CommandManager();

            registerAllCommands(commandManager);

            OutputtingMessages.OutputProvider guiOutputProvider = new OutputtingMessages.OutputProvider() {
                @Override public void print(String s) { scriptOutputBuffer.append(s); }
                @Override public void println(String s) { scriptOutputBuffer.append(s).append("\n"); }
                @Override public void printErr(String s) { scriptOutputBuffer.append("ERROR: ").append(s).append("\n"); }
            };

            context = new Context(pcm, new MovieCreation.ConsoleMovieDescription(), guiOutputProvider, commandManager);
        }
    }

    private void registerAllCommands(CommandManager cm) {
        cm.registerCommand(new ConcreteCommands.AddCommand());
        cm.registerCommand(new ConcreteCommands.ShowCommand());
        cm.registerCommand(new ConcreteCommands.ClearCommand());
        cm.registerCommand(new ConcreteCommands.MinByOscarsCountCommand());
        cm.registerCommand(new ConcreteCommands.ExecuteScriptCommand());
        cm.registerCommand(new ConcreteCommands.RemoveByIdCommand());
        cm.registerCommand(new ConcreteCommands.InfoCommand());
        cm.registerCommand(new ConcreteCommands.PrintAscendingCommand());
        cm.registerCommand(new ConcreteCommands.FilterStartsWithNameCommand());
        cm.registerCommand(new ConcreteCommands.RemoveGreaterCommand());
        cm.registerCommand(new ConcreteCommands.RemoveLowerCommand());
        cm.registerCommand(new ConcreteCommands.HelpCommand());
        cm.registerCommand(new ConcreteCommands.SaveCommand());
        cm.registerCommand(new ConcreteCommands.AddIfMinCommand());
        cm.registerCommand(new ConcreteCommands.UpdateIdCommand());
        cm.registerCommand(new ConcreteCommands.ExitCommand());
    }

    @Override
    public void start(Stage primaryStage) {
        if (sc == null) {
            primaryStage.setScene(new Scene(new StackPane(new Label("Critical Error: Cannot connect to server.")), 400, 300));
            primaryStage.show();
            return;
        }

        Authenticator.show(primaryStage, clientRouter, pcm, (username, password, locale, loadedMovies) -> {
            showMainDashboard(primaryStage, username, password, locale, loadedMovies);
        });
    }

    private void showMainDashboard(Stage primaryStage, String username, String password, Locale startingLocale, List<Movie> serverMovies) {
        ObservableList<Movie> allMovies = FXCollections.observableArrayList(serverMovies);
        Timeline pollingTimeline = new Timeline();
        final long[] localLastUpdate = {0L};

        ComboBox<Locale> languageBox = Authenticator.createLanguageBox(startingLocale);
        Label userLabel = new Label();
        Button logoutButton = new Button();
        HBox header = new HBox(15, userLabel, languageBox, logoutButton);
        header.setAlignment(Pos.CENTER_RIGHT);

        TextField filterField = new TextField();
        ComboBox<String> filterModeBox = createFilterModeBox();
        Button addButton = new Button();
        Label activeUsersLabel = createActiveUsersLabel();

        MenuButton actionsMenu = new MenuButton("Действия");
        MenuItem infoItem = new MenuItem("Информация (Info)"); MenuItem minItem = new MenuItem("Минимум Оскаров");
        MenuItem printAscItem = new MenuItem("Сортировка по возрастанию"); MenuItem clearItem = new MenuItem("Очистить мои фильмы (Clear)");
        MenuItem addIfMinItem = new MenuItem("Добавить, если минимальный"); MenuItem removeGreaterItem = new MenuItem("Удалить бóльшие");
        MenuItem removeLowerItem = new MenuItem("Удалить меньшие"); MenuItem executeItem = new MenuItem("Исполнить скрипт (Execute)");
        MenuItem helpItem = new MenuItem("Справка (Help)");
        actionsMenu.getItems().addAll(infoItem, minItem, printAscItem, clearItem, new SeparatorMenuItem(), addIfMinItem, removeGreaterItem, removeLowerItem, new SeparatorMenuItem(), executeItem, helpItem);

        ContextMenu contextMenu = new ContextMenu();
        MenuItem viewItem = new MenuItem("Просмотр"); MenuItem updateItem = new MenuItem("Изменить"); MenuItem removeItem = new MenuItem("Удалить");
        contextMenu.getItems().addAll(viewItem, updateItem, removeItem);

        TableView<Movie> table = buildTable(allMovies);
        Pane visualizationPane = new Pane();
        visualizationPane.setStyle("-fx-background-color: #2b2b2b;");
        ScrollPane mapScroll = new ScrollPane(visualizationPane);
        mapScroll.setPannable(true); mapScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); mapScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mapVisualizer.drawMovies(visualizationPane, allMovies, username, ResourceBundle.getBundle("bundles.GuiLabels", startingLocale));

        setupMapInteractions(visualizationPane, mapScroll, table, contextMenu);
        setupFiltering(filterField, filterModeBox, table, allMovies, languageBox);
        setupSmartPolling(pollingTimeline, username, password, allMovies, table, visualizationPane, activeUsersLabel, languageBox, localLastUpdate);
        setupScriptExecution(primaryStage, executeItem, languageBox, pollingTimeline);

        logoutButton.setOnAction(e -> { pollingTimeline.stop(); start(primaryStage); });
        addButton.setOnAction(e -> DialogWindowManager.showMovieDialog(primaryStage, username, password, clientRouter, null, languageBox.getValue(), "add"));
        addIfMinItem.setOnAction(e -> DialogWindowManager.showMovieDialog(primaryStage, username, password, clientRouter, null, languageBox.getValue(), "addIfMin"));
        removeGreaterItem.setOnAction(e -> DialogWindowManager.showMovieDialog(primaryStage, username, password, clientRouter, null, languageBox.getValue(), "removeGreater"));
        removeLowerItem.setOnAction(e -> DialogWindowManager.showMovieDialog(primaryStage, username, password, clientRouter, null, languageBox.getValue(), "removeLower"));
        helpItem.setOnAction(e -> DialogWindowManager.showHelpDialog(primaryStage, languageBox.getValue()));

        bindActionListeners(username, password, table, languageBox, primaryStage, visualizationPane, infoItem, minItem, printAscItem, clearItem, viewItem, updateItem, removeItem, contextMenu);

        filterModeBox.prefHeightProperty().bind(filterField.heightProperty());
        HBox searchGroup = new HBox(0, filterField, filterModeBox);
        searchGroup.setAlignment(Pos.CENTER_LEFT);
        HBox tableControls = new HBox(10, searchGroup, addButton, actionsMenu);

        VBox tableContainer = new VBox(10, tableControls, table, activeUsersLabel);
        VBox.setVgrow(table, Priority.ALWAYS);

        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(tableContainer, mapScroll);
        splitPane.setDividerPositions(0.4);

        setupLocalizationUpdater(languageBox, primaryStage, userLabel, logoutButton, filterField, filterModeBox, actionsMenu, infoItem, minItem, printAscItem, clearItem, updateItem, viewItem, removeItem, addButton, executeItem, helpItem, addIfMinItem, removeGreaterItem, removeLowerItem, table, username);

        VBox root = new VBox(15, header, splitPane);
        root.setPrefSize(1000, 700);
        primaryStage.setScene(new Scene(root));
        primaryStage.centerOnScreen();
    }


    private TableView<Movie> buildTable(ObservableList<Movie> allMovies) {
        TableView<Movie> table = new TableView<>();
        TableColumn<Movie, Long> idCol = new TableColumn<>(); idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Movie, String> nameCol = new TableColumn<>(); nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Movie, Integer> oscarsCol = new TableColumn<>(); oscarsCol.setCellValueFactory(new PropertyValueFactory<>("oscarsCount"));
        TableColumn<Movie, String> coordsCol = new TableColumn<>(); coordsCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getCoordinates().toString()));
        TableColumn<Movie, Integer> lengthCol = new TableColumn<>(); lengthCol.setCellValueFactory(new PropertyValueFactory<>("length"));
        TableColumn<Movie, String> genreCol = new TableColumn<>(); genreCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getGenre() != null ? cd.getValue().getGenre().toString() : ""));
        TableColumn<Movie, String> ratingCol = new TableColumn<>(); ratingCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getRating() != null ? cd.getValue().getRating().toString() : ""));
        TableColumn<Movie, String> operatorCol = new TableColumn<>(); operatorCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getOperator() != null ? cd.getValue().getOperator().getName() : ""));
        TableColumn<Movie, LocalDateTime> dateCol = new TableColumn<>(); dateCol.setCellValueFactory(new PropertyValueFactory<>("creationDate"));
        table.getColumns().addAll(idCol, nameCol, oscarsCol, coordsCol, lengthCol, genreCol, ratingCol, operatorCol, dateCol);
        table.setItems(allMovies);
        return table;
    }

    private void setupMapInteractions(Pane visualizationPane, ScrollPane mapScroll, TableView<Movie> table, ContextMenu contextMenu) {
        final boolean[] disableTeleport = {false};

        visualizationPane.setOnMouseClicked(event -> {
            if (event.getTarget() instanceof Circle clickedCircle) {
                Movie clickedMovie = (Movie) clickedCircle.getUserData();
                if (clickedMovie != null) {
                    if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                        contextMenu.hide(); table.getSelectionModel().select(clickedMovie);
                    } else if (event.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                        disableTeleport[0] = true; table.getSelectionModel().select(clickedMovie);
                        Platform.runLater(() -> disableTeleport[0] = false);
                        contextMenu.show(clickedCircle, event.getScreenX(), event.getScreenY());
                    }
                }
            } else { contextMenu.hide(); table.getSelectionModel().clearSelection(); }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                for (javafx.scene.Node node : visualizationPane.getChildren()) {
                    if (node instanceof Circle && newSelection.equals(node.getUserData())) { node.toFront(); break; }
                }
                if (!disableTeleport[0]) {
                    double targetX = newSelection.getCoordinates().getX() + 2000; double targetY = newSelection.getCoordinates().getY() + 2000;
                    double viewWidth = mapScroll.getViewportBounds().getWidth(); double viewHeight = mapScroll.getViewportBounds().getHeight();
                    double hMax = visualizationPane.getPrefWidth() - viewWidth; double vMax = visualizationPane.getPrefHeight() - viewHeight;
                    double hVal = Math.max(0.0, Math.min(1.0, (targetX - viewWidth / 2) / hMax)); double vVal = Math.max(0.0, Math.min(1.0, (targetY - viewHeight / 2) / vMax));
                    new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.millis(500), new javafx.animation.KeyValue(mapScroll.hvalueProperty(), hVal), new javafx.animation.KeyValue(mapScroll.vvalueProperty(), vVal))).play();
                }
            }
        });

        table.setRowFactory(tv -> {
            TableRow<Movie> row = new TableRow<>();
            row.setOnContextMenuRequested(event -> {
                if (!row.isEmpty()) { table.getSelectionModel().select(row.getItem()); contextMenu.show(row, event.getScreenX(), event.getScreenY()); }
            });
            return row;
        });
    }

    private void setupSmartPolling(javafx.animation.Timeline pollingTimeline, String username, String password, ObservableList<Movie> allMovies, TableView<Movie> table, Pane visualizationPane, Label activeUsersLabel, ComboBox<Locale> languageBox, long[] localLastUpdate) {
        pollingTimeline.getKeyFrames().add(new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1), event -> {
            try {
                Request checkReq = new Request("getUpdateTimestamp", null); checkReq.setCredentials(username, password); Response checkRes = clientRouter.sendAndReceive(checkReq);
                if (checkRes != null && checkRes.getStatus() == ResponseStatus.OK && checkRes.getArgument() != null) {

                    Request usersReq = new Request("get_active_users", null); usersReq.setCredentials(username, password); Response usersRes = clientRouter.sendAndReceive(usersReq);
                    if (usersRes != null && usersRes.getStatus() == ResponseStatus.OK) {
                        Platform.runLater(() -> {
                            ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue());
                            int realCount = 1; try { realCount = Integer.parseInt(usersRes.getArgument().toString()); } catch (Exception ignore) {}
                            activeUsersLabel.setText((b.containsKey("dash.activeUsers") ? b.getString("dash.activeUsers") : "Активные пользователи:") + " " + String.format("54940%02d%03d", 10 + new Random().nextInt(90), realCount));
                        });
                    }

                    long serverTimestamp = ((Number) checkRes.getArgument()).longValue();
                    if (serverTimestamp > localLastUpdate[0]) {
                        localLastUpdate[0] = serverTimestamp; Request showReq = new Request("show", null); showReq.setCredentials(username, password); Response showRes = clientRouter.sendAndReceive(showReq);
                        if (showRes != null && showRes.getStatus() == ResponseStatus.OK) {
                            List<Movie> freshMovies = (List<Movie>) showRes.getArgument();
                            Platform.runLater(() -> {
                                Movie selected = table.getSelectionModel().getSelectedItem(); allMovies.setAll(freshMovies);
                                mapVisualizer.drawMovies(visualizationPane, allMovies, username, ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()));
                                if (selected != null && allMovies.contains(selected)) table.getSelectionModel().select(selected);
                            });
                        }
                    }
                }
            } catch (Exception ex) {}
        }));
        pollingTimeline.setCycleCount(javafx.animation.Timeline.INDEFINITE); pollingTimeline.play();
    }

    private void setupScriptExecution(Stage primaryStage, MenuItem executeItem, ComboBox<Locale> languageBox, Timeline pollingTimeline) {
        executeItem.setOnAction(e -> {
            Locale currentLocale = languageBox.getValue();
            ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", currentLocale);

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle(bundle.containsKey("cmd.execute") ? bundle.getString("cmd.execute") : "Исполнить скрипт");

            File selectedFile = fileChooser.showOpenDialog(primaryStage);

            if (selectedFile != null) {
                scriptOutputBuffer.setLength(0);
                pollingTimeline.pause();

                Thread scriptThread = new Thread(() -> {
                    PrintStream originalErr = System.err; PrintStream originalOut = System.out;
                    ByteArrayOutputStream consoleTrap = new ByteArrayOutputStream(); PrintStream trapStream = new PrintStream(consoleTrap);
                    System.setErr(trapStream); System.setOut(trapStream);
                    boolean crashed = false; String crashReason = "";

                    try {
                        String[] args = { selectedFile.getAbsolutePath() };
                        context.getCommandManager().executeCommand("executeScript", args, context);
                    } catch (Exception ex) {
                        crashed = true; crashReason = ex.getMessage() != null ? ex.getMessage() : ex.toString();
                    } finally {
                        System.setErr(originalErr); System.setOut(originalOut);
                        String consoleText = consoleTrap.toString().trim(); String bufferText = scriptOutputBuffer.toString().trim();
                        StringBuilder finalRaw = new StringBuilder();
                        if (!consoleText.isEmpty()) finalRaw.append(consoleText).append("\n");
                        if (!bufferText.isEmpty()) finalRaw.append(bufferText).append("\n");
                        if (crashed) finalRaw.append("\n").append(bundle.containsKey("msg.criticalCrash") ? bundle.getString("msg.criticalCrash") : "[КРИТИЧЕСКИЙ СБОЙ]: ").append(crashReason);

                        String rawOutput = finalRaw.toString().trim();
                        String translatedMsg = rawOutput.replaceAll("Script finished with (\\d+) total mistakes\\.", bundle.containsKey("msg.scriptFinished") ? bundle.getString("msg.scriptFinished").replace("%s", "$1") : "Скрипт завершен. Ошибок: $1").replaceAll("CRITICAL ERROR: Infinite recursion detected! The script '(.*?)' is already running\\. Stopping execution\\.", bundle.containsKey("msg.scriptRecursion") ? bundle.getString("msg.scriptRecursion").replace("%s", "$1") : "КРИТИЧЕСКАЯ ОШИБКА: Рекурсия! Скрипт '$1' уже запущен.").replaceAll("Script wasn't executed\\.", bundle.containsKey("msg.scriptNotExecuted") ? bundle.getString("msg.scriptNotExecuted") : "Скрипт не был выполнен (файл не найден).").replaceAll("CRITICAL: Script ran out of lines while trying to execute '(.*?)'\\. Check your script formatting!", bundle.containsKey("msg.scriptRanOut") ? bundle.getString("msg.scriptRanOut").replace("%s", "$1") : "ОШИБКА: Неожиданный конец файла на команде '$1'.");
                        if (translatedMsg.trim().isEmpty()) translatedMsg = bundle.containsKey("msg.scriptSuccess") ? bundle.getString("msg.scriptSuccess") : "Скрипт успешно выполнен!";
                        final String finalMsg = translatedMsg; final boolean isError = crashed || finalMsg.contains("ОШИБКА") || finalMsg.contains("ERROR") || finalMsg.contains("Network error") || finalMsg.contains("GREŠKA");

                        Platform.runLater(() -> {
                            Alert alert = new Alert(isError ? Alert.AlertType.WARNING : Alert.AlertType.INFORMATION);
                            alert.setTitle(bundle.containsKey("cmd.execute") ? bundle.getString("cmd.execute") : "Скрипт");
                            alert.setHeaderText((bundle.containsKey("msg.executionResult") ? bundle.getString("msg.executionResult") : "Результат выполнения:") + " " + selectedFile.getName());
                            TextArea textArea = new TextArea(finalMsg); textArea.setEditable(false); textArea.setWrapText(true); textArea.setMaxWidth(Double.MAX_VALUE); textArea.setMaxHeight(Double.MAX_VALUE);
                            alert.getDialogPane().setContent(textArea); alert.showAndWait(); pollingTimeline.play();
                        });
                    }
                });
                scriptThread.setDaemon(true); scriptThread.start();
            }
        });
    }

    private void setupFiltering(TextField filterField, ComboBox<String> filterModeBox, TableView<Movie> table, ObservableList<Movie> allMovies, ComboBox<Locale> languageBox) {
        Runnable applyFilter = () -> {
            String text = filterField.getText(); boolean isStartsWith = (filterModeBox.getSelectionModel().getSelectedIndex() == 1);
            if (text == null || text.isEmpty()) { Platform.runLater(() -> table.setItems(allMovies)); } else {
                List<Movie> filteredList = allMovies.stream().filter(m -> isStartsWith ? m.getName().toLowerCase().startsWith(text.toLowerCase()) : m.getName().toLowerCase().contains(text.toLowerCase())).collect(Collectors.toList());
                Platform.runLater(() -> table.setItems(FXCollections.observableArrayList(filteredList)));
            }
        };
        filterField.textProperty().addListener((obs, old, newVal) -> applyFilter.run());
        filterModeBox.getSelectionModel().selectedIndexProperty().addListener((obs, old, newVal) -> {
            if (newVal != null && newVal.intValue() != -1) { applyFilter.run(); ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); filterField.setPromptText(newVal.intValue() == 1 ? (bundle.containsKey("dash.filter.startsWith") ? bundle.getString("dash.filter.startsWith") : "Начинается с...") : (bundle.containsKey("dash.filter.contains") ? bundle.getString("dash.filter.contains") : "Содержит текст...")); }
        });
    }

    private void bindActionListeners(String username, String password, TableView<Movie> table, ComboBox<Locale> languageBox, Stage primaryStage, Pane visualizationPane, MenuItem infoItem, MenuItem minItem, MenuItem printAscItem, MenuItem clearItem, MenuItem viewItem, MenuItem updateItem, MenuItem removeItem, ContextMenu contextMenu) {
        infoItem.setOnAction(e -> {
            try { Request infoReq = new Request("info", null); infoReq.setCredentials(username, password); Response response = clientRouter.sendAndReceive(infoReq); Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle(b.containsKey("cmd.info") ? b.getString("cmd.info") : "Информация"); alert.setHeaderText(null); alert.setContentText(response.getArgument() != null ? response.getArgument().toString() : response.getMessage()); alert.showAndWait(); });
            } catch (Exception ex) { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); new Alert(Alert.AlertType.ERROR, b.getString("error.network")).showAndWait(); }); }
        });

        clearItem.setOnAction(e -> {
            try { Request clearReq = new Request("clear", null); clearReq.setCredentials(username, password); Response response = clientRouter.sendAndReceive(clearReq);
                if (response.getStatus() == ResponseStatus.OK) { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle(b.containsKey("cmd.clear") ? b.getString("cmd.clear") : "Clear"); alert.setHeaderText(null); alert.setContentText(b.getString("msg.moviesCleared")); alert.showAndWait(); });
                } else { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); Alert alert = new Alert(Alert.AlertType.ERROR); alert.setTitle(b.getString("error.removeTitle")); alert.setHeaderText(b.getString("error.removeTitle")); alert.setContentText(b.containsKey("error.notOwner") ? b.getString("error.notOwner") : response.getMessage()); alert.showAndWait(); }); }
            } catch (Exception ex) { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); new Alert(Alert.AlertType.ERROR, b.getString("error.network")).showAndWait(); }); }
        });

        removeItem.setOnAction(e -> {
            Movie selectedMovie = table.getSelectionModel().getSelectedItem();
            if (selectedMovie != null) {
                try { Request removeReq = new Request("removeById", selectedMovie.getId()); removeReq.setCredentials(username, password); Response response = clientRouter.sendAndReceive(removeReq);
                    if (response.getStatus() == ResponseStatus.OK) { Platform.runLater(() -> { contextMenu.hide(); table.getSelectionModel().clearSelection(); });
                    } else { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); Alert alert = new Alert(Alert.AlertType.ERROR); alert.setTitle(b.getString("error.removeTitle")); alert.setHeaderText(b.getString("error.removeTitle")); alert.setContentText(b.containsKey("error.notOwner") ? b.getString("error.notOwner") : response.getMessage()); alert.showAndWait(); }); }
                } catch (Exception ex) { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); new Alert(Alert.AlertType.ERROR, b.getString("error.network")).showAndWait(); }); }
            }
        });

        updateItem.setOnAction(e -> {
            Movie selectedMovie = table.getSelectionModel().getSelectedItem();
            if (selectedMovie != null) {
                try { Request checkAccessReq = new Request("check_access", selectedMovie.getId()); checkAccessReq.setCredentials(username, password); Response accessResponse = clientRouter.sendAndReceive(checkAccessReq);
                    if (accessResponse.getStatus() == ResponseStatus.OK) { DialogWindowManager.showMovieDialog(primaryStage, username, password, clientRouter, selectedMovie, languageBox.getValue(), "update");
                    } else { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); Alert alert = new Alert(Alert.AlertType.ERROR); alert.setTitle(b.getString("error.accessDeniedTitle")); alert.setHeaderText(b.getString("error.accessDeniedTitle")); alert.setContentText(b.containsKey("error.notOwner") ? b.getString("error.notOwner") : accessResponse.getMessage()); alert.showAndWait(); }); }
                } catch (Exception ex) { Platform.runLater(() -> { ResourceBundle b = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); new Alert(Alert.AlertType.ERROR, b.getString("error.network")).showAndWait(); }); }
            }
        });

        viewItem.setOnAction(e -> {
            Movie selectedMovie = table.getSelectionModel().getSelectedItem();
            if (selectedMovie != null) {
                Locale currentLocale = languageBox.getValue(); ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", currentLocale); Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle(bundle.containsKey("cmd.view") ? bundle.getString("cmd.view") : "Просмотр"); alert.setHeaderText(selectedMovie.getName());
                String content = bundle.getString("table.name") + ": " + selectedMovie.getName() + "\n" + bundle.getString("table.oscars") + ": " + selectedMovie.getOscarsCount() + "\n" + bundle.getString("table.length") + ": " + selectedMovie.getLength() + "\n" + bundle.getString("table.genre") + ": " + (selectedMovie.getGenre() != null ? selectedMovie.getGenre() : "-") + "\n" + bundle.getString("table.rating") + ": " + selectedMovie.getRating() + "\n" + bundle.getString("table.coords") + ": " + selectedMovie.getCoordinates().toString() + "\n" + bundle.getString("table.operator") + ": " + selectedMovie.getOperator().getName() + "\n" + bundle.getString("dash.user") + " " + selectedMovie.getOwner();
                alert.setContentText(content); alert.showAndWait();
            }
        });

        minItem.setOnAction(e -> {
            try { Request minReq = new Request("minByOscarsCount", null); minReq.setCredentials(username, password); Response response = clientRouter.sendAndReceive(minReq);
                Platform.runLater(() -> {
                    if (response.getStatus() == ResponseStatus.OK && response.getArgument() != null) { Movie minMovie = (Movie) response.getArgument(); ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", languageBox.getValue()); Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle(bundle.getString("cmd.minByOscars")); alert.setHeaderText(bundle.containsKey("msg.minMovie") ? bundle.getString("msg.minMovie") : "Фильм с минимальным количеством Оскаров:");
                        String content = bundle.getString("table.name") + ": " + minMovie.getName() + "\n" + bundle.getString("table.oscars") + ": " + minMovie.getOscarsCount() + "\n" + bundle.getString("table.length") + ": " + minMovie.getLength() + "\n" + bundle.getString("table.genre") + ": " + (minMovie.getGenre() != null ? minMovie.getGenre() : "-") + "\n" + bundle.getString("table.rating") + ": " + minMovie.getRating() + "\n" + bundle.getString("table.coords") + ": " + minMovie.getCoordinates().toString() + "\n" + bundle.getString("table.operator") + ": " + minMovie.getOperator().getName() + "\n" + bundle.getString("dash.user") + " " + minMovie.getOwner();
                        alert.setContentText(content); alert.showAndWait();
                    } else { new Alert(Alert.AlertType.WARNING, response.getMessage()).showAndWait(); }
                });
            } catch (Exception ex) { Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Сетевая ошибка!").showAndWait()); }
        });

        printAscItem.setOnAction(e -> {
            try { Request ascReq = new Request("printAscending", null); ascReq.setCredentials(username, password); Response response = clientRouter.sendAndReceive(ascReq);
                if (response.getStatus() == ResponseStatus.OK && response.getArgument() != null) { List<Movie> ascMovies = (List<Movie>) response.getArgument(); Platform.runLater(() -> table.setItems(FXCollections.observableArrayList(ascMovies))); }
            } catch (Exception ex) { Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Сетевая ошибка!").showAndWait()); }
        });
    }

    private void setupLocalizationUpdater(ComboBox<Locale> languageBox, Stage primaryStage, Label userLabel, Button logoutButton, TextField filterField, ComboBox<String> filterModeBox, MenuButton actionsMenu, MenuItem infoItem, MenuItem minItem, MenuItem printAscItem, MenuItem clearItem, MenuItem updateItem, MenuItem viewItem, MenuItem removeItem, Button addButton, MenuItem executeItem, MenuItem helpItem, MenuItem addIfMinItem, MenuItem removeGreaterItem, MenuItem removeLowerItem, TableView<Movie> table, String username) {
        Runnable updateDashboardTexts = () -> {
            Locale currentLocale = languageBox.getValue(); ResourceBundle bundle = ResourceBundle.getBundle("bundles.GuiLabels", currentLocale);
            primaryStage.setTitle(bundle.getString("app.title"));
            int currentFilterMode = filterModeBox.getSelectionModel().getSelectedIndex() == -1 ? 0 : filterModeBox.getSelectionModel().getSelectedIndex();
            filterModeBox.getItems().setAll(bundle.containsKey("filter.mode.contains") ? bundle.getString("filter.mode.contains") : "Содержит", bundle.containsKey("filter.mode.startsWith") ? bundle.getString("filter.mode.startsWith") : "Начинается с");
            filterModeBox.getSelectionModel().select(currentFilterMode);
            filterField.setPromptText(currentFilterMode == 1 ? (bundle.containsKey("dash.filter.startsWith") ? bundle.getString("dash.filter.startsWith") : "Начинается с...") : (bundle.containsKey("dash.filter.contains") ? bundle.getString("dash.filter.contains") : "Содержит текст..."));
            filterModeBox.getTooltip().setText(bundle.containsKey("dash.filter.tooltip") ? bundle.getString("dash.filter.tooltip") : "Режим фильтрации");
            actionsMenu.setText(bundle.containsKey("dash.actions") ? bundle.getString("dash.actions") : "Действия"); infoItem.setText(bundle.containsKey("cmd.info") ? bundle.getString("cmd.info") : "Информация"); minItem.setText(bundle.containsKey("cmd.minByOscars") ? bundle.getString("cmd.minByOscars") : "Мин. по Оскарам"); printAscItem.setText(bundle.containsKey("cmd.printAscending") ? bundle.getString("cmd.printAscending") : "Вывести по возрастанию"); clearItem.setText(bundle.containsKey("cmd.clear") ? bundle.getString("cmd.clear") : "Очистить");
            userLabel.setText(bundle.getString("dash.user") + " " + username); logoutButton.setText(bundle.getString("dash.logout")); updateItem.setText(bundle.containsKey("cmd.update") ? bundle.getString("cmd.update") : "Изменить"); viewItem.setText(bundle.containsKey("cmd.view") ? bundle.getString("cmd.view") : "Просмотр"); removeItem.setText(bundle.containsKey("cmd.remove") ? bundle.getString("cmd.remove") : "Удалить");
            addButton.setText(bundle.containsKey("dash.add") ? bundle.getString("dash.add") : "Добавить"); executeItem.setText(bundle.containsKey("cmd.execute") ? bundle.getString("cmd.execute") : "Запустить скрипт"); helpItem.setText(bundle.containsKey("cmd.help") ? bundle.getString("cmd.help") : "Справка");

            table.getColumns().get(0).setText(bundle.getString("table.id")); table.getColumns().get(1).setText(bundle.getString("table.name")); table.getColumns().get(2).setText(bundle.getString("table.oscars")); table.getColumns().get(3).setText(bundle.containsKey("table.coords") ? bundle.getString("table.coords") : "Координаты"); table.getColumns().get(4).setText(bundle.containsKey("table.length") ? bundle.getString("table.length") : "Длина"); table.getColumns().get(5).setText(bundle.containsKey("table.genre") ? bundle.getString("table.genre") : "Жанр"); table.getColumns().get(6).setText(bundle.containsKey("table.rating") ? bundle.getString("table.rating") : "Рейтинг"); table.getColumns().get(7).setText(bundle.containsKey("table.operator") ? bundle.getString("table.operator") : "Оператор"); table.getColumns().get(8).setText(bundle.containsKey("table.date") ? bundle.getString("table.date") : "Дата");

            DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(currentLocale);
            ((TableColumn<Movie, LocalDateTime>) table.getColumns().get(8)).setCellFactory(column -> new TableCell<>() { @Override protected void updateItem(LocalDateTime item, boolean empty) { super.updateItem(item, empty); if (empty || item == null) { setText(null); } else { setText(formatter.format(item)); } } });
            table.refresh(); addIfMinItem.setText(bundle.containsKey("cmd.addIfMin") ? bundle.getString("cmd.addIfMin") : "Добавить, если мин."); removeGreaterItem.setText(bundle.containsKey("cmd.removeGreater") ? bundle.getString("cmd.removeGreater") : "Удалить бóльшие"); removeLowerItem.setText(bundle.containsKey("cmd.removeLower") ? bundle.getString("cmd.removeLower") : "Удалить меньшие");
        };

        languageBox.valueProperty().addListener((obs, old, newVal) -> updateDashboardTexts.run()); updateDashboardTexts.run();
    }

    private ComboBox<String> createFilterModeBox() {
        ComboBox<String> filterModeBox = new ComboBox<>(); filterModeBox.setPrefWidth(28); filterModeBox.setMinWidth(28); filterModeBox.setMaxWidth(28); filterModeBox.setStyle("-fx-padding: 0 4 0 4;");
        filterModeBox.setButtonCell(new ListCell<>() { @Override protected void updateItem(String item, boolean empty) { super.updateItem(item, empty); setText(null); setGraphic(null); setPadding(Insets.EMPTY); } }); filterModeBox.setTooltip(new Tooltip("Режим фильтрации"));
        return filterModeBox;
    }

    private Label createActiveUsersLabel() {
        Label label = new Label("Активные пользователи: 1");
        label.setStyle("-fx-font-family: 'Consolas', monospace; -fx-text-fill: #00ff00; -fx-background-color: #1e1e1e; -fx-padding: 4 8 4 8; -fx-border-color: #00ff00; -fx-border-radius: 3; -fx-background-radius: 3;");
        label.setMaxWidth(Double.MAX_VALUE); label.setAlignment(Pos.CENTER);
        return label;
    }

    private SocketChannel connectToServer() {
        try { SocketChannel channel = SocketChannel.open(); channel.configureBlocking(false); channel.connect(new InetSocketAddress("localhost", 38142)); while (!channel.finishConnect()) { Thread.sleep(10); } return channel; } catch (Exception e) { return null; }
    }

    public static void main(String[] args) { launch(args); }
}