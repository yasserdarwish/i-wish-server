/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.iwish.network.ServerManager;
import javafx.scene.control.ComboBox;
import com.iwish.model.Item;
import com.iwish.model.Response;
import com.iwish.service.ItemService;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * FXML Controller class
 *
 * @author Yasser
 * @author malak
 */
public class ItemCatalogController implements Initializable {

    @FXML
    private VBox root;
    @FXML
    private HBox adminHeader;
    @FXML
    private Label adminTitle;
    @FXML
    private Label serverStatusLabel;
    @FXML
    private Button startServerButton;
    @FXML
    private Button stopServerButton;
    @FXML
    private Button catalogTab;
    @FXML
    private ScrollPane adminScroll;
    @FXML
    private Label pageTitle;
    @FXML
    private Label pageSubtitle;
    @FXML
    private TextField itemNameField;
    @FXML
    private TextField itemPriceField;
    @FXML
    private TextField itemImageField;
    @FXML
    private Button addItemButton;
    @FXML
    private VBox catalogTable;
    @FXML
    private HBox serverStatusPill;
    @FXML
    private Button browseButton;
    @FXML
    private VBox catalogRows;
    @FXML
    private Label nameError;
    @FXML
    private Label priceError;
    @FXML
    private Label imageError;

    ServerManager serverManager = new ServerManager();

    private Item editingItem = null;
    private byte[] imageBytes;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        updateServerControls(true);
        Platform.runLater(() -> {
            Stage stage = (Stage) root.getScene().getWindow();
            stage.setOnCloseRequest(event -> {
                if (serverManager != null) {
                    serverManager.stopServer();
                    return;
                }
                Platform.exit();
            });
        });

    }

    private void updateServerControls(boolean stopped) {

        // Disable the entire catalog
        catalogTable.setDisable(stopped);
        itemNameField.setDisable(stopped);
        itemPriceField.setDisable(stopped);
        itemImageField.setDisable(stopped);
        browseButton.setDisable(stopped);
        addItemButton.setDisable(stopped);
    }

    @FXML
    private void onStart(ActionEvent event) {
        serverManager.startServer();
        updateServerControls(false);
        startServerButton.getStyleClass().setAll("admin-btn-stop");
        stopServerButton.getStyleClass().setAll("admin-btn-start");
        serverStatusPill.getStyleClass().setAll("status-pill", "status-running");

        serverStatusLabel.setText("Running · Port 5005");
        refreshCatalog();
        itemNameField.textProperty().addListener((o, a, b) -> hideFieldError(itemNameField, nameError));
        itemPriceField.textProperty().addListener((o, a, b) -> hideFieldError(itemPriceField, priceError));
        itemImageField.textProperty().addListener((o, a, b) -> hideFieldError(itemImageField, imageError));
    }

    @FXML
    private void onStop(ActionEvent event) {
        serverManager.stopServer();
        updateServerControls(true);
        startServerButton.getStyleClass().setAll("admin-btn-start");
        stopServerButton.getStyleClass().setAll("admin-btn-stop");

        serverStatusPill.getStyleClass().setAll("status-pill", "status-stopped");

        serverStatusLabel.setText("Stopped · Press Start");
    }

    private void refreshCatalog() {
        catalogRows.getChildren().clear();

        Response response;
        try {
            response = ItemService.getAllItems();
            if (response.isSuccess()) {

                JsonArray itemsArray = response.getData().getAsJsonArray("items");

                for (JsonElement element : itemsArray) {

                    Item item = new Gson().fromJson(element, Item.class);

                    catalogRows.getChildren().add(buildRows(item));
                }

            } else {

                showError(response.getMessage());

            }
        } catch (SQLException ex) {
            System.getLogger(ItemCatalogController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    private HBox buildRows(Item item) {
        Label name = new Label(item.getName());
        name.setAlignment(Pos.CENTER_LEFT);

        HBox nameBox = new HBox(12, buildThumb(item.getImage()), name);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        nameBox.setMinWidth(0);
        HBox.setHgrow(nameBox, Priority.ALWAYS);

        Label price = new Label("$" + (int) item.getPrice());
        price.getStyleClass().add("row-name");
        price.setAlignment(Pos.CENTER_LEFT);
        price.setMinWidth(120);
        price.setPrefWidth(120);
        price.setMaxWidth(120);

        Button edit = iconButton("icon-pencil", "btn-ghost");
        edit.setOnAction(e -> editItem(item));
        Button del = iconButton("icon-trash", "btn-danger");
        del.setOnAction(e -> deleteItem(item));
        for (Button b : new Button[]{edit, del}) {
            b.setMinSize(40, 40);
            b.setPrefSize(40, 40);
            b.setMaxSize(40, 40);
        }

        HBox actions = new HBox(8, edit, del);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setMinWidth(120);
        actions.setPrefWidth(120);
        actions.setMaxWidth(120);

        HBox row = new HBox(24, nameBox, price, actions);   // 190 became 24
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("table-row");
        return row;
    }

    private void deleteItem(Item item) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/DeleteCatalogItemDialog.fxml"));
            Parent root = loader.load();

            DeleteCatalogItemDialogController dialog = loader.getController();
            dialog.setItem(item, () -> {
                // runs after a successful delete
                if (editingItem != null && editingItem.getId() == item.getId()) {
                    editingItem = null;
                    addItemButton.setText("Add to catalog");
                    clearForm();
                }
                refreshCatalog();
            });

            Stage stage = new Stage(StageStyle.TRANSPARENT);
            stage.initModality(Modality.APPLICATION_MODAL);   // blocks the catalog window
            Window owner = itemNameField.getScene().getWindow();
            stage.setOnShown(e -> {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            });
            stage.initOwner(owner);
            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);

            stage.showAndWait();
        } catch (IOException e) {
            showError("Could not open the dialog: " + e.getMessage());
        }
    }

    private void editItem(Item item) {
        editingItem = item;
        itemNameField.setText(item.getName());
        itemPriceField.setText(String.valueOf(item.getPrice()));
        imageBytes = item.getImage();
        itemImageField.setText(imageBytes == null ? "" : "Current image");
        addItemButton.setText("Save changes");
    }

    @FXML
    private void onBrowseImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose item image");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp"));

        File file = fc.showOpenDialog(itemImageField.getScene().getWindow());
        if (file == null) {
            return;   // admin pressed Cancel
        }
        try {
            BufferedImage src = ImageIO.read(file);

            if (src == null) {
                showError("Please choose a PNG, JPG or GIF image.");
                return;
            }

            double scale = Math.min(1.0, 500.0 / Math.max(src.getWidth(), src.getHeight()));
            int w = Math.max(1, (int) (src.getWidth() * scale));
            int h = Math.max(1, (int) (src.getHeight() * scale));

            BufferedImage small = new BufferedImage(
                    w, h, BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g = small.createGraphics();

            g.drawImage(
                    src.getScaledInstance(w, h, java.awt.Image.SCALE_SMOOTH),
                    0, 0, java.awt.Color.WHITE, null
            );

            g.dispose();

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            ImageIO.write(small, "jpg", out);

            imageBytes = out.toByteArray();

            itemImageField.setText(file.getName());

        } catch (IOException e) {
            showError("Could not read image: " + e.getMessage());
        }
    }

    @FXML
    private void onAddToCatalog(ActionEvent event) {

        if (!validateFields()) {
            return;
        }
        String name = itemNameField.getText().trim();
        double price = Double.parseDouble(itemPriceField.getText().trim());
        Response response;
        try {
            if (editingItem == null) {
                response = ItemService.addItem(
                        new Item(0, name, price, imageBytes, null)
                );
            } else {

                editingItem.setName(name);
                editingItem.setPrice(price);
                editingItem.setImage(imageBytes);
                response = ItemService.updateItem(editingItem);

            }
            if (response.isSuccess()) {

                editingItem = null;
                addItemButton.setText("Add to catalog");

                clearForm();
                refreshCatalog();
                ServerManager.notifyCatalogChanged();

            } else {

                showError(response.getMessage());
            }

        } catch (Exception e) {

            showError("An unexpected error occurred. Please try again.");
            e.printStackTrace();
        }
    }

    // ---------- HELPERS ----------
    private Button iconButton(String iconClass, String variantClass) {
        Region icon = new Region();
        icon.getStyleClass().addAll("icon", iconClass);

        Button b = new Button();
        b.setGraphic(icon);
        b.getStyleClass().addAll("btn", variantClass);
        return b;
    }

    private void clearForm() {
        itemNameField.clear();
        itemPriceField.clear();
        itemImageField.clear();
        imageBytes = null;
    }

    private StackPane buildThumb(byte[] data) {
        final double SIZE = 44;
        Image img = loadImage(data);

        StackPane box = new StackPane();
        box.setMinSize(SIZE, SIZE);
        box.setPrefSize(SIZE, SIZE);
        box.setMaxSize(SIZE, SIZE);
        box.setStyle("-fx-background-color: #f1ecfb; -fx-background-radius: 10;");

        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(SIZE);
            iv.setFitHeight(SIZE);
            iv.setPreserveRatio(true);

            Rectangle clip = new Rectangle(SIZE, SIZE);
            clip.setArcWidth(20);
            clip.setArcHeight(20);
            box.setClip(clip);

            box.getChildren().add(iv);
            img.errorProperty().addListener((o, was, isError) -> {
                if (isError) {
                    box.getChildren().clear();
                }
            });

        }
        if (img != null && img.isError()) {
            return box;
        }
        return box;
    }

   private Image loadImage(byte[] data) {
    if (data == null || data.length == 0) {
        return null;
    }
    return new Image(new java.io.ByteArrayInputStream(data));
}

    private void showError(String msg) {
        Window owner = catalogRows.getScene().getWindow();
        AlertDialogController.showError(owner, "Error", msg);

    }

    private boolean validateFields() {
        clearErrors();
        boolean ok = true;

        String name = itemNameField.getText().trim();
        String priceText = itemPriceField.getText().trim().replace(',', '.');
        String img = itemImageField.getText().trim();

        // ---- name ----
        if (name.isEmpty()) {
            ok &= showFieldError(itemNameField, nameError, "Name is required");
        } else if (name.length() > 100) {
            ok &= showFieldError(itemNameField, nameError, "Name must be 100 characters or fewer");
        }

        // ---- price ----
        String priceMsg = null;
        if (priceText.isEmpty()) {
            priceMsg = "Price is required";
        } else if (!priceText.matches("\\d+(\\.\\d{1,2})?")) {
            priceMsg = "Enter a number with up to 2 decimals, e.g. 150 or 150.50";
        } else {
            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                priceMsg = "Price must be greater than 0";
            } else if (price > 1_000_000) {
                priceMsg = "Price is too large";
            }
        }
        if (priceMsg != null) {
            ok &= showFieldError(itemPriceField, priceError, priceMsg);
        }

        // ---- image ----
        if (imageBytes == null) {
            ok &= showFieldError(itemImageField, imageError, "Image is required. Use Browse.");
        }
        return ok;
    }

    private boolean showFieldError(TextField field, Label label, String message) {
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
        if (!field.getStyleClass().contains("field-error")) {
            field.getStyleClass().add("field-error");     // pink border from base.css
        }
        return false;
    }

    private void hideFieldError(TextField field, Label label) {
        label.setVisible(false);
        label.setManaged(false);
        field.getStyleClass().remove("field-error");
    }

    private void clearErrors() {
        hideFieldError(itemNameField, nameError);
        hideFieldError(itemPriceField, priceError);
        hideFieldError(itemImageField, imageError);
    }

}
