// BarrelInfo.java
package com.example.googol.backend; // Coloque o pacote apropriado aqui

import java.io.Serializable;

public class BarrelInfo implements Serializable {
    private String nome;
    private String valor;

    public BarrelInfo(String nome, String valor) {
        this.nome = nome;
        this.valor = valor;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getValor() {
        return valor;
    }

    
}
