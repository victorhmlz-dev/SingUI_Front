package controllers;

import java.util.Map;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import singui_front.util.ComingSoonPopup;

/**
 * Controlador reutilizable del menú lateral (menu.xml).
 *
 * Cada ventana lo incluye con:
 *   &lt;fx:include fx:id="menu" source="menu.xml"/&gt;
 * y recibe este controlador en un campo {@code @FXML private Menu menuController;}.
 */
public class Menu {

    /** Opciones del menú. */
    public enum Option { HOME, RESTAURANTS, RESERVATIONS, ORDERS, PRODUCTS, USERS, REPORTS, SETTINGS }

    @FXML private ToggleGroup navGroup;
    @FXML private ToggleButton navHome;
    @FXML private ToggleButton navRestaurants;
    @FXML private ToggleButton navReservations;
    @FXML private ToggleButton navOrders;
    @FXML private ToggleButton navProducts;
    @FXML private ToggleButton navUsers;
    @FXML private ToggleButton navReports;
    @FXML private ToggleButton navSettings;

    private Map<Option, ToggleButton> buttons;

    @FXML
    private void initialize() {
        buttons = Map.of(
                Option.HOME, navHome,
                Option.RESTAURANTS, navRestaurants,
                Option.RESERVATIONS, navReservations,
                Option.ORDERS, navOrders,
                Option.PRODUCTS, navProducts,
                Option.USERS, navUsers,
                Option.REPORTS, navReports,
                Option.SETTINGS, navSettings);

        // Siempre tiene que haber una opción seleccionada.
        navGroup.selectedToggleProperty().addListener(this::keepSelection);
    }

    /** Marca la opción activa de la ventana que incluye el menú. */
    public void setActive(Option option) {
        buttons.get(option).setSelected(true);
    }

    private void keepSelection(ObservableValue<? extends Toggle> obs,
                               Toggle oldToggle, Toggle newToggle) {
        if (newToggle == null && oldToggle != null) {
            oldToggle.setSelected(true);
        }
    }

    // ---------- Eventos ----------

    @FXML
    private void handleNavigation(ActionEvent event) {
        ComingSoonPopup.show(navHome);
    }

    @FXML
    private void handleDiscover(ActionEvent event) {
        ComingSoonPopup.show(navHome);
    }
}
