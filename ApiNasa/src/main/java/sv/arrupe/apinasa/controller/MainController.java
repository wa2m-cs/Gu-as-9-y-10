package sv.arrupe.apinasa.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.concurrent.Task;
import javafx.application.Platform;

import javafx.scene.layout.BorderPane;
import sv.arrupe.apinasa.model.ApodResponse;
import sv.arrupe.apinasa.service.NasaService;

import java.time.LocalDate;

public class MainController {
    @FXML
    private BorderPane root;

    private boolean oscuro = false;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Label lblTitulo;

    @FXML
    private Label lblDescripcion;

    @FXML
    private ImageView imageView;

    @FXML
    private Button btnAbrirVideo;

    @FXML
    private ProgressIndicator loading;


    private NasaService nasaService = new NasaService();

    private static final LocalDate MIN_APOD_DATE = LocalDate.of(1995, 6, 16);

    private String ultimoVideoUrl = null;

    @FXML
    public void initialize() {
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    private void buscarImagen() {

        loading.setVisible(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {

                try {
                    LocalDate fechaValidar = datePicker.getValue();
                    if(!validarFecha(fechaValidar)){
                        javafx.application.Platform.runLater(() ->
                                mostrarAlert("Fecha inválida","Tiene q ingresar una fecha válida.")
                        );
                        return null;
                    } else {
                        String fecha = datePicker.getValue().toString();
                        ApodResponse apod = nasaService.getApod(fecha);

                        javafx.application.Platform.runLater(() -> {
                            lblTitulo.setText(apod.getTitle());
                            lblDescripcion.setText(apod.getExplanation());

                            if (apod.getMedia_type().equals("image")) {

                                ultimoVideoUrl = null;

                                btnAbrirVideo.setVisible(false);
                                btnAbrirVideo.setManaged(false);

                                Image image = new Image(apod.getUrl(), true);
                                imageView.setImage(image);

                            } else if (apod.getMedia_type().equals("video")) {

                                ultimoVideoUrl = apod.getUrl();

                                imageView.setImage(null);

                                btnAbrirVideo.setVisible(true);
                                btnAbrirVideo.setManaged(true);

                            } else {

                                ultimoVideoUrl = null;

                                imageView.setImage(null);

                                btnAbrirVideo.setVisible(false);
                                btnAbrirVideo.setManaged(false);
                            }
                        });
                    }

                } catch (java.net.ConnectException | java.net.UnknownHostException e) {

                    javafx.application.Platform.runLater(() ->
                            mostrarAlert("Error de conexión", "No se pudo conectar con la NASA. Revisá tu internet.")
                    );

                } catch (java.io.IOException e) {

                    javafx.application.Platform.runLater(() ->
                            mostrarAlert("Error de conexión", "Hubo un problema de red al conectar con la NASA.")
                    );

                } catch (RuntimeException e) {

                    javafx.application.Platform.runLater(() -> {
                        if ("HTTP_429".equals(e.getMessage())) {
                            mostrarAlert("Límite de API (429)",
                                    "Se alcanzó el límite de la API. Intentá más tarde o usá tu propia API KEY.");
                        } else {
                            mostrarAlert("Error", "Ocurrió un error: " + e.getMessage());
                        }
                    });

                } catch (Exception e) {
                    javafx.application.Platform.runLater(() ->
                            mostrarAlert("Error", "Ocurrió un error inesperado.")
                    );
                }

                return null;
            }
        };

        task.setOnSucceeded(e -> loading.setVisible(false));
        task.setOnFailed(e -> loading.setVisible(false));

        new Thread(task).start();
    }

    @FXML
    private void FechaDeHoy(){
        datePicker.setValue(LocalDate.now());
        buscarImagen();
    }

    @FXML
    private void abrirVideo() {
        try {
            if (ultimoVideoUrl == null || ultimoVideoUrl.isBlank()) return;
            java.awt.Desktop.getDesktop().browse(java.net.URI.create(ultimoVideoUrl));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean validarFecha(LocalDate fecha) {
        if (fecha == null) {
            mostrarAlert("Fecha requerida", "Seleccioná una fecha.");
            return false;
        }
        if (fecha.isBefore(MIN_APOD_DATE)) {
            mostrarAlert("Fecha inválida",
                    "APOD no tiene datos antes del 16 de junio de 1995.");
            return false;
        }
        return true;
    }

    private void mostrarAlert(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }


    @FXML
    private void cambioTema() {
        var scene = root.getScene();
        scene.getStylesheets().clear();

        String css = oscuro ? "light-theme.css" : "dark-theme.css";
        oscuro = !oscuro;

        scene.getStylesheets().add(
                getClass().getResource("/sv/arrupe/apinasa/view/" + css).toExternalForm()
        );
    }

}

