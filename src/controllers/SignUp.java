package controllers;

import SignUI_Front.client.UserRESTClient;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import singui_front.model.User;
import singui_front.util.PasswordPolicy;

/**
 * Controlador de la ventana de registro (sign_up.fxml).
 *
 * Flujo:
 *   1. Valida todos los campos en el cliente (reglas de contraseña en PasswordPolicy).
 *   2. Comprueba en el backend que el email no exista y crea el usuario (POST).
 *      El id lo asigna el backend.
 *   3. Si todo va bien, vuelve a Sign In con el email ya escrito.
 *
 * @author teo
 * @version 1.0
 */
public class SignUp {

    private static final Logger LOGGER = Logger.getLogger("controllers.SignUp");

    /** Mismo formato de email que SignIn. */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}$");

    /** Teléfono: "+" opcional y de 9 a 15 dígitos (espacios y guiones se quitan antes). */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{9,15}$");

    private static final String SIGN_IN_FXML = "/views/res/layout/sign_in.fxml";

    // ---------- Nodos del FXML ----------

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;

    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private ToggleButton passwordToggle;

    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField confirmPasswordVisibleField;
    @FXML private ToggleButton confirmPasswordToggle;

    @FXML private TextField phoneField;

    @FXML private TextField stateField;
    @FXML private TextField cityField;
    @FXML private TextField streetField;
    @FXML private TextField zipField;

    @FXML private CheckBox termsCheckBox;
    @FXML private Button signUpButton;
    @FXML private Hyperlink signInLink;
    @FXML private Label messageLabel;
    @FXML private Label strengthLabel;

    /** Recuadros (.auth-input) de todos los campos, para quitarles el borde rojo. */
    private final List<Node> inputContainers = new ArrayList<>();

    // ---------- Inicialización ----------

    /**
     * Asocia los manejadores de eventos y deja la ventana en su estado inicial.
     */
    @FXML
    public void initialize() {
        LOGGER.info("Initializing sign up.");

        // Mostrar/ocultar contraseña. Cada pareja de campos comparte el mismo texto.
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        confirmPasswordVisibleField.textProperty().bindBidirectional(confirmPasswordField.textProperty());
        showPassword(passwordField, passwordVisibleField, false);
        showPassword(confirmPasswordField, confirmPasswordVisibleField, false);
        passwordToggle.setOnAction(this::handlePasswordToggle);
        confirmPasswordToggle.setOnAction(this::handleConfirmPasswordToggle);

        // Todos los campos editables: al escribir en cualquiera se limpia el error.
        TextField[] fields = {
            firstNameField, lastNameField, emailField, phoneField, passwordField, confirmPasswordField,
            stateField, cityField, streetField, zipField
        };
        for (TextField field : fields) {
            inputContainers.add(containerOf(field));
            field.textProperty().addListener(this::handleTextChanged);
        }
        termsCheckBox.selectedProperty().addListener(this::handleTextChanged);

        // Indicador de fortaleza en vivo. También depende del email (regla del nombre).
        passwordField.textProperty().addListener(this::handleStrengthChanged);
        emailField.textProperty().addListener(this::handleStrengthChanged);

        clearError();
        setStrength("");
        Platform.runLater(this::focusFirstName);
    }

    // ---------- Manejadores de eventos ----------

    /**
     * Al cambiar cualquier campo se oculta el mensaje de error.
     *
     * @param observable propiedad observada
     * @param oldValue valor anterior
     * @param newValue valor nuevo
     */
    private void handleTextChanged(ObservableValue observable, Object oldValue, Object newValue) {
        clearError();
    }

    /**
     * Al cambiar la contraseña o el email se recalcula la fortaleza.
     *
     * @param observable propiedad observada
     * @param oldValue valor anterior
     * @param newValue valor nuevo
     */
    private void handleStrengthChanged(ObservableValue observable, Object oldValue, Object newValue) {
        updatePasswordStrength();
    }

    /**
     * Botón del ojo de la contraseña.
     *
     * @param event evento del ToggleButton
     */
    private void handlePasswordToggle(ActionEvent event) {
        showPassword(passwordField, passwordVisibleField, passwordToggle.isSelected());
        focus(passwordField);
    }

    /**
     * Botón del ojo de la confirmación de contraseña.
     *
     * @param event evento del ToggleButton
     */
    private void handleConfirmPasswordToggle(ActionEvent event) {
        showPassword(confirmPasswordField, confirmPasswordVisibleField, confirmPasswordToggle.isSelected());
        focus(confirmPasswordField);
    }

    /**
     * Valida el formulario y registra el usuario.
     *
     * @param event evento del botón Sign Up
     */
    @FXML
    public void handleSignUp(ActionEvent event) {
        clearError();

        // 1. Campos obligatorios: se marca el primero que esté vacío.
        TextField[] required = {
            firstNameField, lastNameField, emailField, phoneField, passwordField, confirmPasswordField,
            stateField, cityField, streetField, zipField
        };
        for (TextField field : required) {
            if (field.getText() == null || field.getText().trim().isEmpty()) {
                failOn(field, "All fields are required.");
                return;
            }
        }

        String firstName = firstNameField.getText().trim();
        String lastName  = lastNameField.getText().trim();
        String email     = emailField.getText().trim().toLowerCase();       // siempre en minúsculas
        String phone     = phoneField.getText().replaceAll("[\\s-]", "");    // sin espacios ni guiones
        String password  = passwordField.getText();
        String confirm   = confirmPasswordField.getText();
        String state     = stateField.getText().trim();
        String city      = cityField.getText().trim();
        String street    = streetField.getText().trim();
        String zip       = zipField.getText().trim();

        // 2. Email
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            failOn(emailField, "The email format is not valid.");
            return;
        }

        // 2b. Teléfono (en la base de datos, máximo 20 caracteres)
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            failOn(phoneField, "The phone number must have 9 to 15 digits (optionally starting with +).");
            return;
        }

        // 3. Contraseña: se indica exactamente qué requisitos faltan.
        List<String> passwordErrors = PasswordPolicy.validate(password, email);
        if (!passwordErrors.isEmpty()) {
            failOn(passwordField, String.join(" ", passwordErrors));
            return;
        }

        // 4. Confirmación
        if (!password.equals(confirm)) {
            failOn(confirmPasswordField, "Passwords do not match.");
            return;
        }

        // 5. Código postal (en la base de datos es un int)
        if (!zip.matches("\\d{5}")) {
            failOn(zipField, "The zip code must have 5 digits.");
            return;
        }

        // 6. Términos, al final porque no es un campo de texto.
        if (!termsCheckBox.isSelected()) {
            showMessage("You must accept the Terms and Privacy Policy.", true);
            termsCheckBox.requestFocus();
            return;
        }

        // Sin id: lo asigna el backend al crear el usuario.
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setState(state);
        user.setCity(city);
        user.setStreet(street);
        user.setZip(zip);

        registerUser(user);
    }

    /**
     * Vuelve a la pantalla de inicio de sesión.
     *
     * @param event evento del enlace
     */
    @FXML
    public void handleSignIn(ActionEvent event) {
        navigateToSignIn(null);
    }

    // ---------- Registro en el backend ----------

    /**
     * Comprueba que el email no exista (GET) y crea el usuario (POST).
     * Si todo va bien, vuelve a Sign In con el email escrito.
     *
     * @param user usuario a registrar
     */
    private void registerUser(User user) {
        String email = user.getEmail();
        UserRESTClient client = new UserRESTClient();
        try {
            // a) ¿Existe ya el email?
            boolean exists = false;
            try {
                List<User> existing = client.findByEmail_XML(new GenericType<List<User>>() {}, email);
                if (existing != null && !existing.isEmpty()) {
                    exists = true;
                }
            } catch (NotFoundException notFound) {
                // 404: el email no existe, se puede registrar.
            }
            if (exists) {
                LOGGER.warning("Email already registered: " + email);
                failOn(emailField, "An account with this email already exists.");
                return;
            }

            // b) Crear el usuario.
            client.create_XML(user);
            LOGGER.info("User registered: " + email);
            navigateToSignIn(email);

        } catch (ProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not connect to the server", e);
            showMessage("Could not connect to the server.", true);
        } catch (WebApplicationException e) {
            LOGGER.log(Level.SEVERE, "The server rejected the registration", e);
            int status = e.getResponse().getStatus();
            showMessage("The server rejected the registration (HTTP " + status + ").", true);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error registering user", e);
            showMessage("An unexpected error occurred. Please try again later.", true);
        } finally {
            client.close();
        }
    }

    // ---------- Navegación ----------

    /**
     * Abre Sign In. Si se pasa un email (registro correcto), lo deja escrito
     * y pone el foco en la contraseña.
     *
     * @param email email registrado, o null
     */
    private void navigateToSignIn(String email) {
        try {
            URL resource = getClass().getResource(SIGN_IN_FXML);
            if (resource == null) {
                showMessage("FXML not found: " + SIGN_IN_FXML, true);
                return;
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            if (email != null) {
                SignIn signIn = loader.getController();
                signIn.prefillEmail(email);
            }

            Stage stage = (Stage) signUpButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error loading the sign in screen", e);
            showMessage("Error loading the sign in screen.", true);
        }
    }

    // ---------- Indicador de fortaleza ----------

    /** Muestra qué falta o, si la contraseña es válida, su fortaleza. */
    private void updatePasswordStrength() {
        String password = passwordField.getText();
        if (password == null || password.isEmpty()) {
            setStrength("");
            return;
        }
        List<String> errors = PasswordPolicy.validate(password, emailField.getText());
        if (errors.isEmpty()) {
            setStrength("Strength: " + PasswordPolicy.strength(password).label());
        } else {
            setStrength(String.join(" ", errors));
        }
    }

    /**
     * Pone el texto de fortaleza. La etiqueta solo ocupa espacio si tiene texto.
     *
     * @param text texto a mostrar ("" para ocultarla)
     */
    private void setStrength(String text) {
        strengthLabel.setText(text);
        strengthLabel.setVisible(!text.isEmpty());
        strengthLabel.setManaged(!text.isEmpty());
    }

    // ---------- Utilidades de interfaz ----------

    /**
     * Muestra uno de los dos campos de una contraseña y oculta el otro.
     *
     * @param hidden campo con la contraseña oculta
     * @param visible campo con la contraseña en claro
     * @param show true para ver la contraseña en claro
     */
    private void showPassword(PasswordField hidden, TextField visible, boolean show) {
        visible.setVisible(show);
        visible.setManaged(show);
        hidden.setVisible(!show);
        hidden.setManaged(!show);
    }

    /**
     * Muestra el error, marca el campo en rojo y le da el foco.
     *
     * @param field campo que falla
     * @param message texto del error
     */
    private void failOn(TextField field, String message) {
        showMessage(message, true);
        Node container = containerOf(field);
        if (container != null && !container.getStyleClass().contains("error")) {
            container.getStyleClass().add("error");
        }
        focus(field);
    }

    private void focusFirstName() {
        firstNameField.requestFocus();
    }

    /**
     * Da el foco al campo; si es una contraseña mostrada, al campo visible.
     *
     * @param field campo que recibe el foco
     */
    private void focus(TextField field) {
        if (field == passwordField && passwordToggle.isSelected()) {
            passwordVisibleField.requestFocus();
        } else if (field == confirmPasswordField && confirmPasswordToggle.isSelected()) {
            confirmPasswordVisibleField.requestFocus();
        } else {
            field.requestFocus();
        }
    }

    /**
     * Sube por la jerarquía hasta el HBox con estilo "auth-input" que envuelve el campo.
     *
     * @param node campo de texto
     * @return el recuadro del campo, o null si no tiene
     */
    private Node containerOf(Node node) {
        Node current = node;
        while (current != null && !current.getStyleClass().contains("auth-input")) {
            current = current.getParent();
        }
        return current;
    }

    private void showMessage(String message, boolean isError) {
        messageLabel.getStyleClass().removeAll("auth-error", "auth-success");
        if (isError) {
            messageLabel.getStyleClass().add("auth-error");
        } else {
            messageLabel.getStyleClass().add("auth-success");
        }
        messageLabel.setText(message);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    private void clearError() {
        messageLabel.setText("");
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
        for (Node container : inputContainers) {
            if (container != null) {
                container.getStyleClass().remove("error");
            }
        }
    }
}
