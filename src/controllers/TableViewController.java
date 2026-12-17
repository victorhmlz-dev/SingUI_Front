/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import jakarta.ws.rs.core.GenericType;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import newpackage.client.TableClient;
import singui_front.model.DmmTable;

/**
 *
 * @author javi
 */
public class TableViewController {
    @FXML
    private TableView tableView;
    @FXML
    private TableColumn idColumn;
    @FXML
    private TableColumn numberColumn;
    @FXML
    private TableColumn capacityColumn;
    @FXML
    private TableColumn locationColumn;
    @FXML
    private TableColumn statusColumn;
    @FXML
    private TableColumn orderIdColumn;
    
    
    private TableClient client;
    @FXML
    public void initialize(){
            this.idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            this.numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
            this.capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
            this.locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
            this.statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
            this.orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        
            client = new TableClient();
            List<DmmTable> tables = client.findAll_XML(new GenericType<List<DmmTable>>() {});
            ObservableList<DmmTable> dmmTable=FXCollections.observableArrayList(tables);
            this.tableView.setItems(dmmTable);
    }
}