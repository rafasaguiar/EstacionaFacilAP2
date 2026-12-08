package estacionaFacil.model;

import java.io.*;

public class EstacionamentoRepositorio {

    private File arquivo;

    public EstacionamentoRepositorio() {
        this.arquivo = new File("dados", "estacionamento.ser");
    }

    public EstacionamentoRepositorio(File arquivo) {
        this.arquivo = arquivo;
    }

    public void salvar(DadosEstacionamento dados) throws IOException {

        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            out.writeObject(dados);
        }
    }

    public DadosEstacionamento carregar() throws IOException, ClassNotFoundException {

        if (!arquivo.exists()) {
            return null;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (DadosEstacionamento) in.readObject();
        }
    }

    public void salvar(VagaRepository vagas, EstadiaRepository estadias, ReservaRepository reservas)
        throws IOException {

        DadosEstacionamento dados = new DadosEstacionamento(vagas.listar(), estadias.listar(), reservas.listar());

        salvar(dados);
}
}