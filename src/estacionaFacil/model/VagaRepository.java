
package estacionaFacil.model;

import java.util.ArrayList;

public class VagaRepository {

    private ArrayList<Vaga> vagas;

    public VagaRepository() {
        vagas = new ArrayList<>();

        criarVagas(30, Categoria.CARRO);
        criarVagas(10, Categoria.MOTO);
        criarVagas(5, Categoria.VAN);
        criarVagas(2, Categoria.CAMINHAO);
        criarVagas(10, Categoria.BICICLETA);
        criarVagas(3, Categoria.ONIBUS);
    }

    public VagaRepository(ArrayList<Vaga> vagas) {
        this.vagas = vagas;
    }

    private void criarVagas(int quantidade, Categoria categoria) {
        for (int i = 0; i < quantidade; i++) {
            vagas.add(new Vaga(vagas.size() + 1, categoria));
        }
    }

    public ArrayList<Vaga> listar() {
        return new ArrayList<>(vagas);
    }

    public int quantidade() {
        return vagas.size();
    }

    public Vaga buscar(int numero) {
        for (Vaga vaga : vagas) {
            if (vaga.getNumero() == numero) {
                return vaga;
            }
        }

        return null;
    }

    public Vaga buscarLivre(Categoria categoria) {
        for (Vaga vaga : vagas) {
            if (vaga.getCategoria() == categoria && vaga.estaLivre()) {
                return vaga;
            }
        }

        return null;
    }

    public int contarLivres(Categoria categoria) {
        int quantidade = 0;

        for (Vaga vaga : vagas) {
            if (vaga.getCategoria() == categoria && vaga.estaLivre()) {
                quantidade++;
            }
        }

        return quantidade;
    }
}

