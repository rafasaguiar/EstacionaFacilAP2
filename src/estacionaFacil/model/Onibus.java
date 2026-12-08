package estacionaFacil.model;

public class Onibus extends Veiculo {

    public Onibus(String placa, String modelo, String cor) {
        super(placa, modelo, cor);
    }

    @Override
    public double getTarifaHora() {
        return 15.0;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.ONIBUS;
    }
}