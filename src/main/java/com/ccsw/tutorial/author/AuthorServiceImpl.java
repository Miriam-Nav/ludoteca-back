package com.ccsw.tutorial.author;

import com.ccsw.tutorial.author.model.Author;
import com.ccsw.tutorial.author.model.AuthorDto;
import com.ccsw.tutorial.author.model.AuthorSearchDto;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ccsw
 *
 */
@Service
@Transactional
public class AuthorServiceImpl implements AuthorService {

    @Autowired
    AuthorRepository authorRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Author> findAll() {

        return (List<Author>) this.authorRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Author get(Long id) {

        return this.authorRepository.findById(id).orElse(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<Author> findPage(AuthorSearchDto dto) {
        // Saca el PageableRequest del DTO y lo convierte al Pageable de Spring
        // Pide esa página a la BBDD
        return this.authorRepository.findAll(dto.getPageable().getPageable());

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Long id, AuthorDto data) {

        Author author;

        // Si no hay id es autor nuevo
        if (id == null) {
            author = new Author();
        } else {
            // Si hay id lo saca de la base de datos para modificarlo
            author = this.get(id);
        }

        // Copia los datos del dto al autor ignorando el id
        BeanUtils.copyProperties(data, author, "id");

        // Guarda el autor en la base de datos
        this.authorRepository.save(author);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) throws Exception {

        // Comprueba si el autor existe en la base de datos, si no existe lanza error
        if(this.get(id) == null){
            throw new Exception("Not exists");
        }

        // Elimina el autor de la base de datos por su id
        this.authorRepository.deleteById(id);
    }

}
