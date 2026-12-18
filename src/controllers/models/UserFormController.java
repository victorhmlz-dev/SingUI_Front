package controllers.models;

import SignUI_Front.client.UserRESTClient;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import singui_front.model.User;
import singui_front.util.PasswordPolicy;

/**
 * Controlador de la ventana modal "Añadir usuario" (models/user_form.fxml).
 *
 * Pide los mismos datos que Sign Up, los valida y crea el usuario en el
 * backend. Si se crea, {@link #isCreated()} devuelve true para que la tabla
 * de usuarios se recargue.
 *
 * Uso (igual que en los apuntes: acoplar Stage y Controller):
 * <pre>
 *   FXMLLoader loader = new FXMLLoader(getClass().getResource(".../user_form.fxml"));
 *   Parent root = loader.load();
 *   UserFormController controller = loader.getController();
 *   controller.setStage(new Stage());
 *   controller.initStage(root, ventanaPadre);
 * </pre>
 *
 * @author Victor
 * @version 1.0
 */
public class UserFormController {

    private static final Logger LOGGER = Logger.getLogger("controllers.models.UserFormController");

    /** Mismo formato de email que Sign In y Sign Up. */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}$");
    /** Teléfono: "+" opcional y de 9 a 15 dígitos (espacios y guiones se quitan antes). */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{9,15}$");

    // ---------- Nodos del FXML ----------

    @FXML private TextField tfFirstName;
    @FXML private TextField tfLastName;
    @FXML private TextField tfEmail;
    @FXML private TextField tfPhone;
    @FXML private TextField pfPassword;
    @FXML private TextField pfConfirm;
    @FXML private TextField tfStreet;
    @FXML private TextField tfCity;
    @FXML private TextField tfState;
    @FXML private TextField tfZip;
    @FXML private Label lbStrength;
    @FXML private Label lbError;
    @FXML private Button btSave;
    @FXML private Button btCancel;

    /** Ventana modal de este formulario. */
    private Stage stage;

    /** true si el usuario se ha creado en el backend. */
    private boolean created = false;

    // ---------- Ventana ----------

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * true si se ha guardado un usuario nuevo.
     *
     * @return true si el usuario se ha creado
     */
    public boolean isCreated() {
        return created;
    }

    /**
     * Inicializa y muestra la ventana modal (espera hasta que se cierre).
     *
     * @param root raíz cargada del FXML
     * @param owner ventana propietaria (la principal)
     */
    public void initStage(Parent root, Window owner) {
        LOGGER.info("Initializing add user window.");
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Añadir usuario");
        stage.setResizable(false);
        stage.setOnShowing(this::handleWindowShowing);

        // Al escribir en cualquier campo se oculta el error.
        TextField[] fields = allFields();
        for (TextField field : fields) {
            field.textProperty().addListener(this::handleTextChanged);
        }
        // Fortaleza de la contraseña en vivo (depende también del email).
        pfPassword.textProperty().addListener(this::handleStrengthChanged);
        tfEmail.textProperty().addListener(this::handleStrengthChanged);

        stage.showAndWait();
    }

    /**
     * Estado inicial de la ventana.
     *
     * @param event evento de ventana
     */
    private void handleWindowShowing(WindowEvent event) {
        clearError();
        setStrength("");
        tfFirstName.requestFocus();
    }

    // ---------- Manejadores de eventos ----------

    /**
     * Al cambiar cualquier campo se oculta el error.
     *
     * @param observable propiedad text del campo
     * @param oldValue texto anterior
     * @param newValue texto nuevo
     */
    private void handleTextChanged(ObservableValue observable, Object oldValue, Object newValue) {
        clearError();
    }

    /**
     * Recalcula la fortaleza de la contraseña.
     *
     * @param observable propiedad text del campo
     * @param oldValue texto anterior
     * @param newValue texto nuevo
     */
    private void handleStrengthChanged(ObservableValue observable, Object oldValue, Object newValue) {
        String password = pfPassword.getText();
        if (password == null || password.isEmpty()) {
            setStrength("");
            return;
        }
        List<String> errors = PasswordPolicy.validate(password, tfEmail.getText());
        if (errors.isEmpty()) {
            setStrength("Seguridad: " + PasswordPolicy.strength(password).label());
        } else {
            setStrength(String.join(" ", errors));
        }
    }

    /**
     * Cierra la ventana sin guardar.
     *
     * @param event evento del botón Cancelar
     */
    @FXML
    private void handleCancel(ActionEvent event) {
        stage.close();
    }

    /**
     * Valida el formulario y crea el usuario en el backend.
     *
     * @param event evento del botón Guardar
     */
    @FXML
    private void handleSave(ActionEvent event) {
        clearError();

        // 1. Todos los campos son obligatorios: se marca el primero vacío.
        TextField[] fields = allFields();
        for (TextField field : fields) {
            if (field.getText() == null || field.getText().trim().isEmpty()) {
                failOn(field, "Todos los campos son obligatorios.");
                return;
            }
        }

        String firstName = tfFirstName.getText().trim();
        String lastName = tfLastName.getText().trim();
        String email = tfEmail.getText().trim().toLowerCase();
        String phone = tfPhone.getText().replaceAll("[\\s-]", "");
        String password = pfPassword.getText();
        String confirm = pfConfirm.getText();
        String street = tfStreet.getText().trim();
        String city = tfCity.getText().trim();
        String state = tfState.getText().trim();
        String zip = tfZip.getText().trim();

        // 2. Longitudes máximas (@Size de la entidad User del backend).
        if (firstName.length() > 50) {
            failOn(tfFirstName, "El nombre admite como máximo 50 caracteres.");
            return;
        }
        if (lastName.length() > 50) {
            failOn(tfLastName, "El apellido admite como máximo 50 caracteres.");
            return;
        }
        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            failOn(tfEmail, "El email no tiene un formato válido.");
            return;
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            failOn(tfPhone, "El teléfono debe tener de 9 a 15 dígitos (puede empezar por +).");
            return;
        }

        // 3. Contraseña (misma política que Sign Up y Change Password).
        List<String> passwordErrors = PasswordPolicy.validate(password, email);
        if (!passwordErrors.isEmpty()) {
            // Los requisitos que faltan ya se ven debajo de la contraseña.
            failOn(pfPassword, "La contraseña no cumple los requisitos.");
            return;
        }
        if (!password.equals(confirm)) {
            failOn(pfConfirm, "Las contraseñas no coinciden.");
            return;
        }

        // 4. Dirección.
        if (street.length() > 100) {
            failOn(tfStreet, "La calle admite como máximo 100 caracteres.");
            return;
        }
        if (city.length() > 50) {
            failOn(tfCity, "La ciudad admite como máximo 50 caracteres.");
            return;
        }
        if (state.length() > 50) {
            failOn(tfState, "La provincia admite como máximo 50 caracteres.");
            return;
        }
        if (!zip.matches("\\d{5}")) {
            failOn(tfZip, "El código postal debe tener 5 dígitos.");
            return;
        }

        // 5. Crear el usuario (el id lo asigna el backend).
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setStreet(street);
        user.setCity(city);
        user.setState(state);
        user.setZip(zip);

        createUser(user);
    }

    // ---------- Backend ----------

    /**
     * Comprueba que el email no exista y crea el usuario. Si va bien, cierra la ventana.
     *
     * @param user usuario ya validado
     */
    private void createUser(User user) {
        UserRESTClient client = new UserRESTClient();
        try {
            boolean exists = false;
            try {
                List<User> existing = client.findByEmail_XML(
                        new GenericType<List<User>>() {}, user.getEmail());
                if (existing != null && !existing.isEmpty()) {
                    exists = true;
                }
            } catch (NotFoundException notFound) {
                // 404: el email no existe, se puede crear.
            }
            if (exists) {
                failOn(tfEmail, "Ya existe un usuario con ese email.");
                return;
            }

            client.create_XML(user);
            LOGGER.info("User created: " + user.getEmail());
            created = true;
            stage.close();

        } catch (ProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not connect to the server", e);
            showError("No se pudo conectar con el servidor.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating user", e);
            showError("No se pudo crear el usuario. Inténtalo de nuevo.");
        } finally {
            client.close();
        }
    }

    // ---------- Utilidades de interfaz ----------

    /**
     * Todos los campos del formulario, en el orden en que se ven.
     *
     * @return array con los campos
     */
    private TextField[] allFields() {
        TextField[] fields = {
            tfFirstName, tfLastName, tfEmail, tfPhone, pfPassword, pfConfirm,
            tfStreet, tfCity, tfState, tfZip
        };
        return fields;
    }

    /**
     * Marca el campo en rojo, muestra el error y le da el foco.
     *
     * @param field campo que falla
     * @param message texto del error
     */
    private void failOn(TextField field, String message) {
        showError(message);
        if (!field.getStyleClass().contains("error")) {
            field.getStyleClass().add("error");
        }
        field.requestFocus();
    }

    private void showError(String message) {
        lbError.setText(message);
        lbError.setVisible(true);
        lbError.setManaged(true);
        resizeWindow();
    }

    /** Ajusta el tamaño de la ventana cuando aparece o desaparece un mensaje. */
    private void resizeWindow() {
        if (stage != null) {
            stage.sizeToScene();
        }
    }

    private void clearError() {
        lbError.setText("");
        lbError.setVisible(false);
        lbError.setManaged(false);
        TextField[] fields = allFields();
        for (TextField field : fields) {
            field.getStyleClass().remove("error");
        }
        resizeWindow();
    }

    /**
     * Texto bajo la contraseña. Solo ocupa espacio si tiene texto.
     *
     * @param text texto a mostrar ("" para ocultarlo)
     */
    private void setStrength(String text) {
        lbStrength.setText(text);
        lbStrength.setVisible(!text.isEmpty());
        lbStrength.setManaged(!text.isEmpty());
        resizeWindow();
    }
}
