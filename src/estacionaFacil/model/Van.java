package estacionaFacil.model;

public class Van extends Veiculo {

    public Van(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    public double getTarifaHora() {
        return 8.0;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.VAN;
    }
}