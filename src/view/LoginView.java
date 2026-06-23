package view;

import controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import service.BibliotecaService;

public class LoginView {

    private final Stage stage;
    private final BibliotecaService biblioteca;

    public LoginView(Stage stage) {
        this.stage = stage;
        this.biblioteca = new BibliotecaService();
    }

    public void mostrar() {
        Label titulo = new Label("Biblioteca Escolar");
        titulo.setFont(new Font("Arial", 22));

        Label subtitulo = new Label("Sistema de Gestao");
        subtitulo.setFont(new Font("Arial", 13));

        TextField txtLogin = new TextField();
        txtLogin.setPromptText("Login");
        txtLogin.setMaxWidth(260);

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha");
        txtSenha.setMaxWidth(260);

        Button btnEntrar = new Button("Entrar");
        btnEntrar.setPrefWidth(260);
        btnEntrar.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14;");

        Label lblErro = new Label("");
        lblErro.setStyle("-fx-text-fill: red;");

        txtSenha.setOnAction(e -> btnEntrar.fire());

        btnEntrar.setOnAction(e -> {
            LoginController ctrl = new LoginController();
            if (ctrl.autenticar(txtLogin.getText(), txtSenha.getText())) {
                new DashboardView(stage, biblioteca).mostrar();
            } else {
                lblErro.setText("Login ou senha incorretos.");
                txtSenha.clear();
            }
        });

        Label dica = new Label("Login: admin | Senha: 1234");
        dica.setStyle("-fx-text-fill: gray; -fx-font-size: 11;");

        VBox layout = new VBox(12, titulo, subtitulo, new Separator(),
                new Label("Login:"), txtLogin,
                new Label("Senha:"), txtSenha,
                btnEntrar, lblErro, dica);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));

        stage.setScene(new Scene(layout, 360, 380));
        stage.setTitle("Biblioteca Escolar - Login");
        stage.show();
    }
}
