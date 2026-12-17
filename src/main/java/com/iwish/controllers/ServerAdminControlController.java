/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class ServerAdminControlController implements Initializable {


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
    private VBox directoryPanel;
    @FXML
    private TextField newUserNameField;
    @FXML
    private TextField newUserEmailField;
    @FXML
    private Button addUserButton;
    @FXML
    private VBox userTable;
    @FXML
    private HBox userMalak;
    @FXML
    private Label statusMalak;
    @FXML
    private Button deleteMalak;
    @FXML
    private HBox userAhmed;
    @FXML
    private Label statusAhmed;
    @FXML
    private Button deleteAhmed;
    @FXML
    private HBox userOmar;
    @FXML
    private Label statusOmar;
    @FXML
    private Button deleteOmar;
    @FXML
    private HBox userNoura;
    @FXML
    private Label statusNoura;
    @FXML
    private Button deleteNoura;
    @FXML
    private HBox userMariam;
    @FXML
    private Label statusMariam;
    @FXML
    private Button deleteMariam;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
