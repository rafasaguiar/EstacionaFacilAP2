package estacionaFacil.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.Duration;

public class Estadia implements Serializable {

    private Veiculo veiculo;
    private Vaga vaga;
    private LocalDateTime entrada;
    private LocalDateTime saida;
    private double valor;

    public Estadia(Veiculo veiculo, Vaga vaga) {
        this.veiculo = veiculo;
        this.vaga = vaga;
        this.entrada = LocalDateTime.now();
        this.saida = null;
        this.valor = 0.0;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Vaga getVaga() {
        return vaga;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSaida() {
        return saida;
    }

    public double getValor() {
        return valor;
    }

    public boolean estaAtiva() {
        return saida == null;
    }

    public double calcularValor() {

        LocalDateTime fim;

        if (saida == null) {
            fim = LocalDateTime.now();
        } else {
            fim = saida;
        }

        long segundos = Duration.between(entrada, fim).getSeconds();

        double horas = Math.ceil(segundos / 3600.0);

        if (horas < 1) {
            horas = 1;
        }

        return horas * veiculo.getTarifaHora();
    }

    public void finalizar() {
        if (estaAtiva()) {
            this.saida = LocalDateTime.now();
            this.valor = calcularValor();
        }
    }
}