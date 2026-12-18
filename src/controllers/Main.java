package controllers;

import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.StackPane;
import singui_front.model.User;
import singui_front.session.Session;
import singui_front.util.ComingSoonPopup;

/**
 * Controlador del layout principal (layout/main.fxml).
 *
 * Es la "carcasa" de la aplicación: menú lateral + top bar + contentArea.
 * Según la opción del menú, carga en contentArea el model correspondiente
 * de views/res/models (home, users, ...).
 *
 * Los datos del usuario se leen de {@link Session}; no se pasan entre pantallas.
 *
 * @author Victor
 * @version 1.0
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger("controllers.Main");

    // ---------- Nodos del FXML ----------

    /** Controlador del menú lateral incluido (fx:id="menu"). */
    @FXML private Menu menuController;
    /** Hueco central donde se cargan los models. */
    @FXML private StackPane contentArea;

    @FXML private MenuButton userMenu;
    @FXML private Label avatarInitials;

    /** Opción del menú que se está mostrando. */
    private Menu.Option current = Menu.Option.HOME;

    // ---------- Inicialización ----------

    /**
     * Comprueba la sesión, muestra el usuario y carga el inicio.
     */
    @FXML
    private void initialize() {
        LOGGER.info("Initializing main layout.");
        // Sin usuario en sesión no se puede entrar en Main.
        // runLater: durante initialize() la escena todavía no está en la ventana.
        if (!Session.isLoggedIn()) {
            Platform.runLater(this::navSignIn);
            return;
        }

        showUser(Session.getCurrentUser());

        // El menú avisa a este controlador cuando se pulsa una opción.
        menuController.setMain(this);
        menuController.setActive(Menu.Option.HOME);
        loadModel("home");
    }

    // ---------- Navegación entre models ----------

    /**
     * Cambia el contenido central según la opción del menú. Lo llama Menu.
     *
     * @param option opción pulsada en el menú
     */
    public void showSection(Menu.Option option) {
        switch (option) {
            case HOME:
                loadModel("home");
                current = option;
                break;
            case USERS:
                loadModel("users");
                current = option;
                break;
            default:
                comingSoon();
                menuController.setActive(current);   // la selección vuelve a donde estabas
        }
    }

    /**
     * Carga views/res/models/&lt;name&gt;.fxml en el hueco central.
     *
     * @param name nombre del fichero FXML sin extensión
     */
    private void loadModel(String name) {
        try {
            Node model = FXMLLoader.load(
                    getClass().getResource(SceneManager.MODELS_PATH + name + ".fxml"));
            contentArea.getChildren().setAll(model);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Could not load the model: " + name, e);
        }
    }

    // ---------- Datos del usuario ----------

    /**
     * Pinta nombre completo e iniciales en el menú de usuario.
     *
     * @param user usuario en sesión
     */
    private void showUser(User user) {
        String fullName = fullNameOf(user);
        userMenu.setText(fullName);
        avatarInitials.setText(initialsOf(user, fullName));
    }

    /**
     * "Nombre Apellido"; si faltan los dos, el email.
     *
     * @param user usuario en sesión
     * @return nombre a mostrar
     */
    private String fullNameOf(User user) {
        String first = "";
        String last = "";
        if (user.getFirstName() != null) {
            first = user.getFirstName().trim();
        }
        if (user.getLastName() != null) {
            last = user.getLastName().trim();
        }
        String full = (first + " " + last).trim();
        if (full.isEmpty()) {
            return user.getEmail();
        }
        return full;
    }

    /**
     * Iniciales de nombre y apellido ("John Smith" -&gt; "JS");
     * si no hay, las 2 primeras letras del texto alternativo.
     *
     * @param user usuario en sesión
     * @param fallback texto del que sacar las letras si no hay nombre y apellido
     * @return iniciales en mayúsculas
     */
    private String initialsOf(User user, String fallback) {
        String first = user.getFirstName();
        String last = user.getLastName();
        if (first != null && !first.trim().isEmpty() && last != null && !last.trim().isEmpty()) {
            return (first.trim().substring(0, 1) + last.trim().substring(0, 1)).toUpperCase();
        }
        return fallback.substring(0, Math.min(2, fallback.length())).toUpperCase();
    }

    // ---------- Menú de usuario ----------

    /**
     * Abre Change password. ChangePassword obtiene el usuario de Session.
     *
     * @param event evento de la opción del menú
     */
    @FXML
    private void handleChangePassword(ActionEvent event) {
        navChangePassword();
    }

    /**
     * Cierra la sesión y vuelve a Sign In.
     *
     * @param event evento de la opción del menú
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        LOGGER.info("Logout: " + Session.getCurrentUserEmail());
        Session.close();
        navSignIn();
    }

    // ---------- Navegación ----------

    private void navSignIn() {
        SceneManager.changeLayout("sign_in");
    }

    private void navChangePassword() {
        SceneManager.changeLayout("change_password");
    }

    // ---------- Acciones pendientes de implementar ----------

    /**
     * Notificaciones (pendiente de implementar).
     *
     * @param event evento del botón
     */
    @FXML
    private void handleNotifications(ActionEvent event) {
        comingSoon();
    }

    /**
     * Perfil (pendiente de implementar).
     *
     * @param event evento de la opción del menú
     */
    @FXML
    private void handleProfile(ActionEvent event) {
        comingSoon();
    }

    private void comingSoon() {
        ComingSoonPopup.show(userMenu);
    }
}
