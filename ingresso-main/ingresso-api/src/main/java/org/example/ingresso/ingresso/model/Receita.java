package org.example.ingresso.ingresso.model;

import org.example.ingresso.ingresso.model.enums.ReceitaStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.text.Normalizer;
import java.util.Locale;

@Entity
@Table(name = "receita")
public class Receita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaReceita categoria;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(name = "nome_normalizado", nullable = false, length = 120)
    private String nomeNormalizado;

    @Column(length = 3000)
    private String descricao;

    @Column(name = "porcoes", nullable = false)
    private int porcoes;

    @Column(name = "modo_preparo", length = 10000)
    private String modoPreparo;

    @Column(name = "tempo_preparo_minutos", nullable = false)
    private int tempoPreparoMinutos;

    @Column(nullable = false, length = 30)
    private String dificuldade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReceitaStatus status;

    @OneToMany(mappedBy = "receita", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<IngredienteReceita> ingredientes = new ArrayList<>();

    protected Receita() {
    }

    public Receita(
        Usuario autor,
        CategoriaReceita categoria,
        String nome,
        String descricao,
        int porcoes,
        String modoPreparo,
        int tempoPreparoMinutos,
        String dificuldade
    ) {
        this.autor = autor;
        this.categoria = categoria;
        this.nome = nome;
        this.nomeNormalizado = normalizar(nome);
        this.descricao = descricao;
        this.porcoes = porcoes;
        this.modoPreparo = modoPreparo;
        this.tempoPreparoMinutos = tempoPreparoMinutos;
        this.dificuldade = dificuldade;
        this.status = ReceitaStatus.RASCUNHO;
    }

    public void atualizar(
        CategoriaReceita categoria,
        String nome,
        String descricao,
        int porcoes,
        String modoPreparo,
        int tempoPreparoMinutos,
        String dificuldade,
        List<IngredienteReceita> ingredientes
    ) {
        this.categoria = categoria;
        this.nome = nome;
        this.nomeNormalizado = normalizar(nome);
        this.descricao = descricao;
        this.porcoes = porcoes;
        this.modoPreparo = modoPreparo;
        this.tempoPreparoMinutos = tempoPreparoMinutos;
        this.dificuldade = dificuldade;
        this.ingredientes.clear();
        ingredientes.forEach(this::adicionarIngrediente);
    }

    public void adicionarIngrediente(IngredienteReceita ingrediente) {
        ingredientes.add(ingrediente);
        ingrediente.setReceita(this);
    }

    public void publicar() {
        if (modoPreparo == null || modoPreparo.isBlank() || ingredientes.isEmpty()) {
            throw new IllegalArgumentException("Para publicar, informe o modo de preparo e ao menos um ingrediente");
        }
        status = ReceitaStatus.PUBLICADA;
    }

    public void inativar() {
        status = ReceitaStatus.INATIVA;
    }

    public Long getId() {
        return id;
    }

    public Usuario getAutor() {
        return autor;
    }

    public CategoriaReceita getCategoria() {
        return categoria;
    }

    public String getNome() {
        return nome;
    }

    private static String normalizar(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public int getPorcoes() {
        return porcoes;
    }

    public String getModoPreparo() {
        return modoPreparo;
    }

    public int getTempoPreparoMinutos() {
        return tempoPreparoMinutos;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public ReceitaStatus getStatus() {
        return status;
    }

    public List<IngredienteReceita> getIngredientes() {
        return Collections.unmodifiableList(ingredientes);
    }
}
