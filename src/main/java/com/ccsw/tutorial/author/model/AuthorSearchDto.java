package com.ccsw.tutorial.author.model;

import com.ccsw.tutorial.common.pagination.PageableRequest;

/**
 * @author ccsw
 *
 */

// Es una clase aparte de AuthorDto porque aquí van los datos de búsqueda/paginación (y posibles filtros), no los datos de un autor
public class AuthorSearchDto {

    // Datos de paginación (número de página, tamaño y orden) que envía el frontend
    private PageableRequest pageable;

    public PageableRequest getPageable() {
        return pageable;
    }

    public void setPageable(PageableRequest pageable) {
        this.pageable = pageable;
    }
}
