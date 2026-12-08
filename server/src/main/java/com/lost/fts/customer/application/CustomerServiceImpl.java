package com.lost.fts.customer.application;

import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.lost.fts.customer.api.request.CustomerCreateRequest;
import com.lost.fts.customer.api.response.CustomerResponse;
import com.lost.fts.customer.infrastructure.persistence.CustomerEntity;
import com.lost.fts.customer.infrastructure.persistence.CustomerRepository;
import com.lost.fts.security.encryption.DataMaskingService;
import com.lost.fts.security.encryption.FieldEncryptionService;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final DataMaskingService maskingService;
    private final FieldEncryptionService encryptionService;

    public CustomerServiceImpl(CustomerRepository customerRepository, DataMaskingService maskingService,
            FieldEncryptionService encryptionService) {
        this.customerRepository = customerRepository;
        this.maskingService = maskingService;
        this.encryptionService = encryptionService;
    }

    @Override
    @Transactional
    public CustomerResponse createCustomer(CustomerCreateRequest request) {

        String customerRef = request.customerRef().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (customerRepository.existsByCustomerRef(customerRef)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Customer reference already exists: " + customerRef);
        }

        String firstName = request.firstName().trim();
        String lastName = request.lastName().trim();
        String mobileNumber = request.mobileNumber().trim();
        String fullName = firstName + " " + lastName;

        if (fullName.length() > 40) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name must not exceed 40 characters");
        }

        CustomerEntity customer = new CustomerEntity();
        customer.setCustomerRef(customerRef);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setFullName(fullName);
        customer.setEmail(email);
        customer.setMobileNumber(mobileNumber);

        CustomerEntity savedCustomer = customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Override
    public CustomerResponse getCustomerByRef(String customerRef) {

        CustomerEntity customer = customerRepository
                .findByCustomerRef(customerRef.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found: " + customerRef));

        return toResponse(customer);
    }

    @Override
    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::toResponse);
    }

    private CustomerResponse toResponse(CustomerEntity customer) {
        return new CustomerResponse(
                customer.getId(), customer.getCustomerRef(), customer.getFirstName(), customer.getLastName(),
                customer.getFullName(), customer.getMobileNumber(),
                // maskingService.maskPan(encryptionService.decrypt(customer.getPanEncrypted())),
                // maskingService.maskPhone(encryptionService.decrypt(customer.getPhoneEncrypted())),
                maskingService.maskEmail(customer.getEmail()), customer.getStatus(), customer.getCreatedAt(),
                customer.getUpdatedAt());
    }

    @Override
    public CustomerResponse getCustomerByMobileNumber(String mobileNumber) {
        CustomerEntity customer = customerRepository.findByMobileNumber(mobileNumber.trim()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + mobileNumber));
        return toResponse(customer);
    }
}
