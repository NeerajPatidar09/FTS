package com.lost.fts.customer.api;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.lost.fts.customer.api.request.CustomerCreateRequest;
import com.lost.fts.customer.api.response.CustomerResponse;
import com.lost.fts.customer.application.CustomerService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/customers")
@Validated
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PreAuthorize("hasAuthority('CUSTOMER_CREATE')")
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerCreateRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
    @GetMapping("/{customerRef}")
    public ResponseEntity<CustomerResponse> getCustomerByRef(@PathVariable String customerRef) {
        return ResponseEntity.ok(customerService.getCustomerByRef(customerRef));
    }

    @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> getAllCustomers(@RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "ASC") String direction) {
            Sort sort = direction.equalsIgnoreCase("ASC")
            ? Sort.by(sortBy).ascending()
            : Sort.by(sortBy).descending();

    Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(customerService.getAllCustomers(pageable));
    }


    @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
    @GetMapping("/lookup-by-mobile")
    public ResponseEntity<CustomerResponse> getAllCustomers(@RequestParam String mobileNumber) {
        return ResponseEntity.ok(customerService.getCustomerByMobileNumber(mobileNumber));
    }

    // @PreAuthorize("hasAuthority('CUSTOMER_SENSITIVE_VIEW')")
    // @GetMapping("/{customerRef}/sensitive")
    // public ResponseEntity<CustomerSensitiveResponse> getSensitiveData(@PathVariable String customerRef) {
    //     return ResponseEntity.ok(customerService.getSensitiveCustomerData(customerRef));
    // }
}
