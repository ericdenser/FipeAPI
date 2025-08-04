package br.com.eric.TabelaFipe.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Veiculo {
    @JsonProperty("Valor")
    private String valor;
    @JsonProperty("Marca")
    private String marca;
    @JsonProperty("Modelo")
    private String modelo;
    @JsonProperty("AnoModelo")
    private Integer ano;
    @JsonProperty("Combustivel")
    private String tipoCombustivel;

    @Override
    public String toString() {
        return String.format("%s %s %d - %s - %s", marca, modelo, ano, tipoCombustivel, valor);
    }
}
