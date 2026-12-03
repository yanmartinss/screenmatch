package br.com.swgdigital.screenmatch.repository;

import br.com.swgdigital.screenmatch.model.Category;
import br.com.swgdigital.screenmatch.model.Serie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SerieRepository extends JpaRepository<Serie, Long> {
    Optional<Serie> findByTitleContainingIgnoreCase(String nomeSerie);

    List<Serie> findByActorsContainingIgnoreCaseAndRateGreaterThanEqual(String nomeAutor, Double rate);

    List<Serie> findTop5ByOrderByRateDesc();

    List<Serie> findByGenre(Category category);

    List<Serie> findByRateGreaterThanEqualAndTotalSeasonsLessThanEqual(
            Double rate, Integer totalSeasons);

    @Query("select s from Serie s WHERE s.totalSeasons <= :totalSeasons AND s.rate >= :rate")
    List<Serie> seriesPorTemporadaEAvaliacao(Double rate, Integer totalSeasons);
 }
