
package estacionaFacil.controller;

import estacionaFacil.model.*;
import java.util.ArrayList;

public class VagaController {

    private VagaRepository vagas;
    private ReservaRepository reservas;

    public VagaController(VagaRepository vagas, ReservaRepository reservas) {
        this.vagas = vagas;
        this.reservas = reservas;
    }

    public ArrayList<Vaga> listarVagas() {
        reservas.verificarExpiradas();
        return vagas.listar();
    }

    public int getQuantidadeVagas() {
        return vagas.quantidade();
    }

    public Vaga buscarVaga(int numero) {
        reservas.verificarExpiradas();
        return vagas.buscar(numero);
    }

    public Vaga buscarVagaLivre(Categoria categoria) {
        reservas.verificarExpiradas();
        return vagas.buscarLivre(categoria);
    }

    public int contarVagasLivres(Categoria categoria) {
        reservas.verificarExpiradas();
        return vagas.contarLivres(categoria);
    }

    public int contarVagasLivres() {
        reservas.verificarExpiradas();

        int quantidade = 0;

        for (Vaga vaga : vagas.listar()) {
            if (vaga.getStatus() == StatusVaga.LIVRE) {
                quantidade++;
            }
        }

        return quantidade;
    }

    public int contarVagasOcupadas() {
        int quantidade = 0;

        for (Vaga vaga : vagas.listar()) {
            if (vaga.getStatus() == StatusVaga.OCUPADA) {
                quantidade++;
            }
        }

        return quantidade;
    }

    public int contarVagasReservadas() {
        reservas.verificarExpiradas();

        int quantidade = 0;

        for (Vaga vaga : vagas.listar()) {
            if (vaga.getStatus() == StatusVaga.RESERVADA) {
                quantidade++;
            }
        }

        return quantidade;
    }
}
