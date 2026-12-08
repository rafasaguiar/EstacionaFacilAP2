package estacionaFacil.model;

import java.util.ArrayList;

public class ReservaRepository {

    private ArrayList<Reserva> reservas;

    public ReservaRepository() {
        reservas = new ArrayList<>();
    }

    public ReservaRepository(ArrayList<Reserva> reservas) {
        this.reservas = reservas;
    }

    public void adicionar(Reserva reserva) {
        reservas.add(reserva);
    }

    public ArrayList<Reserva> listar() {
        return new ArrayList<>(reservas);
    }

    public int proximoCodigo() {
        int maior = 0;
        for (Reserva reserva : reservas) {
            if (reserva.getCodigo() > maior) {
                maior = reserva.getCodigo();
            }
        }
        return maior + 1;
    }

    public boolean remover(int codigo) {
        return reservas.removeIf(reserva -> reserva.getCodigo() == codigo);
    }

    public Reserva buscar(int codigo) {
        for (Reserva reserva : reservas) {
            if (reserva.getCodigo() == codigo) {
                return reserva;
            }
        }

        return null;
    }

    public Reserva buscarPendente(String identificacao) {
        for (Reserva reserva : reservas) {
            if (reserva.estaPendente() && reserva.getIdentificacao().equalsIgnoreCase(identificacao)) {

                return reserva;
            }
        }

        return null;
    }

    public void verificarExpiradas() {
        for (Reserva reserva : reservas) {
            if (reserva.estaExpirada()) {
                reserva.expirar();
                reserva.getVaga().liberar();
            }
        }
    }
}