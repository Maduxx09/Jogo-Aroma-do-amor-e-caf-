package com.mycompany.jogo;

/**
 * Classe de entrada alternativa.
 *
 * Quando a IDE executa o projeto pelo classpath (exec:exec), a JVM recusa iniciar
 * uma classe que estende Application com o erro "os componentes de runtime do
 * JavaFX não foram encontrados". Esta classe NÃO estende Application, então a
 * JVM inicia normalmente e ela chama o App.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
