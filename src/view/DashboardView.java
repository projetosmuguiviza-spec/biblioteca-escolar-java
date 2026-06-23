package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import service.BibliotecaService;

public class DashboardView {

    private final Stage stage;
    private final BibliotecaService biblioteca;

    public DashboardView(Stage stage, BibliotecaService biblioteca) {
        this.stage = stage;
        this.biblioteca = biblioteca;
    }

    public void mostrar() {
        Label titulo = new Label("Painel Principal");
        titulo.setFont(new Font("Arial", 20));

        Label totalLivros = new Label("Total de livros: " + biblioteca.getTodosLivros().size());
        Label disponiveis = new Label("Disponiveis: " + biblioteca.getLivrosDisponiveis().size());
        Label totalAlunos = new Label("Total de alunos: " + biblioteca.getTodosAlunos().size());
        Label emAberto = new Label("Emprestimos ativos: " + biblioteca.getEmprestimosAtivos().size());
        Label atrasados = new Label("Em atraso: " + biblioteca.getEmprestimosAtrasados().size());

        if (!biblioteca.getEmprestimosAtrasados().isEmpty()) {
            atrasados.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }

        for (Label label : new Label[]{totalLivros, disponiveis, totalAlunos, emAberto, atrasados}) {
            label.setFont(new Font("Arial", 13));
        }

        VBox resumo = new VBox(6, totalLivros, disponiveis, totalAlunos, emAberto, atrasados);
        resumo.setPadding(new Insets(10));
        resumo.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");

        Button btnLivros = criarBotao("Gerir Livros", "#4CAF50");
        Button btnAlunos = criarBotao("Gerir Alunos", "#2196F3");
        Button btnEmprestimos = criarBotao("Emprestimos", "#FF9800");
        Button btnRelatorio = criarBotao("Relatorio", "#9C27B0");

        btnLivros.setOnAction(e -> new LivrosView(stage, biblioteca).mostrar());
        btnAlunos.setOnAction(e -> new AlunosView(stage, biblioteca).mostrar());
        btnEmprestimos.setOnAction(e -> new EmprestimosView(stage, biblioteca).mostrar());
        btnRelatorio.setOnAction(e -> mostrarRelatorio());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.add(btnLivros, 0, 0);
        grid.add(btnAlunos, 1, 0);
        grid.add(btnEmprestimos, 0, 1);
        grid.add(btnRelatorio, 1, 1);

        VBox layout = new VBox(15, titulo, resumo, new Separator(), grid);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        stage.setScene(new Scene(layout, 420, 400));
        stage.setTitle("Biblioteca - Dashboard");
    }

    private void mostrarRelatorio() {
        int total = biblioteca.getTodosLivros().size();
        int disponiveis = biblioteca.getLivrosDisponiveis().size();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Relatorio");
        alert.setHeaderText("Relatorio da Biblioteca");
        alert.setContentText(
                "Total de livros: " + total + "\n" +
                "Livros disponiveis: " + disponiveis + "\n" +
                "Livros emprestados: " + (total - disponiveis) + "\n\n" +
                "Total de alunos: " + biblioteca.getTodosAlunos().size() + "\n\n" +
                "Emprestimos ativos: " + biblioteca.getEmprestimosAtivos().size() + "\n" +
                "Emprestimos atrasados: " + biblioteca.getEmprestimosAtrasados().size()
        );
        alert.showAndWait();
    }

    private Button criarBotao(String texto, String cor) {
        Button btn = new Button(texto);
        btn.setPrefSize(170, 60);
        btn.setFont(new Font("Arial", 13));
        btn.setStyle("-fx-background-color: " + cor + "; -fx-text-fill: white; -fx-cursor: hand;");
        return btn;
    }
}
