package biblioteca.service;

import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import biblioteca.src.model.*;

public class BibliotecaService {
    private final Map<String, Livro> livros = new HashMap<>();
    private final Map<String, Usuario> usuarios = new HashMap<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public BibliotecaService() {
        carregarDados();
    }

    // --- LIVROS ---
    public void salvarLivro(String id, String titulo, String autor) throws Exception {
        if (id.isBlank() || titulo.isBlank()) throw new Exception("ID e Título são obrigatórios.");
        livros.put(id, new Livro(id, titulo, autor, true));
        salvarDados();
    }

    public void excluirLivro(String id) throws Exception {
        Livro l = livros.get(id);
        if (l == null || !l.isDisponivel()) throw new Exception("Livro inexistente ou emprestado.");
        livros.remove(id);
        salvarDados();
    }

    public Collection<Livro> listarLivros() { return livros.values(); }

    // --- USUÁRIOS ---
    public void salvarUsuario(String tipo, String cpf, String nome, String email) throws Exception {
        if (!cpf.matches("\\d{11}")) throw new Exception("CPF deve ter 11 números.");
        if (!email.contains("@")) throw new Exception("E-mail inválido.");
        usuarios.put(cpf, Usuario.criar(tipo, cpf, nome, email));
        salvarDados();
    }

    public void excluirUsuario(String cpf) throws Exception {
        if (!usuarios.containsKey(cpf)) throw new Exception("Usuário não encontrado.");
        usuarios.remove(cpf);
        salvarDados();
    }

    public Collection<Usuario> listarUsuarios() { return usuarios.values(); }

    // --- EMPRÉSTIMO E DEVOLUÇÃO ---
    public LocalDate emprestar(String idLivro, String cpf) throws Exception {
        Livro l = livros.get(idLivro);
        Usuario u = usuarios.get(cpf);
        if (l == null || u == null) throw new Exception("Livro ou Usuário não encontrado.");

        l.emprestar();
        LocalDate hoje = LocalDate.now();
        LocalDate prevista = hoje.plusDays(u.getPrazoDias());
        emprestimos.add(new Emprestimo(idLivro, cpf, hoje, prevista, true));
        salvarDados();
        return prevista;
    }

    public double devolver(String idLivro) throws Exception {
        Livro l = livros.get(idLivro);
        if (l == null) throw new Exception("Livro não encontrado.");

        for (int i = 0; i < emprestimos.size(); i++) {
            Emprestimo e = emprestimos.get(i);
            if (e.idLivro().equals(idLivro) && e.ativo()) {
                // Substitui o record imutável por um novo com ativo = false
                emprestimos.set(i, new Emprestimo(e.idLivro(), e.cpfUsuario(), e.dataEmprestimo(), e.dataPrevista(), false));
                l.devolver();
                salvarDados();
                long atraso = ChronoUnit.DAYS.between(e.dataPrevista(), LocalDate.now());
                return atraso > 0 ? atraso * 2.50 : 0.0;
            }
        }
        throw new Exception("Nenhum empréstimo ativo para este livro.");
    }

    // --- RELATÓRIOS ---
    public List<Emprestimo> listarEmprestados() {
        return emprestimos.stream().filter(Emprestimo::ativo).toList();
    }

    public void relatorioMaisEmprestados() {
        emprestimos.stream()
            .collect(Collectors.groupingBy(Emprestimo::idLivro, Collectors.counting()))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(e -> {
                Livro l = livros.get(e.getKey());
                String nome = (l != null) ? l.getTitulo() : e.getKey();
                System.out.println(nome + " -> " + e.getValue() + " empréstimo(s)");
            });
    }

    // --- PERSISTÊNCIA CSV ---
    private void salvarDados() {
        try {
            List<String> linhasL = livros.values().stream()
                .map(l -> l.getId() + ";" + l.getTitulo() + ";" + l.getAutor() + ";" + l.isDisponivel()).toList();
            Files.write(Paths.get("livros.csv"), linhasL);

            List<String> linhasU = usuarios.values().stream()
                .map(u -> u.getTipo().substring(0, 1) + ";" + u.getCpf() + ";" + u.getNome() + ";" + u.getEmail()).toList();
            Files.write(Paths.get("usuarios.csv"), linhasU);

            List<String> linhasE = emprestimos.stream()
                .map(e -> e.idLivro() + ";" + e.cpfUsuario() + ";" + e.dataEmprestimo() + ";" + e.dataPrevista() + ";" + e.ativo()).toList();
            Files.write(Paths.get("emprestimos.csv"), linhasE);
        } catch (Exception e) {
            System.out.println("Erro ao salvar CSV: " + e.getMessage());
        }
    }

    private void carregarDados() {
        try {
            if (Files.exists(Paths.get("livros.csv"))) {
                for (String s : Files.readAllLines(Paths.get("livros.csv"))) {
                    String[] p = s.split(";");
                    livros.put(p[0], new Livro(p[0], p[1], p[2], Boolean.parseBoolean(p[3])));
                }
            }
            if (Files.exists(Paths.get("usuarios.csv"))) {
                for (String s : Files.readAllLines(Paths.get("usuarios.csv"))) {
                    String[] p = s.split(";");
                    usuarios.put(p[1], Usuario.criar(p[0], p[1], p[2], p[3]));
                }
            }
            if (Files.exists(Paths.get("emprestimos.csv"))) {
                for (String s : Files.readAllLines(Paths.get("emprestimos.csv"))) {
                    String[] p = s.split(";");
                    emprestimos.add(new Emprestimo(p[0], p[1], LocalDate.parse(p[2]), LocalDate.parse(p[3]), Boolean.parseBoolean(p[4])));
                }
            }
        } catch (Exception ignored) {}
    }
}