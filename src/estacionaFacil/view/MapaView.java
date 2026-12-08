package estacionaFacil.view;

import estacionaFacil.model.Categoria;
import estacionaFacil.model.StatusVaga;
import estacionaFacil.model.Vaga;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.TilePane;

import java.util.ArrayList;
import java.util.List;

public class MapaView {

    @FXML
    private TilePane mapaVagas;

    @FXML
    private ComboBox<String> filtroCategoria;

    @FXML
    private ComboBox<String> filtroStatus;

    private List<Vaga> todasVagas = new ArrayList<>();
    private Runnable acaoAtualizar;

    @FXML
    private void initialize() {
        filtroCategoria.getItems().add("Todas");
        for (Categoria c : Categoria.values()) {
            filtroCategoria.getItems().add(c.name());
        }
        filtroCategoria.setValue("Todas");

        filtroStatus.getItems().add("Todos");
        for (StatusVaga s : StatusVaga.values()) {
            filtroStatus.getItems().add(s.name());
        }
        filtroStatus.setValue("Todos");
    }

    public void setAcaoAtualizar(Runnable acaoAtualizar) {
        this.acaoAtualizar = acaoAtualizar;
    }

    @FXML
    private void atualizar() {
        if (acaoAtualizar != null) {
            acaoAtualizar.run();
        }
    }

    public void mostrarVagas(List<Vaga> vagas) {
        this.todasVagas = new ArrayList<>(vagas);
        aplicarFiltros();
    }

    @FXML
    private void aplicarFiltros() {
        String catSelecionada = filtroCategoria.getValue();
        String statusSelecionado = filtroStatus.getValue();

        mapaVagas.getChildren().clear();

        for (Vaga vaga : todasVagas) {
            boolean combinaCategoria = catSelecionada == null || catSelecionada.equals("Todas") || vaga.getCategoria().name().equals(catSelecionada);

            boolean combinaStatus = statusSelecionado == null || statusSelecionado.equals("Todos") || vaga.getStatus().name().equals(statusSelecionado);

            if (combinaCategoria && combinaStatus) {
                Label bloco = new Label(String.format("%02d", vaga.getNumero()));
                bloco.setAlignment(Pos.CENTER);
                bloco.setPrefSize(88, 64);
                bloco.getStyleClass().add("vaga-tile");

                switch (vaga.getStatus()) {
                    case LIVRE:
                        bloco.getStyleClass().add("livre");
                        break;
                    case OCUPADA:
                        bloco.getStyleClass().add("ocupada");
                        break;
                    case RESERVADA:
                        bloco.getStyleClass().add("reservada");
                        break;
                }

                Tooltip dica = new Tooltip("Vaga " + String.format("%02d", vaga.getNumero()) +
                    "\nCategoria: " + vaga.getCategoria() +
                    "\nStatus: " + vaga.getStatus()
                );
                bloco.setTooltip(dica);

                mapaVagas.getChildren().add(bloco);
            }
        }
    }

    @FXML
    private void limparFiltros() {
        
        filtroCategoria.setValue("Todas");
        filtroStatus.setValue("Todos");
        aplicarFiltros();
    }
}