package controller;

import model.Usuario;

public class LoginController {
    private final Usuario usuarioAdmin;

    public LoginController() {
        this.usuarioAdmin = new Usuario(
                "Bibliotecario", "admin@gmail.com", "848373454",
                "admin", "1234"
        );
    }

    public boolean autenticar(String login, String senha) {
        if (login == null || senha == null || login.isBlank() || senha.isBlank()) return false;
        return usuarioAdmin.getLogin().equals(login.trim())
                && usuarioAdmin.verificarSenha(senha.trim());
    }
}
