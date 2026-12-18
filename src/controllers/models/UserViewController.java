package controllers.models;

import SignUI_Front.client.UserRESTClient;
import jakarta.ws.rs.core.GenericType;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import singui_front.model.User;
import singui_front.session.Session;

/**
 * Controlador de la gestión de usuarios (models/users.fxml).
 *
 * Es un "model": se carga dentro del contentArea de Main, así que aquí no hay
 * menú, top bar ni comprobación de sesión (de eso se encarga Main).
 *
 * Todas las columnas menos el ID son editables. Cada columna editable tiene su
 * propio manejador onEditCommit que: valida el nuevo valor, lo pone en el
 * usuario, lo guarda en el backend (update CRUD) y refresca la tabla.
 *
 * @author Victor
 * @version 1.0
 */
public class UserViewController {

    private static final Logger LOGGER = Logger.getLogger("controllers.models.UserViewController");
    private static final String USERS_CSS = "/views/res/models/styles/users.css";
    private static final String USER_FORM_FXML = "/views/res/models/user_form.fxml";
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    // ---------- Nodos del FXML ----------

    @FXML private Label countLabel;
    @FXML private Button btnDelete;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colFirstName;
    @FXML private TableColumn<User, String> colLastName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colPhone;
    @FXML private TableColumn<User, String> colCity;

    /** Lista observable que es el modelo de datos de la tabla. */
    private ObservableList<User> usersData;

    // ---------- Inicialización ----------

    /**
     * Inicializa la tabla: factorías de valores de celda, factorías de celda
     * editables, manejadores de edición y de selección, y carga los datos.
     */
    @FXML
    private void initialize() {
        LOGGER.info("Initializing users view.");

        // 1) Factorías para los valores de las celdas de cada columna.
        //    Email y teléfono son Property en User; el resto se lee con su getter.
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));

        // 2) Factorías de celda: un TextField al editar (tabla editable en el FXML).
        colFirstName.setCellFactory(TextFieldTableCell.forTableColumn());
        colLastName.setCellFactory(TextFieldTableCell.forTableColumn());
        colEmail.setCellFactory(TextFieldTableCell.forTableColumn());
        colPhone.setCellFactory(TextFieldTableCell.forTableColumn());
        colCity.setCellFactory(TextFieldTableCell.forTableColumn());

        // 3) Manejadores de fin de edición de cada columna.
        colFirstName.setOnEditCommit(this::handleFirstNameEditCommit);
        colLastName.setOnEditCommit(this::handleLastNameEditCommit);
        colEmail.setOnEditCommit(this::handleEmailEditCommit);
        colPhone.setOnEditCommit(this::handlePhoneEditCommit);
        colCity.setOnEditCommit(this::handleCityEditCommit);

        // 4) Manejador de selección: "Borrar" solo se habilita con una fila seleccionada.
        btnDelete.setDisable(true);
        usersTable.getSelectionModel().selectedItemProperty()
                .addListener(this::handleUsersTableSelectionChanged);

        // 5) Obtener los datos y establecerlos como modelo de la tabla.
        loadUsers();
    }

    /**
     * Habilita o deshabilita el botón Borrar según haya fila seleccionada.
     *
     * @param observable propiedad observada (fila seleccionada)
     * @param oldValue fila seleccionada antes
     * @param newValue fila seleccionada ahora (null si no hay ninguna)
     */
    private void handleUsersTableSelectionChanged(ObservableValue observable,
                                                  Object oldValue, Object newValue) {
        btnDelete.setDisable(newValue == null);
    }

    // ---------- Edición de celdas (onEditCommit) ----------

    /**
     * Guarda el nuevo nombre.
     *
     * @param event evento de edición con el usuario y el nuevo valor
     */
    private void handleFirstNameEditCommit(CellEditEvent<User, String> event) {
        User user = event.getRowValue();
        String oldValue = user.getFirstName();
        String newValue = clean(event.getNewValue());

        if (!isValid("Nombre", newValue, true, 50)) {
            usersTable.refresh();
            return;
        }
        user.setFirstName(newValue);
        if (!saveUser(user)) {
            user.setFirstName(oldValue);
        }
        usersTable.refresh();
    }

    /**
     * Guarda el nuevo apellido.
     *
     * @param event evento de edición con el usuario y el nuevo valor
     */
    private void handleLastNameEditCommit(CellEditEvent<User, String> event) {
        User user = event.getRowValue();
        String oldValue = user.getLastName();
        String newValue = clean(event.getNewValue());

        if (!isValid("Apellido", newValue, true, 50)) {
            usersTable.refresh();
            return;
        }
        user.setLastName(newValue);
        if (!saveUser(user)) {
            user.setLastName(oldValue);
        }
        usersTable.refresh();
    }

    /**
     * Guarda el nuevo email (además comprueba el formato).
     *
     * @param event evento de edición con el usuario y el nuevo valor
     */
    private void handleEmailEditCommit(CellEditEvent<User, String> event) {
        User user = event.getRowValue();
        String oldValue = user.getEmail();
        String newValue = clean(event.getNewValue());

        if (!isValid("Email", newValue, true, 100)) {
            usersTable.refresh();
            return;
        }
        if (!newValue.matches(EMAIL_REGEX)) {
            showError("El email no tiene un formato válido.");
            usersTable.refresh();
            return;
        }
        user.setEmail(newValue);
        if (!saveUser(user)) {
            user.setEmail(oldValue);
        }
        usersTable.refresh();
    }

    /**
     * Guarda el nuevo teléfono (opcional).
     *
     * @param event evento de edición con el usuario y el nuevo valor
     */
    private void handlePhoneEditCommit(CellEditEvent<User, String> event) {
        User user = event.getRowValue();
        String oldValue = user.getPhone();
        String newValue = clean(event.getNewValue());

        if (!isValid("Teléfono", newValue, false, 20)) {
            usersTable.refresh();
            return;
        }
        user.setPhone(newValue);
        if (!saveUser(user)) {
            user.setPhone(oldValue);
        }
        usersTable.refresh();
    }

    /**
     * Guarda la nueva ciudad (opcional).
     *
     * @param event evento de edición con el usuario y el nuevo valor
     */
    private void handleCityEditCommit(CellEditEvent<User, String> event) {
        User user = event.getRowValue();
        String oldValue = user.getCity();
        String newValue = clean(event.getNewValue());

        if (!isValid("Ciudad", newValue, false, 50)) {
            usersTable.refresh();
            return;
        }
        user.setCity(newValue);
        if (!saveUser(user)) {
            user.setCity(oldValue);
        }
        usersTable.refresh();
    }

    /**
     * Quita los espacios de los extremos (y convierte null en "").
     *
     * @param value texto escrito por el usuario
     * @return el texto limpio
     */
    private String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    /**
     * Comprueba que un valor es obligatorio (si toca) y no supera la longitud.
     * Si no es válido muestra el error al usuario.
     *
     * @param field nombre del campo para el mensaje
     * @param value valor a comprobar
     * @param required true si el campo no puede estar vacío
     * @param maxLength longitud máxima (igual que @Size en la entidad del backend)
     * @return true si es válido
     */
    private boolean isValid(String field, String value, boolean required, int maxLength) {
        if (required && value.isEmpty()) {
            showError("El campo " + field + " es obligatorio.");
            return false;
        }
        if (value.length() > maxLength) {
            showError("El campo " + field + " admite como máximo " + maxLength + " caracteres.");
            return false;
        }
        return true;
    }

    // ---------- Acciones de los botones ----------

    /**
     * Vuelve a cargar los usuarios desde el backend.
     *
     * @param event evento del botón Recargar
     */
    @FXML
    private void handleReload(ActionEvent event) {
        loadUsers();
    }

    /**
     * Abre la ventana modal "Añadir usuario" (user_form.fxml). Esa ventana valida
     * y crea el usuario; al cerrarla, si se ha creado, se recarga la tabla.
     *
     * @param event evento del botón Añadir
     */
    @FXML
    private void handleAdd(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(USER_FORM_FXML));
            Parent root = loader.load();
            UserFormController controller = loader.getController();
            controller.setStage(new Stage());
            controller.initStage(root, usersTable.getScene().getWindow());   // espera a que se cierre

            if (controller.isCreated()) {
                loadUsers(); // recargar para obtener el ID generado por la base de datos
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not open the add user window", e);
            showError("No se pudo abrir la ventana de nuevo usuario.");
        }
    }

    /**
     * Borra el usuario seleccionado tras pedir confirmación.
     *
     * @param event evento del botón Borrar
     */
    @FXML
    private void handleDelete(ActionEvent event) {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        // No permitir borrar el usuario con el que se ha iniciado sesión.
        User current = Session.getCurrentUser();
        if (current != null && selected.getId() != null && selected.getId().equals(current.getId())) {
            showError("No puedes borrar el usuario con el que has iniciado sesión.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres borrar a " + selected.getEmail() + "?\n"
                + "Esta acción no se puede deshacer.",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Borrar usuario");
        confirm.setHeaderText("Borrar usuario");
        styleAlert(confirm);
        confirm.showAndWait();
        if (confirm.getResult() != ButtonType.OK) {
            return;
        }

        UserRESTClient client = new UserRESTClient();
        try {
            client.remove(String.valueOf(selected.getId()));
            usersTable.getItems().remove(selected);
            usersTable.refresh();
            updateCount();
            LOGGER.info("User deleted: " + selected.getEmail());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting user", e);
            showError("No se pudo borrar el usuario.\n"
                    + "Puede que tenga pedidos o reservas asociados.");
        } finally {
            client.close();
        }
    }

    // ---------- Acceso al backend ----------

    /** Obtiene todos los usuarios del backend y los pone como modelo de datos de la tabla. */
    private void loadUsers() {
        LOGGER.info("Loading users.");
        UserRESTClient client = new UserRESTClient();
        try {
            // GenericType indica al cliente REST que la respuesta es una List<User>.
            List<User> users = client.findAll_XML(new GenericType<List<User>>() {});
            usersData = FXCollections.observableArrayList(users);
            usersTable.setItems(usersData);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading users", e);
            showError("No se pudieron cargar los usuarios.");
        } finally {
            client.close();
        }
        updateCount();
    }

    /**
     * Guarda en el backend los cambios de un usuario (update CRUD).
     * Si falla, informa al usuario.
     *
     * @param user usuario con los datos ya modificados
     * @return true si se ha guardado
     */
    private boolean saveUser(User user) {
        UserRESTClient client = new UserRESTClient();
        try {
            client.edit_XML(user, String.valueOf(user.getId()));
            LOGGER.info("User updated: " + user.getId());
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating user", e);
            showError("No se pudo guardar el cambio.");
            return false;
        } finally {
            client.close();
        }
    }

    // ---------- Utilidades de interfaz ----------

    /** Muestra en la cabecera el número de usuarios de la tabla. */
    private void updateCount() {
        countLabel.setText(String.valueOf(usersTable.getItems().size()));
    }

    /**
     * Aplica la paleta de users.css a un Alert (es una ventana aparte).
     *
     * @param alert alerta a la que aplicar el estilo
     */
    private void styleAlert(Alert alert) {
        alert.getDialogPane().getStylesheets().add(getClass().getResource(USERS_CSS).toExternalForm());
        alert.getDialogPane().getStyleClass().addAll("users-root", "users-dialog");
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param message texto del error
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        styleAlert(alert);
        alert.showAndWait();
    }
}
