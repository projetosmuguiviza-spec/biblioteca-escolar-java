package model;

public class Usuario extends Pessoa {
    private final String login;
    private final String senha;

    public Usuario(String nome, String email, String telefone,
                   String login, String senha) {
        super(nome, email, telefone);
        this.login = login;
        this.senha = senha;
    }

    public boolean verificarSenha(String senhaDigitada) {
        return this.senha.equals(senhaDigitada);
    }

    @Override
    public String getTipoUsuario() {
        return "Bibliotecario";
    }

    public String getLogin() { return login; }
    public String getSenha() { return senha; }
}
