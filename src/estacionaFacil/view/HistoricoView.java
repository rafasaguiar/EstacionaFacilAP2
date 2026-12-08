package estacionaFacil.view;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.model.Categoria;
import estacionaFacil.model.Estadia;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class HistoricoView {

    private EstadiaController estadiaController;

    private final ArrayList<Estadia> todasEstadias =
            new ArrayList<>();

    private final DateTimeFormatter formato =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TextField filtroIdentificacao;
    @FXML private ComboBox<String> filtroCategoria;
    @FXML private ComboBox<String> filtroStatus;

    @FXML private TableView<Estadia> listaHistorico;

    @FXML private TableColumn<Estadia, String> colPlaca;
    @FXML private TableColumn<Estadia, String> colCategoria;
    @FXML private TableColumn<Estadia, String> colModelo;
    @FXML private TableColumn<Estadia, String> colCor;
    @FXML private TableColumn<Estadia, String> colVaga;
    @FXML private TableColumn<Estadia, String> colEntrada;
    @FXML private TableColumn<Estadia, String> colSaida;
    @FXML private TableColumn<Estadia, String> colValor;
    @FXML private TableColumn<Estadia, String> colStatus;

    @FXML private Label lblTotalRegistros;

    @FXML
    private void initialize() {

        filtroCategoria.getItems().add("Todas");

        for (Categoria categoria : Categoria.values()) {
            filtroCategoria.getItems().add(categoria.name());
        }

        filtroStatus.getItems().setAll("Todos", "Ativa", "Finalizada");

        filtroCategoria.setValue("Todas");
        filtroStatus.setValue("Todos");

        colPlaca.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getVeiculo().getIdentificacao()));

        colCategoria.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getVeiculo().getCategoria().name()));

        colModelo.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getVeiculo().getModelo()));

        colCor.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getVeiculo().getCor()));

        colVaga.setCellValueFactory(dado -> new SimpleStringProperty(String.format("%02d", dado.getValue().getVaga().getNumero())));

        colEntrada.setCellValueFactory(dado ->new SimpleStringProperty(dado.getValue().getEntrada().format(formato)));

        colSaida.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().estaAtiva() ? "—" : dado.getValue().getSaida().format(formato)));

        colValor.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().estaAtiva()? "—": String.format(Locale.forLanguageTag("pt-BR"),"R$ %.2f", dado.getValue().getValor())));

        colStatus.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().estaAtiva() ? "Ativa" : "Finalizada"));

        colStatus.setCellFactory(coluna -> new TableCell<Estadia, String>() {

            @Override
            protected void updateItem(
                    String status, boolean empty) {

                super.updateItem(status, empty);

                setText(null);
                setGraphic(null);

                if (empty || status == null) {
                    return;
                }

                Label indicador = new Label(status);

                indicador.getStyleClass().add("status-badge");

                if (status.equals("Ativa")) {

                    indicador.getStyleClass()
                            .add("status-pendente");

                } else {

                    indicador.getStyleClass()
                            .add("status-confirmada");
                }

                setGraphic(indicador);
            }
        });

        filtroIdentificacao.textProperty().addListener(
                (observable, anterior, atual) ->
                        aplicarFiltros());
    }

    public void setControllers(
            EstadiaController estadiaController) {

        this.estadiaController = estadiaController;

        atualizar();
    }

    @FXML
    private void atualizar() {

        if (estadiaController == null) {
            return;
        }

        todasEstadias.clear();

        todasEstadias.addAll(estadiaController.listarEstadias());

        todasEstadias.sort((a, b) -> b.getEntrada().compareTo(a.getEntrada()));

        aplicarFiltros();
    }

    @FXML
    private void aplicarFiltros() {

        if (estadiaController == null) {
            return;
        }

        String identificacao = filtroIdentificacao.getText().trim().toUpperCase(Locale.ROOT);

        String categoria = filtroCategoria.getValue();

        String status = filtroStatus.getValue();

        ArrayList<Estadia> filtradas =
                new ArrayList<>();

        for (Estadia estadia : todasEstadias) {

            boolean combinaIdentificacao = estadia.getVeiculo().getIdentificacao().toUpperCase(Locale.ROOT).contains(identificacao);

            boolean combinaCategoria = categoria == null || categoria.equals("Todas") || estadia.getVeiculo().getCategoria().name().equals(categoria);

            boolean combinaStatus = status == null || status.equals("Todos") || (status.equals("Ativa") && estadia.estaAtiva()) || (status.equals("Finalizada") && !estadia.estaAtiva());

            if (combinaIdentificacao && combinaCategoria && combinaStatus) {

                filtradas.add(estadia);
            }
        }

        listaHistorico.getItems().setAll(filtradas);

        if (filtradas.size() == 1) {

            lblTotalRegistros.setText("1 registro encontrado");

        } else {

            lblTotalRegistros.setText(filtradas.size() + " registros encontrados");
        }
    }

    @FXML
    private void limparFiltros() {

        filtroIdentificacao.clear();

        filtroCategoria.setValue("Todas");

        filtroStatus.setValue("Todos");

        aplicarFiltros();
    }
}