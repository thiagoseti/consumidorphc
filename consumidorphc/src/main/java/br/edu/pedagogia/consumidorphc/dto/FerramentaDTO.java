package br.edu.pedagogia.consumidorphc.dto;

import java.util.List;

public class FerramentaDTO {
    private Long id;
    private String nome;

    private List<ConceitoDTO> conceitos;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<ConceitoDTO> getConceitos() {
        return conceitos;
    }

    public void setConceitos(List<ConceitoDTO> conceitos) {
        this.conceitos = conceitos;
    }
}