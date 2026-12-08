package estacionaFacil.view;

import estacionaFacil.controller.EstadiaController;
import estacionaFacil.model.Categoria;
import estacionaFacil.model.Estadia;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

public class FinanceiroView {

    private EstadiaController estadiaController;

    private final Locale idioma = Locale.forLanguageTag("pt-BR");
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(idioma);
    private final DateTimeFormatter formatoDia =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter formatoMes =
            DateTimeFormatter.ofPattern("MM/yyyy");

    @FXML private DatePicker dataConsulta;
    @FXML private ComboBox<String> periodoConsulta;

    @FXML private Label lblPeriodo;
    @FXML private Label lblSituacao;
    @FXML private Label lblTotal;
    @FXML private Label lblQuantidade;
    @FXML private Label lblTicketMedio;

    @FXML private Label qtdCarros;
    @FXML private Label qtdMotos;
    @FXML private Label qtdVans;
    @FXML private Label qtdCaminhoes;
    @FXML private Label qtdBicicletas;
    @FXML private Label qtdOnibus;

    @FXML private Label valorCarros;
    @FXML private Label valorMotos;
    @FXML private Label valorVans;
    @FXML private Label valorCaminhoes;
    @FXML private Label valorBicicletas;
    @FXML private Label valorOnibus;

    @FXML
    private void initialize() {
        periodoConsulta.getItems().setAll("Diário", "Mensal");
        periodoConsulta.setValue("Diário");
        dataConsulta.setValue(LocalDate.now());
    }

    public void setControllers(EstadiaController estadiaController) {
        this.estadiaController = estadiaController;
        atualizar();
    }

    @FXML
    private void atualizar() {
        if (estadiaController == null || dataConsulta.getValue() == null) {
            return;
        }

        LocalDate data = dataConsulta.getValue();
        LocalDate hoje = LocalDate.now();
        YearMonth mes = YearMonth.from(data);
        boolean mensal = "Mensal".equals(periodoConsulta.getValue());

        EnumMap<Categoria, BigDecimal> valores = new EnumMap<>(Categoria.class);
        EnumMap<Categoria, Integer> quantidades = new EnumMap<>(Categoria.class);

        for (Categoria categoria : Categoria.values()) {
            valores.put(categoria, BigDecimal.ZERO);
            quantidades.put(categoria, 0);
        }

        BigDecimal total = BigDecimal.ZERO;
        int quantidade = 0;

        for (Estadia estadia : estadiaController.listarEstadias()) {
            if (estadia.estaAtiva() || estadia.getSaida() == null) {
                continue;
            }

            LocalDate saida = estadia.getSaida().toLocalDate();
            boolean pertenceAoPeriodo = mensal
                    ? YearMonth.from(saida).equals(mes)
                    : saida.equals(data);

            if (!pertenceAoPeriodo) {
                continue;
            }

            Categoria categoria = estadia.getVeiculo().getCategoria();
            BigDecimal valor = BigDecimal.valueOf(estadia.getValor());

            total = total.add(valor);
            quantidade++;

            valores.put(categoria, valores.get(categoria).add(valor));
            quantidades.put(categoria, quantidades.get(categoria) + 1);
        }

        BigDecimal ticketMedio = quantidade == 0
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);

        lblPeriodo.setText(mensal ? "Mês: " + mes.format(formatoMes): "Data: " + data.format(formatoDia));

        int comparacao = mensal
                ? mes.compareTo(YearMonth.from(hoje))
                : data.compareTo(hoje);

        if (comparacao == 0) {
            lblSituacao.setText("Em andamento — parcial acumulada");
        } else if (comparacao < 0) {
            lblSituacao.setText("Período anterior");
        } else {
            lblSituacao.setText("Período futuro");
        }

        lblTotal.setText(moeda.format(total));
        lblQuantidade.setText(String.valueOf(quantidade));
        lblTicketMedio.setText(moeda.format(ticketMedio));

        mostrarCategoria(Categoria.CARRO, qtdCarros, valorCarros, quantidades, valores);
        mostrarCategoria(Categoria.MOTO, qtdMotos, valorMotos, quantidades, valores);
        mostrarCategoria(Categoria.VAN, qtdVans, valorVans, quantidades, valores);
        mostrarCategoria(Categoria.CAMINHAO, qtdCaminhoes, valorCaminhoes, quantidades, valores);
        mostrarCategoria(Categoria.BICICLETA, qtdBicicletas, valorBicicletas, quantidades, valores);
        mostrarCategoria(Categoria.ONIBUS, qtdOnibus, valorOnibus, quantidades, valores);
    }

    private void mostrarCategoria(Categoria categoria, Label quantidade, Label valor, EnumMap<Categoria, Integer> quantidades, EnumMap<Categoria, BigDecimal> valores) {
        quantidade.setText(String.valueOf(quantidades.get(categoria)));
        valor.setText(moeda.format(valores.get(categoria)));
    }

    @FXML
    private void consultarHoje() {
        periodoConsulta.setValue("Diário");
        dataConsulta.setValue(LocalDate.now());
        atualizar();
    }
}
