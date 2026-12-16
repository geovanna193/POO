package biblioteca.src;

import biblioteca.service.BibliotecaService;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BibliotecaService service = new BibliotecaService();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1-Cadastrar/Editar Livro | 2-Listar/Excluir Livro | 3-Cadastrar/Editar Usuário");
            System.out.println("4-Listar/Excluir Usuário | 5-Emprestar | 6-Devolver | 7-Relatórios | 0-Sair");
            System.out.print("Opção: ");

            try {
                int op = Integer.parseInt(sc.nextLine());
                if (op == 0) break;

                switch (op) {
                    case 1 -> {
                        System.out.print("ID: "); String id = sc.nextLine();
                        System.out.print("Título: "); String t = sc.nextLine();
                        System.out.print("Autor: "); String a = sc.nextLine();
                        service.salvarLivro(id, t, a);
                        System.out.println("Salvo!");
                    }
                    case 2 -> {
                        service.listarLivros().forEach(System.out::println);
                        System.out.print("Digite ID para excluir (ou Enter para voltar): ");
                        String id = sc.nextLine();
                        if (!id.isBlank()) { service.excluirLivro(id); System.out.println("Excluído!"); }
                    }
                    case 3 -> {
                        System.out.print("Tipo (A-Aluno / P-Professor): "); String tipo = sc.nextLine();
                        System.out.print("CPF (11 dígitos): "); String cpf = sc.nextLine();
                        System.out.print("Nome: "); String nome = sc.nextLine();
                        System.out.print("E-mail: "); String email = sc.nextLine();
                        service.salvarUsuario(tipo, cpf, nome, email);
                        System.out.println("Salvo!");
                    }
                    case 4 -> {
                        service.listarUsuarios().forEach(System.out::println);
                        System.out.print("Digite CPF para excluir (ou Enter para voltar): ");
                        String cpf = sc.nextLine();
                        if (!cpf.isBlank()) { service.excluirUsuario(cpf); System.out.println("Excluído!"); }
                    }
                    case 5 -> {
                        System.out.print("ID do Livro: "); String id = sc.nextLine();
                        System.out.print("CPF do Usuário: "); String cpf = sc.nextLine();
                        System.out.println("Emprestado! Devolução prevista: " + service.emprestar(id, cpf));
                    }
                    case 6 -> {
                        System.out.print("ID do Livro: "); String id = sc.nextLine();
                        double multa = service.devolver(id);
                        System.out.printf("Devolvido! Multa por atraso: R$ %.2f%n", multa);
                    }
                    case 7 -> {
                        System.out.println("--- Emprestados Agora ---");
                        service.listarEmprestados().forEach(System.out::println);
                        System.out.println("--- Mais Emprestados ---");
                        service.relatorioMaisEmprestados();
                    }
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
        sc.close();
    }
}