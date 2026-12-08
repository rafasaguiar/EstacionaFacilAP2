package estacionaFacil.view;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.controller.VagaController;
import estacionaFacil.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class EntradaView {

    @FXML private ComboBox<Categoria> entradaCategoria;
    @FXML private TextField entradaPlaca;
    @FXML private TextField entradaModelo;
    @FXML private TextField entradaCor;
    @FXML private Label lblPrevTarifa;

    @FXML private Label catCarros;
    @FXML private Label catMotos;
    @FXML private Label catVans;
    @FXML private Label catCaminhoes;
    @FXML private Label catBicicletas;
    @FXML private Label catOnibus;

    private VagaController vagaController;
    private EstadiaController estadiaController;

    @FXML
    public void initialize() {
        entradaCategoria.getItems().setAll(Categoria.values());
        entradaCategoria.setValue(Categoria.CARRO);
        aoSelecionarCategoria();
    }

    public void setControllers(VagaController vagaController, EstadiaController estadiaController) {
        this.vagaController = vagaController;
        this.estadiaController = estadiaController;
        atualizarDisponibilidade();
    }

    @FXML
    private void aoSelecionarCategoria() {
        Categoria cat = entradaCategoria.getValue();
        if (cat == null) return;

        Veiculo temp = criarVeiculo(cat, "TEMP", "", "");
        lblPrevTarifa.setText(String.format("R$ %.2f", temp.getTarifaHora()).replace('.', ','));
    }

    @FXML
    private void registrarEntrada() {
        Categoria cat = entradaCategoria.getValue();
        String placa = entradaPlaca.getText().trim().toUpperCase();
        String modelo = entradaModelo.getText().trim();
        String cor = entradaCor.getText().trim();

        if (cat == null || placa.isEmpty() || modelo.isEmpty() || cor.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atenção", "Preencha todos os campos.");
            return;
        }

        try {
            Veiculo veiculo = criarVeiculo(cat, placa, modelo, cor);
            Estadia estadia = estadiaController.registrarEntrada(veiculo);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso",
                "Veículo " + placa + " estacionado na Vaga #" + estadia.getVaga().getNumero() + "!");

            limparCampos();
            atualizarDisponibilidade();

        } catch (OperacaoInvalidaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", e.getMessage());
        }
    }

    @FXML
    private void limparCampos() {
        entradaPlaca.clear();
        entradaModelo.clear();
        entradaCor.clear();
        entradaCategoria.setValue(Categoria.CARRO);
        aoSelecionarCategoria();
    }

    private void atualizarDisponibilidade() {
        catCarros.setText(String.valueOf(vagaController.contarVagasLivres(Categoria.CARRO)));
        catMotos.setText(String.valueOf(vagaController.contarVagasLivres(Categoria.MOTO)));
        catVans.setText(String.valueOf(vagaController.contarVagasLivres(Categoria.VAN)));
        catCaminhoes.setText(String.valueOf(vagaController.contarVagasLivres(Categoria.CAMINHAO)));
        catBicicletas.setText(String.valueOf(vagaController.contarVagasLivres(Categoria.BICICLETA)));
        catOnibus.setText(String.valueOf(vagaController.contarVagasLivres(Categoria.ONIBUS)));
    }

    private Veiculo criarVeiculo(Categoria cat, String placa, String modelo, String cor) {
        if (cat == Categoria.CARRO) return new Carro(placa, modelo, cor);
        if (cat == Categoria.MOTO) return new Moto(placa, modelo, cor);
        if (cat == Categoria.VAN) return new Van(placa, modelo, cor);
        if (cat == Categoria.CAMINHAO) return new Caminhao(placa, modelo, cor);
        if (cat == Categoria.BICICLETA) return new Bicicleta(placa, modelo, cor);
        return new Onibus(placa, modelo, cor);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}