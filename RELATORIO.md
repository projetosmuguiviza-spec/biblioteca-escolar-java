# Relatorio Tecnico do Projeto

## 1. Identificacao

Projeto: Sistema de Biblioteca Escolar  
Tecnologia principal: Java com JavaFX  
Persistencia: Ficheiros de texto  
Diretorio analisado: `D:\Biblioteca`

## 2. Objetivo do Sistema

O objetivo do sistema e apoiar a gestao basica de uma biblioteca escolar. A aplicacao permite controlar livros, alunos e emprestimos, reduzindo o trabalho manual de verificar disponibilidade, acompanhar devolucoes e identificar atrasos.

## 3. Diagnostico Inicial

A analise encontrou uma estrutura clara, com separacao entre modelos, telas, controlador de login, servico principal e utilitarios. Isso e uma boa base para um projeto academico.

Tambem foram encontrados pontos que precisavam de melhoria:

- Algumas mensagens estavam com caracteres corrompidos por problema de codificacao.
- A restauracao de emprestimos carregava datas do arquivo, mas nao aplicava corretamente essas datas ao objeto.
- Emprestimos devolvidos poderiam perder a data real de devolucao ao reiniciar o programa.
- O servico dependia demais da validacao feita nas telas.
- Campos com o caractere `|` poderiam quebrar o formato dos ficheiros.
- Nao existia documentacao de instalacao, execucao, arquitetura e regras de negocio.
- Nao existia script simples para compilar e executar fora do IDE.

## 4. Melhorias Realizadas

### 4.1 Persistencia

Foi corrigido o carregamento de emprestimos. Agora o objeto `Emprestimo` pode ser reconstruido com ID original, aluno associado, livro associado, datas gravadas e estado devolvido ou aberto.

Isso evita inconsistencias quando o sistema e fechado e aberto novamente.

### 4.2 Regra de Negocio

Foram reforcadas validacoes no `BibliotecaService`:

- Livro precisa ter ISBN, titulo e autor.
- Aluno precisa ter nome, matricula, turma e ano letivo valido.
- Ano de publicacao nao pode ser negativo.
- Ano letivo precisa estar entre 2000 e 2100.
- Campos nao podem conter `|`.
- ISBN e matricula sao comparados sem diferenciar maiusculas e minusculas.

### 4.3 Execucao

Foi criado o script `run.ps1`, que compila e executa o projeto informando o caminho da pasta `lib` do JavaFX.

```powershell
.\run.ps1 -JavaFxLib C:\javafx-sdk-21\lib
```

### 4.4 Documentacao

Foi criado o `README.md` com descricao, funcionalidades, credenciais, requisitos, execucao, estrutura de pastas, regras de negocio, formato dos ficheiros, melhorias, limitacoes e proximos passos.

## 5. Arquitetura Atual

O sistema esta dividido em:

- `model`: entidades do dominio.
- `view`: telas JavaFX.
- `service`: regras de negocio e persistencia.
- `controller`: autenticacao.
- `util`: manipulacao de ficheiros e datas.

O componente mais importante e `BibliotecaService`, porque centraliza operacoes como cadastro, remocao, emprestimo, devolucao e carregamento dos dados.

## 6. Avaliacao de Qualidade

### Pontos Fortes

- Estrutura simples e compreensivel.
- Uso de heranca em `Pessoa`, `Aluno` e `Usuario`.
- Uso de encapsulamento nos modelos.
- Separacao razoavel entre interface e regras de negocio.
- Persistencia facil de entender para fins academicos.

### Pontos a Melhorar

- Criar testes automatizados.
- Remover credenciais fixas do codigo.
- Trocar ficheiros `.txt` por SQLite.
- Melhorar estilos da interface com CSS.
- Validar email e telefone com regras especificas.
- Adicionar logs em vez de apenas `System.err`.

## 7. Riscos Tecnicos

O principal risco e a persistencia em texto. Ela funciona para estudo e pequenos volumes, mas e sensivel a edicoes manuais, ausencia de bloqueio de escrita e falta de transacoes.

Outro risco e a dependencia externa do JavaFX. Sem configurar corretamente o caminho da pasta `lib`, o projeto nao compila nem executa.

## 8. Conclusao

O projeto ficou mais robusto na parte de dados e mais claro para manutencao. As alteracoes preservaram a estrutura original e melhoraram os pontos que poderiam causar perda de informacao ou comportamento inconsistente.

Para uma proxima evolucao, a melhoria com maior retorno seria adicionar testes unitarios para `BibliotecaService` e migrar a persistencia para SQLite.
