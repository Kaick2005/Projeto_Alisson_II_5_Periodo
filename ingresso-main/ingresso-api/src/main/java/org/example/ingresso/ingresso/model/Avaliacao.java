package org.example.ingresso.ingresso.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "avaliacao", uniqueConstraints = @UniqueConstraint(
    name = "uq_avaliacao_usuario_receita", columnNames = {"usuario_id", "receita_id"}
))
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receita_id", nullable = false)
    private Receita receita;

    @Column(nullable = false)
    private int nota;

    protected Avaliacao() {
    }

    public Avaliacao(Usuario usuario, Receita receita, int nota) {
        this.usuario = usuario;
        this.receita = receita;
        this.nota = nota;
    }
}
