# Relato da análise, correção e reorganização do Sistema de Biblioteca

## Introdução

Este relatório apresenta a análise e a correção do sistema de gerenciamento de biblioteca desenvolvido em Java no diretório `biblioteca` do repositório [POO](https://github.com/geovanna193/POO/tree/main/biblioteca). A organização e o estilo de documentação foram inspirados no arquivo `relato.md` do repositório [2026-2-Bimestre-2-Avaliacao-2](https://github.com/geovanna193/2026-2-Bimestre-2-Avaliacao-2).

O objetivo foi revisar a implementação, identificar problemas de lógica, validação, persistência e organização, corrigir os pontos encontrados e documentar as responsabilidades de cada classe e a forma de executar o programa.

## 1. Como o trabalho foi realizado

A revisão foi feita em etapas:

1. Leitura dos arquivos Java disponíveis no diretório `biblioteca` do repositório original.
2. Análise das responsabilidades de `Main`, `BibliotecaService` e das classes do pacote `model`.
3. Verificação das regras de cadastro, empréstimo, devolução, exclusão e geração de relatórios.
4. Revisão do armazenamento e da recuperação dos dados nos arquivos CSV.
5. Reorganização dos fontes em uma estrutura convencional de projeto Java.
6. Compilação com o JDK 21 e execução de um fluxo de teste pelo terminal.

A implementação corrigida não foi enviada diretamente ao repositório remoto. Ela está reunida no arquivo compactado entregue separadamente, para que possa ser baixada, examinada e substituída no repositório quando desejado.

## 2. Problemas encontrados no código original

### 2.1. Organização das classes

- As classes `Aluno` e `Professor` estavam declaradas no mesmo arquivo de `Usuario.java`. Embora isso seja permitido quando não são públicas, dificulta a localização e a manutenção das classes do domínio.
- O projeto não separava explicitamente os arquivos-fonte, os dados gerados e os arquivos de compilação.
- A classe `Main` concentrava a interação com o usuário e a apresentação do menu, sem separar as operações em métodos menores.

### 2.2. Cadastro e validação

- `Usuario.criar()` interpretava qualquer tipo diferente de `P` como aluno. Assim, uma opção inválida era aceita silenciosamente.
- O cadastro de livros e usuários substituía os registros existentes com o mesmo identificador/CPF, sem distinguir cadastro de edição.
- A validação do e-mail verificava somente a existência do caractere `@`, aceitando vários formatos incorretos.
- A validação dos campos obrigatórios era incompleta, especialmente para nome e autor.

### 2.3. Empréstimos e integridade dos dados

- A lógica dependia principalmente do indicador de disponibilidade do livro, sem conferir também a existência de empréstimo ativo correspondente.
- A exclusão de usuários não verificava empréstimos associados. Isso poderia deixar registros históricos apontando para um usuário inexistente.
- A exclusão de livros também precisava considerar o histórico de empréstimos, e não apenas a disponibilidade atual.
- A atualização do empréstimo e do estado do livro precisava manter as duas informações consistentes.

### 2.4. Persistência em CSV

- Os métodos de gravação capturavam exceções e apenas imprimiam uma mensagem. O restante do programa podia continuar como se os dados tivessem sido salvos.
- A leitura usava `split(";")`, que não interpreta corretamente campos CSV entre aspas e com ponto e vírgula no conteúdo.
- O carregamento ignorava todas as exceções (`catch` vazio). Um arquivo inválido podia resultar em dados ausentes sem explicação.
- Não havia validação suficiente da quantidade de colunas e da relação entre empréstimos, livros e usuários.

## 3. Correções realizadas

| Área | Correção aplicada |
|---|---|
| Organização | Separação em `model`, `service` e `util`, com fontes em `src/main/java`. |
| Usuários | Criação de arquivos próprios para `Aluno` e `Professor`; fábrica rejeita tipos desconhecidos. |
| Cadastro | Validação de campos, CPF com 11 dígitos e formato básico de e-mail. Identificadores existentes atualizam dados em vez de criar duplicatas. |
| Empréstimos | Verificação do livro, usuário, disponibilidade e ausência de outro empréstimo ativo para o mesmo livro. |
| Devolução | Encerramento do empréstimo ativo e cálculo da multa de R$ 2,50 por dia de atraso. |
| Exclusão | Bloqueio da exclusão de livros e usuários que possuam histórico de empréstimos, preservando as referências históricas. |
| CSV | Utilitário para leitura e escrita de campos entre aspas, com tratamento de aspas duplicadas. |
| Persistência | Gravação em UTF-8, substituição por arquivo temporário e propagação de erros em vez de ocultá-los. |
| Recuperação | Verificação de colunas, duplicidades e consistência entre disponibilidade dos livros e empréstimos ativos. |
| Menu | Métodos menores para cada operação e tratamento de opções e entradas inválidas. |

## 4. Organização final do projeto

```text
biblioteca/
├── README.md
├── data/
│   ├── livros.csv          # criado na execução
│   ├── usuarios.csv        # criado na execução
│   └── emprestimos.csv     # criado na execução
└── src/
    └── main/
        └── java/
            └── biblioteca/
                ├── Main.java
                ├── model/
                │   ├── Aluno.java
                │   ├── Emprestado.java
                │   ├── Emprestimo.java
                │   ├── Livro.java
                │   ├── Professor.java
                │   └── Usuario.java
                ├── service/
                │   └── BibliotecaService.java
                └── util/
                    └── Csv.java
```

A pasta `out/` pode ser criada durante a compilação e contém somente os arquivos `.class`; ela não é necessária para distribuir o código-fonte. A pasta `data/` recebe os CSVs quando o sistema é utilizado.

## 5. Explicação dos arquivos e funcionalidades

### `Main.java`

É o ponto de entrada da aplicação. Exibe o menu, lê as opções e chama os métodos do serviço. Os métodos auxiliares organizam as ações de cadastrar, listar, excluir, emprestar, devolver e mostrar relatórios. O `Scanner` é encerrado automaticamente com `try-with-resources`.

### `model/Livro.java`

Representa um livro com identificador, título, autor e estado de disponibilidade. Implementa a interface `Emprestado`. O método `emprestar()` impede que um livro indisponível seja emprestado novamente; `devolver()` altera o estado para disponível.

### `model/Usuario.java`

É a classe abstrata que reúne os dados comuns dos usuários: CPF, nome e e-mail. Define os métodos abstratos `getPrazoDias()` e `getTipo()`. O método estático `criar()` instancia somente os tipos reconhecidos: aluno ou professor.

### `model/Aluno.java`

Especializa `Usuario` para representar alunos. O prazo de empréstimo é de 7 dias.

### `model/Professor.java`

Especializa `Usuario` para representar professores. O prazo de empréstimo é de 15 dias.

### `model/Emprestado.java`

Define o contrato de operações de empréstimo e devolução. A interface permite que a classe `Livro` implemente essas operações de forma padronizada.

### `model/Emprestimo.java`

É um `record` imutável que armazena o identificador do livro, CPF do usuário, data do empréstimo, data prevista para devolução e indicador de atividade. O método `encerrar()` cria um novo registro com o empréstimo inativo, sem modificar o registro original.

### `service/BibliotecaService.java`

Concentra as regras de negócio e a persistência. Mantém coleções de livros, usuários e empréstimos. Implementa:

- cadastro e edição de livros e usuários;
- listagem e exclusão, respeitando o histórico;
- realização de empréstimos e devoluções;
- cálculo de multa por atraso;
- listagem de empréstimos ativos;
- relatório de livros mais emprestados;
- leitura e gravação dos dados CSV;
- validação da consistência dos dados carregados.

A regra de multa é de R$ 2,50 por dia após a data prevista. Alunos têm 7 dias e professores 15 dias para devolver o livro.

### `util/Csv.java`

Centraliza a conversão entre campos e linhas CSV. Coloca os valores entre aspas e duplica aspas internas, permitindo armazenar textos com ponto e vírgula sem dividir incorretamente as colunas.

## 6. Como compilar e executar

### Requisitos

- JDK 17 ou superior.
- Terminal com acesso aos comandos `java` e `javac`.
- Não é necessário instalar bibliotecas externas nem Maven/Gradle.

### Compilação

Abra o terminal na pasta raiz `biblioteca_corrigida` e execute:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
```

### Execução

```bash
java -cp out biblioteca.Main
```

Na primeira execução, os arquivos CSV são criados dentro da pasta `data/`. Nas execuções seguintes, os dados são carregados desses arquivos. Para reiniciar os dados, encerre o programa e remova os CSVs da pasta `data/` — faça isso somente se realmente desejar apagar os cadastros e históricos.

## 7. Verificações realizadas

A versão corrigida foi compilada com o JDK 21, sem erros de compilação. Também foi executado pelo terminal um fluxo que:

1. cadastrou um livro;
2. cadastrou um aluno;
3. realizou um empréstimo;
4. consultou os relatórios;
5. registrou a devolução;
6. encerrou o programa.

O fluxo foi concluído e a multa retornada foi de R$ 0,00, pois a devolução ocorreu antes da data prevista. A compilação e esse teste de uso básico foram realizados; não foi criada uma suíte automatizada abrangente de testes unitários.

## 8. Considerações finais

A revisão melhorou a separação de responsabilidades, a validação das entradas e a proteção da integridade dos dados. O sistema continua sendo uma aplicação de console, mas agora possui uma estrutura mais clara e regras de negócio mais explícitas.

O trabalho também evidencia a importância de não ocultar falhas de persistência, validar os dados recuperados e preservar o histórico de operações. A separação entre modelo, serviço, utilitários e interface facilita futuras alterações, como a inclusão de testes automatizados, novos tipos de usuários ou uma interface gráfica.