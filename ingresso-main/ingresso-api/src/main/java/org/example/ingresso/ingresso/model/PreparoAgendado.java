package org.example.ingresso.ingresso.model;

import org.example.ingresso.ingresso.model.enums.PreparoStatus;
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
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "preparo_agendado")
public class PreparoAgendado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receita_id", nullable = false)
    private Receita receita;

    @Column(name = "inicio", nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private int porcoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PreparoStatus status;

    protected PreparoAgendado() {
    }

    public PreparoAgendado(Usuario usuario, Receita receita, Instant inicio, int porcoes) {
        this.usuario = usuario;
        this.receita = receita;
        this.inicio = inicio;
        this.porcoes = porcoes;
        this.status = PreparoStatus.AGENDADO;
    }

    public void iniciar() {
        exigirStatus(PreparoStatus.AGENDADO);
        status = PreparoStatus.EM_PREPARO;
    }

    public void concluir() {
        exigirStatus(PreparoStatus.EM_PREPARO);
        status = PreparoStatus.CONCLUIDO;
    }

    public void cancelar() {
        exigirStatus(PreparoStatus.AGENDADO);
        status = PreparoStatus.CANCELADO;
    }

    private void exigirStatus(PreparoStatus esperado) {
        if (status != esperado) {
            throw new IllegalArgumentException("Transicao invalida para o status " + status);
        }
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Receita getReceita() {
        return receita;
    }

    public Instant getInicio() {
        return inicio;
    }

    public int getPorcoes() {
        return porcoes;
    }

    public PreparoStatus getStatus() {
        return status;
    }
}
