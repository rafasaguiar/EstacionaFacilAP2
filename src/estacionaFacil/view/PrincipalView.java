package estacionaFacil.view;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.controller.ReservaController;
import estacionaFacil.controller.VagaController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class PrincipalView {

    private VagaController vagaController;
    private EstadiaController estadiaController;
    private ReservaController reservaController;

    @FXML private BorderPane painelPrincipal;
    @FXML private Button btnDashboard;
    @FXML private Button btnVagas;
    @FXML private Button btnEntrada;
    @FXML private Button btnSaida;
    @FXML private Button btnReservas;
    @FXML private Button btnHistorico;
    @FXML private Button btnFinanceiro;

    private final String COR_NORMAL =
            "-fx-background-color: #24384E; "
            + "-fx-background-radius: 6; "
            + "-fx-text-fill: white; "
            + "-fx-font-size: 14px;";

    private final String COR_ATIVA =
            "-fx-background-color: #2563EB; "
            + "-fx-background-radius: 6; "
            + "-fx-text-fill: white; "
            + "-fx-font-size: 14px; "
            + "-fx-font-weight: bold;";

    public void setControllers(VagaController vagaController, EstadiaController estadiaController, ReservaController reservaController) {
        this.vagaController = vagaController;
        this.estadiaController = estadiaController;
        this.reservaController = reservaController;
        abrirDashboard();
    }

    private void abrirTela(String fxml, String titulo, Button botaoSelecionado) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/estacionaFacil/view/" + fxml));
            Parent tela = loader.load();
            Object view = loader.getController();

            if (view instanceof DashboardView) {
                ((DashboardView) view).setControllers(vagaController, estadiaController, reservaController);
            } else if (view instanceof MapaView) {
                MapaView mapaView = (MapaView) view;
                mapaView.setAcaoAtualizar(
                        () -> mapaView.mostrarVagas(vagaController.listarVagas()));
                mapaView.mostrarVagas(vagaController.listarVagas());
            } else if (view instanceof EntradaView) {
                ((EntradaView) view).setControllers(
                        vagaController, estadiaController);
            } else if (view instanceof SaidaView) {
                ((SaidaView) view).setControllers(estadiaController);
            } else if (view instanceof ReservasView) {
                ((ReservasView) view).setControllers(reservaController);
            } else if (view instanceof HistoricoView) {
                ((HistoricoView) view).setControllers(estadiaController);
            } else if (view instanceof FinanceiroView) {
                ((FinanceiroView) view).setControllers(estadiaController);
            }

            painelPrincipal.setCenter(tela);

            btnDashboard.setStyle(COR_NORMAL);
            btnVagas.setStyle(COR_NORMAL);
            btnEntrada.setStyle(COR_NORMAL);
            btnSaida.setStyle(COR_NORMAL);
            btnReservas.setStyle(COR_NORMAL);
            btnHistorico.setStyle(COR_NORMAL);
            if (btnFinanceiro != null) {
                btnFinanceiro.setStyle(COR_NORMAL);
            }
            botaoSelecionado.setStyle(COR_ATIVA);

            if (painelPrincipal.getScene() != null) {
                Stage stage = (Stage) painelPrincipal.getScene().getWindow();
                if (stage != null) {
                    stage.setTitle("EstacionaFácil — " + titulo);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Aviso");
            alert.setHeaderText(null);
            alert.setContentText("Não foi possível abrir a tela " + titulo + ".");
            alert.showAndWait();
        }
    }

    @FXML
    private void abrirDashboard() {
        abrirTela("dashboard.fxml", "Dashboard", btnDashboard);
    }

    @FXML
    private void abrirVagas() {
        abrirTela("mapa.fxml", "Mapa de Vagas", btnVagas);
    }

    @FXML
    private void abrirEntrada() {
        abrirTela("entrada.fxml", "Registrar Entrada", btnEntrada);
    }

    @FXML
    private void abrirSaida() {
        abrirTela("saida.fxml", "Registrar Saída", btnSaida);
    }

    @FXML
    private void abrirReservas() {
        abrirTela("reservas.fxml", "Reservas", btnReservas);
    }

    @FXML
    private void abrirHistorico() {
        abrirTela("historico.fxml", "Histórico", btnHistorico);
    }

    @FXML
    private void abrirFinanceiro() {
        abrirTela("financeiro.fxml", "Financeiro", btnFinanceiro);
    }
}
