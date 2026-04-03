package com.example.Accuware.service;

import com.example.Accuware.dto.CustomerRequestDTO;
import com.example.Accuware.dto.CustomerResponseDTO;
import com.example.Accuware.entity.Customer;
import com.example.Accuware.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/CustomerService.java
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerResponseDTO addCustomer(CustomerRequestDTO dto) {
        Customer customer = new Customer();
        mapToEntity(dto, customer);
        return toResponse(customerRepository.save(customer));
    }

    public CustomerResponseDTO updateCustomer(Integer custId, CustomerRequestDTO dto) {
        Customer customer = customerRepository.findById(custId)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + custId));
        mapToEntity(dto, customer);
        return toResponse(customerRepository.save(customer));
    }

    public void deactivateCustomer(Integer custId) {
        if (!customerRepository.existsById(custId)) {
            throw new RuntimeException("Customer not found: " + custId);
        }
        customerRepository.deleteById(custId);
    }

    public CustomerResponseDTO getById(Integer custId) {
        return customerRepository.findById(custId)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + custId));
    }

    public List<CustomerResponseDTO> searchByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    public List<CustomerResponseDTO> getAll() {
        return customerRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    private void mapToEntity(CustomerRequestDTO dto, Customer customer) {
        customer.setName(dto.getName());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        customer.setAddress(dto.getAddress());
        customer.setGstin(dto.getGstin());
    }

    private CustomerResponseDTO toResponse(Customer c) {
        return new CustomerResponseDTO(
                c.getCustId(), c.getName(), c.getPhone(),
                c.getEmail(), c.getAddress(), c.getGstin()
        );
    }
}
