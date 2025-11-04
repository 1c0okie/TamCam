package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController implements Initializable {

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Button btnRegister;   // fx:id="btnRegister" trong FXML
    @FXML private Button btnCancel;     // (tuỳ chọn) fx:id="btnCancel"

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Nút mặc định (Enter) & cancel (Esc)
        if (btnRegister != null) btnRegister.setDefaultButton(true);
        if (btnCancel != null)   btnCancel.setCancelButton(true);

        // Handler nút Register
        if (btnRegister != null) {
            btnRegister.setOnAction(e -> submit());
        }

        // Handler nút Cancel
        if (btnCancel != null) {
            btnCancel.setOnAction(e -> closeStage());
        }
    }

    /** Validate & gửi REGISTER;u;p rồi đóng dialog */
    private void submit() {
        String u = safeTrim(txtUser);
        String p = safeTrim(txtPass);

        if (u.isEmpty() || p.isEmpty()) {
            warn("Username và password không được để trống");
            return;
        }
        // (tuỳ chọn) ràng buộc đơn giản
        if (u.length() < 3) {
            warn("Username phải có ít nhất 3 ký tự");
            return;
        }
        if (p.length() < 3) {
            warn("Password phải có ít nhất 3 ký tự");
            return;
        }

        // Gửi lệnh đăng ký tới server
        App.get().send("REGISTER;" + u + ";" + p);

        // Đóng dialog – kết quả sẽ được App.onServerMessage xử lý (REGISTER_OK / ERROR;...)
        closeStage();
    }

    private String safeTrim(TextField tf) {
        return tf == null || tf.getText() == null ? "" : tf.getText().trim();
    }
    private String safeTrim(PasswordField pf) {
        return pf == null || pf.getText() == null ? "" : pf.getText().trim();
    }

    private void warn(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }

    private void closeStage() {
        Stage s = (Stage) (txtUser != null ? txtUser.getScene().getWindow()
                                           : btnRegister.getScene().getWindow());
        s.close();
    }
}
