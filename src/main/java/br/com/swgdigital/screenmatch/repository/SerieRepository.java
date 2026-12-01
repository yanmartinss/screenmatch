package br.com.swgdigital.screenmatch.repository;

import br.com.swgdigital.screenmatch.model.Serie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SerieRepository extends JpaRepository<Serie, Long> {
    Optional<Serie> findByTitleContainingIgnoreCase(String nomeSerie);

    List<Serie> findByActorsContainingIgnoreCaseAndRateGreaterThanEqual(String nomeAutor, Double rate);
}
