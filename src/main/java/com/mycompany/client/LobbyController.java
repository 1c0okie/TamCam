/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * FXML Controller class
 *
 * @author Admin
 */
public class LobbyController implements Initializable {

    @FXML
    private StackPane root;
    @FXML
    private ImageView bg;
    @FXML
    private Button btnRefresh;
    @FXML
    private Button btnChallenge;
    @FXML
    private Button btnLeaderboard;
    @FXML
    private Button btnLogout;

    @FXML
    private ListView<String> lstOnline;
    @FXML
    private Label lblUser;

    private Timeline poller;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // TODO
        bg.setPreserveRatio(true);
        bg.setSmooth(true);
        // Ảnh luôn “vừa” với khung, không bị cắt
        bg.fitWidthProperty().bind(root.widthProperty());
        bg.fitHeightProperty().bind(root.heightProperty());

        // Refresh online list
        btnRefresh.setOnAction(e -> App.get().send("GET_ONLINE"));
        // Leaderboard
        btnLeaderboard.setOnAction(e -> App.get().send("GET_LEADERBOARD"));
        // Logout
        btnLogout.setOnAction(e -> {
            App.get().send("LOGOUT");
            App.get().stop(); // Đóng kết nối hiện tại
            try {
                App.get().showLogin(); // quay về màn login - sẽ tự động kết nối lại
            } catch (Exception ignored) {
            }
        });

        // Challenge selected user
        btnChallenge.setOnAction(e -> {
            String sel = lstOnline.getSelectionModel().getSelectedItem();
            if (sel == null || sel.isBlank())
                return;
            String user = sel.split("\\(")[0].trim();
            App.get().send("CHALLENGE;" + user);
        });

        poller = new Timeline(
                new KeyFrame(Duration.ZERO, e -> App.get().send("GET_ONLINE")),
                new KeyFrame(Duration.seconds(3)));
        poller.setCycleCount(Animation.INDEFINITE);
        // ===== Hiển thị chấm tròn trạng thái (online / busy / offline) =====
        // ===== Hiển thị chấm tròn trạng thái người chơi (idle / busy) =====
        lstOnline.setCellFactory(lv -> new ListCell<String>() {
            private final Label name = new Label();
            private final Circle statusDot = new Circle(6);
            private final HBox container = new HBox(8, statusDot, name);

            {
                container.setAlignment(Pos.CENTER_LEFT);
                statusDot.setStroke(Color.WHITE); // viền trắng giúp nổi rõ trên nền ảnh
                statusDot.setStrokeWidth(1.2);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    // Giả sử server gửi chuỗi kiểu: "alice (idle)" hoặc "bob (busy)"
                    String lower = item.toLowerCase();

                    if (lower.contains("busy")) {
                        statusDot.setFill(Color.web("#ef4444")); // đỏ
                    } else if (lower.contains("idle")) {
                        statusDot.setFill(Color.web("#22c55e")); // xanh lá
                    } else {
                        statusDot.setFill(Color.GRAY); // fallback
                    }

                    name.setText(item.replace("(idle)", "")
                            .replace("(busy)", "")
                            .trim());
                    name.setStyle("-fx-text-fill: white; -fx-font-weight: 600;");

                    setGraphic(container);
                }
            }
        });

    }

    /** Cập nhật danh sách online từ chuỗi ONLINE_LIST. */
    public void updateOnline(String msg) {
        // format: ONLINE_LIST;name(state):score:wins;...
        Platform.runLater(() -> {
            // format: ONLINE_LIST;name(state):score:wins;...
            ObservableList<String> items = lstOnline.getItems();
            items.clear();
            if (msg == null || msg.isBlank())
                return;

            String[] parts = msg.split(";");
            for (int i = 1; i < parts.length; i++) {
                String p = parts[i].trim();
                if (!p.isEmpty())
                    items.add(p);
            }
        });
    }

    /** Yêu cầu server gửi danh sách online. */
    public void requestOnline() {
        App.get().send("GET_ONLINE");
    }

    /** Bắt đầu polling định kỳ danh sách online. */
    public void startPolling() {
        if (poller != null && poller.getStatus() != Animation.Status.RUNNING) {
            poller.play();
        }
    }

    /** Dừng polling. */
    public void stopPolling() {
        if (poller != null)
            poller.stop();
    }

    /** Hiển thị username hiện tại. */
    public void setCurrentUser(String username) {
        lblUser.setText(username);
    }

}
