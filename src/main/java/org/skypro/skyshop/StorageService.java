package org.skypro.skyshop;

import org.skypro.skyshop.exceptions.NoSuchProductException;
import org.skypro.skyshop.product.Product;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StorageService {
    private final Map<UUID, Searchable> storage = new HashMap<>();

    public void add(Searchable searchable) {
        storage.put(searchable.getId(), searchable);
    }

    public Optional<Searchable> getById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Product getProductById(UUID id) {
        if (storage.get(id) instanceof Product product) {
            return product;
        }
        throw new NoSuchProductException("Продукт с id " + id + " не найден");
    }

    public Collection<Searchable> getAll() {
        return storage.values();
    }
}
