package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@UnitTest
class MyUnitTests {

    @Mock
    private NotificationService notificationService;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void normalProductInStockIsDecremented() {
        Product product = product("NORMAL", 1, 15);

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        verify(productRepository).save(product);
        verify(notificationService, never()).sendDelayNotification(15, product.getName());
    }

    @Test
    void normalProductOutOfStockNotifiesItsLeadTime() {
        Product product = product("NORMAL", 0, 15);

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        verify(productRepository).save(product);
        verify(notificationService).sendDelayNotification(15, product.getName());
    }

    @Test
    void normalProductOutOfStockWithoutLeadTimeDoesNotNotify() {
        Product product = product("NORMAL", 0, 0);

        productService.processProduct(product);

        verify(productRepository, never()).save(product);
        verify(notificationService, never()).sendDelayNotification(0, product.getName());
    }

    @Test
    void seasonalProductInSeasonAndInStockIsDecremented() {
        Product product = product("SEASONAL", 2, 10);
        product.setSeasonStartDate(LocalDate.now().minusDays(1));
        product.setSeasonEndDate(LocalDate.now().plusDays(1));

        productService.processProduct(product);

        assertEquals(1, product.getAvailable());
        verify(productRepository).save(product);
    }

    @Test
    void seasonalProductWithLeadTimeWithinSeasonNotifiesDelay() {
        Product product = product("SEASONAL", 0, 1);
        product.setSeasonStartDate(LocalDate.now().minusDays(1));
        product.setSeasonEndDate(LocalDate.now().plusDays(5));

        productService.processProduct(product);

        verify(notificationService).sendDelayNotification(1, product.getName());
    }

    @Test
    void seasonalProductWhoseLeadTimeExceedsSeasonIsMarkedUnavailable() {
        Product product = product("SEASONAL", 0, 10);
        product.setSeasonStartDate(LocalDate.now().minusDays(1));
        product.setSeasonEndDate(LocalDate.now().plusDays(5));

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        verify(notificationService).sendOutOfStockNotification(product.getName());
        verify(productRepository).save(product);
    }

    @Test
    void seasonalProductBeforeItsSeasonNotifiesUnavailability() {
        Product product = product("SEASONAL", 2, 1);
        product.setSeasonStartDate(LocalDate.now().plusDays(5));
        product.setSeasonEndDate(LocalDate.now().plusDays(10));

        productService.processProduct(product);

        assertEquals(2, product.getAvailable());
        verify(notificationService).sendOutOfStockNotification(product.getName());
        verify(productRepository).save(product);
    }

    @Test
    void unexpiredProductInStockIsDecremented() {
        Product product = product("EXPIRABLE", 2, 10);
        product.setExpiryDate(LocalDate.now().plusDays(1));

        productService.processProduct(product);

        assertEquals(1, product.getAvailable());
        verify(productRepository).save(product);
    }

    @Test
    void expiredProductIsMarkedUnavailableAndNotifies() {
        Product product = product("EXPIRABLE", 2, 10);
        product.setExpiryDate(LocalDate.now().minusDays(1));

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        verify(notificationService).sendExpirationNotification(product.getName(), product.getExpiryDate());
        verify(productRepository).save(product);
    }

    private static Product product(String type, int available, int leadTime) {
        return new Product(null, leadTime, available, type, "Test product", null, null, null);
    }
}
