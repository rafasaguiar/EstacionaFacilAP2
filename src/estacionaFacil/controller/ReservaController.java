package estacionaFacil.controller;

import estacionaFacil.model.*;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.io.IOException;

public class ReservaController {

    private VagaRepository vagas;
    private EstadiaRepository estadias;
    private ReservaRepository reservas;
    private EstacionamentoRepositorio repositorio;

    public ReservaController(VagaRepository vagas, EstadiaRepository estadias, ReservaRepository reservas, EstacionamentoRepositorio repositorio) {
        this.vagas = vagas;
        this.estadias = estadias;
        this.reservas = reservas;
        this.repositorio = repositorio;
    }

    public ArrayList<Reserva> listarReservas() {
        reservas.verificarExpiradas();
        return reservas.listar();
    }

    public Reserva buscarReserva(int codigo) {
        reservas.verificarExpiradas();
        return reservas.buscar(codigo);
    }

    public Reserva buscarReservaPendente(String identificacao) {
        reservas.verificarExpiradas();
        return reservas.buscarPendente(identificacao);
    }

    public Veiculo buscarVeiculoDaReserva(Reserva reserva) {
        if (reserva == null || reserva.getStatus() != StatusReserva.CONFIRMADA) {
            return null;
        }

        ArrayList<Estadia> lista = estadias.listar();
        for (int i = lista.size() - 1; i >= 0; i--) {
            Estadia estadia = lista.get(i);
            if (estadia.getVeiculo() != null && estadia.getVeiculo().getIdentificacao().equalsIgnoreCase(reserva.getIdentificacao()) && estadia.getVaga() != null && estadia.getVaga().getNumero() == reserva.getVaga().getNumero()) {
                return estadia.getVeiculo();
            }
        }

        return null;
    }

    public Reserva criarReserva(String cliente, String identificacao, Categoria categoria, LocalDateTime horario)
            throws OperacaoInvalidaException {

        reservas.verificarExpiradas();

        if (cliente == null || cliente.trim().isEmpty() || identificacao == null || identificacao.trim().isEmpty() || categoria == null || horario == null) {
            throw new OperacaoInvalidaException("Dados da reserva invalidos.");
        }

        LocalDateTime agora = LocalDateTime.now();

        if (horario.isBefore(agora)) {
            throw new OperacaoInvalidaException("Nao e possivel reservar um horario passado.");
        }

        if (horario.toLocalDate().isAfter(agora.toLocalDate().plusDays(7))) {
            throw new OperacaoInvalidaException("Reservas permitidas com no maximo 7 dias de antecedencia.");
        }

        if (estadias.buscarAtiva(identificacao) != null) {
            throw new OperacaoInvalidaException("Este veiculo ja esta estacionado.");
        }

        if (reservas.buscarPendente(identificacao) != null) {
            throw new OperacaoInvalidaException("Este veiculo ja possui uma reserva.");
        }

        Vaga vaga = vagas.buscarLivre(categoria);

        if (vaga == null) {
            throw new OperacaoInvalidaException("Nao existem vagas disponiveis.");
        }

        Reserva reserva = new Reserva(reservas.proximoCodigo(), cliente, identificacao, vaga, horario);

        vaga.reservar();
        reservas.adicionar(reserva);

        salvarDados();

        return reserva;
    }

    private Reserva localizarReservaPendente(int codigo)
            throws OperacaoInvalidaException {

        reservas.verificarExpiradas();

        Reserva reserva = reservas.buscar(codigo);

        if (reserva == null) {
            throw new OperacaoInvalidaException("Reserva nao encontrada.");
        }

        if (!reserva.estaPendente()) {
            throw new OperacaoInvalidaException("Esta reserva nao esta pendente.");
        }

        return reserva;
    }

    public void cancelarReserva(int codigo)
            throws OperacaoInvalidaException {

        Reserva reserva = localizarReservaPendente(codigo);

        reserva.cancelar();
        reserva.getVaga().liberar();

        Vaga vagaOficial = vagas.buscar(reserva.getVaga().getNumero());
        if (vagaOficial != null) {
            vagaOficial.liberar();
        }

        salvarDados();
    }

    public void excluirReserva(int codigo)
            throws OperacaoInvalidaException {

        reservas.verificarExpiradas();

        Reserva reserva = reservas.buscar(codigo);

        if (reserva == null) {
            throw new OperacaoInvalidaException("Reserva nao encontrada.");
        }

        if (reserva.getStatus() == StatusReserva.CONFIRMADA) {
            Estadia ativa = estadias.buscarAtiva(reserva.getIdentificacao());
            if (ativa != null && ativa.getVaga() != null && reserva.getVaga() != null && ativa.getVaga().getNumero() == reserva.getVaga().getNumero()) {
                throw new OperacaoInvalidaException("Finalize a saida do veiculo antes de excluir esta reserva.");
            }
        }

        if (reserva.estaPendente() && reserva.getVaga() != null) {
            reserva.getVaga().liberar();

            Vaga vagaOficial = vagas.buscar(reserva.getVaga().getNumero());
            if (vagaOficial != null) {
                vagaOficial.liberar();
            }
        }

        if (!reservas.remover(codigo)) {
            throw new OperacaoInvalidaException("Nao foi possivel excluir a reserva.");
        }

        salvarDados();
    }

    public Estadia confirmarReserva(int codigo, Veiculo veiculo)
            throws OperacaoInvalidaException {

        Reserva reserva = localizarReservaPendente(codigo);

        if (veiculo == null || veiculo.getIdentificacao() == null || veiculo.getIdentificacao().trim().isEmpty()) {
            throw new OperacaoInvalidaException("Veiculo invalido.");
        }

        if (veiculo.getModelo() == null || veiculo.getModelo().trim().isEmpty() || veiculo.getCor() == null || veiculo.getCor().trim().isEmpty()) {
            throw new OperacaoInvalidaException("Informe o modelo e a cor do veiculo.");
        }

        if (!reserva.getIdentificacao().equalsIgnoreCase(veiculo.getIdentificacao())) {
            throw new OperacaoInvalidaException("Veiculo diferente do informado na reserva.");
        }

        if (reserva.getVaga().getCategoria() != veiculo.getCategoria()) {
            throw new OperacaoInvalidaException("Categoria do veiculo incompativel.");
        }

        if (estadias.buscarAtiva(veiculo.getIdentificacao()) != null) {
            throw new OperacaoInvalidaException("Este veiculo ja esta estacionado.");
        }

        if (reserva.getVaga().getStatus() != StatusVaga.RESERVADA) {
            throw new OperacaoInvalidaException("A vaga reservada esta indisponivel.");
        }

        Estadia estadia = new Estadia(veiculo, reserva.getVaga());

        reserva.confirmar();
        reserva.getVaga().ocupar();

        estadias.adicionar(estadia);

        salvarDados();

        return estadia;
    }

    public void verificarReservasExpiradas() {
        reservas.verificarExpiradas();
    }

    private void salvarDados()
            throws OperacaoInvalidaException {

        try {
            repositorio.salvar(vagas, estadias, reservas);
        } catch (IOException e) {
            throw new OperacaoInvalidaException(
                    "Operacao realizada em memoria, mas houve erro ao salvar os dados.");
        }
    }
}