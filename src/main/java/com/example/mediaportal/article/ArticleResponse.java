package com.example.mediaportal.article;

import java.time.LocalDate;

public record ArticleResponse(Long id, String title, String body, String author, LocalDate publicationDate) {

    static ArticleResponse from(Article article) {
        return new ArticleResponse(article.getId(), article.getTitle(), article.getBody(),
                article.getAuthor(), article.getPublicationDate());
    }
}
