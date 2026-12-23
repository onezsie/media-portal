package com.example.mediaportal.article;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ArticleServiceTest {

    private final ArticleRepository repository = mock(ArticleRepository.class);
    private final ArticleService service = new ArticleService(repository);

    @Test
    void updatesExistingArticle() {
        Article article = new Article();
        when(repository.findById(1L)).thenReturn(Optional.of(article));
        when(repository.save(article)).thenReturn(article);
        var request = new ArticleRequest("Кино", "Обзор", "Анна", LocalDate.of(2026, 12, 12));

        service.update(1L, request);

        assertThat(article.getTitle()).isEqualTo("Кино");
        assertThat(article.getBody()).isEqualTo("Обзор");
        assertThat(article.getAuthor()).isEqualTo("Анна");
        assertThat(article.getPublicationDate()).isEqualTo(request.publicationDate());
    }

    @Test
    void doesNotSaveArticleWhenIdIsMissing() {
        var request = new ArticleRequest("Кино", "Обзор", "Анна", LocalDate.of(2026, 12, 12));

        assertThatThrownBy(() -> service.update(7L, request)).isInstanceOf(EntityNotFoundException.class);
        verify(repository, never()).save(any());
    }
}
