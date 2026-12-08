package estacionaFacil.model;

import java.io.Serializable;

public class Vaga implements Serializable {

    private int numero;
    private Categoria categoria;
    private StatusVaga status;

    public Vaga(int numero, Categoria categoria) {
        this.numero = numero;
        this.categoria = categoria;
        this.status = StatusVaga.LIVRE;
    }

    public int getNumero() {
        return numero;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public StatusVaga getStatus() {
        return status;
    }

    public boolean estaLivre() {
        return status == StatusVaga.LIVRE;
    }

    public void ocupar() {
        this.status = StatusVaga.OCUPADA;
    }

    public void reservar() {
        this.status = StatusVaga.RESERVADA;
    }

    public void liberar() {
        this.status = StatusVaga.LIVRE;
    }
}