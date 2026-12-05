package ma.enset.customerservice.query.handlers;

import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.queries.GetAllCustomersQuery;
import ma.enset.customerservice.query.queries.GetCustomerByIdQuery;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerQueryHandler {
    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @QueryHandler
    public List<Customer> on(GetAllCustomersQuery query) {
        return customerRepository.findAll();
    }

    @QueryHandler
    public Customer on(GetCustomerByIdQuery query) {
        return customerRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Client introuvable : " + query.getId()));
    }
}
