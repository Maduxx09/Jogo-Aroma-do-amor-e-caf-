package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.GameState;
import com.mycompany.jogo.model.Receitas;
import java.io.IOException;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controla a tela de jogo (gameplay.fxml): sorteia o pedido do cliente, roda o
 * timer, monta os botões de ingredientes, confere a seleção do jogador,
 * desconta estoque, paga as moedas e abre inventário, loja e painel de receitas.
 */
public class GameplayController {

    @FXML private Label lblDia;
    @FXML private Label lblMoedas;
    @FXML private Label lblClientes;
    @FXML private Label lblTempo;
    @FXML private Label lblPedido;
    @FXML private Label lblReceita;
    @FXML private Label lblStatus;
    @FXML private Label lblSelecao;
    @FXML private ProgressBar progressTempo;
    @FXML private FlowPane paneIngredientes;
    @FXML private ImageView imgCenario;
    @FXML private ImageView imgCliente;
    @FXML private VBox painelReceitas;
    @FXML private ListView<String> listaReceitas;
    @FXML private Label lblDetalheReceita;

    private Timeline timer;
    private int tempoRestante = 30;
    private int tempoTotal = 30;

    // Receitas vêm da classe Receitas (lista única do jogo)
    private final Map<String, Map<String, Integer>> receitas = Receitas.todas();
    private String pedidoAtual = "";

    @FXML
    private void initialize() {
        criarBotoesIngredientes();
        preencherListaReceitas();
        atualizarUI();
        novoPedido();
    }

    private void preencherListaReceitas() {
        if (listaReceitas != null) {
            listaReceitas.setItems(FXCollections.observableArrayList(receitas.keySet()));
            listaReceitas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
                if (novo != null && lblDetalheReceita != null) {
                    Map<String, Integer> req = receitas.get(novo);
                    StringBuilder sb = new StringBuilder();
                    req.forEach((k, v) -> sb.append(k).append(" x").append(v).append("\n"));
                    lblDetalheReceita.setText(sb.toString().trim());
                }
            });
        }
    }

    @FXML
    private void toggleReceitas() {
        if (painelReceitas != null) {
            boolean visivel = painelReceitas.isVisible();
            painelReceitas.setVisible(!visivel);
            painelReceitas.setManaged(!visivel);
        }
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
            mostrarAlerta("Sem estoque", "Você não tem mais " + ing + " em estoque suficiente!");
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
        // Refresh button stock numbers
        criarBotoesIngredientes();
    }

    private void novoPedido() {
        GameState.resetSelection();
        atualizarSelecao();

        String[] nomes = receitas.keySet().toArray(new String[0]);
        pedidoAtual = nomes[(int) (Math.random() * nomes.length)];

        Map<String, Integer> req = receitas.get(pedidoAtual);
        
        // Mostra o nome do pedido
        lblPedido.setText("Cliente pediu: " + pedidoAtual);

        lblStatus.setText("Prepare a tempo!");

        tempoTotal = 2 + (req.size() * 5); // more ingredients = more time
        tempoRestante = tempoTotal;
        iniciarTimer();
        atualizarUI();
    }

    private void iniciarTimer() {
        if (timer != null) timer.stop();
        progressTempo.setProgress(1.0);
        lblTempo.setText("Tempo: " + tempoRestante + "s");

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            tempoRestante--;
            lblTempo.setText("Tempo: " + tempoRestante + "s");
            progressTempo.setProgress((double) tempoRestante / tempoTotal);
            if (tempoRestante <= 0) {
                timer.stop();
                falhaPedido("Tempo esgotado!");
                
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    @FXML
    private void limparSelecao() {
        GameState.resetSelection();
        atualizarSelecao();
    }

    @FXML
    private void servirPedido() {
        if (timer != null) timer.stop();

        Map<String, Integer> requerido = receitas.get(pedidoAtual);
        boolean correto = true;

        // Check quantities match exactly
        if (GameState.currentSelection.size() != requerido.size()) {
            correto = false;
        } else {
            for (var entry : requerido.entrySet()) {
                if (!GameState.currentSelection.getOrDefault(entry.getKey(), 0).equals(entry.getValue())) {
                    correto = false;
                    break;
                }
            }
        }

        if (correto) {
            // Consume stock
            for (var entry : requerido.entrySet()) {
                GameState.consume(entry.getKey(), entry.getValue());
            }
            int ganho = 15 + (requerido.size() * 5);
            GameState.money += ganho;
            GameState.customersServed++;
            lblStatus.setText("Pedido entregue! +" + ganho + " moedas");
            mostrarAlerta("Sucesso!", "Pedido correto! Você ganhou " + ganho + " moedas.");
            criarBotoesIngredientes();
            novoPedido();
        } else {
            falhaPedido("Ingredientes errados!");
        }
    }

    private void falhaPedido(String motivo) {
        GameState.failedOrders++;
        lblStatus.setText(motivo + " Cliente insatisfeito.");
        mostrarAlerta("Falhou", motivo + "\nNenhum dinheiro ganho.");
        novoPedido();
    }

    private void atualizarUI() {
        lblDia.setText("Dia: " + GameState.day);
        lblMoedas.setText("Moedas: " + GameState.money);
        lblClientes.setText("Clientes: " + GameState.customersServed);
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
    private void finalizarTurno()
    {
        if (timer != null) timer.stop();
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText("Dia " + GameState.day + " finalizado!\n"
                + "Clientes atendidos: " + GameState.customersServed + "\n"
                + "Moedas atuais: " + GameState.money);
        a.showAndWait();
        GameState.day++;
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
        stage.showAndWait();
        // Refresh after closing inventory
        criarBotoesIngredientes();
        atualizarSelecao();
        atualizarUI();
    }

    @FXML
    private void irParaLoja() throws IOException {
        if (timer != null) timer.stop();
        App.setRoot("upgrades");
    }

    @FXML
    private void finalizarDia() throws IOException {
        finalizarTurno();
        GameState.day++;
        App.setRoot("upgrades"); // go to store after day
    }

    @FXML
    private void voltar() throws IOException {
        if (timer != null) timer.stop();
        App.setRoot("menuPrincipal");
    }
}
