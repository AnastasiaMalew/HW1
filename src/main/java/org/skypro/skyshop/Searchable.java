package org.skypro.skyshop;

import java.util.UUID;

public interface Searchable {

    String getSearchTerm();

    String getContentType();

    String getName();

    default String getStringRepresentation() {
            return getName() + " — " + getContentType();
        }

    int hashCode();

    UUID getId();
}
