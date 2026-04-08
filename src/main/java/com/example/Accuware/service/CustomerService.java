package com.example.Accuware.service;

import com.example.Accuware.dto.CustomerRequestDTO;
import com.example.Accuware.dto.CustomerResponseDTO;
import com.example.Accuware.entity.Customer;
import com.example.Accuware.entity.Firm;
import com.example.Accuware.entity.FirmCustomer;
import com.example.Accuware.entity.FirmCustomerId;
import com.example.Accuware.entity.Staff;
import com.example.Accuware.exception.ResourceNotFoundException;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.repository.CustomerRepository;
import com.example.Accuware.repository.FirmCustomerRepository;
import com.example.Accuware.repository.FirmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/CustomerService.java
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final FirmCustomerRepository firmCustomerRepository;
    private final FirmRepository firmRepository;
    private final StaffService staffService;

    // links an existing or newly created customer to a firm
    public CustomerResponseDTO addCustomerToFirm(
            CustomerRequestDTO dto, Integer firmId) {
        Staff staff = staffService.verifyAndGetCurrentStaff(firmId);
        Firm firm = firmRepository.findById(firmId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Firm not found: " + firmId));

        // create or find customer globally
        Customer customer = new Customer();
        mapToEntity(dto, customer);
        customer = customerRepository.save(customer);

        // link to firm
        FirmCustomerId fcId = new FirmCustomerId();
        fcId.setFirmId(firmId);
        fcId.setCustId(customer.getCustId());

        FirmCustomer fc = new FirmCustomer();
        fc.setId(fcId);
        fc.setFirm(firm);
        fc.setCustomer(customer);
        fc.setAddedBy(staff);
        fc.setActive(true);
        firmCustomerRepository.save(fc);

        return toResponse(customer);
    }

    public CustomerResponseDTO getById(Integer custId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        firmCustomerRepository.findByFirmIdAndCustId(firmId, custId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Customer does not belong to your firm"));
        return customerRepository.findById(custId)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Customer not found: " + custId));
    }

    public List<CustomerResponseDTO> getByFirm(Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmCustomerRepository.findActiveByFirmId(firmId)
            .stream()
            .map(fc -> toResponse(fc.getCustomer()))
            .toList();
    }

    public CustomerResponseDTO updateCustomer(
            Integer custId, CustomerRequestDTO dto, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        firmCustomerRepository.findByFirmIdAndCustId(firmId, custId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Customer does not belong to your firm"));
        Customer customer = customerRepository.findById(custId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Customer not found: " + custId));
        mapToEntity(dto, customer);
        return toResponse(customerRepository.save(customer));
    }

    public void deactivateCustomer(Integer custId, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        FirmCustomer fc = firmCustomerRepository
            .findByFirmIdAndCustId(firmId, custId)
            .orElseThrow(() -> new UnauthorizedAccessException(
                "Customer does not belong to your firm"));
        fc.setActive(false);
        firmCustomerRepository.save(fc);
    }

    public List<CustomerResponseDTO> searchByName(String name, Integer firmId) {
        staffService.verifyAndGetCurrentStaff(firmId);
        return firmCustomerRepository.findActiveByFirmId(firmId)
            .stream()
            .map(fc -> fc.getCustomer())
            .filter(c -> c.getName().toLowerCase()
                .contains(name.toLowerCase()))
            .map(this::toResponse)
            .toList();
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
