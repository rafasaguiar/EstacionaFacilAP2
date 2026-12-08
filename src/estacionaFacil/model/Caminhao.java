package estacionaFacil.model;

public class Caminhao extends Veiculo {

    public Caminhao(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    public double getTarifaHora() {
        return 12.0;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.CAMINHAO;
    }
}