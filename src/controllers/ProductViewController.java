/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import newpackage.client.ProductClient;
import singui_front.model.DmmProduct;

/**
 *
 * @author Teo
 */
public class ProductViewController {
    @FXML
    private TableView tableView;
    @FXML
    private TableColumn idColumn;
    @FXML
    private TableColumn nameColumn;
    @FXML
    private TableColumn descriptionColumn;
    @FXML
    private TableColumn priceColumn;
    @FXML
    private TableColumn categoryColumn;
    @FXML
    private TableColumn disponibilityColumn;

    private ProductClient client;

    @FXML
    public void initialize() {
        this.idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        this.nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        this.descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        this.priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        this.categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        this.disponibilityColumn.setCellValueFactory(new PropertyValueFactory<>("disponibility"));

        client = new ProductClient();
        DmmProduct[] products = client.findAll_XML(DmmProduct[].class);
        ObservableList<DmmProduct> dmmProduct = FXCollections.observableArrayList(products);
        this.tableView.setItems(dmmProduct);
    }
}