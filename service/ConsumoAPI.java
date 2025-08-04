package br.com.eric.TabelaFipe.service;

import br.com.eric.TabelaFipe.model.*;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
public class ConsumoAPI {

    private final WebClient webClient;

    public ConsumoAPI(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://parallelum.com.br/fipe/api/v1").build();
    }

    public Flux<Marca> obterMarcas(String tipoVeiculo) {
        return webClient
                .get()
                .uri("/{tipo}/marcas", tipoVeiculo)
                .retrieve()
                .bodyToFlux(Marca.class);
    }

    public Flux<Modelo> obterModelos(String tipoVeiculo, String codigoMarca) {
        return webClient
                .get()
                .uri("/{tipo}/marcas/{codigoMarca}/modelos", tipoVeiculo, codigoMarca)
                .retrieve()
                .bodyToMono(ModelosResponse.class)
                .flatMapMany(response -> Flux.fromIterable(response.getModelos()));
    }

    public Flux<Ano> obterAnos(String tipoVeiculo, String codigoMarca, String codigoModelo) {
        return webClient
                .get()
                .uri("/{tipo}/marcas/{codigoMarca}/modelos/{codigoModelo}/anos", tipoVeiculo, codigoMarca, codigoModelo)
                .retrieve()
                .bodyToFlux(Ano.class);
    }

    public Mono<Veiculo> obterVeiculo(String tipoVeiculo, String codigoMarca, String codigoModelo, String codigoAno) {
        return webClient
                .get()
                .uri("/{tipo}/marcas/{codigoMarca}/modelos/{codigoModelo}/anos/{codigoAno}",
                        tipoVeiculo, codigoMarca, codigoModelo, codigoAno)
                .retrieve()
                .bodyToMono(Veiculo.class);
    }
}
