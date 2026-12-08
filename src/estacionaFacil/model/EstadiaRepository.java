
package estacionaFacil.model;

import java.util.ArrayList;

public class EstadiaRepository {

    private ArrayList<Estadia> estadias;

    public EstadiaRepository() {
        estadias = new ArrayList<>();
    }

    public EstadiaRepository(ArrayList<Estadia> estadias) {
        this.estadias = estadias;
    }

    public void adicionar(Estadia estadia) {
        estadias.add(estadia);
    }

    public ArrayList<Estadia> listar() {
        return new ArrayList<>(estadias);
    }

    public Estadia buscarAtiva(String identificacao) {
        for (Estadia estadia : estadias) {
            if (estadia.estaAtiva() && estadia.getVeiculo().getIdentificacao().equalsIgnoreCase(identificacao)) {

                return estadia;
            }
        }

        return null;
    }
}
