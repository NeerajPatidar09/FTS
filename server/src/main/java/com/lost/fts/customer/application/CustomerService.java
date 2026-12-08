package com.lost.fts.customer.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.lost.fts.customer.api.request.CustomerCreateRequest;
import com.lost.fts.customer.api.response.CustomerResponse;

public interface CustomerService {
    CustomerResponse createCustomer(CustomerCreateRequest request);
    CustomerResponse getCustomerByRef(String customerRef);
    Page<CustomerResponse> getAllCustomers(Pageable pageable);
    CustomerResponse getCustomerByMobileNumber(String mobileNumber);
}
