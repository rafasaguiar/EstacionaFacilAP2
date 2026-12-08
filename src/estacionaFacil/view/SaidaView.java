package estacionaFacil.view;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.model.Estadia;
import estacionaFacil.model.OperacaoInvalidaException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SaidaView {

    private EstadiaController estadiaController;

    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final List<String> placasAtivas = new ArrayList<>();
    private final Map<String, Estadia> estadiasAtivas = new LinkedHashMap<>();
    private boolean atualizandoLista = false;

    @FXML private ComboBox<String> saidaPlaca;

    @FXML private Label lblIdentificacao;
    @FXML private Label lblCategoria;
    @FXML private Label lblVaga;
    @FXML private Label lblEntrada;
    @FXML private Label lblValor;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        saidaPlaca.setPlaceholder(new Label("Nenhum veículo estacionado no momento"));
        saidaPlaca.setVisibleRowCount(8);

        saidaPlaca.setCellFactory(listView -> new ListCell<String>() {
            @Override
            protected void updateItem(String placa, boolean empty) {
                super.updateItem(placa, empty);
                if (empty || placa == null) {
                    setText(null);
                } else {
                    Estadia estadia = estadiasAtivas.get(placa);
                    if (estadia != null) {
                        setText(String.format("%s — %s (Vaga %02d)", placa, estadia.getVeiculo().getCategoria().name(), estadia.getVaga().getNumero()));
                    } else {
                        setText(placa);
                    }
                }
            }
        });

        saidaPlaca.setOnShowing(event -> {
            if (estadiaController == null) {
                return;
            }
            String textoAtual = obterIdentificacao();
            if (textoAtual.isEmpty() || estadiasAtivas.containsKey(textoAtual)) {
                carregarVeiculosAtivos(true);
            }
        });

        saidaPlaca.getEditor().setOnMouseClicked(event -> {
            if (estadiaController != null && !saidaPlaca.isShowing()) {
                saidaPlaca.show();
            }
        });

        saidaPlaca.setOnAction(event -> {
            if (atualizandoLista) {
                return;
            }
            String selecionada = saidaPlaca.getSelectionModel().getSelectedItem();
            if (selecionada != null && estadiasAtivas.containsKey(selecionada)) {
                mostrarEstadiaAtiva(estadiasAtivas.get(selecionada));
            }
        });

        saidaPlaca.getEditor().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && !saidaPlaca.isShowing()) {
                buscarVeiculo();
            }
        });

        saidaPlaca.getEditor().textProperty().addListener((obs, textoAntigo, novoTexto) -> {
            if (atualizandoLista || estadiaController == null) {
                return;
            }

            String textoDigitado = novoTexto == null ? "" : novoTexto;
            String filtro = textoDigitado.trim().toUpperCase(Locale.ROOT);
            String selecionada = saidaPlaca.getSelectionModel().getSelectedItem();

            if (selecionada != null && filtro.equals(selecionada)) {
                return;
            }

            Platform.runLater(() -> {
                if (atualizandoLista) {
                    return;
                }
                String textoCorrente = saidaPlaca.getEditor().getText();
                if (textoCorrente == null) {
                    textoCorrente = "";
                }
                if (!textoCorrente.equals(textoDigitado)) {
                    return;
                }

                List<String> filtradas = new ArrayList<>();
                for (String placa : placasAtivas) {
                    Estadia estadia = estadiasAtivas.get(placa);
                    String descricao = estadia != null
                            ? (placa + " " + estadia.getVeiculo().getCategoria().name()
                               + " " + String.format("%02d", estadia.getVaga().getNumero()))
                               .toUpperCase(Locale.ROOT)
                            : placa;

                    if (filtro.isEmpty() || descricao.contains(filtro)) {
                        filtradas.add(placa);
                    }
                }

                int caret = saidaPlaca.getEditor().getCaretPosition();

                atualizandoLista = true;
                try {
                    saidaPlaca.getSelectionModel().clearSelection();
                    saidaPlaca.getItems().setAll(filtradas);
                    saidaPlaca.getEditor().setText(textoDigitado);
                    saidaPlaca.getEditor().positionCaret(Math.min(caret, textoDigitado.length()));
                } finally {
                    atualizandoLista = false;
                }

                if (saidaPlaca.getEditor().isFocused()) {
                    if (!filtradas.isEmpty()) {
                        if (!saidaPlaca.isShowing()) {
                            saidaPlaca.show();
                        }
                    } else if (saidaPlaca.isShowing()) {
                        saidaPlaca.hide();
                    }
                }
            });
        });
    }

    public void setControllers(EstadiaController estadiaController) {
        this.estadiaController = estadiaController;
        carregarVeiculosAtivos(false);
    }

    private void carregarVeiculosAtivos(boolean preservarTexto) {
        if (estadiaController == null) {
            return;
        }

        String textoAtual = preservarTexto ? saidaPlaca.getEditor().getText() : null;
        int caret = preservarTexto ? saidaPlaca.getEditor().getCaretPosition() : 0;

        estadiasAtivas.clear();
        placasAtivas.clear();

        for (Estadia estadia : estadiaController.listarEstadias()) {
            if (estadia.estaAtiva() && estadia.getVeiculo() != null) {
                String placa = estadia.getVeiculo().getIdentificacao()
                        .trim()
                        .toUpperCase(Locale.ROOT);
                estadiasAtivas.put(placa, estadia);
                placasAtivas.add(placa);
            }
        }

        atualizandoLista = true;
        try {
            saidaPlaca.getItems().setAll(placasAtivas);
            if (preservarTexto && textoAtual != null) {
                saidaPlaca.getEditor().setText(textoAtual);
                saidaPlaca.getEditor().positionCaret(Math.min(caret, textoAtual.length()));
            }
        } finally {
            atualizandoLista = false;
        }
    }

    @FXML
    private void buscarVeiculo() {
        String identificacao = obterIdentificacao();

        if (identificacao.isEmpty()) {
            mostrarErro("Informe ou selecione a placa ou o código do veículo.");
            return;
        }

        Estadia estadia = estadiaController.buscarEstadiaAtiva(identificacao);

        if (estadia == null) {
            limparInformacoes();
            mostrarErro("Nenhum veículo ativo foi encontrado.");
            return;
        }

        mostrarEstadiaAtiva(estadia);
    }

    private void mostrarEstadiaAtiva(Estadia estadia) {
        mostrarEstadia(estadia);
        lblValor.setText("A calcular");
        lblStatus.setText("Veículo estacionado");
    }

    @FXML
    private void registrarSaida() {
        String identificacao = obterIdentificacao();

        if (identificacao.isEmpty()) {
            mostrarErro("Informe ou selecione a placa ou o código do veículo.");
            return;
        }

        try {
            Estadia estadia = estadiaController.registrarSaida(identificacao);

            mostrarEstadia(estadia);

            String valor = String.format(
                    Locale.forLanguageTag("pt-BR"),
                    "R$ %.2f",
                    estadia.getValor());

            lblValor.setText(valor);
            lblStatus.setText("Estadia finalizada");

            atualizandoLista = true;
            try {
                saidaPlaca.getSelectionModel().clearSelection();
                saidaPlaca.setValue(null);
                saidaPlaca.getEditor().clear();
            } finally {
                atualizandoLista = false;
            }
            carregarVeiculosAtivos(false);

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Saída registrada");
            alerta.setHeaderText("Estadia finalizada com sucesso!");
            alerta.setContentText(
                    "Veículo: "
                    + estadia.getVeiculo().getIdentificacao()
                    + "\nVaga liberada: "
                    + estadia.getVaga().getNumero()
                    + "\nValor total: "
                    + valor);

            alerta.showAndWait();

        } catch (OperacaoInvalidaException e) {
            limparInformacoes();
            mostrarErro(e.getMessage());
        }
    }

    private void mostrarEstadia(Estadia estadia) {
        lblIdentificacao.setText(estadia.getVeiculo().getIdentificacao());
        lblCategoria.setText(estadia.getVeiculo().getCategoria().name());
        lblVaga.setText(String.format("%02d", estadia.getVaga().getNumero()));
        lblEntrada.setText(estadia.getEntrada().format(formato));
    }

    private String obterIdentificacao() {
        String texto = saidaPlaca.getEditor().getText();
        if (texto == null) {
            texto = saidaPlaca.getValue();
        }
        if (texto == null) {
            return "";
        }
        return texto.trim().toUpperCase(Locale.ROOT);
    }

    @FXML
    private void limpar() {
        atualizandoLista = true;
        try {
            saidaPlaca.getSelectionModel().clearSelection();
            saidaPlaca.setValue(null);
            saidaPlaca.getEditor().clear();
        } finally {
            atualizandoLista = false;
        }
        carregarVeiculosAtivos(false);
        limparInformacoes();
        saidaPlaca.requestFocus();
    }

    private void limparInformacoes() {
        lblIdentificacao.setText("—");
        lblCategoria.setText("—");
        lblVaga.setText("—");
        lblEntrada.setText("—");
        lblValor.setText("—");
        lblStatus.setText("Aguardando consulta");
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Atenção");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}