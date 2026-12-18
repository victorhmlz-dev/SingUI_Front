package controllers;

import SignUI_Front.client.UserRESTClient;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.GenericType;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import singui_front.model.User;
import singui_front.session.Session;

/**
 * Controlador de la ventana de inicio de sesión (sign_in.fxml).
 *
 * Flujo:
 *   1. Valida email y contraseña en el cliente (SI-05, SI-06, SI-07).
 *   2. Pide el usuario al backend por email (SI-04).
 *   3. Si existe y la contraseña coincide, lo guarda en {@link Session}
 *      y navega a Main.
 *
 * @author javi
 * @version 1.0
 */
public class SignIn {

    private static final Logger LOGGER = Logger.getLogger("controllers.SignIn");

    /** Formato de email: usuario@dominio.ext (extensión de al menos 2 letras). */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}$");

    private static final String MAIN_FXML    = "/views/res/layout/main.fxml";
    private static final String SIGN_UP_FXML = "/views/res/layout/sign_up.fxml";

    // ---------- Nodos del FXML ----------

    @FXML private HBox emailContainer;
    @FXML private TextField emailField;

    @FXML private HBox passwordContainer;
    @FXML private PasswordField passwordField;        // contraseña oculta
    @FXML private TextField passwordVisibleField;     // contraseña visible
    @FXML private ToggleButton passwordToggle;        // botón del ojo

    @FXML private Hyperlink forgotPasswordLink;
    @FXML private Label errorLabel;
    @FXML private Button signInButton;
    @FXML private Hyperlink signUpLink;

    // ---------- Inicialización ----------

    /**
     * Asocia los manejadores de eventos y deja la ventana en su estado inicial.
     */
    @FXML
    public void initialize() {
        LOGGER.info("Initializing sign in.");
        clearError();

        // Mostrar/ocultar contraseña. Los dos campos comparten el mismo texto.
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        showPassword(false);
        passwordToggle.setOnAction(this::handlePasswordToggle);

        // Al escribir, se oculta el error y se quitan los bordes rojos (SI-03).
        emailField.textProperty().addListener(this::handleTextChanged);
        passwordField.textProperty().addListener(this::handleTextChanged);

        // Foco inicial en el email (SI-02). runLater: la escena aún no está montada.
        Platform.runLater(this::focusEmail);
    }

    // ---------- Manejadores de eventos ----------

    /**
     * Al cambiar el texto de cualquier campo se oculta el mensaje de error.
     *
     * @param observable propiedad text del campo
     * @param oldValue texto anterior
     * @param newValue texto nuevo
     */
    private void handleTextChanged(ObservableValue observable, Object oldValue, Object newValue) {
        clearError();
    }

    /**
     * Botón del ojo: muestra u oculta la contraseña.
     *
     * @param event evento del ToggleButton
     */
    private void handlePasswordToggle(ActionEvent event) {
        showPassword(passwordToggle.isSelected());
        focusPassword();
        if (passwordToggle.isSelected()) {
            passwordVisibleField.positionCaret(passwordVisibleField.getText().length());
        } else {
            passwordField.positionCaret(passwordField.getText().length());
        }
    }

    /**
     * Valida los campos y autentica contra el backend REST.
     *
     * @param event evento del botón Sign In
     */
    @FXML
    public void handleSignIn(ActionEvent event) {
        clearError();

        String email = "";
        if (emailField.getText() != null) {
            email = emailField.getText().trim().toLowerCase();
        }
        String password = passwordField.getText();

        // 1. Email vacío (SI-05)
        if (email.isEmpty()) {
            failOn(emailContainer, "Please enter your email.");
            emailField.requestFocus();
            return;
        }

        // 2. Formato de email (SI-06)
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            failOn(emailContainer, "The email format is not valid.");
            emailField.requestFocus();
            return;
        }

        // 3. Contraseña vacía (SI-07)
        if (password == null || password.isEmpty()) {
            failOn(passwordContainer, "Please enter your password.");
            focusPassword();
            return;
        }

        // 4. Autenticación contra el backend (SI-04).
        UserRESTClient client = new UserRESTClient();
        try {
            // El endpoint email/{email} devuelve una lista (<users>).
            List<User> users = client.findByEmail_XML(new GenericType<List<User>>() {}, email);

            if (users != null && !users.isEmpty() && password.equals(users.get(0).getPassword())) {
                Session.start(users.get(0));   // a partir de aquí, toda la app lo conoce
                LOGGER.info("Sign in OK: " + email);
                navigateToHome();
            } else {
                showWrongCredentials();
            }
        } catch (NotFoundException e) {
            // 404: el email no existe, se trata como credenciales incorrectas.
            showWrongCredentials();
        } catch (Exception e) {
            // Error de red o del servidor (SI-10).
            LOGGER.log(Level.SEVERE, "Error signing in", e);
            passwordField.clear();
            showError("An unexpected error occurred. Please try again later.");
        } finally {
            client.close();   // liberar la conexión siempre
        }
    }

    /**
     * Diálogo informativo de recuperación de contraseña (SI-15).
     *
     * @param event evento del enlace
     */
    @FXML
    public void handleForgotPassword(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Forgot password");
        alert.setHeaderText(null);
        alert.setContentText("Contact the administrator to reset your password.");
        alert.initOwner(signInButton.getScene().getWindow());
        alert.showAndWait();
    }

    /**
     * Navega a la pantalla de registro (SI-16).
     *
     * @param event evento del enlace
     */
    @FXML
    public void handleSignUp(ActionEvent event) {
        navigateTo(SIGN_UP_FXML);
    }

    // ---------- Navegación ----------

    /** Abre Main. Los datos del usuario ya están en Session. */
    private void navigateToHome() {
        navigateTo(MAIN_FXML);
    }

    /**
     * Carga un FXML y lo pone como escena de la ventana actual.
     *
     * @param fxmlPath ruta del FXML
     */
    private void navigateTo(String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                showError("FXML not found: " + fxmlPath);
                return;
            }
            Parent root = FXMLLoader.load(resource);
            Stage stage = (Stage) signInButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error loading " + fxmlPath, e);
            showError("Error loading screen: " + fxmlPath);
        }
    }

    // ---------- Utilidades de interfaz ----------

    /** Email o contraseña incorrectos: borra la contraseña y lo indica. */
    private void showWrongCredentials() {
        LOGGER.warning("Incorrect email or password.");
        passwordField.clear();
        showError("Incorrect email or password.");
        focusPassword();
    }

    /**
     * Muestra uno de los dos campos de contraseña y oculta el otro.
     *
     * @param show true para ver la contraseña en claro
     */
    private void showPassword(boolean show) {
        passwordVisibleField.setVisible(show);
        passwordVisibleField.setManaged(show);
        passwordField.setVisible(!show);
        passwordField.setManaged(!show);
    }

    /**
     * Error de validación: borra la contraseña, muestra el mensaje y marca el campo en rojo.
     *
     * @param container recuadro del campo que falla
     * @param message texto del error
     */
    private void failOn(HBox container, String message) {
        passwordField.clear();
        showError(message);
        highlight(container);
    }

    private void focusEmail() {
        emailField.requestFocus();
    }

    /** Da el foco al campo de contraseña que esté visible en ese momento. */
    private void focusPassword() {
        if (passwordToggle.isSelected()) {
            passwordVisibleField.requestFocus();
        } else {
            passwordField.requestFocus();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
        emailContainer.getStyleClass().remove("error");
        passwordContainer.getStyleClass().remove("error");
    }

    private void highlight(HBox container) {
        if (!container.getStyleClass().contains("error")) {
            container.getStyleClass().add("error");
        }
    }

    /**
     * Usado por SignUp tras un registro correcto: deja el email escrito
     * y pone el foco en la contraseña.
     *
     * @param email email recién registrado
     */
    public void prefillEmail(String email) {
        emailField.setText(email);
        Platform.runLater(this::focusPassword);
    }
}
