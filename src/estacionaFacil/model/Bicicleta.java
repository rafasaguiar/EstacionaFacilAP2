package estacionaFacil.model;

public class Bicicleta extends Veiculo {

    public Bicicleta(String codigo, String modelo, String cor) {
        super(codigo, modelo, cor);
    }

    @Override
    public double getTarifaHora() {
        return 2.0;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.BICICLETA;
    }
}