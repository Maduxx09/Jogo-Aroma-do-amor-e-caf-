package com.mycompany.jogo.controller;

import com.mycompany.jogo.util.Janelas;
import com.mycompany.jogo.App;
import com.mycompany.jogo.model.GameState;
import com.mycompany.jogo.model.Receitas;
import com.mycompany.jogo.util.Banco;
import java.io.IOException;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controla a tela de jogo: relógio do dia, chegada dos clientes, pedido, tempo de
 * preparo, ingredientes e a entrega da bebida arrastando até o cliente.
 */
public class GameplayController {

    private static final String[] CLIENTES = {"crianca", "estudante", "leitora", "menino", "velho"};
    private static final double LINHA_BALCAO = 592; // onde o balcão "corta" o cliente

    @FXML private StackPane raiz;
    @FXML private Pane palco;
    @FXML private ImageView imgFundo;
    @FXML private Label lblDia, lblTempoDia, lblMoedas, lblClientes;
    @FXML private Label lblTempo, lblPedido, lblStatus, lblSelecao;
    @FXML private ProgressBar progressTempo;
    @FXML private FlowPane paneIngredientes;
    @FXML private Pane areaCliente;
    @FXML private ImageView imgCliente;
    @FXML private VBox balao, painelReceitas;
    @FXML private StackPane balcao;
    @FXML private Button btnPreparar;
    @FXML private ListView<String> listaReceitas;
    @FXML private Label lblDetalheReceita;

    // Receitas vêm da classe Receitas (lista única do jogo)
    private final Map<String, Map<String, Integer>> receitas = Receitas.todas();

    private Timeline relogioDia;
    private Timeline timer;            // tempo de preparo
    private PauseTransition espera;    // chegada e saída do cliente
    private String pedidoAtual;        // null = ninguém esperando bebida
    private String bebidaPronta;       // null = balcão vazio
    private String ultimoCliente = "";
    private int tempoRestante, tempoTotal;

    @FXML
    private void initialize() {
        ajustarAoTamanhoDaJanela();
        imgFundo.setImage(new Image(App.class.getResource("cenario_cafeteria.png").toExternalForm()));
        preencherListaReceitas();
        criarBotoesIngredientes();
        configurarArrastar();
        limparCliente();
        atualizarUI();
        iniciarRelogioDoDia();
        aguardarProximoCliente();
    }

    private void ajustarAoTamanhoDaJanela() {
        DoubleBinding escala = Bindings.createDoubleBinding(
                () -> raiz.getWidth() == 0 ? 1.0
                        : Math.min(raiz.getWidth() / 1280, raiz.getHeight() / 720),
                raiz.widthProperty(), raiz.heightProperty());
        palco.scaleXProperty().bind(escala);
        palco.scaleYProperty().bind(escala);
    }

    // ---------- Relógio do dia ----------

    private void iniciarRelogioDoDia() {
        relogioDia = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            GameState.tempoDia--;
            atualizarUI();
            if (GameState.tempoDia <= 0) {
                pararTudo();
                // o alerta não pode abrir de dentro da animação
                Platform.runLater(this::encerrarDia);
            }
        }));
        relogioDia.setCycleCount(Timeline.INDEFINITE);
        relogioDia.play();
    }

    private void encerrarDia() {
        Janelas.avisar("Dia " + GameState.day + " finalizado!",
                "Clientes atendidos hoje: " + GameState.atendidosHoje + "\n"
                + "Pedidos errados ou perdidos: " + GameState.errosHoje + "\n"
                + "Moedas ganhas hoje: " + GameState.ganhoHoje + "\n"
                + "Moedas atuais: " + GameState.money);
        Banco.registrarDia();
        GameState.proximoDia();
        Banco.salvar();
        abrirTela("upgrades");
    }

    // ---------- Clientes ----------

    private void depoisDe(double segundos, Runnable acao) {
        espera = new PauseTransition(Duration.seconds(segundos));
        espera.setOnFinished(e -> acao.run());
        espera.play();
    }

    private void aguardarProximoCliente() {
        lblStatus.setText("Esperando o próximo cliente...");
        lblTempo.setText("");
        progressTempo.setProgress(0);
        depoisDe(3 + Math.random() * 3, this::chegarCliente);
    }

    private void chegarCliente() {
        String nome;
        do {
            nome = CLIENTES[(int) (Math.random() * CLIENTES.length)];
        } while (nome.equals(ultimoCliente));
        ultimoCliente = nome;

        Image img = new Image(App.class.getResource("clientes/" + nome + ".png").toExternalForm());
        boolean crianca = nome.equals("crianca");
        double alturaTotal = crianca ? 400 : 520;
        double parteVisivel = crianca ? 0.74 : 0.70; // o resto fica atrás do balcão
        double altura = alturaTotal * parteVisivel;
        double largura = img.getWidth() * alturaTotal / img.getHeight();

        imgCliente.setImage(img);
        imgCliente.setViewport(new Rectangle2D(0, 0, img.getWidth(), img.getHeight() * parteVisivel));
        imgCliente.setFitHeight(altura);
        imgCliente.setLayoutX((areaCliente.getPrefWidth() - largura) / 2);
        imgCliente.setLayoutY(LINHA_BALCAO - areaCliente.getLayoutY() - altura);
        imgCliente.setVisible(true);

        FadeTransition aparecer = new FadeTransition(Duration.seconds(0.8), imgCliente);
        aparecer.setFromValue(0);
        aparecer.setToValue(1);
        TranslateTransition andar = new TranslateTransition(Duration.seconds(0.8), imgCliente);
        andar.setFromX(-120);
        andar.setToX(0);
        aparecer.play();
        andar.play();

        depoisDe(1.8, this::fazerPedido);
    }

    private void fazerPedido() {
        if (ultimoCliente.equals("crianca")) {
            // o menino só quer cookie: um ou dois
            pedidoAtual = Math.random() < 0.5 ? "Cookie" : "Dois Cookies";
        } else {
            // os outros clientes não pedem os dois cookies
            String[] nomes = receitas.keySet().stream()
                    .filter(n -> !n.equals("Dois Cookies"))
                    .toArray(String[]::new);
            pedidoAtual = nomes[(int) (Math.random() * nomes.length)];
        }

        lblPedido.setText("Eu quero: " + pedidoAtual + "!");
        lblPedido.setGraphic(Receitas.imagem(pedidoAtual, 90));
        lblPedido.setContentDisplay(javafx.scene.control.ContentDisplay.BOTTOM);
        balao.setVisible(true);
        lblStatus.setText("Prepare a tempo!");
        btnPreparar.setDisable(false);

        // mais ingredientes = mais tempo
        tempoTotal = 2 + receitas.get(pedidoAtual).size() * 5;
        tempoRestante = tempoTotal;
        iniciarTimer();
    }

    private void iniciarTimer() {
        progressTempo.setProgress(1.0);
        lblTempo.setText("Tempo de preparo: " + tempoRestante + "s");
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            tempoRestante--;
            lblTempo.setText("Tempo de preparo: " + tempoRestante + "s");
            progressTempo.setProgress((double) tempoRestante / tempoTotal);
            if (tempoRestante <= 0) {
                GameState.failedOrders++;
                GameState.errosHoje++;
                despedirCliente("Demorou demais!");
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    /** O cliente reage, vai embora e o próximo é chamado. */
    private void despedirCliente(String fala) {
        timer.stop();
        Banco.salvar(); // salva a cada pedido, mesmo se o jogo for fechado à força
        pedidoAtual = null;
        btnPreparar.setDisable(true);
        limparBalcao();
        GameState.resetSelection();
        atualizarSelecao();
        lblPedido.setGraphic(null);
        lblPedido.setText(fala);
        lblStatus.setText(fala);
        depoisDe(1.8, () -> {
            limparCliente();
            aguardarProximoCliente();
        });
    }

    private void limparCliente() {
        imgCliente.setVisible(false);
        balao.setVisible(false);
        btnPreparar.setDisable(true);
        limparBalcao();
    }

    // ---------- Preparo ----------

    private void preencherListaReceitas() {
        listaReceitas.setItems(FXCollections.observableArrayList(receitas.keySet()));
        listaReceitas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            if (novo != null) {
                lblDetalheReceita.setText(Receitas.descricao(novo));
                lblDetalheReceita.setGraphic(Receitas.imagem(novo, 80));
            }
        });
    }

    @FXML
    private void toggleReceitas() {
        painelReceitas.setVisible(!painelReceitas.isVisible());
    }

    private void criarBotoesIngredientes() {
        paneIngredientes.getChildren().clear();
        for (String ing : GameState.stock.keySet()) {
            Button btn = new Button(ing + " (" + GameState.stock.get(ing) + ")");
            btn.getStyleClass().add("ingredient-btn");
            btn.setOnAction(e -> adicionarIngrediente(ing));
            paneIngredientes.getChildren().add(btn);
        }
    }

    private void adicionarIngrediente(String ing) {
        int selecionado = GameState.currentSelection.getOrDefault(ing, 0);
        if (GameState.hasStock(ing, selecionado + 1)) {
            GameState.currentSelection.merge(ing, 1, Integer::sum);
            atualizarSelecao();
        } else {
            lblStatus.setText("Sem estoque de " + ing + "! Compre na Loja.");
        }
    }

    private void atualizarSelecao() {
        if (GameState.currentSelection.isEmpty()) {
            lblSelecao.setText("Selecionados: nenhum");
        } else {
            StringBuilder sb = new StringBuilder("Selecionados: ");
            GameState.currentSelection.forEach((k, v) -> sb.append(k).append(" x").append(v).append(", "));
            lblSelecao.setText(sb.substring(0, sb.length() - 2));
        }
        criarBotoesIngredientes(); // atualiza os números do estoque
    }

    @FXML
    private void limparSelecao() {
        limparBalcao();
        GameState.resetSelection();
        atualizarSelecao();
    }

    /** Junta os ingredientes escolhidos e coloca a bebida no balcão. */
    @FXML
    private void prepararBebida() {
        if (bebidaPronta != null) {
            lblStatus.setText("Entregue ou descarte a bebida que está no balcão.");
            return;
        }

        String nome = null;
        for (var receita : receitas.entrySet()) {
            if (receita.getValue().equals(GameState.currentSelection)) {
                nome = receita.getKey();
            }
        }
        if (nome == null) {
            lblStatus.setText("Essa combinação não forma nenhuma bebida.");
            return;
        }

        receitas.get(nome).forEach(GameState::consume);
        bebidaPronta = nome;
        balcao.getChildren().setAll(Receitas.imagem(nome, 170));
        GameState.resetSelection();
        atualizarSelecao();
        lblStatus.setText(nome + " no balcão! Arraste até o cliente.");
    }

    private void limparBalcao() {
        bebidaPronta = null;
        balcao.getChildren().clear();
    }

    // ---------- Entrega ----------

    private void configurarArrastar() {
        balcao.setOnDragDetected(e -> {
            if (bebidaPronta == null) return;
            Dragboard db = balcao.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent conteudo = new ClipboardContent();
            conteudo.putString(bebidaPronta);
            db.setContent(conteudo);
            db.setDragView(Receitas.imagem(bebidaPronta, 100).getImage(), 50, 50);
            e.consume();
        });

        // Chamado quando o jogador solta o mouse
        balcao.setOnDragDone(e -> {
            if (e.getTransferMode() == TransferMode.MOVE) {
                entregarBebida();
            }
            e.consume();
        });

        areaCliente.setOnDragOver(e -> {
            if (e.getGestureSource() == balcao && pedidoAtual != null) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });
        areaCliente.setOnDragEntered(e -> {
            if (e.getGestureSource() == balcao && pedidoAtual != null) {
                areaCliente.getStyleClass().add("cliente-destaque");
            }
        });
        areaCliente.setOnDragExited(e -> areaCliente.getStyleClass().remove("cliente-destaque"));
        areaCliente.setOnDragDropped(e -> {
            e.setDropCompleted(true);
            e.consume();
        });
    }

    private void entregarBebida() {
        if (bebidaPronta == null || pedidoAtual == null) return;

        if (bebidaPronta.equals(pedidoAtual)) {
            // custo dos ingredientes na loja + lucro
            int custo = receitas.get(pedidoAtual).entrySet().stream()
                    .mapToInt(i -> GameState.prices.get(i.getKey()) * i.getValue())
                    .sum();
            int ganho = custo + 4;

            GameState.money += ganho;
            GameState.ganhoHoje += ganho;
            GameState.customersServed++;
            GameState.atendidosHoje++;
            atualizarUI();
            despedirCliente("Obrigado! +" + ganho + " moedas");
        } else {
            GameState.failedOrders++;
            GameState.errosHoje++;
            despedirCliente("Não foi isso que pedi!");
        }
    }

    // ---------- Tela e navegação ----------

    private void atualizarUI() {
        lblDia.setText("Dia: " + GameState.day);
        lblTempoDia.setText(String.format("Fim do dia: %d:%02d",
                GameState.tempoDia / 60, GameState.tempoDia % 60));
        lblMoedas.setText("Moedas: " + GameState.money);
        lblClientes.setText("Clientes hoje: " + GameState.atendidosHoje);
    }

    private void pararTudo() {
        if (relogioDia != null) relogioDia.stop();
        if (timer != null) timer.stop();
        if (espera != null) espera.stop();
    }

    private void abrirTela(String nome) {
        try {
            App.setRoot(nome);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void abrirInventario() throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("inventario.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("Estoque de Ingredientes");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);

        // o jogo fica pausado com o inventário aberto
        var animacoes = new javafx.animation.Animation[]{relogioDia, timer, espera};
        var rodando = new java.util.ArrayList<javafx.animation.Animation>();
        for (var a : animacoes) {
            if (a != null && a.getStatus() == javafx.animation.Animation.Status.RUNNING) {
                a.pause();
                rodando.add(a);
            }
        }
        stage.showAndWait();
        rodando.forEach(javafx.animation.Animation::play);
        atualizarSelecao();
        atualizarUI();
    }

    @FXML
    private void irParaLoja() {
        pararTudo();
        Banco.salvar();
        abrirTela("upgrades");
    }

    @FXML
    private void voltar() {
        pararTudo();
        Banco.salvar();
        abrirTela("menuPrincipal");
    }
}
