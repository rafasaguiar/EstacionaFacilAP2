package estacionaFacil.view;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.controller.ReservaController;
import estacionaFacil.controller.VagaController;
import estacionaFacil.model.Categoria;
import estacionaFacil.model.Estadia;
import estacionaFacil.model.Reserva;
import estacionaFacil.model.StatusReserva;
import estacionaFacil.model.StatusVaga;
import estacionaFacil.model.Vaga;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class DashboardView {

    @FXML private Label totalVagas;
    @FXML private Label totalLivres;
    @FXML private Label totalOcupadas;
    @FXML private Label totalReservadas;

    @FXML private Label catCarros;
    @FXML private Label catMotos;
    @FXML private Label catVans;
    @FXML private Label catCaminhoes;
    @FXML private Label catBicicletas;
    @FXML private Label catOnibus;

    @FXML private ListView<String> listaAtividadesRecentes;

    private VagaController vagaController;
    private EstadiaController estadiaController;
    private ReservaController reservaController;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private static class Atividade {

        private final LocalDateTime horario;
        private final String descricao;

        public Atividade(LocalDateTime horario, String descricao) {

            this.horario = horario;
            this.descricao = descricao;
        }
    }

    public void setControllers(VagaController vagaController, EstadiaController estadiaController, ReservaController reservaController) {

        this.vagaController = vagaController;
        this.estadiaController = estadiaController;
        this.reservaController = reservaController;

        atualizarTela();
    }

    private void atualizarTela() {

        totalVagas.setText(String.valueOf(vagaController.getQuantidadeVagas()));

        totalLivres.setText(String.valueOf(vagaController.contarVagasLivres()));

        totalOcupadas.setText(String.valueOf(vagaController.contarVagasOcupadas()));

        totalReservadas.setText(String.valueOf(vagaController.contarVagasReservadas()));

        catCarros.setText(String.valueOf(contarOcupadas(Categoria.CARRO)));

        catMotos.setText(String.valueOf(contarOcupadas(Categoria.MOTO)));

        catVans.setText(String.valueOf(contarOcupadas(Categoria.VAN)));

        catCaminhoes.setText(String.valueOf(contarOcupadas(Categoria.CAMINHAO)));

        catBicicletas.setText(String.valueOf(contarOcupadas(Categoria.BICICLETA)));

        catOnibus.setText(String.valueOf(contarOcupadas(Categoria.ONIBUS)));

        atualizarAtividades();
    }

    private void atualizarAtividades() {

        listaAtividadesRecentes.getItems().clear();

        ArrayList<Atividade> atividades = new ArrayList<>();

        for (Estadia e : estadiaController.listarEstadias()) {

            String placa = e.getVeiculo().getIdentificacao();
            String modelo = e.getVeiculo().getModelo();
            int vaga = e.getVaga().getNumero();

            atividades.add(new Atividade(e.getEntrada(),"[ENTRADA] " + placa + " (" + modelo + ")" + " - Vaga #" + vaga + " às " + e.getEntrada().format(fmt)));

            if (e.getSaida() != null) {

                String valor = String.format(
                        Locale.forLanguageTag("pt-BR"), "R$ %.2f", e.getValor());

                atividades.add(new Atividade(e.getSaida(), "[SAÍDA] " + placa + " (" + modelo + ")" + " - Vaga #" + vaga + " às " + e.getSaida().format(fmt) + " | " + valor));
            }
        }

        atividades.sort((a, b) -> b.horario.compareTo(a.horario));

        for (Atividade atividade : atividades) {

            listaAtividadesRecentes.getItems().add(atividade.descricao);
        }

        ArrayList<String> atividadesReservas = new ArrayList<>();

        if (reservaController != null) {

            for (Reserva r : reservaController.listarReservas()) {

                String placa = r.getIdentificacao();
                String cliente = r.getCliente();
                int vaga = r.getVaga().getNumero();
                String hora = r.getHorario().format(fmt);

                String descricao = "";

                if (r.getStatus() == StatusReserva.PENDENTE) {

                    descricao = "[RESERVA CRIADA] " + placa + " (" + cliente + ")" + " - Vaga #" + vaga + " para " + hora;

                } else if (r.getStatus() == StatusReserva.CANCELADA) {

                    descricao = "[RESERVA CANCELADA] " + placa + " (" + cliente + ")" + " - Vaga #" + vaga;

                } else if (r.getStatus() == StatusReserva.EXPIRADA) {

                    descricao = "[RESERVA EXPIRADA] " + placa + " (" + cliente + ")" + " - Vaga #" + vaga;

                } else if (r.getStatus() == StatusReserva.CONFIRMADA) {

                    descricao = "[RESERVA CONFIRMADA] " + placa + " (" + cliente + ")" + " - Vaga #" + vaga;
                }

                if (!descricao.isEmpty()) {
                    atividadesReservas.add(0, descricao);
                }
            }
        }

        listaAtividadesRecentes.getItems().addAll(atividadesReservas);
    }

    private int contarOcupadas(Categoria categoria) {

        int cont = 0;

        for (Vaga v : vagaController.listarVagas()) {

            if (v.getCategoria() == categoria
                    && v.getStatus() == StatusVaga.OCUPADA) {

                cont++;
            }
        }

        return cont;
    }
}