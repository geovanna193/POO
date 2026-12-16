package biblioteca.src.model;

public abstract class Usuario {
    private String cpf;
    private String nome;
    private String email;

    public Usuario(String cpf, String nome, String email) {
        this.cpf = cpf;
        this.nome = nome;
        this.email = email;
    }

    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public abstract int getPrazoDias();
    public abstract String getTipo();

    public static Usuario criar(String tipo, String cpf, String nome, String email) {
        return tipo.equalsIgnoreCase("P") ? new Professor(cpf, nome, email) : new Aluno(cpf, nome, email);
    }

    @Override
    public String toString() {
        return "[" + getTipo() + "] " + nome + " (CPF: " + cpf + " | E-mail: " + email + ")";
    }
}

class Aluno extends Usuario {
    public Aluno(String cpf, String nome, String email) { super(cpf, nome, email); }
    @Override public int getPrazoDias() { return 7; }
    @Override public String getTipo() { return "ALUNO"; }
}

class Professor extends Usuario {
    public Professor(String cpf, String nome, String email) { super(cpf, nome, email); }
    @Override public int getPrazoDias() { return 15; }
    @Override public String getTipo() { return "PROFESSOR"; }
}