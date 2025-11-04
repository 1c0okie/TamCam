package com.mycompany.client;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.net.URL;
import java.util.*;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class GameController implements Initializable {

    // Top bar
    @FXML private Label lblTimer;
    @FXML private Label lblMyScore;
    @FXML private Label lblOppScore;
    @FXML private Label lblStatus;
    @FXML private Button btnReady;
    @FXML private Button btnLeave;

    // Center play area (canvas-like)
    @FXML private AnchorPane playArea;
    private ImageView matView;   // giữ tham chiếu ảnh mẹt

    // Buckets
    @FXML private StackPane bucketThoc;
    @FXML private StackPane bucketGao;
    @FXML private StackPane bucketSan;

    // State
    private final Map<String, Group> itemNodeById = new HashMap<>(); // id -> node(Group)
    private long startAtMs = 0L;
    private int durationSec = 30;
    private Timeline countdown;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Giữ playArea luôn vuông theo chiều ngắn hơn

         // Nạp ảnh cho 3 bucket
    setBucketImage(bucketThoc, "/com/mycompany/client/bucket_thoc.png");
    setBucketImage(bucketGao,  "/com/mycompany/client/bucket_gao.png");
    setBucketImage(bucketSan,  "/com/mycompany/client/bucket_san.png");
    

        
        // ban đầu khoá kéo-thả
        setPlayEnabled(false);
        lblTimer.setText("00:30");
        lblMyScore.setText("Me: 0");
        lblOppScore.setText("Opp: 0");
        lblStatus.setText("Wait both Ready");
         // ⚙️ Giữ playArea luôn vuông (để bo tròn cân đối)
// Giữ playArea vuông theo chiều rộng (đơn giản, ổn định hơn)
playArea.prefHeightProperty().bind(playArea.widthProperty());
playArea.minHeightProperty().bind(playArea.prefHeightProperty());
playArea.maxHeightProperty().bind(playArea.prefHeightProperty());


    // 🎯 Bo tròn playArea bằng Circle clip
    javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle();
    clip.centerXProperty().bind(playArea.widthProperty().divide(2));
    clip.centerYProperty().bind(playArea.heightProperty().divide(2));
    clip.radiusProperty().bind(
        javafx.beans.binding.Bindings.min(playArea.widthProperty(), playArea.heightProperty()).divide(2)
    );

        var u = App.class.getResource("/com/mycompany/client/met.png");
        
    // nền mẹt phủ toàn bộ playArea
    if (u != null) {
        matView = new ImageView(new Image(u.toExternalForm()));
        matView.setPreserveRatio(false);
        matView.setMouseTransparent(true);
        matView.setPickOnBounds(false);

        AnchorPane.setTopAnchor(matView, 0.0);
        AnchorPane.setRightAnchor(matView, 0.0);
        AnchorPane.setBottomAnchor(matView, 0.0);
        AnchorPane.setLeftAnchor(matView, 0.0);

        matView.fitWidthProperty().bind(playArea.widthProperty());
        matView.fitHeightProperty().bind(playArea.heightProperty());

        playArea.getChildren().add(0, matView);
    }

        
    }
    private void setBucketImage(StackPane bucket, String resourcePath) {
    URL u = App.class.getResource(resourcePath);
    if (u == null) {
        System.err.println("Missing bucket image: " + resourcePath);
        return;
    }
    ImageView iv = new ImageView(new Image(u.toExternalForm()));
    iv.setMouseTransparent(true);     // không chặn kéo hạt
    iv.setPickOnBounds(false);
    iv.setPreserveRatio(true);
    // khớp kích thước stackpane
    iv.fitWidthProperty().bind(bucket.widthProperty());
    iv.fitHeightProperty().bind(bucket.heightProperty());

    // Chèn xuống đáy, giữ label (nếu có) ở trên
    bucket.getChildren().add(0, iv);
}

    /* ====================== Handlers từ App ======================= */

    /** ROOM_CREATED;room;...;ITEMS;id:type,id:type,... */
    public void onRoomCreated(String msg) {
        Platform.runLater(() -> {
            clearAllItems();

            // Parse ITEMS
            String[] parts = msg.split(";ITEMS;");
            if (parts.length == 2) {
                String csv = parts[1];
                String[] arr = csv.split(",");
                // Random spawn trong “vòng tròn”
                Random r = new Random();
                double w = playArea.getWidth() > 0 ? playArea.getWidth() : 300;
                double h = playArea.getHeight() > 0 ? playArea.getHeight() : 300;
                double cx = w / 2, cy = h / 2;
                double radius = Math.min(w, h) / 3;

                for (String it : arr) {
                    if (it == null || it.isBlank()) continue;
                    String[] ab = it.split(":");
                    String id = ab[0];
                    String type = ab.length > 1 ? ab[1] : "thoc";

                    // toạ độ ngẫu nhiên theo cực
                    double ang = r.nextDouble() * Math.PI * 2;
                    double rad = r.nextDouble() * radius;
                    double x = cx + rad * Math.cos(ang) - 20; // -nửa width
                    double y = cy + rad * Math.sin(ang) - 12; // -nửa height

                    Group node = createItemNode(id, type);
                    itemNodeById.put(id, node);
                    playArea.getChildren().add(node);
                    relocateSafe(node, x, y);
                }
            }

            // reset UI
            btnReady.setVisible(true);
            setPlayEnabled(false);
            lblTimer.setText("00:30");
            lblStatus.setText("Wait both Ready");
        });
    }

    /** START;timestamp;DURATION;sec */
    public void onStart(String msg) {
        Platform.runLater(() -> {
            String[] p = msg.split(";");
            if (p.length >= 2) {
                try { startAtMs = Long.parseLong(p[1]); } catch (Exception ignored) {}
            }
            if (p.length >= 4 && "DURATION".equals(p[2])) {
                try { durationSec = Integer.parseInt(p[3]); } catch (Exception ignored) {}
            }

            lblStatus.setText("Playing");
            startCountdown();
            setPlayEnabled(true);
            btnReady.setVisible(false);
        });
    }

    /** SCORE;A;sa;B;sb */
    public void onScore(String msg) {
        Platform.runLater(() -> {
            String[] p = msg.split(";");
            if (p.length >= 5) {
                lblMyScore.setText(p[1] + ": " + p[2]);
                lblOppScore.setText(p[3] + ": " + p[4]);
            }
        });
    }

    /** END;reason;A;sA;B;sB;WINNER;{username|draw} */
    public void onEnd(String msg) {
        Platform.runLater(() -> {
            new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
            clearAllItems();
            lblMyScore.setText("Me: 0");
            lblOppScore.setText("Opp: 0");
            lblTimer.setText("00:30");
            setPlayEnabled(false);
            stopCountdown();
            btnReady.setVisible(true);
            lblStatus.setText("Wait both Ready");
        });
    }

    /* ====================== Buttons ======================= */

    @FXML
    private void onReady() {
        App.get().send("READY");
        lblStatus.setText("You are ready. Waiting opponent...");
    }

    @FXML
    private void onLeave() {
        App.get().send("LEAVE_ROOM");
        setPlayEnabled(false);
    }

    /* ====================== Gameplay (drag logic) ======================= */

private Group createItemNode(String id, String type) {
    // Map type -> đúng tên file (đúng đuôi .png/.jpg bạn đang có)
    String imgName;
    switch (type) {
        case "thoc": imgName = "thoc.png"; break; // đã có
        case "gao":  imgName = "gao.png";  break; // bạn đang để .jpg
        case "san":  imgName = "san.png";  break; // bạn đang để .jpg
        default:     imgName = "pending.png"; // thêm file này từ ảnh “đá xám”
    }

    // Đường dẫn resource đúng với cấu trúc: /com/mycompany/client/<file>
    java.net.URL u = App.class.getResource("/com/mycompany/client/" + imgName);

    ImageView img = new ImageView();
    if (u != null) {
        img.setImage(new Image(u.toExternalForm(), 60, 60, true, true)); // fit 60, preserveRatio, smooth
    } else {
        System.err.println("Không tìm thấy ảnh: /com/mycompany/client/" + imgName);
        // fallback để vẫn thấy item nếu thiếu ảnh
  Color color;
switch (type) {
    case "thoc":
        color = Color.rgb(120, 200, 120);
        break;
    case "gao":
        color = Color.rgb(220, 190, 120);
        break;
    case "san":
        color = Color.rgb(140, 160, 220);
        break;
    default:
        color = Color.LIGHTGRAY;
        break;
}

javafx.scene.shape.Rectangle rect = new javafx.scene.shape.Rectangle(60, 60, color);

        Group g = new Group(rect, new javafx.scene.text.Text(6, 54, id));
        g.setUserData(new ItemData(id, type));
        g.setOnMousePressed(this::onDragStart);
        g.setOnMouseDragged(this::onDragMove);
        g.setOnMouseReleased(this::onDragEnd);
        return g;
    }

    Label lbl = new Label(id);
    lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #222;");

    VBox box = new VBox(img, lbl);
    box.setSpacing(2);
    box.setPadding(new Insets(2));
    box.setAlignment(Pos.CENTER);

    Group g = new Group(box);
    g.setUserData(new ItemData(id, type));
    g.setOnMousePressed(this::onDragStart);
    g.setOnMouseDragged(this::onDragMove);
    g.setOnMouseReleased(this::onDragEnd);
    return g;
}



    private double pressDx, pressDy;

    private void onDragStart(MouseEvent e) {
        if (!isPlayEnabled()) return;
        Group g = (Group) e.getSource();
        // offset giữa con trỏ và gốc node
        pressDx = e.getX();
        pressDy = e.getY();
        // đưa node lên trên cùng
        g.toFront();
    }

    private void onDragMove(MouseEvent e) {
        if (!isPlayEnabled()) return;
        Group g = (Group) e.getSource();
        double nx = g.getLayoutX() + e.getX() - pressDx;
        double ny = g.getLayoutY() + e.getY() - pressDy;
        relocateSafe(g, nx, ny);
    }

    private void onDragEnd(MouseEvent e) {
        if (!isPlayEnabled()) return;
        Group g = (Group) e.getSource();
        String bucket = detectBucketCollision(g);
        if (bucket != null) {
            ItemData d = (ItemData) g.getUserData();
            App.get().send("PLAY;" + bucket + ";" + d.id);
            playArea.getChildren().remove(g);
            itemNodeById.remove(d.id);
        }
    }

    private String detectBucketCollision(Group g) {
        Bounds gb = g.localToScene(g.getBoundsInLocal());
        if (intersectsScene(bucketThoc, gb)) return "thoc";
        if (intersectsScene(bucketGao,  gb)) return "gao";
        if (intersectsScene(bucketSan,  gb)) return "san";
        return null;
    }

    private boolean intersectsScene(StackPane bucket, Bounds nodeSceneBounds) {
        Bounds bb = bucket.localToScene(bucket.getBoundsInLocal());
        return bb.intersects(nodeSceneBounds);
    }

private void relocateSafe(Group g, double x, double y) {
    double margin = 250; // cho phép tràn khỏi playArea để chạm buckets
    double minX = -margin, minY = -margin;
    double maxX = playArea.getWidth()  - g.getBoundsInLocal().getWidth()  + margin;
    double maxY = playArea.getHeight() - g.getBoundsInLocal().getHeight() + margin;
    g.setLayoutX(Math.min(Math.max(minX, x), maxX));
    g.setLayoutY(Math.min(Math.max(minY, y), maxY));
}


    /* ====================== Timer ======================= */

    private void startCountdown() {
        stopCountdown();
        countdown = new Timeline(new KeyFrame(Duration.millis(100), e -> {
            long now = System.currentTimeMillis();
            long end = startAtMs + durationSec * 1000L;
            long msLeft = Math.max(0, end - now);
            int sec = (int) Math.ceil(msLeft / 1000.0);
            lblTimer.setText(String.format("%02d:%02d", sec / 60, sec % 60));
            if (msLeft <= 0) stopCountdown();
        }));
        countdown.setCycleCount(Timeline.INDEFINITE);
        countdown.play();
    }

    private void stopCountdown() {
        if (countdown != null) {
            countdown.stop();
            countdown = null;
        }
    }

    /* ====================== Utils ======================= */

    private void setPlayEnabled(boolean enabled) {
        playArea.setDisable(!enabled);
    }
    private boolean isPlayEnabled() {
        return !playArea.isDisabled() && startAtMs > 0 && System.currentTimeMillis() >= startAtMs;
    }

    private void clearAllItems() {
        if (matView != null) {
            playArea.getChildren().retainAll(matView); // giữ lại duy nhất mẹt
        } else {
            playArea.getChildren().clear();
        }
        itemNodeById.clear();
    }



    private static class ItemData {
        final String id, type;
        ItemData(String id, String type) { this.id = id; this.type = type; }
    }
}
