/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.text.Font;

public class LoginController implements Initializable {

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Button btnLogin;
    @FXML private Button btnRegister;
    
    private App app;
    public void setApp(App app) { this.app = app; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Đăng nhập
        btnLogin.setOnAction(e -> {
            String u = txtUser.getText() == null ? "" : txtUser.getText().trim();
            String p = txtPass.getText() == null ? "" : txtPass.getText().trim();
            if (u.isEmpty() || p.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Username và Password không được rỗng").showAndWait();
                return;
            }
            App.get().send("LOGIN;" + u + ";" + p);
        });

        // Mở cửa sổ Register (register.fxml)
        btnRegister.setOnAction(e -> {
                App.get().showRegister();
        });
    }
   
      


}
