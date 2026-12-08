package estacionaFacil.model;

public class Moto extends Veiculo {

    public Moto(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    public double getTarifaHora() {
        return 4.0;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.MOTO;
    }
}