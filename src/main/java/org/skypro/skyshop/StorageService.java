package org.skypro.skyshop;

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

    public Collection<Searchable> getAll() {
        return storage.values();
    }
}
