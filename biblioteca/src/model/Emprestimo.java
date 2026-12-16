package biblioteca.src.model;

import java.time.LocalDate;

public record Emprestimo(
    String idLivro,
    String cpfUsuario,
    LocalDate dataEmprestimo,
    LocalDate dataPrevista,
    boolean ativo
) {}