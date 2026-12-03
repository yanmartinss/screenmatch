package br.com.swgdigital.screenmatch.application;

import br.com.swgdigital.screenmatch.model.*;
import br.com.swgdigital.screenmatch.repository.SerieRepository;
import br.com.swgdigital.screenmatch.service.ConsumoApi;
import br.com.swgdigital.screenmatch.service.ConverteDados;

import java.util.*;
import java.util.stream.Collectors;

public class Program {

    private Scanner sc = new Scanner(System.in);
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    private final String ENDERECO = "http://www.omdbapi.com/?t=";
    private final String API_KEY = "&apikey=" + System.getenv("API_KEY_OMDB");
    private List<DadosSerie>  dadosSerie = new ArrayList<>();

    private SerieRepository serieRepository;

    private List<Serie> series =  new ArrayList<>();

    public Program(SerieRepository serieRepository) {
        this.serieRepository = serieRepository;
    }

    public void showMenu() {

        var opcao = -1;
        while (opcao != 0) {
            var menu = """
                1 - Buscar séries
                2 - Buscar episódios
                3 - Listar séries buscadas
                4 - Buscar série por título
                5 - Buscar séries por ator
                6 - Top 5 Séries
                7 - Buscar séries pela categoria
                8 - Buscar séries por avaliação e temporadas
                
                0 - Sair                                 
                """;

            IO.println(menu);
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {
                case 1:
                    buscarSerieWeb();
                    break;
                case 2:
                    buscarEpisodioPorSerie();
                    break;
                case 3:
                    listarSeriesBuscadas();
                    break;
                case 4:
                    buscarSeriePorTitulo();
                    break;
                case 5:
                    buscarSeriesPorAtor();
                    break;
                case 6:
                    buscarTop5Series();
                    break;
                case 7:
                    buscarSeriesPorCategoria();
                    break;
                case 8:
                    buscarSeriesPorFiltros();
                    break;
                case 0:
                    IO.println("Saindo...");
                    break;
                default:
                    IO.println("Opção inválida");
            }
        }

    }

    private void buscarSerieWeb() {
        DadosSerie dados = getDadosSerie();
        Serie serie = new Serie(dados);
        //dadosSerie.add(dados);
        serieRepository.save(serie);
        IO.println(dados);
    }

    private DadosSerie getDadosSerie() {
        IO.println("Digite o nome da série para busca");
        var nomeSerie = sc.nextLine();
        var json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + API_KEY);
        DadosSerie dados = conversor.obterDados(json, DadosSerie.class);
        return dados;
    }

    private void buscarEpisodioPorSerie() {
        listarSeriesBuscadas();
        IO.println("Escolha uma série pelo nome:");
        String nomeSerie = sc.nextLine();

        Optional<Serie> serie = series.stream()
                .filter(s -> s.getTitle().toLowerCase().contains(nomeSerie.toLowerCase()))
                .findFirst();

        if (serie.isPresent()) {

            var serieEncontrada = serie.get();

            List<DadosTemporada> temporadas = new ArrayList<>();

            for (int i = 1; i <= serieEncontrada.getTotalSeasons(); i++) {
                var json = consumo.obterDados(ENDERECO + serieEncontrada.getTitle().replace(" ", "+") + "&season=" + i + API_KEY);
                DadosTemporada dadosTemporada = conversor.obterDados(json, DadosTemporada.class);
                temporadas.add(dadosTemporada);
            }
            temporadas.forEach(IO::println);

            List<Episodio> episodios = temporadas.stream()
                    .flatMap(d -> d.episodes().stream()
                            .map(e -> new Episodio(d.season(), e)))
                    .toList();

            serieEncontrada.setEpisodios(episodios);

            serieRepository.save(serieEncontrada);

        } else {
            IO.println("Série não encontrada!");
        }
    }

    private void listarSeriesBuscadas() {
        series = serieRepository.findAll();
        series.stream()
                .sorted(Comparator.comparing(Serie::getGenre))
                .forEach(IO::println);
    }

    private void buscarSeriePorTitulo() {
        IO.println("Escolha uma série pelo nome:");
        String nomeSerie = sc.nextLine();
        Optional<Serie> serieBuscada = serieRepository.findByTitleContainingIgnoreCase(nomeSerie);

        if (serieBuscada.isPresent()) {
            IO.println("Dados da série: " + serieBuscada.get());
        } else {
            IO.println("Série não encontrada!");
        }
    }

    private void buscarSeriesPorAtor() {
        IO.println("Escolha um ator pra buscar as séries:");
        String nomeAutor = sc.nextLine();

        IO.println("Avaliação mínima: ");
        Double minRate =  sc.nextDouble();

        List<Serie> seriesEncontradas = serieRepository.findByActorsContainingIgnoreCaseAndRateGreaterThanEqual(nomeAutor, minRate);

        IO.println("Séries em que " + nomeAutor + " trabalhou:");
        seriesEncontradas.forEach(s -> IO.println(s.getTitle() + " avaliação: " + s.getRate()));
    }

    private void buscarTop5Series() {
        List<Serie> seriesTop = serieRepository.findTop5ByOrderByRateDesc();

        seriesTop.forEach(s -> IO.println(s.getTitle() + " avaliação: " + s.getRate()));
     }

     private void buscarSeriesPorCategoria() {
        IO.println("Escolha uma categoria:");
        String nomeCategoria = sc.nextLine();
        Category categoria = Category.fromPortugues(nomeCategoria);
        List<Serie> seriesPorCategoria = serieRepository.findByGenre(categoria);

        IO.println("Séries da categoria " + nomeCategoria + ":");
        seriesPorCategoria.forEach(IO::println);
     }

    private void buscarSeriesPorFiltros() {

        IO.println("Avaliação mínima:");
        Double minRate = sc.nextDouble();

        IO.println("Número máximo de temporadas:");
        Integer maxTemporadas = sc.nextInt();
        sc.nextLine(); // consome a quebra de linha que sobra do nextInt

        List<Serie> seriesFiltradas = serieRepository.seriesPorTemporadaEAvaliacao(minRate, maxTemporadas);

        seriesFiltradas.forEach(s -> IO.println(s.getTitle()
                + " avaliação: " + s.getRate()
                + " temporadas: " + s.getTotalSeasons()));
    }

}
