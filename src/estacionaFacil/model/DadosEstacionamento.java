package estacionaFacil.model;

import java.io.Serializable;
import java.util.ArrayList;

public class DadosEstacionamento implements Serializable {

    private ArrayList<Vaga> vagas;
    private ArrayList<Estadia> estadias;
    private ArrayList<Reserva> reservas;

    public DadosEstacionamento(ArrayList<Vaga> vagas, ArrayList<Estadia> estadias, ArrayList<Reserva> reservas) {
        this.vagas = vagas;
        this.estadias = estadias;
        this.reservas = reservas;
    }

    public ArrayList<Vaga> getVagas() {
        return vagas;
    }

    public ArrayList<Estadia> getEstadias() {
        return estadias;
    }

    public ArrayList<Reserva> getReservas() {
        return reservas;
    }
}