package com.oms.service;

import com.oms.model.Customer;
import com.oms.dto.CustomerRequest;
import com.oms.dto.CustomerResponse;
import com.oms.repository.CustomerRepository;
import com.oms.repository.OrderRepository;
import com.oms.exception.DomainException;
import com.oms.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new DomainException("Email already registered");
        }
        Customer c = new Customer(request.name(), request.email(), request.address());
        customerRepository.save(c);
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
        return toResponse(c);
    }

    @Transactional
    public CustomerResponse update(long id, CustomerRequest request) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DomainException("Email taken");
        }
        c.setName(request.name());
        c.setEmail(request.email());
        c.setAddress(request.address());
        return toResponse(c);
    }

    @Transactional
    public void delete(long id) {
        if (!customerRepository.existsById(id)) {
            throw new NotFoundException("Customer not found: " + id);
        }
        if (orderRepository.countAllOrdersForCustomer(id) > 0) {
            throw new DomainException("Cannot delete customer with existing orders");
        }
        customerRepository.deleteById(id);
    }

    private static CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getEmail(), c.getAddress());
    }
}
