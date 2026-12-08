package estacionaFacil;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.controller.ReservaController;
import estacionaFacil.controller.VagaController;
import estacionaFacil.model.*;
import estacionaFacil.view.PrincipalView;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        EstacionamentoRepositorio repositorio = new EstacionamentoRepositorio();
        DadosEstacionamento dados = null;

        try {
            dados = repositorio.carregar();
        } catch (Exception e) {
            e.printStackTrace();
        }

        VagaRepository vagas;
        EstadiaRepository estadias;
        ReservaRepository reservas;

        if (dados != null) {
            vagas = (dados.getVagas() != null && !dados.getVagas().isEmpty())
                    ? new VagaRepository(dados.getVagas())
                    : new VagaRepository();
            estadias = (dados.getEstadias() != null)
                    ? new EstadiaRepository(dados.getEstadias())
                    : new EstadiaRepository();
            reservas = (dados.getReservas() != null)
                    ? new ReservaRepository(dados.getReservas())
                    : new ReservaRepository();
        } else {
            vagas = new VagaRepository();
            estadias = new EstadiaRepository();
            reservas = new ReservaRepository();
        }

        VagaController vagaController = new VagaController(vagas, reservas);
        EstadiaController estadiaController = new EstadiaController(vagas, estadias, reservas, repositorio);
        ReservaController reservaController = new ReservaController(vagas, estadias, reservas, repositorio);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/estacionaFacil/view/principal.fxml"));
        Parent root = loader.load();

        PrincipalView principal = loader.getController();
        principal.setControllers(vagaController, estadiaController, reservaController);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("EstacionaFácil — Dashboard");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/estacionaFacil/recursos/icones/logo_escuro.png")));
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}