package com.quang.httpserver.gui;

import com.quang.httpserver.config.ServerConfig;
import com.quang.httpserver.server.HttpServer;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;

public class ServerControlController {

    @FXML private TextField portField;
    @FXML private TextField rootField;
    @FXML private Label statusLabel;
    @FXML private Button startButton;
    @FXML private Button stopButton;

    private Thread serverThread;
    private HttpServer httpServer;

    @FXML
    private void onBrowse() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Web Root Folder");

        File dir = chooser.showDialog(new Stage());
        if (dir != null) {
            rootField.setText(dir.getAbsolutePath());
        }
    }

    @FXML
    private void onStart() {
        try {
            int port = Integer.parseInt(portField.getText());
            String root = rootField.getText();

            if (root.isEmpty()) {
                alert("Missing Root Folder", "Please choose the www root folder!");
                return;
            }

            // Lưu config server
            ServerConfig.PORT = port;
            ServerConfig.ROOT = root;

            httpServer = new HttpServer(port);

            serverThread = new Thread(httpServer::start);
            serverThread.setDaemon(true);
            serverThread.start();

            statusLabel.setText("Status: RUNNING (Port " + port + ")");
            startButton.setDisable(true);
            stopButton.setDisable(false);

        } catch (Exception e) {
            alert("Error", "Start server failed:\n" + e.getMessage());
        }
    }

    @FXML
    private void onStop() {
        try {
            if (httpServer != null) {
                httpServer.stop();
            }

            statusLabel.setText("Status: STOPPED");
            startButton.setDisable(false);
            stopButton.setDisable(true);

        } catch (Exception e) {
            alert("Error", "Stop server failed:\n" + e.getMessage());
        }
    }

    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
