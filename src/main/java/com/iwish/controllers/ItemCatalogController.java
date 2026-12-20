/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.network.ServerManager;

import javafx.scene.control.ComboBox;
import com.iwish.model.Item;
import com.iwish.service.ItemService;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.ResourceBundle;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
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
    private Button controlTab;
    @FXML
    private Button catalogTab;
    @FXML
    private Button downloadPngsButton;
    @FXML
    private Button clientAppButton;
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
    private ComboBox<?> itemCategoryCombo;
    @FXML
    private TextField itemPriceField;
    @FXML
    private TextField itemImageField;
    @FXML
    private Button addItemButton;
    @FXML
    private TextField catalogSearchField;
    @FXML
    private VBox catalogTable;
    @FXML
    private HBox itemHeadphones;
    @FXML
    private Button editHeadphones;
    @FXML
    private Button deleteHeadphones;
    @FXML
    private HBox itemBackpack;
    @FXML
    private Button editBackpack;
    @FXML
    private Button deleteBackpack;
    @FXML
    private HBox itemLamp;
    @FXML
    private Button editLamp;
    @FXML
    private Button deleteLamp;
    @FXML
    private HBox itemBooks;
    @FXML
    private Button editBooks;
    @FXML
    private Button deleteBooks;
    @FXML
    private HBox itemWatch;
    @FXML
    private Button editWatch;
    @FXML
    private Button deleteWatch;
    @FXML
    private Region statusDot;
    @FXML
    private HBox serverStatusPill;
    
    private Button browseButton;
    @FXML
    private Button addItemButton;
    @FXML
    private VBox catalogTable;
    @FXML
    private VBox catalogRows;
    @FXML 
    private Label nameError;
    @FXML 
    private Label priceError;
    @FXML 
    private Label imageError;

    ServerManager serverManager = new ServerManager();
  
    private Item editingItem=null; 
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refreshCatalog();
        itemNameField.textProperty().addListener((o, a, b) -> hideFieldError(itemNameField, nameError));
        itemPriceField.textProperty().addListener((o, a, b) -> hideFieldError(itemPriceField, priceError));
        itemImageField.textProperty().addListener((o, a, b) -> hideFieldError(itemImageField, imageError));
    }    
  
    @FXML
    private void btnStopServer(ActionEvent event) {
        serverManager.stopServer();
        
        startServerButton.getStyleClass().setAll("admin-btn-stop");
        stopServerButton.getStyleClass().setAll("admin-btn-start");
        
        serverStatusPill.getStyleClass().setAll("status-pill","status-stopped");
        
        serverStatusLabel.setText("Stopped · Press Start");
    }
    
    
    @FXML
    private void onStart(ActionEvent event) {
        serverManager.startServer();
        
        startServerButton.getStyleClass().setAll("admin-btn-start");
        stopServerButton.getStyleClass().setAll("admin-btn-stop");
        
        serverStatusPill.getStyleClass().setAll("status-pill","status-running");
        
        serverStatusLabel.setText("Running · Port 5005");
    }

    @FXML
    private void onStop(ActionEvent event) {
           serverManager.stopServer();
        
        startServerButton.getStyleClass().setAll("admin-btn-stop");
        stopServerButton.getStyleClass().setAll("admin-btn-start");
        
        serverStatusPill.getStyleClass().setAll("status-pill","status-stopped");
        
        serverStatusLabel.setText("Stopped · Press Start");
    }
    
   private void refreshCatalog()
   {
       catalogRows.getChildren().clear();
       
       try
       {
           for(Item item: ItemService.getAllItems())
           {
               catalogRows.getChildren().add(buildRows(item));
           }
       } catch (SQLException ex) {
            System.getLogger(ItemCatalogController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
   }
   private HBox buildRows(Item item)
    {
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
            stage.setX(owner.getX() + (owner.getWidth()  - stage.getWidth())  / 2);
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
    private void editItem(Item item)
    {
        editingItem = item;
        itemNameField.setText(item.getName());
        itemPriceField.setText(String.valueOf(item.getPrice()));
        itemImageField.setText(item.getImage() == null ? "" : item.getImage());
        addItemButton.setText("Save changes");
    }
    @FXML
    private void onBrowseImage(ActionEvent event) {
         FileChooser fc = new FileChooser();
        fc.setTitle("Choose item image");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));

        File file = fc.showOpenDialog(itemImageField.getScene().getWindow());
        if (file == null) return;   // admin pressed Cancel

        try {
            Path dir = Paths.get("images");
            Files.createDirectories(dir);
            String filename = System.currentTimeMillis() + "_" + file.getName();

            Path target = dir.resolve(filename);

            Files.copy(file.toPath(), target, StandardCopyOption.REPLACE_EXISTING);

            itemImageField.setText(filename);
        } catch (IOException e) {
            showError("Could not copy image: " + e.getMessage());
        }
    }
    @FXML
    private void onAddToCatalog(ActionEvent event) {
        
        if(!validateFields()) return;
        String name = itemNameField.getText().trim();
        String img = itemImageField.getText().trim();
        double price=Double.parseDouble(itemPriceField.getText().trim());
        

        try {
            if (editingItem == null) {
                ItemService.addItem(new Item(0, name, price, img, null));   // path = null
            } else {
                editingItem.setName(name);
                editingItem.setPrice(price);
                editingItem.setImage(img);
                ItemService.updateItem(editingItem);
                editingItem = null;
                addItemButton.setText("Add to catalog");
            }
            clearForm();
            refreshCatalog();
        } catch (SQLException e) {
            showError("ItemService error: " + e.getMessage());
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
    }
    private StackPane buildThumb(String path) {
    final double SIZE = 44;

    StackPane box = new StackPane();
    box.setMinSize(SIZE, SIZE);
    box.setPrefSize(SIZE, SIZE);
    box.setMaxSize(SIZE, SIZE);
    box.setStyle("-fx-background-color: #f1ecfb; -fx-background-radius: 10;");

    Image img = loadImage(path, SIZE);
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
            if (isError) box.getChildren().clear();   
        });
        
    }
    if (img != null && img.isError()) return box;   
    return box;
}
    private Image loadImage(String s, double size) {
        if (s == null || s.isBlank()) return null;

        String url;
        if (s.startsWith("http")) {
            url = s;                                 
        } else {
            File f = new File(s);                    
            if (!f.exists()) return null;
            url = f.toURI().toString();               
        }
        return new Image(url, size * 2, size * 2, true, true, true);
    }
    private void showError(String msg) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(null);
    alert.setContentText(msg);
    
    }
    private boolean validateFields() {
    clearErrors();
    boolean ok = true;

    String name      = itemNameField.getText().trim();
    String priceText = itemPriceField.getText().trim().replace(',', '.');
    String img       = itemImageField.getText().trim();

    // ---- name ----
    if (name.isEmpty())
        ok &= showFieldError(itemNameField, nameError, "Name is required");
    else if (name.length() > 100)
        ok &= showFieldError(itemNameField, nameError, "Name must be 100 characters or fewer");

    // ---- price ----
    String priceMsg = null;
    if (priceText.isEmpty()) {
        priceMsg = "Price is required";
    } else if (!priceText.matches("\\d+(\\.\\d{1,2})?")) {
        priceMsg = "Enter a number with up to 2 decimals, e.g. 150 or 150.50";
    } else {
        double price = Double.parseDouble(priceText);
        if (price <= 0)              priceMsg = "Price must be greater than 0";
        else if (price > 1_000_000)  priceMsg = "Price is too large";
    }
    if (priceMsg != null)
        ok &= showFieldError(itemPriceField, priceError, priceMsg);
    
      // ---- image ----
     if (img.isEmpty()) {
        ok &= showFieldError(itemImageField, imageError, "Image is required. Use Browse or paste a link.");
    } else {
        boolean isWeb = img.startsWith("http://") || img.startsWith("https://");
        if (img.length() > 500)
            ok &= showFieldError(itemImageField, imageError, "Image path is too long");
        else if (!isWeb && !new File(img).isFile())
            ok &= showFieldError(itemImageField, imageError, "File not found. Use Browse or a valid link.");
    }
    return ok;
}
    private boolean showFieldError(TextField field, Label label, String message) {
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
        if (!field.getStyleClass().contains("field-error"))
            field.getStyleClass().add("field-error");     // pink border from base.css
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
