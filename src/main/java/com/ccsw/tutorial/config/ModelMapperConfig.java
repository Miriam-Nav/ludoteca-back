package com.ccsw.tutorial.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author ccsw
 *
 */

@Configuration
public class ModelMapperConfig {

    // Crea un ModelMapper al arrancar para poder inyectarlo con @Autowired en los controladores
    // y convertir entidades de BBDD a DTOs automáticamente
    @Bean
    public ModelMapper getModelMapper() {

        return new ModelMapper();
    }

}
