package org.skypro.skyshop;

import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class SearchService {
    private final StorageService storageService;

    public SearchService(StorageService storageService) {
        this.storageService = storageService;
    }

    public Collection<Searchable> search(String query) {
        if (query == null || query.isBlank()) {
            return storageService.getAll();
        }
        String lowerQuery = query.toLowerCase();
        return storageService.getAll().stream()
                .filter(item -> item.getSearchTerm().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
}
