package controllers.models;

import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;
import singui_front.util.ComingSoonPopup;

/**
 * Controlador del dashboard de inicio (models/home.fxml).
 *
 * Es un "model": se carga dentro del contentArea de Main, así que aquí no hay
 * menú, top bar ni comprobación de sesión (de eso se encarga Main).
 *
 * @author Victor
 * @version 1.0
 */
public class HomeViewController {

    private static final Logger LOGGER = Logger.getLogger("controllers.models.HomeViewController");

    // ---------- Nodos del FXML ----------

    @FXML private ComboBox<String> periodCombo;
    @FXML private AreaChart<String, Number> activityChart;
    @FXML private NumberAxis yAxis;

    // ---------- Inicialización ----------

    /** Formato del eje Y y datos de la gráfica. */
    @FXML
    private void initialize() {
        LOGGER.info("Initializing home view.");
        // Eje Y en miles: 1000 -> "1k". Clase anónima que convierte número -> texto.
        yAxis.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number n) {
                if (n.intValue() == 0) {
                    return "0";
                }
                return (n.intValue() / 1000) + "k";
            }

            @Override
            public Number fromString(String s) {
                return null;   // el eje no se edita
            }
        });

        loadChart();
    }

    // ---------- Gráfica (datos de ejemplo) ----------

    /** Carga en la gráfica los datos de ejemplo de la semana. */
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

    // ---------- Acciones pendientes de implementar ----------

    @FXML private void handleDemo(ActionEvent event)                { comingSoon(); }
    @FXML private void handleLearnMore(ActionEvent event)           { comingSoon(); }
    @FXML private void handleKnowMore(ActionEvent event)            { comingSoon(); }
    @FXML private void handleFeatureReservations(MouseEvent event)  { comingSoon(); }
    @FXML private void handleFeatureOrders(MouseEvent event)        { comingSoon(); }
    @FXML private void handleFeatureReports(MouseEvent event)       { comingSoon(); }
    @FXML private void handleFeatureAll(MouseEvent event)           { comingSoon(); }

    private void comingSoon() {
        ComingSoonPopup.show(activityChart);
    }
}
