package com.ccsw.tutorial.customer;

import com.ccsw.tutorial.customer.CustomerRepository;
import com.ccsw.tutorial.customer.CustomerServiceImpl;
import com.ccsw.tutorial.customer.model.Customer;
import com.ccsw.tutorial.customer.model.CustomerDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    public static final Long NOT_EXISTS_CUSTOMER_ID = 0L;

    @Test
    public void getExistsCustomerIdShouldReturnCustomer() {

        Customer customer = mock(Customer.class);
        when(customer.getId()).thenReturn(EXISTS_CUSTOMER_ID);
        when(customerRepository.findById(EXISTS_CUSTOMER_ID)).thenReturn(Optional.of(customer));

        Customer customerResponse = customerService.get(EXISTS_CUSTOMER_ID);

        assertNotNull(customerResponse);
        assertEquals(EXISTS_CUSTOMER_ID, customer.getId());
    }

    @Test
    public void getNotExistsCustomerIdShouldReturnNull() {

        when(customerRepository.findById(NOT_EXISTS_CUSTOMER_ID)).thenReturn(Optional.empty());

        Customer customer = customerService.get(NOT_EXISTS_CUSTOMER_ID);

        assertNull(customer);
    }


    @Test
    public void findAllShouldReturnAllCustomers() {

        List<Customer> list = new ArrayList<>();
        list.add(mock(Customer.class));

        when(customerRepository.findAll()).thenReturn(list);

        List<Customer> customers = customerService.findAll();

        assertNotNull(customers);
        assertEquals(1, customers.size());
    }

    public static final String CUSTOMER_NAME = "CLI1";

    @Test
    public void saveNotExistsCustomerIdShouldInsert() {

        CustomerDto customerDto = new CustomerDto();
        customerDto.setName(CUSTOMER_NAME);

        ArgumentCaptor<Customer> customer = ArgumentCaptor.forClass(Customer.class);

        customerService.save(null, customerDto);

        verify(customerRepository).save(customer.capture());

        assertEquals(CUSTOMER_NAME, customer.getValue().getName());
    }

    public static final Long EXISTS_CUSTOMER_ID = 1L;

    @Test
    public void saveExistsCustomerIdShouldUpdate() {

        CustomerDto customerDto = new CustomerDto();
        customerDto.setName(CUSTOMER_NAME);

        Customer customer = mock(Customer.class);
        when(customerRepository.findById(EXISTS_CUSTOMER_ID)).thenReturn(Optional.of(customer));

        customerService.save(EXISTS_CUSTOMER_ID, customerDto);

        verify(customerRepository).save(customer);
    }

    @Test
    public void deleteExistsCustomerIdShouldDelete() throws Exception {

        Customer customer = mock(Customer.class);
        when(customerRepository.findById(EXISTS_CUSTOMER_ID)).thenReturn(Optional.of(customer));

        customerService.delete(EXISTS_CUSTOMER_ID);

        verify(customerRepository).deleteById(EXISTS_CUSTOMER_ID);
    }

    @Test
    public void deleteNotExistsCustomerIdShouldThrowException() {

        when(customerRepository.findById(NOT_EXISTS_CUSTOMER_ID)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> {
            customerService.delete(NOT_EXISTS_CUSTOMER_ID);
        });
    }

    @Test
    public void saveWithDuplicatedNameShouldThrowException() {

        CustomerDto dto = new CustomerDto();
        dto.setName(CUSTOMER_NAME);

        Customer existingCustomer = new Customer();
        existingCustomer.setId(EXISTS_CUSTOMER_ID);
        existingCustomer.setName(CUSTOMER_NAME);

        when(customerRepository.findByNameIgnoreCase(CUSTOMER_NAME)).thenReturn(Optional.of(existingCustomer));

        assertThrows(IllegalArgumentException.class, () -> {
            customerService.save(null, dto);
        });

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    public void modifyWithDuplicatedNameShouldThrowException() {

        CustomerDto dto = new CustomerDto();
        dto.setName(CUSTOMER_NAME);

        Customer existingCustomer = new Customer();
        existingCustomer.setId(2L);
        existingCustomer.setName(CUSTOMER_NAME);

        when(customerRepository.findByNameIgnoreCase(CUSTOMER_NAME)).thenReturn(Optional.of(existingCustomer));

        assertThrows(IllegalArgumentException.class, () -> {
            customerService.save(EXISTS_CUSTOMER_ID, dto);
        });

        verify(customerRepository, never()).save(any(Customer.class));
    }


}