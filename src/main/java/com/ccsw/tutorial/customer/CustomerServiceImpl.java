package com.ccsw.tutorial.customer;

import com.ccsw.tutorial.customer.model.Customer;
import com.ccsw.tutorial.customer.model.CustomerDto;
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
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    CustomerRepository customerRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public Customer get(Long id) {

        return this.customerRepository.findById(id).orElse(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Customer> findAll() {

        return (List<Customer>) this.customerRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Long id, CustomerDto dto) {
        // Comprueba que se ha introducido un nombre de cliente
        if (dto == null || dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }

        // Elimina espacios en blando delante y detrás del nombre.
        String name = dto.getName().trim();

        // Busca en la base de datos si ya existe un cliente con ese nombre ignorando mayúsculas y minúsculas
        // .orElse(null) si encuentra un cliente devuelve objeto Customer, si no devuelve null
        Customer exists = customerRepository.findByNameIgnoreCase(name).orElse(null);

        Customer customer;

        // Si no hay id es cliente nuevo
        if (id == null) {

            // Si ya existe un cliente con ese nombre lanza error de validación
            if (exists != null) {
                throw new IllegalArgumentException("Ya existe un cliente con ese nombre");
            }

            customer = new Customer();

        // Si hay id es una modificación
        } else {

            // Si hay un cliente con ese nombre y no es el mismo que se está editando, lanza error de validación
            if (exists != null && !exists.getId().equals(id)) {
                throw new IllegalArgumentException("Ya existe un cliente con ese nombre");
            }

            // Saca el cliente de la base de datos
            customer = this.get(id);

            // Si no existe lanza RuntimeException
            // No obliga a añadir throws en save()
            // Hace rollback automáticamente con @Transactional
            // Evita entrar en el @ExceptionHandler y devuelve HTTP 500
            if (customer == null) {
                throw new RuntimeException("Not exists");
            }
        }

        // Asigna el nombre al cliente
        customer.setName(name);

        // Guarda el cliente en la base de datos
        this.customerRepository.save(customer);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) throws Exception {

        // Comprueba si el cliente existe en la base de datos, si no existe lanza error
        if(this.get(id) == null){
            throw new Exception("Not exists");
        }

        // Elimina el cliente de la base de datos por su id
        this.customerRepository.deleteById(id);
    }

}
