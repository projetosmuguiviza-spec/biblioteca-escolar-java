package service;

import model.Aluno;
import model.Emprestimo;
import model.Livro;
import util.ArquivoUtil;
import util.DateUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BibliotecaService {

    private final ArrayList<Livro> livros = new ArrayList<>();
    private final ArrayList<Aluno> alunos = new ArrayList<>();
    private final ArrayList<Emprestimo> emprestimos = new ArrayList<>();
    private int contadorEmprestimo = 1;

    public BibliotecaService() {
        ArquivoUtil.inicializar();
        carregarLivros();
        carregarAlunos();
        carregarEmprestimos();
    }

    public String cadastrarLivro(Livro livro) {
        String erro = validarLivro(livro);
        if (erro != null) return erro;

        boolean isbnExiste = livros.stream()
                .anyMatch(l -> l.getIsbn().equalsIgnoreCase(livro.getIsbn()));
        if (isbnExiste) return "Erro: ja existe um livro com este ISBN.";

        livros.add(livro);
        salvarLivros();
        return "Livro '" + livro.getTitulo() + "' cadastrado com sucesso!";
    }

    public String removerLivro(String isbn) {
        Optional<Livro> livro = buscarLivroPorIsbn(isbn);
        if (livro.isEmpty()) return "Erro: livro nao encontrado.";
        if (!livro.get().isDisponivel()) return "Erro: livro esta emprestado, nao pode ser removido.";

        livros.remove(livro.get());
        salvarLivros();
        return "Livro removido com sucesso!";
    }

    public Optional<Livro> buscarLivroPorIsbn(String isbn) {
        String termo = normalizar(isbn);
        return livros.stream()
                .filter(l -> l.getIsbn().equalsIgnoreCase(termo))
                .findFirst();
    }

    public List<Livro> buscarLivroPorTitulo(String titulo) {
        String termo = normalizar(titulo).toLowerCase();
        return livros.stream()
                .filter(l -> l.getTitulo().toLowerCase().contains(termo))
                .collect(Collectors.toList());
    }

    public List<Livro> getLivrosDisponiveis() {
        return livros.stream().filter(Livro::isDisponivel).collect(Collectors.toList());
    }

    public ArrayList<Livro> getTodosLivros() {
        return livros;
    }

    public String cadastrarAluno(Aluno aluno) {
        String erro = validarAluno(aluno);
        if (erro != null) return erro;

        boolean matriculaExiste = alunos.stream()
                .anyMatch(a -> a.getNumeroMatricula().equalsIgnoreCase(aluno.getNumeroMatricula()));
        if (matriculaExiste) return "Erro: ja existe um aluno com esta matricula.";

        alunos.add(aluno);
        salvarAlunos();
        return "Aluno '" + aluno.getNome() + "' cadastrado com sucesso!";
    }

    public String removerAluno(String matricula) {
        Optional<Aluno> aluno = buscarAlunoPorMatricula(matricula);
        if (aluno.isEmpty()) return "Erro: aluno nao encontrado.";

        boolean temEmprestimoAtivo = emprestimos.stream()
                .anyMatch(e -> e.getAluno().getNumeroMatricula().equalsIgnoreCase(normalizar(matricula))
                        && !e.isDevolvido());
        if (temEmprestimoAtivo) return "Erro: aluno tem emprestimo ativo, nao pode ser removido.";

        alunos.remove(aluno.get());
        salvarAlunos();
        return "Aluno removido com sucesso!";
    }

    public Optional<Aluno> buscarAlunoPorMatricula(String matricula) {
        String termo = normalizar(matricula);
        return alunos.stream()
                .filter(a -> a.getNumeroMatricula().equalsIgnoreCase(termo))
                .findFirst();
    }

    public List<Aluno> buscarAlunoPorNome(String nome) {
        String termo = normalizar(nome).toLowerCase();
        return alunos.stream()
                .filter(a -> a.getNome().toLowerCase().contains(termo))
                .collect(Collectors.toList());
    }

    public ArrayList<Aluno> getTodosAlunos() {
        return alunos;
    }

    public String realizarEmprestimo(String matricula, String isbn) {
        Optional<Aluno> alunoOpt = buscarAlunoPorMatricula(matricula);
        if (alunoOpt.isEmpty()) return "Erro: aluno nao encontrado.";

        Optional<Livro> livroOpt = buscarLivroPorIsbn(isbn);
        if (livroOpt.isEmpty()) return "Erro: livro nao encontrado.";

        Aluno aluno = alunoOpt.get();
        Livro livro = livroOpt.get();

        if (!livro.isDisponivel()) return "Erro: livro '" + livro.getTitulo() + "' ja esta emprestado.";

        long ativos = emprestimos.stream()
                .filter(e -> e.getAluno().getNumeroMatricula().equalsIgnoreCase(aluno.getNumeroMatricula())
                        && !e.isDevolvido())
                .count();
        if (ativos >= 2) return "Erro: aluno ja tem 2 livros emprestados (limite maximo).";

        String id = "EMP-" + contadorEmprestimo++;
        Emprestimo emp = new Emprestimo(id, aluno, livro);
        livro.setDisponivel(false);
        emprestimos.add(emp);

        salvarLivros();
        salvarEmprestimos();

        return "Emprestimo " + id + " realizado!\nDevolucao prevista: "
                + DateUtil.formatar(emp.getDataPrevistaDevolucao());
    }

    public String realizarDevolucao(String idEmprestimo) {
        String id = normalizar(idEmprestimo);
        Optional<Emprestimo> opt = emprestimos.stream()
                .filter(e -> e.getId().equalsIgnoreCase(id))
                .findFirst();

        if (opt.isEmpty()) return "Erro: emprestimo nao encontrado.";

        Emprestimo emp = opt.get();
        if (emp.isDevolvido()) return "Erro: este emprestimo ja foi devolvido.";

        emp.registrarDevolucao();
        emp.getLivro().setDisponivel(true);

        salvarLivros();
        salvarEmprestimos();

        String msg = "Devolucao registada com sucesso!";
        if (emp.getDiasAtraso() > 0) {
            msg += "\nAtraso de " + emp.getDiasAtraso() + " dia(s).";
        }
        return msg;
    }

    public List<Emprestimo> getTodosEmprestimos() {
        return emprestimos;
    }

    public List<Emprestimo> getEmprestimosAtivos() {
        return emprestimos.stream().filter(e -> !e.isDevolvido()).collect(Collectors.toList());
    }

    public List<Emprestimo> getEmprestimosAtrasados() {
        return emprestimos.stream()
                .filter(e -> !e.isDevolvido() && e.estaAtrasado())
                .collect(Collectors.toList());
    }

    private void salvarLivros() {
        List<String> linhas = livros.stream().map(Livro::paraTexto).collect(Collectors.toList());
        ArquivoUtil.gravar("livros.txt", linhas);
    }

    private void salvarAlunos() {
        List<String> linhas = alunos.stream().map(Aluno::paraTexto).collect(Collectors.toList());
        ArquivoUtil.gravar("alunos.txt", linhas);
    }

    private void salvarEmprestimos() {
        List<String> linhas = emprestimos.stream().map(Emprestimo::paraTexto).collect(Collectors.toList());
        ArquivoUtil.gravar("emprestimos.txt", linhas);
    }

    private void carregarLivros() {
        for (String linha : ArquivoUtil.ler("livros.txt")) {
            try {
                Livro livro = Livro.deTexto(linha);
                if (livro != null) livros.add(livro);
            } catch (RuntimeException e) {
                System.err.println("Linha de livro ignorada: " + linha);
            }
        }
    }

    private void carregarAlunos() {
        for (String linha : ArquivoUtil.ler("alunos.txt")) {
            try {
                Aluno aluno = Aluno.deTexto(linha);
                if (aluno != null) alunos.add(aluno);
            } catch (RuntimeException e) {
                System.err.println("Linha de aluno ignorada: " + linha);
            }
        }
    }

    private void carregarEmprestimos() {
        for (String linha : ArquivoUtil.ler("emprestimos.txt")) {
            try {
                String[] p = linha.split("\\|", -1);
                if (p.length < 7) continue;

                String id = p[0];
                Optional<Aluno> aluno = buscarAlunoPorMatricula(p[1]);
                Optional<Livro> livro = buscarLivroPorIsbn(p[2]);
                if (aluno.isEmpty() || livro.isEmpty()) continue;

                LocalDate dataEmprestimo = DateUtil.parsear(p[3]);
                LocalDate dataPrevista = DateUtil.parsear(p[4]);
                LocalDate dataDevolucao = "null".equalsIgnoreCase(p[5]) ? null : DateUtil.parsear(p[5]);
                boolean devolvido = Boolean.parseBoolean(p[6]);

                if (dataEmprestimo == null || dataPrevista == null) continue;

                Emprestimo emp = new Emprestimo(id, aluno.get(), livro.get(),
                        dataEmprestimo, dataPrevista, dataDevolucao, devolvido);
                livro.get().setDisponivel(devolvido);
                emprestimos.add(emp);
                atualizarContadorEmprestimo(id);
            } catch (RuntimeException e) {
                System.err.println("Linha de emprestimo ignorada: " + linha);
            }
        }
    }

    private void atualizarContadorEmprestimo(String id) {
        try {
            int num = Integer.parseInt(id.replace("EMP-", ""));
            if (num >= contadorEmprestimo) contadorEmprestimo = num + 1;
        } catch (NumberFormatException ignored) {
            // IDs antigos ou editados manualmente nao devem impedir a aplicacao de abrir.
        }
    }

    private String validarLivro(Livro livro) {
        if (livro == null) return "Erro: livro invalido.";
        if (normalizar(livro.getIsbn()).isEmpty()) return "Erro: ISBN e obrigatorio.";
        if (normalizar(livro.getTitulo()).isEmpty()) return "Erro: titulo e obrigatorio.";
        if (normalizar(livro.getAutor()).isEmpty()) return "Erro: autor e obrigatorio.";
        if (livro.getAnoPublicacao() < 0) return "Erro: ano de publicacao invalido.";
        if (temSeparador(livro.getIsbn(), livro.getTitulo(), livro.getAutor(), livro.getCategoria())) {
            return "Erro: os campos nao podem conter o caractere '|'.";
        }

        livro.setTitulo(normalizar(livro.getTitulo()));
        livro.setAutor(normalizar(livro.getAutor()));
        livro.setCategoria(normalizar(livro.getCategoria()));
        return null;
    }

    private String validarAluno(Aluno aluno) {
        if (aluno == null) return "Erro: aluno invalido.";
        if (normalizar(aluno.getNome()).isEmpty()) return "Erro: nome e obrigatorio.";
        if (normalizar(aluno.getNumeroMatricula()).isEmpty()) return "Erro: matricula e obrigatoria.";
        if (normalizar(aluno.getTurma()).isEmpty()) return "Erro: turma e obrigatoria.";
        if (aluno.getAnoLetivo() < 2000 || aluno.getAnoLetivo() > 2100) return "Erro: ano letivo invalido.";
        if (temSeparador(aluno.getNome(), aluno.getEmail(), aluno.getTelefone(),
                aluno.getNumeroMatricula(), aluno.getTurma())) {
            return "Erro: os campos nao podem conter o caractere '|'.";
        }

        aluno.setNome(normalizar(aluno.getNome()));
        aluno.setEmail(normalizar(aluno.getEmail()));
        aluno.setTelefone(normalizar(aluno.getTelefone()));
        aluno.setNumeroMatricula(normalizar(aluno.getNumeroMatricula()));
        aluno.setTurma(normalizar(aluno.getTurma()));
        return null;
    }

    private boolean temSeparador(String... valores) {
        for (String valor : valores) {
            if (valor != null && valor.contains("|")) return true;
        }
        return false;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
