package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import util.DateUtil;

public class Emprestimo {
    private static final int PRAZO_DIAS = 7;

    private final String id;
    private final Aluno aluno;
    private final Livro livro;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucaoReal;
    private boolean devolvido;

    public Emprestimo(String id, Aluno aluno, Livro livro) {
        this(id, aluno, livro, LocalDate.now(), LocalDate.now().plusDays(PRAZO_DIAS), null, false);
    }

    public Emprestimo(String id, Aluno aluno, Livro livro,
                      LocalDate dataEmprestimo,
                      LocalDate dataPrevistaDevolucao,
                      LocalDate dataDevolucaoReal,
                      boolean devolvido) {
        this.id = id;
        this.aluno = aluno;
        this.livro = livro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.dataDevolucaoReal = dataDevolucaoReal;
        this.devolvido = devolvido;
    }

    public boolean estaAtrasado() {
        return !devolvido && LocalDate.now().isAfter(dataPrevistaDevolucao);
    }

    public long getDiasAtraso() {
        if (!estaAtrasado()) return 0;
        return ChronoUnit.DAYS.between(dataPrevistaDevolucao, LocalDate.now());
    }

    public void registrarDevolucao() {
        this.dataDevolucaoReal = LocalDate.now();
        this.devolvido = true;
    }

    public String paraTexto() {
        return id + "|"
                + aluno.getNumeroMatricula() + "|"
                + livro.getIsbn() + "|"
                + DateUtil.formatar(dataEmprestimo) + "|"
                + DateUtil.formatar(dataPrevistaDevolucao) + "|"
                + DateUtil.formatar(dataDevolucaoReal) + "|"
                + devolvido;
    }

    public String getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Livro getLivro() { return livro; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public LocalDate getDataDevolucaoReal() { return dataDevolucaoReal; }
    public boolean isDevolvido() { return devolvido; }

    public String getNomeAluno() { return aluno.getNome(); }
    public String getTituloLivro() { return livro.getTitulo(); }

    public String getStatus() {
        if (devolvido) return "Devolvido";
        if (estaAtrasado()) return "Atrasado " + getDiasAtraso() + "d";
        return "Em aberto";
    }

    public String getDataEmprestimoStr() { return DateUtil.formatar(dataEmprestimo); }
    public String getDataPrevistaStr() { return DateUtil.formatar(dataPrevistaDevolucao); }
}
