package br.edu.pedagogia.consumidorphc.model;
import jakarta.persistence.*;

@Entity
public class UsoPedagogicoIA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public StatusVinculo getStatus() {
        return status;
    }

    public void setStatus(StatusVinculo status) {
        this.status = status;
    }

    @Enumerated(EnumType.STRING)
    private StatusVinculo status;

    // Dados da ferramenta (vindos da API)
    private Long ferramentaId;
    private String nomeFerramenta;

    // Conceito associado (ex: PLN, Visão Computacional)
    private String conceitoIA;

    @ManyToOne
    @JoinColumn(name = "fase_id")
    private FasePHC fase;

    @Column(length = 1500)
    private String explicacaoPedagogica;

    @Column(length = 1500)
    private String exemploAplicacao;

    // getters e setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFerramentaId() {
        return ferramentaId;
    }

    public void setFerramentaId(Long ferramentaId) {
        this.ferramentaId = ferramentaId;
    }

    public String getNomeFerramenta() {
        return nomeFerramenta;
    }

    public void setNomeFerramenta(String nomeFerramenta) {
        this.nomeFerramenta = nomeFerramenta;
    }

    public String getConceitoIA() {
        return conceitoIA;
    }

    public void setConceitoIA(String conceitoIA) {
        this.conceitoIA = conceitoIA;
    }

    public FasePHC getFase() {
        return fase;
    }

    public void setFase(FasePHC fase) {
        this.fase = fase;
    }

    public String getExplicacaoPedagogica() {
        return explicacaoPedagogica;
    }

    public void setExplicacaoPedagogica(String explicacaoPedagogica) {
        this.explicacaoPedagogica = explicacaoPedagogica;
    }

    public String getExemploAplicacao() {
        return exemploAplicacao;
    }

    public void setExemploAplicacao(String exemploAplicacao) {
        this.exemploAplicacao = exemploAplicacao;
    }
}
