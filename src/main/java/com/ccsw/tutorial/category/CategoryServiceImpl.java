package com.ccsw.tutorial.category;

import com.ccsw.tutorial.category.model.Category;
import com.ccsw.tutorial.category.model.CategoryDto;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ccsw
 *
 */
@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    CategoryRepository categoryRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public Category get(Long id) {

        return this.categoryRepository.findById(id).orElse(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Category> findAll() {

        return (List<Category>) this.categoryRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Long id, CategoryDto dto) {

        Category category;

        // Si no hay id es categoría nueva
        if (id == null) {
            category = new Category();
        } else {
            // Si hay id la saca de la base de datos para modificarla
            category = this.get(id);
        }

        // Asigna el nombre a la categoría
        category.setName(dto.getName());

        // Guarda en la base de datos
        this.categoryRepository.save(category);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) throws Exception {

        // Comprueba si la categoría existe en la base de datos, si no existe lanza error
        if(this.get(id) == null){
            throw new Exception("Not exists");
        }

        // Elimina la categoría de la base de datos por su id
        this.categoryRepository.deleteById(id);
    }

}
