package view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Aluno;
import service.BibliotecaService;

public class AlunosView {

    private final Stage stage;
    private final BibliotecaService biblioteca;
    private TableView<Aluno> tabela;
    private ObservableList<Aluno> dados;

    public AlunosView(Stage stage, BibliotecaService biblioteca) {
        this.stage = stage;
        this.biblioteca = biblioteca;
    }

    public void mostrar() {
        Label titulo = new Label("Gestao de Alunos");
        titulo.setFont(new Font("Arial", 18));

        tabela = new TableView<>();
        dados = FXCollections.observableArrayList(biblioteca.getTodosAlunos());
        tabela.setItems(dados);
        tabela.setPrefHeight(230);

        TableColumn<Aluno, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(180);

        TableColumn<Aluno, String> colMatricula = new TableColumn<>("Matricula");
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("numeroMatricula"));
        colMatricula.setPrefWidth(100);

        TableColumn<Aluno, String> colTurma = new TableColumn<>("Turma");
        colTurma.setCellValueFactory(new PropertyValueFactory<>("turma"));
        colTurma.setPrefWidth(80);

        TableColumn<Aluno, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(160);

        tabela.getColumns().addAll(colNome, colMatricula, colTurma, colEmail);

        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Buscar por nome...");
        txtBusca.textProperty().addListener((obs, ant, novo) -> {
            if (novo.isBlank()) dados.setAll(biblioteca.getTodosAlunos());
            else dados.setAll(biblioteca.buscarAlunoPorNome(novo));
        });

        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome completo *");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        TextField txtTelefone = new TextField();
        txtTelefone.setPromptText("Telefone");
        TextField txtMatricula = new TextField();
        txtMatricula.setPromptText("Matricula *");
        TextField txtTurma = new TextField();
        txtTurma.setPromptText("Turma *");
        TextField txtAno = new TextField();
        txtAno.setPromptText("Ano letivo *");
        txtAno.setText(String.valueOf(java.time.LocalDate.now().getYear()));

        Label lblMsg = new Label("");
        lblMsg.setWrapText(true);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                txtNome.setText(sel.getNome());
                txtEmail.setText(sel.getEmail());
                txtTelefone.setText(sel.getTelefone());
                txtMatricula.setText(sel.getNumeroMatricula());
                txtTurma.setText(sel.getTurma());
                txtAno.setText(String.valueOf(sel.getAnoLetivo()));
            }
        });

        Button btnCadastrar = new Button("Cadastrar");
        btnCadastrar.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnCadastrar.setPrefWidth(130);
        btnCadastrar.setOnAction(e -> cadastrarAluno(txtNome, txtEmail, txtTelefone, txtMatricula, txtTurma, txtAno, lblMsg));

        Button btnRemover = new Button("Remover");
        btnRemover.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        btnRemover.setPrefWidth(130);
        btnRemover.setOnAction(e -> removerAluno(txtNome, txtEmail, txtTelefone, txtMatricula, txtTurma, txtAno, lblMsg));

        Button btnLimpar = new Button("Limpar");
        btnLimpar.setPrefWidth(80);
        btnLimpar.setOnAction(e -> limpar(txtNome, txtEmail, txtTelefone, txtMatricula, txtTurma));

        Button btnVoltar = new Button("Voltar");
        btnVoltar.setOnAction(e -> new DashboardView(stage, biblioteca).mostrar());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.add(new Label("Nome:"), 0, 0);
        form.add(txtNome, 1, 0);
        form.add(new Label("Email:"), 0, 1);
        form.add(txtEmail, 1, 1);
        form.add(new Label("Telefone:"), 0, 2);
        form.add(txtTelefone, 1, 2);
        form.add(new Label("Matricula:"), 0, 3);
        form.add(txtMatricula, 1, 3);
        form.add(new Label("Turma:"), 0, 4);
        form.add(txtTurma, 1, 4);
        form.add(new Label("Ano Letivo:"), 0, 5);
        form.add(txtAno, 1, 5);

        HBox botoes = new HBox(10, btnCadastrar, btnRemover, btnLimpar);

        VBox layout = new VBox(10, titulo, txtBusca, tabela,
                new Separator(), new Label("Dados do Aluno:"), form, botoes, lblMsg, btnVoltar);
        layout.setPadding(new Insets(15));

        stage.setScene(new Scene(layout, 620, 700));
        stage.setTitle("Biblioteca - Alunos");
    }

    private void cadastrarAluno(TextField txtNome, TextField txtEmail, TextField txtTelefone,
                                TextField txtMatricula, TextField txtTurma, TextField txtAno, Label lblMsg) {
        int ano;
        try {
            ano = Integer.parseInt(txtAno.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarMsg(lblMsg, "Ano letivo deve ser numero.", "red");
            return;
        }

        Aluno novo = new Aluno(txtNome.getText().trim(), txtEmail.getText().trim(),
                txtTelefone.getText().trim(), txtMatricula.getText().trim(), txtTurma.getText().trim(), ano);
        String resultado = biblioteca.cadastrarAluno(novo);
        atualizarDepoisDaAcao(resultado, lblMsg, txtNome, txtEmail, txtTelefone, txtMatricula, txtTurma);
    }

    private void removerAluno(TextField txtNome, TextField txtEmail, TextField txtTelefone,
                              TextField txtMatricula, TextField txtTurma, TextField txtAno, Label lblMsg) {
        Aluno selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarMsg(lblMsg, "Selecione um aluno na tabela.", "red");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remover o aluno '" + selecionado.getNome() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmar remocao");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                String resultado = biblioteca.removerAluno(selecionado.getNumeroMatricula());
                atualizarDepoisDaAcao(resultado, lblMsg, txtNome, txtEmail, txtTelefone, txtMatricula, txtTurma);
            }
        });
    }

    private void atualizarDepoisDaAcao(String resultado, Label lblMsg, TextField... campos) {
        if (resultado.startsWith("Erro")) mostrarMsg(lblMsg, resultado, "red");
        else {
            mostrarMsg(lblMsg, resultado, "green");
            dados.setAll(biblioteca.getTodosAlunos());
            limpar(campos);
        }
    }

    private void mostrarMsg(Label label, String msg, String cor) {
        label.setText(msg);
        label.setStyle("-fx-text-fill: " + cor + ";");
    }

    private void limpar(TextField... campos) {
        for (TextField campo : campos) campo.clear();
    }
}
