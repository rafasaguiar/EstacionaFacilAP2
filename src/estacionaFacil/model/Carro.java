package estacionaFacil.model;

public class Carro extends Veiculo {

    public Carro(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    public double getTarifaHora() {
        return 6.0;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.CARRO;
    }
}