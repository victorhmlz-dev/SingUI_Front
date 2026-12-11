/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import singui_front.session.Session;

/**
 *
 * @author javi
 */
public class MenuBar {
    @FXML
    MenuItem miInicio;
    
    public void handlerirInicio(ActionEvent event){
        //sacar una alerta
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Bienvenido a la aplicación Inicio!");
        alert.showAndWait();
    }
    
    @FXML
    MenuItem miSalir;
    //metodo para salir de la aplicacion 
    public void salir(ActionEvent event){
        //cerrar la ventana
        Platform.exit();       
    }
    
    @FXML
    MenuItem micerrarSesion;
    public void cerrarSesion(ActionEvent action){
        //cerrar ventana actual
        
        
    }
}
