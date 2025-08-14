package model;

public class Jogo {
    private String nome;
    private String plataforma;
    private String tipoPlataforma;
    private double valorGasto;
    private String status;
    private int nota;
    private String caminhoIcone; // campo novo para o ícone

    public Jogo(String nome, String plataforma, String tipoPlataforma, double valorGasto, String status, int nota, String caminhoIcone) {
        this.nome = nome;
        this.plataforma = plataforma;
        this.tipoPlataforma = tipoPlataforma;
        this.valorGasto = valorGasto;
        this.status = status;
        this.nota = nota;
        this.caminhoIcone = caminhoIcone;
    }

    // getters e setters normais

    public String getNome() { return nome; }
    public String getPlataforma() { return plataforma; }
    public String getTipoPlataforma() { return tipoPlataforma; }
    public double getValorGasto() { return valorGasto; }
    public String getStatus() { return status; }
    public int getNota() { return nota; }
    public String getCaminhoIcone() { return caminhoIcone; }

    public void setNome(String nome) { this.nome = nome; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }
    public void setTipoPlataforma(String tipoPlataforma) { this.tipoPlataforma = tipoPlataforma; }
    public void setValorGasto(double valorGasto) { this.valorGasto = valorGasto; }
    public void setStatus(String status) { this.status = status; }
    public void setNota(int nota) { this.nota = nota; }
    public void setCaminhoIcone(String caminhoIcone) { this.caminhoIcone = caminhoIcone; }
}
