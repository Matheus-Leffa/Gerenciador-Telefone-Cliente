package matheusleffa.telefoneCliente.application.usecase;

import matheusleffa.telefoneCliente.adapters.in.controller.dto.AddPhoneRequest;
import matheusleffa.telefoneCliente.domain.exception.CustomerNotFoundException;
import matheusleffa.telefoneCliente.domain.model.Customer;
import matheusleffa.telefoneCliente.domain.model.PhoneType;
import matheusleffa.telefoneCliente.domain.ports.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddPhoneToCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AddPhoneToCustomerUseCase addPhoneToCustomerUseCase;

    @Test
    void addsPhoneAndSavesCustomer() {
        UUID customerId = UUID.randomUUID();
        Customer customer = new Customer(customerId, "Maria", "12345678901");
        AddPhoneRequest request = new AddPhoneRequest("55", "11", "912345678", PhoneType.MOBILE);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        addPhoneToCustomerUseCase.execute(customerId, request);

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());
        Customer savedCustomer = customerCaptor.getValue();
        assertEquals(1, savedCustomer.getPhones().size());
        assertNull(savedCustomer.getPhones().get(0).getId());
        assertEquals(request.countryCode(), savedCustomer.getPhones().get(0).getCountryCode());
        assertEquals(request.ddd(), savedCustomer.getPhones().get(0).getDdd());
        assertEquals(request.number(), savedCustomer.getPhones().get(0).getNumber());
        assertEquals(request.type(), savedCustomer.getPhones().get(0).getType());
    }

    @Test
    void throwsWhenCustomerDoesNotExist() {
        UUID customerId = UUID.randomUUID();
        AddPhoneRequest request = new AddPhoneRequest("55", "11", "912345678", PhoneType.MOBILE);
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
                CustomerNotFoundException.class,
                () -> addPhoneToCustomerUseCase.execute(customerId, request));

        assertEquals("Customer with ID " + customerId + " not found", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
