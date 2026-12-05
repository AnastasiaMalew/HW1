package org.skypro.skyshop;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Collection;

@RestController
public class ShopController {
    private final SearchService searchService;

    public ShopController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public Collection<Searchable> search(@RequestParam(required = false) String query) {
        return searchService.search(query);
    }
}
