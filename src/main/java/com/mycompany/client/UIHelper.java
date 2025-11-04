package com.mycompany.client;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.stage.Window;

public class UIHelper {

    private static void baseStyle(DialogPane pane) {
        pane.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #FAF3E0, #E8E3D0);" +
            "-fx-border-color: #38512F;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );
    }

    private static Button styleBtn(Button b, boolean primary) {
        if (primary) {
            b.setStyle("-fx-background-color: #38512F; -fx-text-fill: white; -fx-font-weight: 600; -fx-background-radius: 10; -fx-padding: 6 16;");
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #4A6F3C; -fx-text-fill: white; -fx-font-weight: 600; -fx-background-radius: 10; -fx-padding: 6 16;"));
            b.setOnMouseExited (e -> b.setStyle("-fx-background-color: #38512F; -fx-text-fill: white; -fx-font-weight: 600; -fx-background-radius: 10; -fx-padding: 6 16;"));
        } else {
            b.setStyle("-fx-background-color: transparent; -fx-text-fill: #38512F; -fx-font-weight: 600; -fx-background-radius: 10; -fx-padding: 6 16; -fx-border-color:#38512F; -fx-border-radius:10;");
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #EDE7D9; -fx-text-fill: #38512F; -fx-font-weight: 600; -fx-background-radius: 10; -fx-padding: 6 16; -fx-border-color:#38512F; -fx-border-radius:10;"));
            b.setOnMouseExited (e -> b.setStyle("-fx-background-color: transparent; -fx-text-fill: #38512F; -fx-font-weight: 600; -fx-background-radius: 10; -fx-padding: 6 16; -fx-border-color:#38512F; -fx-border-radius:10;"));
        }
        return b;
    }

    private static Node messageNode(String msg) {
        Label lbl = new Label(msg);
        lbl.setWrapText(true);
        lbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #2E2E2E;");
        VBox box = new VBox(12, lbl);
        box.setPadding(new Insets(18, 22, 10, 22));
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static void info(Window owner, String title, String message) {
        Dialog<Void> d = new Dialog<>();
        if (owner != null) d.initOwner(owner);
        d.initModality(Modality.APPLICATION_MODAL);
        d.initStyle(StageStyle.UNDECORATED);
        d.setTitle(title);
        d.setHeaderText(null);

        d.getDialogPane().setContent(messageNode(message));
        d.getDialogPane().getButtonTypes().add(ButtonType.OK);
        baseStyle(d.getDialogPane());

        Button ok = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        styleBtn(ok, true);
        d.showAndWait();
    }

    public static void error(Window owner, String title, String message) {
        Dialog<Void> d = new Dialog<>();
        if (owner != null) d.initOwner(owner);
        d.initModality(Modality.APPLICATION_MODAL);
        d.initStyle(StageStyle.UNDECORATED);
        d.setTitle(title);
        d.setHeaderText(null);

        Node node = messageNode(message);
        ((VBox)node).setStyle("-fx-background-color: rgba(255,0,0,0.04); -fx-background-radius: 10;");
        d.getDialogPane().setContent(node);

        d.getDialogPane().getButtonTypes().add(ButtonType.OK);
        baseStyle(d.getDialogPane());

        Button ok = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        styleBtn(ok, true);
        d.showAndWait();
    }

    /** Trả về true nếu người dùng chọn OK, false nếu Cancel */
    public static boolean confirm(Window owner, String title, String message, String okText, String cancelText) {
        Dialog<Boolean> d = new Dialog<>();
        if (owner != null) d.initOwner(owner);
        d.initModality(Modality.APPLICATION_MODAL);
        d.initStyle(StageStyle.UNDECORATED);
        d.setTitle(title);
        d.setHeaderText(null);

        d.getDialogPane().setContent(messageNode(message));
        baseStyle(d.getDialogPane());

        ButtonType okType = new ButtonType(okText == null ? "OK" : okText, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType(cancelText == null ? "Hủy" : cancelText, ButtonBar.ButtonData.CANCEL_CLOSE);
        d.getDialogPane().getButtonTypes().addAll(okType, cancelType);

        // Style nút
        Button okBtn = (Button) d.getDialogPane().lookupButton(okType);
        Button cancelBtn = (Button) d.getDialogPane().lookupButton(cancelType);
        styleBtn(okBtn, true);
        styleBtn(cancelBtn, false);

        d.setResultConverter(bt -> bt == okType);
        return d.showAndWait().orElse(false);
    }
}
