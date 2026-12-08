package org.skypro.skyshop;

import java.util.Objects;
import java.util.UUID;

public class Article implements Searchable {

    private final UUID id;
    private final String nameArticle;
    private final String textArticle;

    public Article(UUID id, String nameArticle, String textArticle) {
        if (id == null) {
            throw new IllegalArgumentException("Идентификатор статьи отсутствует");
        }
        if (nameArticle == null || textArticle == null) {
            throw new IllegalArgumentException("Название и текст статьи отсутствуют");
        }
        this.id = id;
        this.nameArticle = nameArticle;
        this.textArticle = textArticle;
    }

    public UUID getId() {
        return id;
    }

    public String getNameArticle() {
        return nameArticle;
    }

    public String getTextArticle() {
        return textArticle;
    }

    @Override
    public String getSearchTerm() {
        return nameArticle + "\n" + textArticle;
    }

    @Override
    public String getContentType() {
        return "ARTICLE";
    }

    @Override
    public String getName() {
        return nameArticle;
    }

    @Override
    public String toString() {
        return nameArticle + "\n" + textArticle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Article article = (Article) o;
        return Objects.equals(id, article.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
