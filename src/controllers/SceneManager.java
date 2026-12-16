/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import singui_front.SingUI_Front;
import java.util.logging.Logger;

/**
 * @author Victor Muñoz
 */

// Class dedicated to make simple the navigation. Get and save the Stage one 
// single time, once the app is loaded. The controllers going to take the Stage from here.
public class SceneManager {
    
    private static final Logger LOGGER = Logger.getLogger(SceneManager.class.getName());

    public SceneManager() { }
  
    public static void changeView(String viewName){        
        try {
            // Get the path of view
            URL resource = SceneManager.class.getResource(
                "/views/res/models/" + viewName + ".fxml"
            );
            // Loader with the FXML to read
            FXMLLoader loader = new FXMLLoader(resource);
            // Get the root node on FXML view
            Parent root = loader.load();
            // Getting primary stage from SingUI_Front, also can use userMenu.getScene().getWindow()
            Stage stage = SingUI_Front.getPrimaryStage();
            // Getting Scene from root
            Scene scene = new Scene(root);
            // Loading scene on the stage
            stage.setScene(scene);
        } catch (IOException e) {
            LOGGER.severe("Could not load the view: " + viewName);
        }      
    }
}

/**
 * NO INITIALIZE NAVIGATION LOGIC:
 * 
* // Get the path of view
    URL resource = SceneManager.class.getResource(
        "/views/res/models/" + viewName + ".fxml"
    );
    // Loader with the FXML to read
    FXMLLoader loader = new FXMLLoader(resource);
    // Get the root node on FXML view
    Parent root = loader.load();
    // ChangePassword Controller created from loader
    ChangePassword changePasswordController = loader.getController(); 
    // Getting primary stage from SingUI_Front, also can use userMenu.getScene().getWindow()
    Stage stage = SingUI_Front.getPrimaryStage();
    //Pass Homes window to ChangePassword (Stage)
    changePasswordController.setStage(stage);
    //Initializing ChangePassword calling initStage()
    changePasswordController.initStage(root);
 */
