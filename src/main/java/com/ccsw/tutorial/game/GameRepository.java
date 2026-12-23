package com.ccsw.tutorial.game;

import com.ccsw.tutorial.game.model.Game;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * @author ccsw
 *
 */
public interface GameRepository extends CrudRepository<Game, Long>, JpaSpecificationExecutor<Game> {

    /**
     * Recupera el listado de {@link Game} filtrados, cargando {@code category} y {@code author}
     * en la misma consulta mediante {@link EntityGraph}.
     *
     * @param spec especificación con los filtros de búsqueda
     * @return {@link List} de {@link Game}
     */
    @Override
     // @EntityGraph hace que al buscar juegos también cargue category y author en la misma consulta 
     // Evita consultas extra por cada juego
    @EntityGraph(attributePaths = {"category", "author"})
    List<Game> findAll(Specification<Game> spec);
}
