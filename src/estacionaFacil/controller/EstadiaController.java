package estacionaFacil.controller;

import estacionaFacil.model.*;
import java.util.ArrayList;
import java.io.IOException;

public class EstadiaController {

    private VagaRepository vagas;
    private EstadiaRepository estadias;
    private ReservaRepository reservas;
    private EstacionamentoRepositorio repositorio;

    public EstadiaController(VagaRepository vagas, EstadiaRepository estadias, ReservaRepository reservas, EstacionamentoRepositorio repositorio) {
        this.vagas = vagas;
        this.estadias = estadias;
        this.reservas = reservas;
        this.repositorio = repositorio;
    }

    public ArrayList<Estadia> listarEstadias() {
        return estadias.listar();
    }

    public Estadia buscarEstadiaAtiva(String identificacao) {
        return estadias.buscarAtiva(identificacao);
    }

    public Estadia registrarEntrada(Veiculo veiculo)
            throws OperacaoInvalidaException {

        reservas.verificarExpiradas();

        if (veiculo == null || veiculo.getIdentificacao() == null || veiculo.getIdentificacao().trim().isEmpty()) {
            throw new OperacaoInvalidaException("Veiculo invalido.");
        }

        if (estadias.buscarAtiva(veiculo.getIdentificacao()) != null) {
            throw new OperacaoInvalidaException("Este veiculo ja esta estacionado.");
        }

        if (reservas.buscarPendente(veiculo.getIdentificacao()) != null) {

            throw new OperacaoInvalidaException("Este veiculo possui uma reserva pendente.");
        }

        Vaga vaga = vagas.buscarLivre(veiculo.getCategoria());

        if (vaga == null) {
            throw new OperacaoInvalidaException("Nao existem vagas livres para esta categoria.");
        }

        Estadia estadia = new Estadia(veiculo, vaga);

        vaga.ocupar();
        estadias.adicionar(estadia);

        salvarDados();

        return estadia;
    }

    public Estadia registrarSaida(String identificacao)
            throws OperacaoInvalidaException {

        reservas.verificarExpiradas();

        Estadia estadia = estadias.buscarAtiva(identificacao);

        if (estadia == null) {
            throw new OperacaoInvalidaException("Veiculo nao encontrado.");
        }

        estadia.finalizar();
        estadia.getVaga().liberar();

        salvarDados();

        return estadia;
    }

    private void salvarDados()
            throws OperacaoInvalidaException {

        try {
            repositorio.salvar(vagas, estadias, reservas);

        } catch (IOException e) {

            throw new OperacaoInvalidaException("Operacao realizada em memoria, mas houve erro ao salvar os dados.");
        }
    }
}
