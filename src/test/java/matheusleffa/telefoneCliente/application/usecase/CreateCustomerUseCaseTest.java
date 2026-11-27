package matheusleffa.telefoneCliente.application.usecase;

import matheusleffa.telefoneCliente.adapters.in.controller.dto.CreateCustomerRequest;
import matheusleffa.telefoneCliente.domain.exception.CpfAlreadyExistsException;
import matheusleffa.telefoneCliente.domain.model.Customer;
import matheusleffa.telefoneCliente.domain.ports.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CreateCustomerUseCase createCustomerUseCase;

    @Test
    void createsCustomerWhenCpfDoesNotExist() {
        CreateCustomerRequest request = new CreateCustomerRequest("Maria", "12345678901");
        Customer savedCustomer = new Customer("Maria", "12345678901");
        when(customerRepository.existsByCpf(request.cpf())).thenReturn(false);
        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        Customer result = createCustomerUseCase.execute(request);

        assertSame(savedCustomer, result);
        verify(customerRepository).existsByCpf(request.cpf());
        verify(customerRepository).save(argThat(customer ->
                customer.getName().equals(request.name()) && customer.getCpf().equals(request.cpf())));
    }

    @Test
    void throwsWhenCpfAlreadyExists() {
        CreateCustomerRequest request = new CreateCustomerRequest("Maria", "12345678901");
        when(customerRepository.existsByCpf(request.cpf())).thenReturn(true);

        CpfAlreadyExistsException exception = assertThrows(
                CpfAlreadyExistsException.class,
                () -> createCustomerUseCase.execute(request));

        assertEquals("Customer with CPF 12345678901 already exists", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
