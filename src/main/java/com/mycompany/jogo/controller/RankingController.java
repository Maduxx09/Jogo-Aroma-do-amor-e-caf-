package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.util.Banco;
import java.io.IOException;
import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Controla a tela de ranking: mostra os 10 melhores jogadores salvos no banco. */
public class RankingController {

    @FXML private TableView<String[]> tabelaRanking;
    @FXML private Label lblAviso;

    @FXML
    private void initialize() {
        for (int i = 0; i < tabelaRanking.getColumns().size(); i++) {
            final int coluna = i;
            @SuppressWarnings("unchecked")
            TableColumn<String[], String> c =
                    (TableColumn<String[], String>) tabelaRanking.getColumns().get(i);
            c.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[coluna]));
        }
        try {
            tabelaRanking.setItems(FXCollections.observableArrayList(Banco.ranking()));
            lblAviso.setText(tabelaRanking.getItems().isEmpty()
                    ? "Termine um dia para entrar no ranking." : "");
        } catch (SQLException e) {
            lblAviso.setText("Não foi possível conectar ao banco de dados.");
            System.err.println(e.getMessage());
        }
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menuPrincipal");
    }
}
