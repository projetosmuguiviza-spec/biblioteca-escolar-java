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
import model.Livro;
import service.BibliotecaService;

public class LivrosView {

    private final Stage stage;
    private final BibliotecaService biblioteca;
    private TableView<Livro> tabela;
    private ObservableList<Livro> dados;

    public LivrosView(Stage stage, BibliotecaService biblioteca) {
        this.stage = stage;
        this.biblioteca = biblioteca;
    }

    public void mostrar() {
        Label titulo = new Label("Gestao de Livros");
        titulo.setFont(new Font("Arial", 18));

        tabela = new TableView<>();
        dados = FXCollections.observableArrayList(biblioteca.getTodosLivros());
        tabela.setItems(dados);
        tabela.setPrefHeight(250);

        TableColumn<Livro, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colIsbn.setPrefWidth(80);

        TableColumn<Livro, String> colTitulo = new TableColumn<>("Titulo");
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colTitulo.setPrefWidth(180);

        TableColumn<Livro, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colAutor.setPrefWidth(140);

        TableColumn<Livro, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setPrefWidth(100);

        TableColumn<Livro, Boolean> colDisp = new TableColumn<>("Disponivel");
        colDisp.setCellValueFactory(new PropertyValueFactory<>("disponivel"));
        colDisp.setPrefWidth(80);

        tabela.getColumns().addAll(colIsbn, colTitulo, colAutor, colCategoria, colDisp);

        TextField txtBusca = new TextField();
        txtBusca.setPromptText("Buscar por titulo...");
        txtBusca.textProperty().addListener((obs, antigo, novo) -> {
            if (novo.isBlank()) dados.setAll(biblioteca.getTodosLivros());
            else dados.setAll(biblioteca.buscarLivroPorTitulo(novo));
        });

        TextField txtIsbn = new TextField();
        txtIsbn.setPromptText("ISBN *");
        TextField txtTit = new TextField();
        txtTit.setPromptText("Titulo *");
        TextField txtAut = new TextField();
        txtAut.setPromptText("Autor *");
        TextField txtCat = new TextField();
        txtCat.setPromptText("Categoria");
        TextField txtAno = new TextField();
        txtAno.setPromptText("Ano");

        Label lblMsg = new Label("");
        lblMsg.setWrapText(true);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                txtIsbn.setText(sel.getIsbn());
                txtTit.setText(sel.getTitulo());
                txtAut.setText(sel.getAutor());
                txtCat.setText(sel.getCategoria());
                txtAno.setText(String.valueOf(sel.getAnoPublicacao()));
            }
        });

        Button btnCadastrar = new Button("Cadastrar");
        btnCadastrar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnCadastrar.setPrefWidth(130);
        btnCadastrar.setOnAction(e -> cadastrarLivro(txtIsbn, txtTit, txtAut, txtCat, txtAno, lblMsg));

        Button btnRemover = new Button("Remover");
        btnRemover.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        btnRemover.setPrefWidth(130);
        btnRemover.setOnAction(e -> removerLivro(txtIsbn, txtTit, txtAut, txtCat, txtAno, lblMsg));

        Button btnLimpar = new Button("Limpar");
        btnLimpar.setPrefWidth(80);
        btnLimpar.setOnAction(e -> limparCampos(txtIsbn, txtTit, txtAut, txtCat, txtAno));

        Button btnVoltar = new Button("Voltar");
        btnVoltar.setOnAction(e -> new DashboardView(stage, biblioteca).mostrar());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.add(new Label("ISBN:"), 0, 0);
        form.add(txtIsbn, 1, 0);
        form.add(new Label("Titulo:"), 0, 1);
        form.add(txtTit, 1, 1);
        form.add(new Label("Autor:"), 0, 2);
        form.add(txtAut, 1, 2);
        form.add(new Label("Categoria:"), 0, 3);
        form.add(txtCat, 1, 3);
        form.add(new Label("Ano:"), 0, 4);
        form.add(txtAno, 1, 4);

        HBox botoes = new HBox(10, btnCadastrar, btnRemover, btnLimpar);

        VBox layout = new VBox(10, titulo, txtBusca, tabela,
                new Separator(), new Label("Dados do Livro:"), form, botoes, lblMsg, btnVoltar);
        layout.setPadding(new Insets(15));

        stage.setScene(new Scene(layout, 620, 680));
        stage.setTitle("Biblioteca - Livros");
    }

    private void cadastrarLivro(TextField txtIsbn, TextField txtTit, TextField txtAut,
                                TextField txtCat, TextField txtAno, Label lblMsg) {
        int ano = 0;
        String anoTxt = txtAno.getText().trim();
        if (!anoTxt.isEmpty()) {
            try {
                ano = Integer.parseInt(anoTxt);
            } catch (NumberFormatException ex) {
                mostrarMensagem(lblMsg, "Ano deve ser um numero.", "red");
                return;
            }
        }

        String resultado = biblioteca.cadastrarLivro(new Livro(
                txtIsbn.getText().trim(),
                txtTit.getText().trim(),
                txtAut.getText().trim(),
                txtCat.getText().trim(),
                ano
        ));
        atualizarDepoisDaAcao(resultado, lblMsg, txtIsbn, txtTit, txtAut, txtCat, txtAno);
    }

    private void removerLivro(TextField txtIsbn, TextField txtTit, TextField txtAut,
                              TextField txtCat, TextField txtAno, Label lblMsg) {
        Livro selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarMensagem(lblMsg, "Selecione um livro na tabela para remover.", "red");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remover o livro '" + selecionado.getTitulo() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmar remocao");
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                String resultado = biblioteca.removerLivro(selecionado.getIsbn());
                atualizarDepoisDaAcao(resultado, lblMsg, txtIsbn, txtTit, txtAut, txtCat, txtAno);
            }
        });
    }

    private void atualizarDepoisDaAcao(String resultado, Label lblMsg, TextField... campos) {
        if (resultado.startsWith("Erro")) mostrarMensagem(lblMsg, resultado, "red");
        else {
            mostrarMensagem(lblMsg, resultado, "green");
            dados.setAll(biblioteca.getTodosLivros());
            limparCampos(campos);
        }
    }

    private void mostrarMensagem(Label label, String msg, String cor) {
        label.setText(msg);
        label.setStyle("-fx-text-fill: " + cor + ";");
    }

    private void limparCampos(TextField... campos) {
        for (TextField campo : campos) campo.clear();
    }
}
