package com.adopt.revenuemanagement.core.service.customeraddress;

import com.adopt.revenuemanagement.core.entity.customers.CustomerAddress;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.entity.customers.QCustomerAddress;
import com.adopt.revenuemanagement.core.repository.customer.CustomerAddressRepository;
import com.querydsl.core.types.dsl.BooleanExpression;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CustomerAddressService {
    @Autowired
    CustomerAddressRepository customerAddressRepository;

    public CustomerAddress findByAddressTypeAndCustomer(String addressType, Customers customer, String version) {
        return customerAddressRepository.findByAddressTypeAndCustomerAndVersion(addressType, customer, version);
    }

    public List<CustomerAddress> findAddressByCustomerId(Integer customerId) {
        return customerAddressRepository.findAddressesByCustomerId(customerId);
    }
}
