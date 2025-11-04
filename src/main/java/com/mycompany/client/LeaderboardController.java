package com.mycompany.client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LeaderboardController implements Initializable {

    @FXML private TextArea txtBoard;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // nothing special here
    }

    /** Nhận chuỗi LEADERBOARD;name:points:wins;... và đổ ra TextArea dạng cột. */
    public void setMessage(String msg) {
        StringBuilder sb = new StringBuilder();
        // Header
        sb.append(String.format("%-18s %8s %8s%n", "Player", "Points", "Wins"));
        sb.append("-----------------------------------------------").append('\n');

        if (msg != null && !msg.isBlank()) {
            String[] parts = msg.split(";");
            for (int i = 1; i < parts.length; i++) {
                String it = parts[i];
                if (it == null || it.isBlank()) continue;
                String[] p = it.split(":");
                String name = p.length > 0 ? p[0] : "";
                String pts  = p.length > 1 ? p[1] : "0";
                String wins = p.length > 2 ? p[2] : "0";
                sb.append(String.format("%-18s %8s %8s%n", name, pts, wins));
            }
        }
        txtBoard.setText(sb.toString());
        txtBoard.positionCaret(0); // cuộn về đầu
    }

    @FXML
    private void onClose() {
        Stage st = (Stage) txtBoard.getScene().getWindow();
        st.close();
    }

    /** Tiện ích mở dialog modal, dùng thẳng từ App.onServerMessage(...) */
    public static void show(Window owner, String msg) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/leaderboard.fxml"));
            Scene scene = new Scene(loader.load());
            LeaderboardController ctl = loader.getController();
            ctl.setMessage(msg);

            Stage dialog = new Stage();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle("Leaderboard");
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
