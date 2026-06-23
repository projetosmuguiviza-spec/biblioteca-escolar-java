package model;

public class Aluno extends Pessoa {
    private String numeroMatricula;
    private String turma;
    private int anoLetivo;

    public Aluno(String nome, String email, String telefone,
                 String numeroMatricula, String turma, int anoLetivo) {
        super(nome, email, telefone);
        this.numeroMatricula = numeroMatricula;
        this.turma = turma;
        this.anoLetivo = anoLetivo;
    }

    @Override
    public String getTipoUsuario() {
        return "Aluno";
    }

    public String getNumeroMatricula() { return numeroMatricula; }
    public void setNumeroMatricula(String numeroMatricula) { this.numeroMatricula = numeroMatricula; }
    public String getTurma() { return turma; }
    public void setTurma(String turma) { this.turma = turma; }
    public int getAnoLetivo() { return anoLetivo; }
    public void setAnoLetivo(int anoLetivo) { this.anoLetivo = anoLetivo; }

    public String paraTexto() {
        return getNome() + "|" + getEmail() + "|" + getTelefone() + "|"
                + numeroMatricula + "|" + turma + "|" + anoLetivo;
    }

    public static Aluno deTexto(String linha) {
        String[] p = linha.split("\\|", -1);
        if (p.length < 6) return null;
        return new Aluno(p[0], p[1], p[2], p[3], p[4], Integer.parseInt(p[5]));
    }

    @Override
    public String toString() {
        return getNome() + " | " + numeroMatricula + " | Turma: " + turma;
    }
}
