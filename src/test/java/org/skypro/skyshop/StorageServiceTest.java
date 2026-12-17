package org.skypro.skyshop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skypro.skyshop.exceptions.NoSuchProductException;
import org.skypro.skyshop.product.Product;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StorageServiceTest {

    private StorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new StorageService();
    }

    private Searchable searchableWithId(UUID id) {
        Searchable mock = mock(Searchable.class);
        when(mock.getId()).thenReturn(id);
        return mock;
    }

    // Сценарий 1. Добавление и получение по id
    @Test
    @DisplayName("Добавленный объект находится по id")
    void getById_afterAdd_returnsObject() {
        UUID id = UUID.randomUUID();
        Searchable item = searchableWithId(id);

        storageService.add(item);

        Optional<Searchable> result = storageService.getById(id);
        assertTrue(result.isPresent());
        assertEquals(item, result.get());
    }

    // Сценарий 2 (доп). Объект с тем же id перезаписывается
    @Test
    @DisplayName("Повторное добавление с тем же id перезаписывает объект")
    void add_withSameId_overwritesExisting() {
        UUID id = UUID.randomUUID();
        Searchable first = searchableWithId(id);
        Searchable second = searchableWithId(id);

        storageService.add(first);
        storageService.add(second);

        assertEquals(1, storageService.getAll().size());
        assertEquals(second, storageService.getById(id).orElseThrow());
    }

    // Сценарий 3. getById для несуществующего id — Optional.empty
    @Test
    @DisplayName("getById для отсутствующего id возвращает Optional.empty")
    void getById_whenNotPresent_returnsEmptyOptional() {
        assertTrue(storageService.getById(UUID.randomUUID()).isEmpty());
    }

    // Сценарий 4. getProductById возвращает Product, если он лежит в хранилище
    @Test
    @DisplayName("getProductById возвращает объект, если это Product")
    void getProductById_whenProductPresent_returnsProduct() {
        UUID id = UUID.randomUUID();
        Product product = mock(Product.class);
        when(product.getId()).thenReturn(id);

        storageService.add(product);

        assertSame(product, storageService.getProductById(id));
    }

    // Сценарий 5. getProductById бросает NoSuchProductException, если объекта нет
    @Test
    @DisplayName("getProductById бросает NoSuchProductException, если объекта нет")
    void getProductById_whenAbsent_throwsException() {
        UUID id = UUID.randomUUID();

        NoSuchProductException exception = assertThrows(
                NoSuchProductException.class,
                () -> storageService.getProductById(id)
        );
        assertTrue(exception.getMessage().contains(id.toString()));
    }

    // Сценарий 6 (доп). getProductById бросает исключение, если объект есть, но это не Product
    @Test
    @DisplayName("getProductById бросает исключение, если объект не Product")
    void getProductById_whenNotProduct_throwsException() {
        UUID id = UUID.randomUUID();
        storageService.add(searchableWithId(id));

        assertThrows(
                NoSuchProductException.class,
                () -> storageService.getProductById(id)
        );
    }

    // Сценарий 7 (доп). getAll возвращает все добавленные объекты
    @Test
    @DisplayName("getAll возвращает все добавленные объекты")
    void getAll_afterAdds_returnsAll() {
        storageService.add(searchableWithId(UUID.randomUUID()));
        storageService.add(searchableWithId(UUID.randomUUID()));
        storageService.add(searchableWithId(UUID.randomUUID()));

        Collection<Searchable> all = storageService.getAll();
        assertEquals(3, all.size());
    }
}
