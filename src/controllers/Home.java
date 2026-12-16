package controllers;

import java.io.IOException;
import java.net.URL;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import singui_front.model.User;
import singui_front.session.Session;
import singui_front.util.ComingSoonPopup;
import java.util.logging.Level;
import java.util.logging.Logger;
import singui_front.SingUI_Front;

/**
 * Controlador del panel principal (home.fxml).
 *
 * Los datos del usuario se leen de {@link Session}; no se pasan entre pantallas.
 */
public class Home {
    private static final Logger LOGGER = Logger.getLogger(Home.class.getName());
    
    // ---------- Nodos del FXML ----------

    /** Controlador del menú lateral incluido (fx:id="menu"). */
    @FXML private Menu menuController;
    @FXML private ComboBox<String> periodCombo;
    @FXML private AreaChart<String, Number> activityChart;
    @FXML private NumberAxis yAxis;

    @FXML private MenuButton userMenu;
    @FXML private Label avatarInitials;

    // ---------- Inicialización ----------

    @FXML
    private void initialize() {
        // If is any user logged, Home never give access
        // Using runLater because while initialize() the scene doesnt exist.
        if (!Session.isLoggedIn()) {
            Platform.runLater(this::navSignIn);
            return;
        }

        showUser(Session.getCurrentUser());

        // Opción activa del menú lateral.
        menuController.setActive(Menu.Option.HOME);

        // Eje Y en miles: 1000 -> "1k".
        yAxis.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number n) {
                return n.intValue() == 0 ? "0" : (n.intValue() / 1000) + "k";
            }

            @Override
            public Number fromString(String s) {
                return null;   // el eje no se edita
            }
        });

        loadChart();
    }
    
    // ---------- User format ----------

    /** Pinta nombre completo e iniciales en el menú de usuario. */
    private void showUser(User user) {
        String fullName = fullNameOf(user);
        userMenu.setText(fullName);
        avatarInitials.setText(initialsOf(user, fullName));
    }

    /** "Nombre Apellido"; si faltan los dos, el email. */
    private String fullNameOf(User user) {
        String first = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String last  = user.getLastName()  == null ? "" : user.getLastName().trim();
        String full  = (first + " " + last).trim();
        return full.isEmpty() ? user.getEmail() : full;
    }

    /** Iniciales de nombre y apellido ("John Smith" -> "JS"); si no hay, las 2 primeras letras. */
    private String initialsOf(User user, String fallback) {
        String first = user.getFirstName();
        String last  = user.getLastName();
        if (first != null && !first.isBlank() && last != null && !last.isBlank()) {
            return (first.trim().substring(0, 1) + last.trim().substring(0, 1)).toUpperCase();
        }
        return fallback.substring(0, Math.min(2, fallback.length())).toUpperCase();
    }

    // ---------- Gráfica (datos de ejemplo) ----------

    private void loadChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        int[] values  = {950, 1900, 2350, 2450, 1950, 2550, 2950};
        for (int i = 0; i < days.length; i++) {
            series.getData().add(new XYChart.Data<>(days[i], values[i]));
        }
        activityChart.getData().setAll(series);

        // Resaltar el último punto de la serie.
        XYChart.Data<String, Number> last = series.getData().get(series.getData().size() - 1);
        if (last.getNode() != null) {
            last.getNode().getStyleClass().add("last-point");
        }
    }

    // ----------User menu ----------

    /** Abre Change password. ChangePassword obtiene el usuario de Session. */
    @FXML
    private void handleChangePassword(ActionEvent event) {
        navChangePassword();
    }

    /** Cierra la sesión y vuelve a Sign In. */
    @FXML
    private void handleLogout(ActionEvent event) {
        Session.close();
        navSignIn();
    }
    
   //----------- Navigation ------------
    private void navSignIn(){
        String view = "sign_in";
        SceneManager.changeView(view);
    }
    
    private void navChangePassword(){
        String view = "change_password";
        SceneManager.changeView(view);
    }

    // ---------- Acciones pendientes de implementar(Será SCHINCHAN)----------

    @FXML private void handleNotifications(ActionEvent event)       { comingSoon(); }
    @FXML private void handleProfile(ActionEvent event)             { comingSoon(); }
    @FXML private void handleDemo(ActionEvent event)                { comingSoon(); }
    @FXML private void handleLearnMore(ActionEvent event)           { comingSoon(); }
    @FXML private void handleKnowMore(ActionEvent event)            { comingSoon(); }
    @FXML private void handleFeatureReservations(MouseEvent event)  { comingSoon(); }
    @FXML private void handleFeatureOrders(MouseEvent event)        { comingSoon(); }
    @FXML private void handleFeatureReports(MouseEvent event)       { comingSoon(); }
    @FXML private void handleFeatureAll(MouseEvent event)           { comingSoon(); }

    private void comingSoon() {
        ComingSoonPopup.show(userMenu);
    }
}