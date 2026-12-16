package biblioteca.src.model;

public class Livro implements Emprestado {
    private String id;
    private String titulo;
    private String autor;
    private boolean disponivel;

    public Livro(String id, String titulo, String autor, boolean disponivel) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.disponivel = disponivel;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public boolean isDisponivel() { return disponivel; }

    @Override
    public void emprestar() throws Exception {
        if (!disponivel) throw new Exception("Livro já está emprestado!");
        this.disponivel = false;
    }

    @Override
    public void devolver() {
        this.disponivel = true;
    }

    @Override
    public String toString() {
        return id + " - " + titulo + " (" + autor + ") | " + (disponivel ? "Disponível" : "Emprestado");
    }
}