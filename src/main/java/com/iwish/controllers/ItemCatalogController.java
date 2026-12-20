/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.network.ServerManager;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author Yasser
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
    
    ServerManager serverManager = new ServerManager();
    @FXML
    private HBox serverStatusPill;
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void btnStartServer(ActionEvent event) {
        serverManager.startServer();
        
        startServerButton.getStyleClass().setAll("admin-btn-start");
        stopServerButton.getStyleClass().setAll("admin-btn-stop");
        
        serverStatusPill.getStyleClass().setAll("status-pill","status-running");
        
        serverStatusLabel.setText("Running · Port 5005");
    }

    @FXML
    private void btnStopServer(ActionEvent event) {
        serverManager.stopServer();
        
        startServerButton.getStyleClass().setAll("admin-btn-stop");
        stopServerButton.getStyleClass().setAll("admin-btn-start");
        
        serverStatusPill.getStyleClass().setAll("status-pill","status-stopped");
        
        serverStatusLabel.setText("Stopped · Press Start");
    }
    
}
