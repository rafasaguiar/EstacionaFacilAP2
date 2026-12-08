package estacionaFacil.model;

import java.io.Serializable;

public abstract class Veiculo implements Serializable {

    private String identificacao;
    private String modelo;
    private String cor;

    public Veiculo(String identificacao, String modelo, String cor) {
        this.identificacao = identificacao;
        this.modelo = modelo;
        this.cor = cor;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public String getModelo() {
        return modelo;
    }

    public String getCor() {
        return cor;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public abstract double getTarifaHora();

    public abstract Categoria getCategoria();
}