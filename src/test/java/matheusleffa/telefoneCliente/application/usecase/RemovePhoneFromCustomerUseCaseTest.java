package matheusleffa.telefoneCliente.application.usecase;

import matheusleffa.telefoneCliente.domain.exception.CustomerNotFoundException;
import matheusleffa.telefoneCliente.domain.model.Customer;
import matheusleffa.telefoneCliente.domain.model.Phone;
import matheusleffa.telefoneCliente.domain.model.PhoneType;
import matheusleffa.telefoneCliente.domain.ports.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RemovePhoneFromCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private RemovePhoneFromCustomerUseCase removePhoneFromCustomerUseCase;

    @Test
    void removesRequestedPhoneAndSavesCustomer() {
        UUID customerId = UUID.randomUUID();
        UUID phoneId = UUID.randomUUID();
        UUID otherPhoneId = UUID.randomUUID();
        Customer customer = new Customer(customerId, "Maria", "12345678901");
        customer.addPhone(new Phone(phoneId, "55", "11", "912345678", PhoneType.MOBILE));
        customer.addPhone(new Phone(otherPhoneId, "55", "21", "987654321", PhoneType.MOBILE));
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        removePhoneFromCustomerUseCase.execute(customerId, phoneId);

        assertEquals(1, customer.getPhones().size());
        assertEquals(otherPhoneId, customer.getPhones().get(0).getId());
        verify(customerRepository).save(customer);
    }

    @Test
    void throwsWhenCustomerDoesNotExist() {
        UUID customerId = UUID.randomUUID();
        UUID phoneId = UUID.randomUUID();
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
                CustomerNotFoundException.class,
                () -> removePhoneFromCustomerUseCase.execute(customerId, phoneId));

        assertEquals("Customer with ID " + customerId + " not found", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
