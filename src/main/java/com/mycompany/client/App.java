package com.mycompany.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Window;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * JavaFX App
 */
public class App extends Application {
    private Stage stage;
    private static Scene scene;
    private static App INSTANCE;
    private final ClientConnection connection = new ClientConnection();
    private String currentUser = "";
    private LoginController loginController;
    private LobbyController lobbyController;
    private GameController gameController;

    @Override
    public void start(Stage primaryStage) throws IOException {
        Font font = Font.loadFont(getClass().getResourceAsStream("/com/mycompany/client/ICIEL-Bambola.otf"), 20);
        System.out.println("Font loaded: " + font);
        INSTANCE = this;
        this.stage = primaryStage;

        try {
            connection.connect("localhost", 5000, this::onServerMessage);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Không kết nối được server").showAndWait();
            Platform.exit();
            return;
        }

        // Mở màn login mặc định
        showLogin();
        stage.setTitle("Tam Nhat Thoc Online");
        stage.show();

    }

    public static App get() {
        return INSTANCE;
    }

    public Stage getStage() {
        return stage;
    }

    public void send(String cmd) {
        // Nếu connection đóng, thử kết nối lại trước khi gửi
        if (!connection.isConnected()) {
            try {
                connection.connect("localhost", 5000, this::onServerMessage);
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Không kết nối được server. Vui lòng thử lại.").showAndWait();
                return;
            }
        }
        connection.send(cmd);
    }

    @Override
    public void stop() {
        connection.close();
    }

    public void showLogin() throws IOException {
        FXMLLoader loader = loadFXML("/fxml/login");
        Parent root = loader.getRoot();
        loginController = loader.getController();
        loginController.setApp(this);
        Scene scene = new Scene(root);
        stage.setScene(scene);

        // Ép Stage khớp theo preferred size của root (496x329 từ FXML)
        stage.sizeToScene();
        stage.setTitle("Login - Tam Nhat Thoc Online");
    }

    /**
     * Mở cửa sổ đăng ký (register.fxml) trong một Stage riêng (popup).
     */
    // App.java
    public void showRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/register.fxml"));
            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.initOwner(getStage()); // stage cha là cửa sổ chính
            dialog.initModality(Modality.WINDOW_MODAL); // modal: chặn thao tác với stage cha
            dialog.setTitle("Register"); // <-- sửa lại tiêu đề, không phải "/fxml/Register"
            dialog.setScene(new Scene(root));
            dialog.show();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Không mở được cửa sổ Register").showAndWait();
        }
    }

    public void showLobby() throws IOException {
        FXMLLoader loader = loadFXML("/fxml/lobby");
        Parent root = loader.getRoot();
        lobbyController = loader.getController();
        lobbyController.setCurrentUser(currentUser);
        Scene scene = new Scene(root, 600, 600);
        stage.setScene(scene);
        // (tuỳ chọn) cố định 600×600 để ảnh luôn khít
        stage.setResizable(false);
        stage.sizeToScene(); // bảo đảm khớp scene
        stage.centerOnScreen();
        stage.show();
        stage.setTitle("Lobby - " + currentUser);
        lobbyController.startPolling();
        send("GET_ONLINE");
    }

    public void showGame() throws IOException {
        FXMLLoader loader = loadFXML("/fxml/game");
        Parent root = loader.getRoot();
        gameController = loader.getController();
        setSceneRoot(root);
        stage.setTitle("Game - " + currentUser);
        if (lobbyController != null) {
            lobbyController.stopPolling();
        }
    }

    private void setSceneRoot(Parent root) {
        if (scene == null) {
            scene = new Scene(root, 900, 600);
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    private static FXMLLoader loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        fxmlLoader.load();
        return fxmlLoader;
    }

    /**
     * Nhận message từ server và cập nhật UI trên JavaFX thread.
     */
    private void onServerMessage(String msg) {
        Platform.runLater(() -> {
            System.out.println("[SERVER] " + msg);
            final Window owner = stage != null && stage.getScene() != null ? stage.getScene().getWindow() : null;

            // Login thành công → chuyển lobby
            if (msg.startsWith("Welcome ")) {
                currentUser = msg.substring("Welcome ".length()).trim();
                UIHelper.info(owner, "Đăng nhập thành công", "Xin chào: " + currentUser);
                try {
                    showLobby();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return;
            }

            if (msg.startsWith("REGISTER_OK")) {
                UIHelper.info(owner, "Thông báo", "Đăng ký thành công! Bạn có thể đăng nhập.");
                return;
            }

            if (msg.startsWith("ERROR;")) {
                UIHelper.error(owner, "Lỗi", msg);
                return;
            }

            // ==== LOBBY routing ====
            if (msg.startsWith("ONLINE_LIST;")) {
                if (lobbyController != null) {
                    lobbyController.updateOnline(msg);
                }
                return;
            }

            if (msg.startsWith("CHALLENGE;")) {
                String from = msg.split(";", 2)[1];
                boolean ok = UIHelper.confirm(owner, "Thách đấu",
                        from + " thách đấu bạn. Bạn có đồng ý?",
                        "Đồng ý", "Từ chối");
                send("RESPOND;" + (ok ? "OK" : "REJECT"));
                return;
            }

            if (msg.startsWith("CHALLENGE_OK;")) {
                UIHelper.info(owner, "Thách đấu", "Đối thủ đồng ý. Đang tạo phòng...");
                return;
            }

            if (msg.startsWith("CHALLENGE_REJECT;")) {
                String who = msg.split(";", 2)[1];
                UIHelper.info(owner, "Thách đấu", who + " đã từ chối lời mời.");
                return;
            }

            if (msg.startsWith("CHALLENGE_SENT;")) {
                String to = msg.split(";", 2)[1];
                UIHelper.info(owner, "Thách đấu", "Đã gửi lời mời đến " + to + ".");
                return;
            }

            // ==== GAME routing ====
            if (msg.startsWith("ROOM_CREATED;")) {
                try {
                    showGame();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                if (gameController != null) {
                    gameController.onRoomCreated(msg);
                }
                return;
            }

            if (msg.startsWith("START;")) {
                if (gameController != null) {
                    gameController.onStart(msg);
                }
                return;
            }

            if (msg.startsWith("SCORE;")) {
                if (gameController != null) {
                    gameController.onScore(msg);
                }
                return;
            }

            if (msg.startsWith("END;")) {
                if (gameController != null) {
                    gameController.onEnd(msg);
                }
                // trở về lobby sau khi kết thúc trận
                try {
                    showLobby();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return;
            }

            if (msg.startsWith("LEADERBOARD;")) {
                LeaderboardController.show(owner, msg);
                return;
            }
        });
    }

    public static void main(String[] args) {
        launch();
    }

}