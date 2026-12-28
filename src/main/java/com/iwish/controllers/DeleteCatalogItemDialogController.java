/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.model.Item;
import com.iwish.model.Response;
import com.iwish.network.ServerManager;
import com.iwish.service.ItemService;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * FXML Controller class
 *
 * @author malak
 */
public class DeleteCatalogItemDialogController implements Initializable {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogTitle;
    @FXML
    private Label dialogSubtitle;
    @FXML
    private Button cancelButton;
    @FXML
    private Button deleteItemButton;
    /**
     * Initializes the controller class.
     */
    private Item item;
    private Runnable onDeleted;   // runs after a successful delete

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Esc closes the dialog (the scene exists only after the window is built)
        dialogCard.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null) {
                scene.setOnKeyPressed(e -> {
                    if (e.getCode() == KeyCode.ESCAPE) {
                        close();
                    }
                });
            }
        });
    }

    /**
     * Called by the catalog controller right after the FXML is loaded.
     */
    public void setItem(Item item, Runnable onDeleted) {
        this.item = item;
        this.onDeleted = onDeleted;
        dialogSubtitle.setText("\"" + item.getName() + "\" will be removed from the catalog.");
    }

    @FXML
    private void onCancel(ActionEvent event) {
        close();
    }

    @FXML
    private void onDelete(ActionEvent event) {
        Response response;
        try {
            response = ItemService.deleteItem(item.getId());
            if (response.isSuccess()) {
                ServerManager.notifyCatalogChanged();

                if (onDeleted != null) {
                    onDeleted.run();
                }

                close();

            } else {

                Window owner = dialogCard.getScene().getWindow();
                AlertDialogController.showError(owner, "Error", response.getMessage());
                close();

            }
        } catch (SQLException ex) {
            System.getLogger(DeleteCatalogItemDialogController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void close() {
        Window w = dialogCard.getScene().getWindow();
        w.hide();
    }

    // ---------- HELPERS ----------
    private void deleteImageFile(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return;
        }
        if (imagePath.startsWith("http")) {
            return;            // web link, nothing on disk
        }
        try {
            Path imagesDir = Paths.get("images").toAbsolutePath().normalize();
            Path file = Paths.get(imagePath).toAbsolutePath().normalize();

            if (!file.startsWith(imagesDir)) {
                return;         // never delete outside images/
            }
            Files.deleteIfExists(file);
        } catch (IOException | InvalidPathException e) {
            System.err.println("Could not delete image: " + e.getMessage());   // do not block the delete
        }
    }
}
