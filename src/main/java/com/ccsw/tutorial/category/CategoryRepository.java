package com.ccsw.tutorial.category;

import com.ccsw.tutorial.category.model.Category;
import org.springframework.data.repository.CrudRepository;

/**
 * @author ccsw
 *
 */
// Hereda de CrudRepository que da los métodos básicos findAll, findById, save, deleteById
public interface CategoryRepository extends CrudRepository<Category, Long> {

}
