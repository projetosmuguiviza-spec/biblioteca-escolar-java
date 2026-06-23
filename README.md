# Sistema de Biblioteca Escolar

Aplicacao desktop em JavaFX para gerir uma biblioteca escolar. O sistema permite cadastrar livros, cadastrar alunos, realizar emprestimos, registrar devolucoes e consultar indicadores gerais no painel principal.

## Documentacao

- [Documentacao completa](DOCUMENTACAO_COMPLETA.md)
- [Relatorio tecnico](RELATORIO.md)

## Funcionalidades

- Login de bibliotecario com utilizador fixo.
- Cadastro e remocao de livros.
- Pesquisa de livros por titulo.
- Cadastro e remocao de alunos.
- Pesquisa de alunos por nome.
- Realizacao de emprestimos por matricula do aluno e ISBN do livro.
- Registro de devolucao por ID do emprestimo.
- Controle de disponibilidade dos livros.
- Limite de 2 emprestimos ativos por aluno.
- Identificacao de emprestimos atrasados.
- Persistencia em ficheiros de texto na pasta `dados`.

## Credenciais

```text
Login: admin
Senha: 1234
```

As credenciais estao definidas em `src/controller/LoginController.java`.

## Requisitos

- JDK 11 ou superior.
- JavaFX SDK compativel com a versao do JDK.
- Windows PowerShell para usar o script `run.ps1`.

O projeto usa JavaFX, por isso a pasta `lib` do JavaFX precisa ser informada no momento da compilacao/execucao.

## Como Executar

No PowerShell, a partir da raiz do projeto:

```powershell
.\run.ps1 -JavaFxLib C:\caminho\para\javafx-sdk\lib
```

Tambem pode definir uma variavel de ambiente:

```powershell
$env:JAVAFX_LIB = "C:\caminho\para\javafx-sdk\lib"
.\run.ps1
```

O script compila os ficheiros `.java` para a pasta `out` e inicia a classe `Main`.

## Estrutura do Projeto

```text
src/
  Main.java
  controller/
  model/
  service/
  util/
  view/
dados/
  alunos.txt
  emprestimos.txt
  livros.txt
```

## Arquitetura

O projeto segue uma organizacao simples em camadas:

- `model`: representa entidades como `Livro`, `Aluno` e `Emprestimo`.
- `service`: centraliza regras de negocio e persistencia.
- `view`: contem as telas JavaFX.
- `controller`: contem a autenticacao do login.
- `util`: funcoes auxiliares para arquivos e datas.

Essa separacao ajuda a manter as regras principais fora das telas. Por exemplo, a view de emprestimos captura os dados digitados e chama `BibliotecaService.realizarEmprestimo`.

## Regras de Negocio

- Um ISBN nao pode ser cadastrado duas vezes.
- Uma matricula nao pode ser cadastrada duas vezes.
- Um livro emprestado nao pode ser removido.
- Um aluno com emprestimo ativo nao pode ser removido.
- Um livro indisponivel nao pode ser emprestado novamente.
- Um aluno pode ter no maximo 2 emprestimos ativos.
- O prazo padrao de devolucao e de 7 dias.
- Um emprestimo fica atrasado quando a data atual passa da data prevista de devolucao.

## Persistencia de Dados

Os dados sao guardados em ficheiros `.txt` na pasta `dados`.

Formato de `livros.txt`:

```text
isbn|titulo|autor|categoria|ano|disponivel
```

Formato de `alunos.txt`:

```text
nome|email|telefone|matricula|turma|anoLetivo
```

Formato de `emprestimos.txt`:

```text
id|matricula|isbn|dataEmprestimo|dataPrevista|dataDevolucao|devolvido
```

As datas usam o formato `dd/MM/yyyy`.

## Melhorias Implementadas

- Correcao da restauracao de emprestimos ao abrir a aplicacao.
- Preservacao da data real de devolucao gravada no ficheiro.
- Recalculo correto do contador de emprestimos a partir dos IDs existentes.
- Validacao contra campos vazios no servico, nao apenas na interface.
- Bloqueio do caractere `|` nos campos, porque ele e usado como separador nos ficheiros.
- Busca por ISBN e matricula sem diferenciar maiusculas/minusculas.
- Script `run.ps1` para compilar e executar fora do IDE.
- Documentacao tecnica e relatorio do projeto.

## Limitacoes Conhecidas

- O login ainda usa um utilizador fixo no codigo.
- A persistencia em `.txt` e simples e adequada para estudo, mas nao e ideal para uso real com muitos dados.
- O projeto ainda nao tem testes automatizados.
- A interface usa JavaFX puro, sem ficheiro CSS separado.

## Proximos Passos Recomendados

- Migrar a persistencia para SQLite.
- Criar testes unitarios para `BibliotecaService`.
- Separar estilos da interface em CSS.
- Adicionar cadastro de usuarios bibliotecarios.
- Criar exportacao de relatorios em PDF ou CSV.
- Adicionar filtros por categoria, turma e periodo.
