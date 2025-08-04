package br.com.eric.TabelaFipe.principal;

import br.com.eric.TabelaFipe.model.Ano;
import br.com.eric.TabelaFipe.model.Modelo;
import br.com.eric.TabelaFipe.model.Veiculo;
import br.com.eric.TabelaFipe.service.ConsumoAPI;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Scanner;

@Component
public class Principal {
    private Scanner read = new Scanner(System.in);

    private final ConsumoAPI consumoAPI;

    public Principal(ConsumoAPI consumoAPI) {
        this.consumoAPI = consumoAPI;
    }

    public void executar() {
        //===========================EXIBE MARCAS====================================//
        var menu = """
                ===== OPCÕES =====
                Carro(1)
                Moto(2)
                Caminhão(3)
                
                Informe uma das opcões para consultar:
                """;


        System.out.print(menu);
        String tipoVeiculo;

        while(true) {
            var opcaoVeiculo = read.nextLine();

            switch (opcaoVeiculo) {
                case "1": tipoVeiculo = "carros"; break;
                case "2": tipoVeiculo = "motos"; break;
                case "3": tipoVeiculo = "caminhoes"; break;
                default:
                    System.out.println("Opcao inválida");
                    continue;
            }
            break;
        }
        var listaMarcas = consumoAPI.obterMarcas(tipoVeiculo).collectList().block();

        listaMarcas.forEach(marca -> System.out.println(marca.getCodigo() + "-" + marca.getNome()));


        //===========================EXIBE MODELOS DAS MARCAS====================================//
        String codigoMarca;

        while (true) {
            System.out.println("Informe o código da marca: ");
            var codigoMarcaInput = read.nextLine();

            boolean codigoExiste = listaMarcas.stream()
                    .anyMatch(marca -> marca.getCodigo().equals(codigoMarcaInput));

            if (codigoExiste) {
                codigoMarca = codigoMarcaInput;
                break;
            } else {
                System.out.println("Código inválido, tente novamente");
            }
        }

        List<Modelo> listaModelos = consumoAPI.obterModelos(tipoVeiculo, codigoMarca)
                .collectList()
                .block();

        listaModelos.forEach(modelo -> System.out.println(modelo.getCodigo() + " - " + modelo.getNome()));


        //=======================EXIBE MODELOS FILTRADOS========================================//
        System.out.println("Trecho do veiculo a ser buscado: ");
        var nomeVeiculo = read.nextLine();

        List<Modelo> modelosFiltrados = listaModelos.stream()
                .filter(m -> m.getNome().toLowerCase().contains(nomeVeiculo.toLowerCase()))
                .toList();

        if (modelosFiltrados.isEmpty()) {
            System.out.println("Nenhum modelo encontrado com esse nome.");
            return;
        }

        modelosFiltrados.forEach(modelo -> System.out.println(modelo.getCodigo() + " - " + modelo.getNome()));


        //===========================EXIBE DETALHES DO VEICULO ESCOLHIDO(POR ANO)===============================//
        String codigoModelo;

        while (true) {
            System.out.println("Informe o código do modelo: ");
            var codigoModeloInput = read.nextLine();

            boolean codigoExiste = listaModelos.stream()
                    .anyMatch(modelo -> modelo.getCodigo().equals(codigoModeloInput));

            if (codigoExiste) {
                codigoModelo = codigoModeloInput;
                break;
            } else {
                System.out.println("Código inválido, tente novamente");
            }
        }

        List<Ano> listaAnos = consumoAPI.obterAnos(tipoVeiculo, codigoMarca, codigoModelo)
                .collectList()
                .block();

        List<Veiculo> listaVeiculos = listaAnos.stream()
                .map(ano -> consumoAPI.obterVeiculo(tipoVeiculo, codigoMarca, codigoModelo, ano.getCodigo()))
                .map(Mono::block)
                .toList();

        listaVeiculos.forEach(System.out::println);

    }

}
