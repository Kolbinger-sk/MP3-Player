package studiplayer.ui;

import studiplayer.audio.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public class Player extends Application {

    public static final String DEFAULT_PLAYLIST = "playlists/DefaultPlayList.m3u";
    private static final String PLAYLIST_DIRECTORY = "playlists";
    private static final String INITIAL_PLAY_TIME_LABEL = "00:00";
    private static final String NO_CURRENT_SONG = " - ";

    private PlayList playList;
    private boolean useCertPlayList = false;

    private Button playButton, pauseButton, stopButton, nextButton, filterButton;
    private Label playListLabel, playTimeLabel, currentSongLabel;
    private ChoiceBox<SortCriterion> sortChoiceBox;
    private TextField searchTextField;
    private SongTable songTable;

    private Thread playbackThread;
    private Thread timerThread;
    private volatile boolean isPaused = false;
    private volatile boolean isStopped = true;
    private volatile boolean isPlaying = false;

    public Player() {}

    public Player(boolean useCertPlayList) {
        this.useCertPlayList = useCertPlayList;
    }

    public static void main(String[] args) {
        launch(args);
    }

    public void start(Stage stage) throws Exception {
        try {
            playList = new PlayList();

            if (useCertPlayList) {
                File playlistFile = new File(DEFAULT_PLAYLIST);
                if (playlistFile.exists()) {
                    playList.loadFromM3U(DEFAULT_PLAYLIST);
                }
            } else {
                FileChooser chooser = new FileChooser();
                chooser.setTitle("M3U-Datei auswählen");
                chooser.setInitialDirectory(new File(PLAYLIST_DIRECTORY));
                chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("M3U Files", "*.m3u"));
                File playlistFile = chooser.showOpenDialog(stage);
                if (playlistFile != null && playlistFile.exists()) {
                    playList.loadFromM3U(playlistFile.getPath());
                }
            }

            BorderPane root = new BorderPane();

            searchTextField = new TextField();
            sortChoiceBox = new ChoiceBox<>();
            sortChoiceBox.getItems().addAll(SortCriterion.values());
            sortChoiceBox.setValue(SortCriterion.DEFAULT);
            filterButton = new Button("Anzeigen");

            VBox filterVBox = new VBox(5);
            filterVBox.setPadding(new Insets(5));
            GridPane filterGrid = new GridPane();
            filterGrid.setHgap(10);
            filterGrid.setVgap(5);
            filterGrid.add(new Label("Suchtext"), 0, 0);
            filterGrid.add(searchTextField, 1, 0);
            filterGrid.add(new Label("Sortierung"), 0, 1);
            filterGrid.add(sortChoiceBox, 1, 1);
            filterGrid.add(filterButton, 2, 1);
            filterVBox.getChildren().add(filterGrid);

            TitledPane filterPane = new TitledPane("Filter", filterVBox);
            filterPane.setCollapsible(false);
            root.setTop(filterPane);

            songTable = new SongTable(playList);
            songTable.refreshSongs();

            ScrollPane scrollPane = new ScrollPane(songTable);
            scrollPane.setFitToHeight(true);
            scrollPane.setFitToWidth(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
            root.setCenter(scrollPane);

            VBox bottomVBox = new VBox(10);
            bottomVBox.setPadding(new Insets(10));

            VBox infoBox = new VBox(5);
            infoBox.setAlignment(Pos.CENTER_LEFT);

            playListLabel = new Label("Playlist: ");
            currentSongLabel = new Label("Aktueller Song: " + NO_CURRENT_SONG);
            playTimeLabel = new Label(INITIAL_PLAY_TIME_LABEL);

            infoBox.getChildren().addAll(playListLabel, currentSongLabel, playTimeLabel);

            HBox buttonBox = new HBox(10);
            buttonBox.setAlignment(Pos.CENTER);

            playButton = createButtonInternal("play.jpg");
            pauseButton = createButtonInternal("pause.jpg");
            stopButton = createButtonInternal("stop.jpg");
            nextButton = createButtonInternal("next.jpg");

            buttonBox.getChildren().addAll(playButton, pauseButton, stopButton, nextButton);
            bottomVBox.getChildren().addAll(infoBox, buttonBox);
            root.setBottom(bottomVBox);

            updateButtonStates();

            playButton.setOnAction(e -> playCurrentSong());
            pauseButton.setOnAction(e -> pausePlayback());
            stopButton.setOnAction(e -> stopPlayback());
            nextButton.setOnAction(e -> nextSong());

            filterButton.setOnAction(e -> {
                String searchText = searchTextField.getText();
                SortCriterion criterion = sortChoiceBox.getValue();
                playList.setSearch(searchText);
                playList.setSortCriterion(criterion);
                songTable.refreshSongs();
            });

            songTable.setRowSelectionHandler(e -> {
                int index = songTable.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < playList.getList().size()) {
                    playList.jumpToAudioFile(playList.getList().get(index));
                    playCurrentSong();
                }
            });

            updatePlayListLabel();

            Scene scene = new Scene(root, 640, 480);
            stage.setTitle("APA Player");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            System.err.println("Fehler beim Start der Anwendung: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Button createButtonInternal(String iconfile) {
        try {
            URL url = getClass().getResource("/icons/" + iconfile);
            if (url == null) {
                System.err.println("Bild nicht gefunden: " + iconfile);
                return new Button("?");
            }
            ImageView view = new ImageView(new Image(url.toString()));
            view.setFitHeight(20);
            view.setFitWidth(20);
            Button button = new Button("", view);
            button.setStyle("-fx-background-color: transparent;");
            return button;
        } catch (Exception e) {
            return new Button("?");
        }
    }

    public Button createButton(String iconfile) {
        return createButtonInternal(iconfile);
    }

    public void loadPlayList(String pathname) {
        try {
            if (pathname != null) {
                playList.loadFromM3U(pathname);
                updatePlayListLabel(pathname);
            } else if (useCertPlayList) {
                File defaultFile = new File(DEFAULT_PLAYLIST);
                if (defaultFile.exists()) {
                    playList.loadFromM3U(DEFAULT_PLAYLIST);
                    updatePlayListLabel(DEFAULT_PLAYLIST);
                } else {
                    System.err.println("Default playlist not found: " + DEFAULT_PLAYLIST);
                    updatePlayListLabel("Keine gültige Playlist");
                }
            } else {
                updatePlayListLabel("Keine Playlist geladen");
            }

            // Filter zurücksetzen
            searchTextField.setText("");
            sortChoiceBox.setValue(SortCriterion.DEFAULT);
            playList.setSearch("");
            playList.setSortCriterion(SortCriterion.DEFAULT);

            if (songTable != null) {
                songTable.refreshSongs();
            }

            updateButtonStates();

        } catch (Exception e) {
            System.err.println("Fehler beim Laden der Playlist: " + e.getMessage());
        }
    }

    private void updatePlayListLabel() {
        updatePlayListLabel(null);
    }

    private void updatePlayListLabel(String pathname) {
        if (playListLabel != null) {
            if (pathname != null) {
                playListLabel.setText("Playlist: " + pathname);
            } else if (useCertPlayList) {
                playListLabel.setText("Playlist: " + DEFAULT_PLAYLIST);
            } else {
                playListLabel.setText("Playlist: ");
            }
        }
    }

    private void playCurrentSong() {
        AudioFile current = playList.currentAudioFile();
        if (current == null) return;

        stopThreads();
        updateSongInfo(current);

        isPaused = false;
        isStopped = false;
        isPlaying = true;

        updateButtonStates();
        startTimer(current);
        startPlaybackSimulation(current);
    }

    private void stopPlayback() {
        stopThreads();
        isPaused = false;
        isStopped = true;
        isPlaying = false;
        updateButtonStates();

        Platform.runLater(() -> playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL));
    }

    private void pausePlayback() {
        isPaused = !isPaused;
    }

    private void nextSong() {
        stopThreads();
        playList.nextSong();
        playCurrentSong();
    }

    private void updateButtonStates() {
        if (Platform.isFxApplicationThread()) {
            updateButtonStatesInternal();
        } else {
            Platform.runLater(this::updateButtonStatesInternal);
        }
    }

    private void updateButtonStatesInternal() {
        if (isPlaying && !isStopped) {
            playButton.setDisable(true);
            pauseButton.setDisable(false);
            stopButton.setDisable(false);
            nextButton.setDisable(false);
        } else {
            playButton.setDisable(false);
            pauseButton.setDisable(true);
            stopButton.setDisable(true);
            nextButton.setDisable(false);
        }
    }

    private void stopThreads() {
        isStopped = true;
        if (timerThread != null && timerThread.isAlive()) {
            timerThread.interrupt();
        }
        if (playbackThread != null && playbackThread.isAlive()) {
            playbackThread.interrupt();
        }
    }

    private void startTimer(AudioFile af) {
        timerThread = new Thread(() -> {
            int seconds = 0;
            int total = (af instanceof SampledFile) ? (int) (((SampledFile) af).getDuration() / 1_000_000) : 300;

            while (seconds <= total && !isStopped) {
                if (!isPaused) {
                    final String time = String.format("%02d:%02d", seconds / 60, seconds % 60);
                    Platform.runLater(() -> playTimeLabel.setText(time));
                    seconds++;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }

            if (!isStopped) {
                Platform.runLater(this::nextSong);
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();
    }

    private void startPlaybackSimulation(AudioFile af) {
        playbackThread = new Thread(() -> {
            try {
                if (af instanceof SampledFile) {
                    long duration = ((SampledFile) af).getDuration() / 1000;
                    Thread.sleep(duration);
                } else {
                    Thread.sleep(300000);
                }
            } catch (InterruptedException ignored) {}
        });
        playbackThread.setDaemon(true);
        playbackThread.start();
    }

    private void updateSongInfo(AudioFile af) {
        Platform.runLater(() -> {
            currentSongLabel.setText("Aktueller Song: " + (af != null ? af.toString() : NO_CURRENT_SONG));
            if (!isPlaying) {
                playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);
            }
        });
    }

    public void setUseCertPlayList(boolean value) {
        this.useCertPlayList = value;
    }
}
