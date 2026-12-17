package org.skypro.skyshop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.product.Product; // не используется в этом тесте — можно удалить

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private StorageService storageService;

    @InjectMocks
    private SearchService searchService;

    private Searchable searchable(UUID id, String searchTerm) {
        Searchable mock = mock(Searchable.class);
        lenient().when(mock.getId()).thenReturn(id);
        lenient().when(mock.getSearchTerm()).thenReturn(searchTerm);
        return mock;
    }

    @Test
    @DisplayName("Поиск по пустому хранилищу возвращает пустую коллекцию")
    void search_whenStorageEmpty_returnsEmptyCollection() {
        when(storageService.getAll()).thenReturn(Collections.emptyList());

        Collection<Searchable> result = searchService.search("ноутбук");

        assertTrue(result.isEmpty());
        verify(storageService, times(1)).getAll();
    }

    @Test
    @DisplayName("Поиск без совпадений возвращает пустую коллекцию")
    void search_whenNoMatches_returnsEmptyCollection() {
        when(storageService.getAll()).thenReturn(Arrays.asList(
                searchable(UUID.randomUUID(), "Смартфон Samsung"),
                searchable(UUID.randomUUID(), "Ноутбук ASUS")
        ));

        Collection<Searchable> result = searchService.search("утюг");

        assertTrue(result.isEmpty());
    }

    // Сценарий 3. Есть подходящий объект — возвращается только он
    @Test
    @DisplayName("Поиск возвращает только подходящие объекты")
    void search_whenMatchExists_returnsMatchingOnly() {
        Searchable matching = searchable(UUID.randomUUID(), "Ноутбук ASUS ROG");
        when(storageService.getAll()).thenReturn(Arrays.asList(
                searchable(UUID.randomUUID(), "Смартфон Samsung"),
                matching,
                searchable(UUID.randomUUID(), "Микроволновка LG")
        ));

        Collection<Searchable> result = searchService.search("ноутбук");

        assertEquals(1, result.size());
        assertTrue(result.contains(matching));
    }

    // Сценарий 4 (доп). Поиск нечувствителен к регистру
    @Test
    @DisplayName("Поиск находит объект вне зависимости от регистра")
    void search_isCaseInsensitive() {
        Searchable matching = searchable(UUID.randomUUID(), "НОУТБУК ASUS");
        when(storageService.getAll()).thenReturn(Arrays.asList(
                matching,
                searchable(UUID.randomUUID(), "Смартфон Samsung")
        ));

        Collection<Searchable> result = searchService.search("Ноутбук");

        assertEquals(1, result.size());
        assertTrue(result.contains(matching));
    }

    // Сценарий 5 (доп). Несколько подходящих объектов возвращаются все
    @Test
    @DisplayName("Поиск возвращает все подходящие объекты")
    void search_whenMultipleMatches_returnsAllMatches() {
        Searchable first = searchable(UUID.randomUUID(), "Ноутбук ASUS");
        Searchable second = searchable(UUID.randomUUID(), "Ноутбук Lenovo");
        when(storageService.getAll()).thenReturn(Arrays.asList(
                first,
                searchable(UUID.randomUUID(), "Чайник Bosch"),
                second
        ));

        Collection<Searchable> result = searchService.search("ноутбук");

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
    }

    // Сценарий 6 (доп). null-запрос — возвращается всё содержимое хранилища
    @Test
    @DisplayName("Поиск с null возвращает все объекты без фильтрации")
    void search_whenQueryIsNull_returnsAllItems() {
        Searchable first = searchable(UUID.randomUUID(), "Смартфон Samsung");
        Searchable second = searchable(UUID.randomUUID(), "Ноутбук ASUS");
        Collection<Searchable> all = Arrays.asList(first, second);
        when(storageService.getAll()).thenReturn(all);

        Collection<Searchable> result = searchService.search(null);

        assertEquals(2, result.size());
        assertEquals(all, result);
        // фильтрация не запускалась — getSearchTerm не вызывался ни разу
        verify(first, never()).getSearchTerm();
        verify(second, never()).getSearchTerm();
    }

    // Сценарий 7 (доп). Пустой и пробельный запрос — аналогично null
    @Test
    @DisplayName("Пустой и пробельный запрос возвращают все объекты")
    void search_whenQueryIsBlank_returnsAllItems() {
        Searchable first = searchable(UUID.randomUUID(), "Смартфон Samsung");
        Searchable second = searchable(UUID.randomUUID(), "Ноутбук ASUS");
        when(storageService.getAll()).thenReturn(Arrays.asList(first, second));

        assertEquals(2, searchService.search("").size());
        assertEquals(2, searchService.search("   ").size());
        verify(first, never()).getSearchTerm();
        verify(second, never()).getSearchTerm();
    }
}
