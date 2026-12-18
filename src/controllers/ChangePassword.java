package controllers;

import SignUI_Front.client.UserRESTClient;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import singui_front.model.User;
import singui_front.session.Session;
import singui_front.util.PasswordPolicy;

/**
 * Controlador de la ventana de cambio de contraseña (change_password.fxml).
 *
 * Flujo:
 *   1. Obtiene el usuario de {@link Session}.
 *   2. Valida: campos obligatorios, contraseña actual correcta, política común
 *      ({@link PasswordPolicy}), nueva distinta de la actual y confirmación.
 *   3. Envía el usuario con la nueva contraseña al backend (PUT entities.user/{id}).
 *   4. Solo si el servidor confirma, actualiza la contraseña en Session.
 *
 * @author Victor
 * @version 1.0
 */
public class ChangePassword {

    private static final Logger LOGGER = Logger.getLogger("controllers.ChangePassword");
    private static final String ERROR_STYLE   = "auth-error";
    private static final String SUCCESS_STYLE = "auth-success";

    // ---------- FXML nodes ----------

    @FXML private PasswordField currentPasswordField;
    @FXML private TextField currentPasswordVisibleField;
    @FXML private ToggleButton currentPasswordToggle;

    @FXML private PasswordField newPasswordField;
    @FXML private TextField newPasswordVisibleField;
    @FXML private ToggleButton newPasswordToggle;

    @FXML private PasswordField confirmPasswordField;

    @FXML private Label strengthLabel;
    @FXML private Label messageLabel;
    @FXML private Button updatePasswordButton;
    @FXML private Button backButton;

    // ---------- Initializing ----------

    /**
     * Comprueba la sesión, asocia los manejadores y deja el formulario vacío.
     */
    @FXML
    public void initialize() {
        LOGGER.info("Initializing change password.");
        // Sin sesión no se puede cambiar la contraseña: volver a Sign In.
        if (!Session.isLoggedIn()) {
            Platform.runLater(this::navSignIn);
            return;
        }

        // Mostrar/ocultar contraseña. Cada pareja de campos comparte el mismo texto.
        currentPasswordVisibleField.textProperty().bindBidirectional(currentPasswordField.textProperty());
        newPasswordVisibleField.textProperty().bindBidirectional(newPasswordField.textProperty());
        showPassword(currentPasswordField, currentPasswordVisibleField, false);
        showPassword(newPasswordField, newPasswordVisibleField, false);
        currentPasswordToggle.setOnAction(this::handleCurrentPasswordToggle);
        newPasswordToggle.setOnAction(this::handleNewPasswordToggle);

        // Fortaleza en vivo de la nueva contraseña.
        newPasswordField.textProperty().addListener(this::updatePasswordStrength);

        // Al escribir en cualquier campo, se oculta el mensaje.
        currentPasswordField.textProperty().addListener(this::hiddingMessage);
        newPasswordField.textProperty().addListener(this::hiddingMessage);
        confirmPasswordField.textProperty().addListener(this::hiddingMessage);

        clearMessage();
        setStrength("");
        Platform.runLater(this::focusing);
    }

    // ---------- Listeners ----------
    // addListener() espera un objeto que implemente la interface ChangeListener<T>
    // por eso los parametros. Es decir, el metodo debe tener esa firma (de contrato)

    /**
     * Oculta el mensaje al escribir en cualquier campo.
     *
     * @param obs propiedad text del campo
     * @param oldValue texto anterior
     * @param newValue texto nuevo
     */
    private void hiddingMessage(ObservableValue<? extends String> obs,
                                String oldValue,
                                String newValue) {
        clearMessage();
    }

    private void focusing() {
        currentPasswordField.requestFocus();
    }

    /**
     * Botón del ojo de la contraseña actual.
     *
     * @param event evento del ToggleButton
     */
    private void handleCurrentPasswordToggle(ActionEvent event) {
        showPassword(currentPasswordField, currentPasswordVisibleField, currentPasswordToggle.isSelected());
        focus(currentPasswordField, currentPasswordVisibleField, currentPasswordToggle);
    }

    /**
     * Botón del ojo de la nueva contraseña.
     *
     * @param event evento del ToggleButton
     */
    private void handleNewPasswordToggle(ActionEvent event) {
        showPassword(newPasswordField, newPasswordVisibleField, newPasswordToggle.isSelected());
        focus(newPasswordField, newPasswordVisibleField, newPasswordToggle);
    }

    // ---------- Acciones ----------

    /** Valida el formulario y guarda la nueva contraseña. */
    @FXML
    private void handleChangePassword() {
        clearMessage();

        User user = Session.getCurrentUser();
        String current = currentPasswordField.getText();
        String newPwd  = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        // 1. Campos obligatorios
        if (isBlank(current) || isBlank(newPwd) || isBlank(confirm)) {
            showError("All fields are required.");
            return;
        }

        // 2. La contraseña actual tiene que ser la del usuario en sesión.
        //    No se aplica la política: las contraseñas antiguas pueden no cumplirla.
        if (!current.equals(user.getPassword())) {
            // Primero se vacía el campo: al cambiar su texto, el listener oculta el mensaje.
            currentPasswordField.clear();
            showError("The current password is incorrect.");
            focus(currentPasswordField, currentPasswordVisibleField, currentPasswordToggle);
            return;
        }

        // 3. Política común: indica exactamente qué falta.
        List<String> passwordErrors = PasswordPolicy.validate(newPwd, user.getEmail());
        if (!passwordErrors.isEmpty()) {
            showError(String.join(" ", passwordErrors));
            focus(newPasswordField, newPasswordVisibleField, newPasswordToggle);
            return;
        }

        // 4. La nueva tiene que ser distinta de la actual.
        if (newPwd.equals(current)) {
            showError("The new password must be different from the current one.");
            focus(newPasswordField, newPasswordVisibleField, newPasswordToggle);
            return;
        }

        // 5. Confirmación
        if (!newPwd.equals(confirm)) {
            showError("The new passwords do not match.");
            confirmPasswordField.requestFocus();
            return;
        }

        saveNewPassword(user, newPwd);
    }

    // ---------- Navigation ----------

    /** Limpia el formulario. */
    @FXML
    private void handleCancel() {
        resetForm();
        clearMessage();
    }

    /** Vuelve a Main. Main lee el usuario de Session. */
    @FXML
    private void handleBack() {
        String view = "main";
        SceneManager.changeLayout(view);
    }

    private void navSignIn() {
        String view = "sign_in";
        SceneManager.changeLayout(view);
    }

    // ---------- Guardado en el backend ----------

    /**
     * Envía el usuario con la nueva contraseña al servidor (PUT entities.user/{id}).
     * Se manda una copia: el usuario de Session solo se modifica si el servidor confirma,
     * para que nunca quede una contraseña que no está en la base de datos.
     *
     * @param user usuario en sesión
     * @param newPwd nueva contraseña ya validada
     */
    private void saveNewPassword(User user, String newPwd) {
        User updated = copyOf(user);
        updated.setPassword(newPwd);

        UserRESTClient client = new UserRESTClient();
        try {
            client.edit_XML(updated, String.valueOf(updated.getId()));
            user.setPassword(newPwd);
            LOGGER.info("Password updated for user " + user.getId());
            resetForm();
            showSuccess("Your password has been updated.");
        } catch (ProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not connect to the server.", e);
            showError("Could not connect to the server.");
        } catch (WebApplicationException e) {
            LOGGER.log(Level.SEVERE, "The server rejected the change.", e);
            int status = e.getResponse().getStatus();
            showError("The server rejected the change (HTTP " + status + ").");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "An unexpected error occurred.", e);
            showError("An unexpected error occurred. Please try again later.");
        } finally {
            client.close();
        }
    }

    /**
     * Copia de todos los campos del usuario (el PUT sustituye el registro completo).
     *
     * @param source usuario original
     * @return copia del usuario
     */
    private User copyOf(User source) {
        User copy = new User(source.getId());
        copy.setFirstName(source.getFirstName());
        copy.setLastName(source.getLastName());
        copy.setEmail(source.getEmail());
        copy.setPassword(source.getPassword());
        copy.setStreet(source.getStreet());
        copy.setCity(source.getCity());
        copy.setState(source.getState());
        copy.setZip(source.getZip());
        copy.setPhone(source.getPhone());
        return copy;
    }

    // ---------- Indicador de fortaleza ----------

    /**
     * Muestra qué falta o, si la nueva contraseña es válida, su fortaleza.
     *
     * @param obs propiedad text de la nueva contraseña
     * @param oldValue texto anterior
     * @param newValue texto nuevo
     */
    private void updatePasswordStrength(ObservableValue<? extends String> obs,
                                        String oldValue,
                                        String newValue) {
        String pwd = newPasswordField.getText();
        if (pwd == null || pwd.isEmpty()) {
            setStrength("");
            return;
        }
        List<String> errors = PasswordPolicy.validate(pwd, Session.getCurrentUserEmail());
        if (errors.isEmpty()) {
            setStrength("Strength: " + PasswordPolicy.strength(pwd).label());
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

    /** Vacía los campos y vuelve a ocultar las contraseñas. */
    private void resetForm() {
        currentPasswordToggle.setSelected(false);
        newPasswordToggle.setSelected(false);
        showPassword(currentPasswordField, currentPasswordVisibleField, false);
        showPassword(newPasswordField, newPasswordVisibleField, false);
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        setStrength("");
    }

    /**
     * Da el foco al campo de contraseña que esté visible.
     *
     * @param hidden campo con la contraseña oculta
     * @param visible campo con la contraseña en claro
     * @param toggle botón del ojo de ese campo
     */
    private void focus(PasswordField hidden, TextField visible, ToggleButton toggle) {
        if (toggle.isSelected()) {
            visible.requestFocus();
        } else {
            hidden.requestFocus();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void showError(String message) {
        showMessage(message, ERROR_STYLE);
    }

    private void showSuccess(String message) {
        showMessage(message, SUCCESS_STYLE);
    }

    private void showMessage(String message, String styleClass) {
        // Quitar el estilo anterior para que no se mezclen error y éxito.
        messageLabel.getStyleClass().removeAll(ERROR_STYLE, SUCCESS_STYLE);
        messageLabel.getStyleClass().add(styleClass);
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    private void clearMessage() {
        messageLabel.setText("");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }
}
