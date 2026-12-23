package com.ccsw.tutorial.game;

import com.ccsw.tutorial.author.AuthorService;
import com.ccsw.tutorial.category.CategoryService;
import com.ccsw.tutorial.common.criteria.SearchCriteria;
import com.ccsw.tutorial.game.model.Game;
import com.ccsw.tutorial.game.model.GameDto;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * @author ccsw
 *
 */
@Service
@Transactional
public class GameServiceImpl implements GameService {

    @Autowired
    GameRepository gameRepository;

    @Autowired
    AuthorService authorService;

    @Autowired
    CategoryService categoryService;

    @Override
    public Game get(Long id) {
        // Saca el juego por id, si no existe devuelve null
        return this.gameRepository.findById(id).orElse(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Game> find(String title, Long idCategory) {

        // Prepara el filtro por título, si title es null se ignora, si trae texto busca con LIKE
        GameSpecification titleSpec = new GameSpecification(new SearchCriteria("title", ":", title));
        // Prepara el filtro por id de categoría, si idCategory es null se ignora, si trae id busca por igualdad
        GameSpecification categorySpec = new GameSpecification(new SearchCriteria("category.id", ":", idCategory));

        // Junta los dos filtros con un AND, si ambos son null devuelve todos los juegos
        Specification<Game> spec = titleSpec.and(categorySpec);

        // Lanza la consulta a la base de datos con los filtros aplicados
        return this.gameRepository.findAll(spec);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Long id, GameDto dto) {

        Game game;

        // Si no hay id es juego nuevo, si hay id lo saca de la base de datos para modificarlo
        if (id == null) {
            game = new Game();
        } else {
            game = this.gameRepository.findById(id).orElse(null);
        }

        // Copia las propiedades básicas ignorando id, author y category
        BeanUtils.copyProperties(dto, game, "id", "author", "category");

        // Busca y asigna las entidades Author y Category reales desde sus servicios
        game.setAuthor(authorService.get(dto.getAuthor().getId()));
        game.setCategory(categoryService.get(dto.getCategory().getId()));

        // Guarda el juego en la base de datos
        this.gameRepository.save(game);
    }

}
