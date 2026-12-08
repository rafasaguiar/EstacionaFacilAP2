package estacionaFacil.view;

import estacionaFacil.controller.ReservaController;
import estacionaFacil.model.Bicicleta;
import estacionaFacil.model.Caminhao;
import estacionaFacil.model.Carro;
import estacionaFacil.model.Categoria;
import estacionaFacil.model.Estadia;
import estacionaFacil.model.Moto;
import estacionaFacil.model.Onibus;
import estacionaFacil.model.OperacaoInvalidaException;
import estacionaFacil.model.Reserva;
import estacionaFacil.model.Van;
import estacionaFacil.model.Veiculo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ReservasView {

    private ReservaController reservaController;
    private final DateTimeFormatter formatoDataHora = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

    @FXML private TextField resCliente;
    @FXML private TextField resPlaca;
    @FXML private DatePicker resData;
    @FXML private TextField resHora;
    @FXML private TextField resCodigo;
    @FXML private TextField resModelo;
    @FXML private TextField resCor;
    @FXML private ComboBox<Categoria> resCategoria;

    @FXML private TableView<Reserva> tabelaReservas;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colIdentificacao;
    @FXML private TableColumn<Reserva, String> colCategoria;
    @FXML private TableColumn<Reserva, String> colVeiculo;
    @FXML private TableColumn<Reserva, String> colHorario;
    @FXML private TableColumn<Reserva, String> colVaga;
    @FXML private TableColumn<Reserva, String> colStatus;

    @FXML
    private void initialize() {
        resCategoria.getItems().setAll(Categoria.values());

        resData.setValue(LocalDate.now());
        resData.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                LocalDate hoje = LocalDate.now();
                if (empty || item == null || item.isBefore(hoje) || item.isAfter(hoje.plusDays(7))) {
                    setDisable(true);
                }
            }
        });

        colCodigo.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getCodigo())));
        colCliente.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCliente()));
        colIdentificacao.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getIdentificacao()));
        colCategoria.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getVaga().getCategoria().toString()));
        colVeiculo.setCellValueFactory(c -> {
            Veiculo v = reservaController != null ? reservaController.buscarVeiculoDaReserva(c.getValue()) : null;
            if (v == null) {
                return new SimpleStringProperty("—");
            }
            String modelo = v.getModelo() == null ? "" : v.getModelo().trim();
            String cor = v.getCor() == null ? "" : v.getCor().trim();
            if (modelo.isEmpty() && cor.isEmpty()) {
                return new SimpleStringProperty("—");
            }
            if (modelo.isEmpty()) {
                return new SimpleStringProperty(cor);
            }
            if (cor.isEmpty()) {
                return new SimpleStringProperty(modelo);
            }
            return new SimpleStringProperty(modelo + " - " + cor);
        });
        colHorario.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getHorario().format(formatoDataHora)));
        colVaga.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("%02d", c.getValue().getVaga().getNumero())));
        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().toString()));

        colStatus.setCellFactory(col -> new TableCell<Reserva, String>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    badge.setText(status);
                    badge.getStyleClass().setAll("status-badge");
                    switch (status) {
                        case "PENDENTE":
                            badge.getStyleClass().add("status-pendente");
                            break;
                        case "CONFIRMADA":
                            badge.getStyleClass().add("status-confirmada");
                            break;
                        case "CANCELADA":
                            badge.getStyleClass().add("status-cancelada");
                            break;
                        case "EXPIRADA":
                            badge.getStyleClass().add("status-expirada");
                            break;
                    }
                    setText(null);
                    setGraphic(badge);
                }
            }
        });

        tabelaReservas.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionada) -> {
            if (selecionada != null) {
                resCodigo.setText(String.valueOf(selecionada.getCodigo()));
            }
        });
    }

    public void setControllers(ReservaController reservaController) {
        this.reservaController = reservaController;
        atualizar();
    }

    @FXML
    public void atualizar() {
        if (reservaController != null) {
            tabelaReservas.getItems().setAll(reservaController.listarReservas());
            tabelaReservas.refresh();
        }
    }

    @FXML
    private void criarReserva() {
        if (reservaController == null) {
            mostrarErro("Controller de reservas não foi inicializado.");
            return;
        }

        String cliente = resCliente.getText() == null ? "" : resCliente.getText().trim();
        String identificacao = resPlaca.getText() == null ? "" : resPlaca.getText().trim().toUpperCase();
        Categoria categoria = resCategoria.getValue();
        LocalDate data = resData.getValue();
        String horarioTexto = resHora.getText() == null ? "" : resHora.getText().trim();

        if (data == null) {
            mostrarErro("Selecione uma data válida para a reserva.");
            return;
        }

        if (horarioTexto.isEmpty()) {
            mostrarErro("Informe o horário no formato HH:mm.");
            return;
        }

        try {
            LocalTime hora = LocalTime.parse(horarioTexto);
            LocalDateTime dataHora = LocalDateTime.of(data, hora);
            Reserva reserva = reservaController.criarReserva(cliente, identificacao, categoria, dataHora);

            resCliente.clear();
            resPlaca.clear();
            resData.setValue(LocalDate.now());
            resHora.clear();
            resCategoria.setValue(null);

            atualizar();
            mostrarMensagem("Reserva criada com sucesso.\nCódigo: " + reserva.getCodigo()
                    + " | Vaga: " + String.format("%02d", reserva.getVaga().getNumero())
                    + "\nData/Horário: " + reserva.getHorario().format(formatoDataHora));
        } catch (DateTimeParseException e) {
            mostrarErro("Horário inválido. Utilize o formato HH:mm (ex.: 18:00).");
        } catch (OperacaoInvalidaException e) {
            atualizar();
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void confirmarReserva() {
        if (reservaController == null) {
            mostrarErro("Controller de reservas não foi inicializado.");
            return;
        }

        String codigoTexto = resCodigo.getText() == null ? "" : resCodigo.getText().trim();

        try {
            int codigo = Integer.parseInt(codigoTexto);
            Reserva reserva = reservaController.buscarReserva(codigo);

            if (reserva == null) {
                mostrarErro("Reserva não encontrada.");
                return;
            }

            String modelo = resModelo.getText() == null ? "" : resModelo.getText().trim();
            String cor = resCor.getText() == null ? "" : resCor.getText().trim();

            if (modelo.isEmpty() || cor.isEmpty()) {
                mostrarErro("Informe o modelo e a cor do veículo para confirmar a chegada.");
                return;
            }

            Veiculo veiculo = criarVeiculo(
                    reserva.getVaga().getCategoria(),
                    reserva.getIdentificacao(),
                    modelo,
                    cor
            );

            Estadia estadia = reservaController.confirmarReserva(codigo, veiculo);

            limparCamposChegada();
            atualizar();
            mostrarMensagem("Chegada confirmada! Veículo estacionado na vaga "
                    + String.format("%02d", estadia.getVaga().getNumero()) + ".");
        } catch (NumberFormatException e) {
            mostrarErro("Código da reserva inválido.");
        } catch (OperacaoInvalidaException e) {
            atualizar();
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void cancelarReserva() {
        if (reservaController == null) {
            mostrarErro("Controller de reservas não foi inicializado.");
            return;
        }

        Integer codigo = obterCodigoSelecionado();
        if (codigo == null) {
            return;
        }

        Reserva reserva = reservaController.buscarReserva(codigo);
        if (reserva == null) {
            atualizar();
            mostrarErro("Reserva não encontrada.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar cancelamento");
        confirmacao.setHeaderText("Cancelar reserva #" + reserva.getCodigo() + "?");
        confirmacao.setContentText("Cliente: " + reserva.getCliente()
                + "\nIdentificação: " + reserva.getIdentificacao()
                + "\nStatus atual: " + reserva.getStatus()
                + "\n\nA vaga reservada será liberada e o status passará para CANCELADA.");

        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
            return;
        }

        try {
            reservaController.cancelarReserva(codigo);

            limparCamposChegada();
            atualizar();
            mostrarMensagem("Reserva cancelada com sucesso.");
        } catch (OperacaoInvalidaException e) {
            atualizar();
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void excluirReserva() {
        if (reservaController == null) {
            mostrarErro("Controller de reservas não foi inicializado.");
            return;
        }

        Integer codigo = obterCodigoSelecionado();
        if (codigo == null) {
            return;
        }

        Reserva reserva = reservaController.buscarReserva(codigo);
        if (reserva == null) {
            atualizar();
            mostrarErro("Reserva não encontrada.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir reserva #" + reserva.getCodigo() + "?");
        confirmacao.setContentText("Cliente: " + reserva.getCliente()
                + "\nIdentificação: " + reserva.getIdentificacao()
                + "\nStatus atual: " + reserva.getStatus()
                + "\n\nEsta ação removerá a reserva da lista permanentemente.");

        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
            return;
        }

        try {
            reservaController.excluirReserva(codigo);

            limparCamposChegada();
            atualizar();
            mostrarMensagem("Reserva excluída com sucesso.");
        } catch (OperacaoInvalidaException e) {
            atualizar();
            mostrarErro(e.getMessage());
        }
    }

    private Integer obterCodigoSelecionado() {
        String codigoTexto = resCodigo.getText() == null ? "" : resCodigo.getText().trim();

        if (!codigoTexto.isEmpty()) {
            try {
                return Integer.parseInt(codigoTexto);
            } catch (NumberFormatException e) {
                mostrarErro("Código da reserva inválido.");
                return null;
            }
        }

        Reserva selecionada = tabelaReservas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarErro("Selecione uma reserva na lista ou informe um código válido.");
            return null;
        }

        return selecionada.getCodigo();
    }

    private void limparCamposChegada() {
        resCodigo.clear();
        resModelo.clear();
        resCor.clear();
        tabelaReservas.getSelectionModel().clearSelection();
    }

    private Veiculo criarVeiculo(Categoria categoria, String identificacao, String modelo, String cor)
            throws OperacaoInvalidaException {
        if (categoria == null) {
            throw new OperacaoInvalidaException("Categoria inválida.");
        }
        switch (categoria) {
            case CARRO:
                return new Carro(identificacao, modelo, cor);
            case MOTO:
                return new Moto(identificacao, modelo, cor);
            case VAN:
                return new Van(identificacao, modelo, cor);
            case CAMINHAO:
                return new Caminhao(identificacao, modelo, cor);
            case BICICLETA:
                return new Bicicleta(identificacao, modelo, cor);
            case ONIBUS:
                return new Onibus(identificacao, modelo, cor);
            default:
                throw new OperacaoInvalidaException("Categoria inválida.");
        }
    }

    private void mostrarMensagem(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Mensagem");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}