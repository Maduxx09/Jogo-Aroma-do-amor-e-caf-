package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

public class RankingController {

    @FXML
    private TableView<?> tabelaRanking;

    @FXML
    private void initialize() {
        // esqueleto — dados do banco depois
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menuPrincipal");
    }
}
