package controllers;

import java.util.logging.Logger;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import singui_front.util.ComingSoonPopup;

/**
 * Controlador del menú lateral (menu.xml).
 *
 * Main lo incluye con:
 *   &lt;fx:include fx:id="menu" source="menu.xml"/&gt;
 * y recibe este controlador (nested controller) en el campo
 * {@code @FXML private Menu menuController;}. Después llama a
 * {@link #setMain(Main)} para que el menú le avise de la opción pulsada.
 *
 * @author Victor
 * @version 1.0
 */
public class Menu {

    private static final Logger LOGGER = Logger.getLogger("controllers.Menu");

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

    /** Controlador de la ventana que contiene el menú (lo pone Main). */
    private Main main;

    /** Asocia el manejador que impide dejar el menú sin ninguna opción marcada. */
    @FXML
    private void initialize() {
        navGroup.selectedToggleProperty().addListener(this::handleSelectionChanged);
    }

    /**
     * Guarda el controlador Main para avisarle de la opción pulsada.
     *
     * @param main controlador del layout principal
     */
    public void setMain(Main main) {
        this.main = main;
    }

    /**
     * Marca como seleccionada la opción indicada.
     *
     * @param option opción a marcar
     */
    public void setActive(Option option) {
        switch (option) {
            case HOME:
                navHome.setSelected(true);
                break;
            case RESTAURANTS:
                navRestaurants.setSelected(true);
                break;
            case RESERVATIONS:
                navReservations.setSelected(true);
                break;
            case ORDERS:
                navOrders.setSelected(true);
                break;
            case PRODUCTS:
                navProducts.setSelected(true);
                break;
            case USERS:
                navUsers.setSelected(true);
                break;
            case REPORTS:
                navReports.setSelected(true);
                break;
            case SETTINGS:
                navSettings.setSelected(true);
                break;
        }
    }

    /**
     * Si se pulsa la opción que ya estaba marcada, el ToggleGroup la desmarca.
     * Aquí se vuelve a marcar para que siempre haya una opción seleccionada.
     *
     * @param observable propiedad observada (opción seleccionada)
     * @param oldValue opción seleccionada antes
     * @param newValue opción seleccionada ahora
     */
    private void handleSelectionChanged(ObservableValue observable, Object oldValue, Object newValue) {
        if (newValue == null && oldValue != null) {
            ((Toggle) oldValue).setSelected(true);
        }
    }

    // ---------- Eventos ----------

    /**
     * Averigua qué botón se ha pulsado y se lo comunica a Main.
     *
     * @param event evento del botón pulsado
     */
    @FXML
    private void handleNavigation(ActionEvent event) {
        Object source = event.getSource();
        Option option;
        if (source == navHome) {
            option = Option.HOME;
        } else if (source == navRestaurants) {
            option = Option.RESTAURANTS;
        } else if (source == navReservations) {
            option = Option.RESERVATIONS;
        } else if (source == navOrders) {
            option = Option.ORDERS;
        } else if (source == navProducts) {
            option = Option.PRODUCTS;
        } else if (source == navUsers) {
            option = Option.USERS;
        } else if (source == navReports) {
            option = Option.REPORTS;
        } else {
            option = Option.SETTINGS;
        }
        LOGGER.info("Menu option pressed: " + option);

        if (main != null) {
            main.showSection(option);
        } else {
            ComingSoonPopup.show(navHome);
        }
    }

    /**
     * Botón "Descubrir" del menú (pendiente de implementar).
     *
     * @param event evento del botón
     */
    @FXML
    private void handleDiscover(ActionEvent event) {
        ComingSoonPopup.show(navHome);
    }
}
