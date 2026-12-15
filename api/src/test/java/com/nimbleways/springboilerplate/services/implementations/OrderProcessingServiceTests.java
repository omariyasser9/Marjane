package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@UnitTest
class OrderProcessingServiceTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private OrderProcessingService orderProcessingService;

    @Test
    void processesEveryProductAndReturnsOrderId() {
        Product firstProduct = new Product();
        Product secondProduct = new Product();
        Order order = new Order(42L, Set.of(firstProduct, secondProduct));
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        Long result = orderProcessingService.processOrder(42L);

        assertEquals(42L, result.longValue());
        verify(productService).processProduct(firstProduct);
        verify(productService).processProduct(secondProduct);
    }

    @Test
    void missingOrderReturnsNotFound() {
        when(orderRepository.findById(42L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderProcessingService.processOrder(42L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(productService, never()).processProduct(org.mockito.ArgumentMatchers.any());
    }
}
