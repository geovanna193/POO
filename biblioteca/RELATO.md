# Relato do Sistema de Biblioteca

## Introdução

O projeto **Sistema de Biblioteca** é uma aplicação desenvolvida em Java que simula operações básicas de gerenciamento de uma biblioteca. Por meio de um menu no terminal, permite cadastrar e consultar livros e usuários, controlar empréstimos e devoluções e visualizar relatórios. A implementação utiliza conceitos de Programação Orientada a Objetos e armazena os dados em arquivos CSV.

## 1. Organização do projeto

O código está organizado no diretório `biblioteca`, com classes separadas por responsabilidade:

```text
biblioteca/
├── RELATO.md
├── Main.java
├── model/
│   ├── Emprestado.java
│   ├── Emprestimo.java
│   ├── Livro.java
│   └── Usuario.java
└── service/
    └── BibliotecaService.java
```

Durante a execução, o sistema cria ou utiliza os arquivos `livros.csv`, `usuarios.csv` e `emprestimos.csv` no diretório de trabalho. Esses arquivos guardam, respectivamente, os dados dos livros, dos usuários e dos empréstimos.

## 2. Funcionalidades

- Cadastro e edição de livros.
- Listagem e exclusão de livros disponíveis.
- Cadastro e edição de alunos e professores.
- Listagem e exclusão de usuários.
- Registro de empréstimos com data prevista para devolução.
- Registro de devoluções e cálculo de multa por atraso.
- Consulta dos empréstimos ativos.
- Relatório dos livros com maior quantidade de empréstimos.
- Salvamento e carregamento dos dados por meio de arquivos CSV.

## 3. Classes e suas responsabilidades

### `Main.java`

Contém o método `main` e apresenta o menu de interação no terminal. Recebe as opções e os dados informados pelo usuário e encaminha as operações para `BibliotecaService`. Também apresenta mensagens de confirmação e de erro.

### `model/Livro.java`

Representa um livro, armazenando identificador, título, autor e disponibilidade. Implementa a interface `Emprestado` e controla a mudança de estado entre disponível e emprestado.

### `model/Usuario.java`

É a classe abstrata que reúne as informações comuns dos usuários: CPF, nome e e-mail. Define o prazo de empréstimo e o tipo de usuário por meio de métodos abstratos. Também contém o método de criação de usuários, que instancia um aluno ou professor conforme o tipo informado.

As classes `Aluno` e `Professor` estão declaradas no mesmo arquivo `Usuario.java`. O prazo de empréstimo definido para alunos é de 7 dias e, para professores, de 15 dias.

### `model/Emprestado.java`

Define uma interface com as operações `emprestar()` e `devolver()`, estabelecendo um contrato para os objetos que possuem esse comportamento. A classe `Livro` implementa essa interface.

### `model/Emprestimo.java`

É um `record` que representa um empréstimo. Armazena o identificador do livro, o CPF do usuário, a data em que o empréstimo foi realizado, a data prevista para devolução e um indicador que informa se o empréstimo continua ativo.

### `service/BibliotecaService.java`

Concentra as regras de funcionamento da biblioteca. Mantém as coleções de livros, usuários e empréstimos e oferece métodos para cadastrar, listar e excluir registros, realizar empréstimos, registrar devoluções e gerar relatórios. Também é responsável por salvar e recuperar os dados nos arquivos CSV.

A multa por atraso é calculada à razão de **R$ 2,50 por dia** após a data prevista para devolução.

## 4. Funcionamento do sistema

Ao iniciar, `BibliotecaService` carrega os dados disponíveis nos arquivos CSV. Em seguida, `Main` apresenta o menu para que o usuário escolha uma operação. As ações são executadas pelo serviço, que atualiza as coleções e grava os dados nos arquivos correspondentes.

No empréstimo, o sistema localiza o livro e o usuário, verifica a disponibilidade do livro e calcula a data prevista com base no prazo associado ao tipo de usuário. Na devolução, encerra o empréstimo ativo, libera o livro e calcula eventual multa por atraso. A opção de relatórios apresenta os empréstimos em andamento e a quantidade de empréstimos registrados por livro.

## 5. Tecnologias e conceitos utilizados

- **Java:** linguagem utilizada no desenvolvimento da aplicação.
- **Programação Orientada a Objetos:** classes, objetos, encapsulamento, herança e abstração.
- **Interface:** contrato de operações de empréstimo e devolução.
- **Record:** representação de dados de empréstimo.
- **Collections Framework:** `Map`, `List`, `HashMap` e `ArrayList` para manter os registros em memória.
- **Streams e expressões lambda:** filtragem, agrupamento e ordenação de informações nos relatórios.
- **Java Time API:** manipulação de datas e cálculo de prazos e atrasos.
- **Arquivos CSV:** persistência dos dados entre execuções.

## 6. Como executar

É necessário ter o **JDK 17 ou superior** instalado.

No terminal, acesse o diretório `biblioteca` e compile os arquivos Java:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find . -name '*.java')
```

Depois, execute a aplicação:

```bash
java -cp out biblioteca.Main
```

Os arquivos CSV são utilizados no diretório em que o programa é iniciado. Por isso, execute o comando a partir da pasta `biblioteca` para manter os dados nesse local.

## Considerações finais

O Sistema de Biblioteca reúne, em uma aplicação de terminal, operações essenciais de uma biblioteca e demonstra a aplicação de conceitos de Java e Programação Orientada a Objetos. A divisão entre a classe de entrada, as classes de modelo e o serviço organiza as responsabilidades do programa, enquanto os arquivos CSV permitem manter os cadastros e os empréstimos entre diferentes execuções.