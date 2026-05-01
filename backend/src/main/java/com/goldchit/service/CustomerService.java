package com.goldchit.service;

import com.goldchit.model.Customer;
import com.goldchit.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    public Customer registerCustomer(Customer customer) {
        // Auto-generate customer ID
        long count = customerRepository.count();
        String customerId = "CUST" + (1001 + count);
        customer.setCustomerId(customerId);
        customer.setRegistrationDate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        customer.setChitStatus("Active");
        return customerRepository.save(customer);
    }

    public Optional<Customer> login(String username, String password) {
        return customerRepository.findByUsernameAndPassword(username, password);
    }

    public Customer updateCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public void deleteCustomer(String id) {
        customerRepository.deleteById(id);
    }

    public boolean usernameExists(String username) {
        return customerRepository.existsByUsername(username);
    }
}
