package view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Emprestimo;
import service.BibliotecaService;

public class EmprestimosView {

    private final Stage stage;
    private final BibliotecaService biblioteca;
    private TableView<Emprestimo> tabela;
    private ObservableList<Emprestimo> dados;

    public EmprestimosView(Stage stage, BibliotecaService biblioteca) {
        this.stage = stage;
        this.biblioteca = biblioteca;
    }

    public void mostrar() {
        Label titulo = new Label("Emprestimos e Devolucoes");
        titulo.setFont(new Font("Arial", 18));

        tabela = new TableView<>();
        dados = FXCollections.observableArrayList(biblioteca.getTodosEmprestimos());
        tabela.setItems(dados);
        tabela.setPrefHeight(240);

        TableColumn<Emprestimo, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(75);

        TableColumn<Emprestimo, String> colAluno = new TableColumn<>("Aluno");
        colAluno.setCellValueFactory(new PropertyValueFactory<>("nomeAluno"));
        colAluno.setPrefWidth(150);

        TableColumn<Emprestimo, String> colLivro = new TableColumn<>("Livro");
        colLivro.setCellValueFactory(new PropertyValueFactory<>("tituloLivro"));
        colLivro.setPrefWidth(160);

        TableColumn<Emprestimo, String> colData = new TableColumn<>("Emprestimo");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataEmprestimoStr"));
        colData.setPrefWidth(95);

        TableColumn<Emprestimo, String> colPrazo = new TableColumn<>("Devolucao prev.");
        colPrazo.setCellValueFactory(new PropertyValueFactory<>("dataPrevistaStr"));
        colPrazo.setPrefWidth(110);

        TableColumn<Emprestimo, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(110);

        tabela.getColumns().addAll(colId, colAluno, colLivro, colData, colPrazo, colStatus);

        ToggleGroup grupo = new ToggleGroup();
        RadioButton rbTodos = new RadioButton("Todos");
        RadioButton rbAtivos = new RadioButton("Em aberto");
        RadioButton rbAtrasados = new RadioButton("Atrasados");
        rbTodos.setToggleGroup(grupo);
        rbAtivos.setToggleGroup(grupo);
        rbAtrasados.setToggleGroup(grupo);
        rbTodos.setSelected(true);

        grupo.selectedToggleProperty().addListener((obs, ant, novo) -> atualizarFiltro(rbTodos, rbAtivos, rbAtrasados));

        HBox filtros = new HBox(15, new Label("Filtrar:"), rbTodos, rbAtivos, rbAtrasados);

        TextField txtMatricula = new TextField();
        txtMatricula.setPromptText("Matricula do aluno");
        TextField txtIsbn = new TextField();
        txtIsbn.setPromptText("ISBN do livro");
        Label lblMsgEmp = new Label("");

        Button btnEmprestar = new Button("Emprestar");
        btnEmprestar.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnEmprestar.setPrefWidth(130);
        btnEmprestar.setOnAction(e -> {
            String resultado = biblioteca.realizarEmprestimo(txtMatricula.getText().trim(), txtIsbn.getText().trim());
            if (resultado.startsWith("Erro")) mostrarMsg(lblMsgEmp, resultado, "red");
            else {
                mostrarMsg(lblMsgEmp, resultado, "green");
                dados.setAll(biblioteca.getTodosEmprestimos());
                txtMatricula.clear();
                txtIsbn.clear();
            }
        });

        TextField txtIdDevolucao = new TextField();
        txtIdDevolucao.setPromptText("ID do emprestimo");
        Label lblMsgDev = new Label("");

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null && !sel.isDevolvido()) txtIdDevolucao.setText(sel.getId());
        });

        Button btnDevolver = new Button("Devolver");
        btnDevolver.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnDevolver.setPrefWidth(130);
        btnDevolver.setOnAction(e -> confirmarDevolucao(txtIdDevolucao, lblMsgDev));

        Button btnVoltar = new Button("Voltar");
        btnVoltar.setOnAction(e -> new DashboardView(stage, biblioteca).mostrar());

        GridPane formEmp = new GridPane();
        formEmp.setHgap(8);
        formEmp.setVgap(8);
        formEmp.add(new Label("Matricula:"), 0, 0);
        formEmp.add(txtMatricula, 1, 0);
        formEmp.add(new Label("ISBN:"), 0, 1);
        formEmp.add(txtIsbn, 1, 1);
        formEmp.add(btnEmprestar, 1, 2);

        GridPane formDev = new GridPane();
        formDev.setHgap(8);
        formDev.setVgap(8);
        formDev.add(new Label("ID Emprestimo:"), 0, 0);
        formDev.add(txtIdDevolucao, 1, 0);
        formDev.add(btnDevolver, 1, 1);

        HBox paineis = new HBox(20,
                new VBox(5, new Label("Novo Emprestimo:"), formEmp, lblMsgEmp),
                new Separator(),
                new VBox(5, new Label("Registar Devolucao:"), formDev, lblMsgDev)
        );

        VBox layout = new VBox(10, titulo, filtros, tabela, new Separator(), paineis, btnVoltar);
        layout.setPadding(new Insets(15));

        stage.setScene(new Scene(layout, 750, 660));
        stage.setTitle("Biblioteca - Emprestimos");
    }

    private void atualizarFiltro(RadioButton rbTodos, RadioButton rbAtivos, RadioButton rbAtrasados) {
        if (rbAtivos.isSelected()) dados.setAll(biblioteca.getEmprestimosAtivos());
        else if (rbAtrasados.isSelected()) dados.setAll(biblioteca.getEmprestimosAtrasados());
        else if (rbTodos.isSelected()) dados.setAll(biblioteca.getTodosEmprestimos());
    }

    private void confirmarDevolucao(TextField txtIdDevolucao, Label lblMsgDev) {
        String id = txtIdDevolucao.getText().trim();
        if (id.isEmpty()) {
            mostrarMsg(lblMsgDev, "Informe o ID do emprestimo.", "red");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Confirmar devolucao do emprestimo " + id + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                String resultado = biblioteca.realizarDevolucao(id);
                if (resultado.startsWith("Erro")) mostrarMsg(lblMsgDev, resultado, "red");
                else {
                    mostrarMsg(lblMsgDev, resultado, "green");
                    dados.setAll(biblioteca.getTodosEmprestimos());
                    txtIdDevolucao.clear();
                }
            }
        });
    }

    private void mostrarMsg(Label label, String msg, String cor) {
        label.setText(msg);
        label.setStyle("-fx-text-fill: " + cor + ";");
    }
}
