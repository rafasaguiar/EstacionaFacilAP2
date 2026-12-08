package estacionaFacil.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Reserva implements Serializable {

    private int codigo;
    private String cliente;
    private String identificacao;
    private Vaga vaga;
    private LocalDateTime horario;
    private StatusReserva status;

    public Reserva(int codigo, String cliente, String identificacao, Vaga vaga, LocalDateTime horario) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.identificacao = identificacao;
        this.vaga = vaga;
        this.horario = horario;
        this.status = StatusReserva.PENDENTE;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getCliente() {
        return cliente;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public Vaga getVaga() {
        return vaga;
    }

    public LocalDateTime getHorario() {
        return horario;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public boolean estaPendente() {
        return status == StatusReserva.PENDENTE;
    }

    public boolean estaExpirada() {
        return estaPendente() &&
                !LocalDateTime.now().isBefore(horario.plusMinutes(30));
    }

    public void confirmar() {
        this.status = StatusReserva.CONFIRMADA;
    }

    public void cancelar() {
        this.status = StatusReserva.CANCELADA;
    }

    public void expirar() {
        this.status = StatusReserva.EXPIRADA;
    }
}