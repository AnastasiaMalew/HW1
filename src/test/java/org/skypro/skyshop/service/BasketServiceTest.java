package org.skypro.skyshop.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.StorageService;
import org.skypro.skyshop.exceptions.NoSuchProductException;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.product.Product;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

    @Mock
    private ProductBasket productBasket;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private BasketService basketService;

    // Хелпер для создания мок-продукта
    private Product product(UUID id, String name, double price) {
        Product prod = mock(Product.class);
        lenient().when(prod.getId()).thenReturn(id);
        lenient().when(prod.getName()).thenReturn(name);
        lenient().when(prod.getPrice()).thenReturn(price);
        return prod;
    }

    @Test
    @DisplayName("Добавление несуществующего товара выбрасывает исключение")
    void addProductToBasket_whenProductNotFound_throwsException() {
        UUID id = UUID.randomUUID();
        // Явно говорим: getById вернет пустой Optional
        when(storageService.getById(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchProductException.class,
                () -> basketService.addProductToBasket(id));

        verify(productBasket, never()).addProduct(any(UUID.class));
    }

    @Test
    @DisplayName("Добавление существующего товара добавляет его в корзину")
    void addProductToBasket_whenProductExists_addsToBasket() {
        // Используем конкретный ID для полной предсказуемости
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Product expectedProduct = product(id, "Кофе", 350.0);

        // КРИТИЧЕСКИ ВАЖНО: Настраиваем мок так, чтобы он точно возвращал Optional.of
        when(storageService.getById(id)).thenReturn(Optional.of(expectedProduct));

        // Вызываем метод
        basketService.addProductToBasket(id);

        // Проверяем:
        // 1. addProduct был вызван ровно 1 раз
        // 2. Аргумент, с которым он был вызван, равен нашему ID
        verify(productBasket, times(1)).addProduct(eq(id));

        // Дополнительная страховка: убедимся, что storageService действительно был вызван
        verify(storageService, times(1)).getById(eq(id));
    }

    @Test
    @DisplayName("Повторное добавление товара увеличивает количество в корзине")
    void addProductToBasket_sameProductTwice_addsTwice() {
        UUID id = UUID.randomUUID();
        Product p = product(id, "Кофе", 350.0);
        when(storageService.getById(id)).thenReturn(Optional.of(p));

        basketService.addProductToBasket(id);
        basketService.addProductToBasket(id);

        verify(productBasket, times(2)).addProduct(eq(id));
        verify(storageService, times(2)).getById(eq(id));
    }

    @Test
    @DisplayName("Пустая корзина возвращает пустой UserBasket")
    void getUserBasket_whenBasketEmpty_returnsEmpty() {
        when(productBasket.getProductsInBasket()).thenReturn(Map.of());

        UserBasket basket = basketService.getUserBasket();

        assertTrue(basket.getItems().isEmpty());
        assertEquals(0.0, basket.getTotal(), 1e-9);
        verify(storageService, never()).getProductById(any(UUID.class));
        verify(storageService, never()).getById(any(UUID.class));
    }

    @Test
    @DisplayName("Корзина собирается корректно из ProductBasket и StorageService")
    void getUserBasket_whenBasketHasItems_returnsFilled() {
        UUID coffeeId = UUID.randomUUID();
        UUID teaId = UUID.randomUUID();
        Product coffee = product(coffeeId, "Кофе", 350.0);
        Product tea = product(teaId, "Чай", 150.0);

        when(productBasket.getProductsInBasket()).thenReturn(Map.of(coffeeId, 2, teaId, 1));
        when(storageService.getProductById(coffeeId)).thenReturn(coffee);
        when(storageService.getProductById(teaId)).thenReturn(tea);

        UserBasket basket = basketService.getUserBasket();

        assertEquals(2, basket.getItems().size());
        assertTrue(basket.getItems().stream()
                .anyMatch(i -> coffee.equals(i.getProduct()) && i.getQuantity() == 2));
        assertTrue(basket.getItems().stream()
                .anyMatch(i -> tea.equals(i.getProduct()) && i.getQuantity() == 1));
        assertEquals(850.0, basket.getTotal(), 1e-9);
    }

    @Test
    @DisplayName("Исключение при сборке корзины, если товара нет в хранилище")
    void getUserBasket_whenProductMissing_throwsException() {
        UUID id = UUID.randomUUID();
        when(productBasket.getProductsInBasket()).thenReturn(Map.of(id, 1));
        when(storageService.getProductById(id))
                .thenThrow(new NoSuchProductException("Продукт с id " + id + " не найден"));

        assertThrows(NoSuchProductException.class,
                () -> basketService.getUserBasket());
    }
}
