package com.example.mediaportal.article;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    public ArticleResponse create(ArticleRequest request) {
        return save(new Article(), request);
    }

    public List<ArticleResponse> getAll() {
        return repository.findAll().stream().map(ArticleResponse::from).toList();
    }

    @Cacheable("articles")
    public ArticleResponse getById(Long id) {
        return ArticleResponse.from(findArticle(id));
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public ArticleResponse update(Long id, ArticleRequest request) {
        return save(findArticle(id), request);
    }

    @Transactional
    @CacheEvict("articles")
    public void delete(Long id) {
        repository.delete(findArticle(id));
    }

    private Article findArticle(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Статья не найдена: " + id));
    }

    private ArticleResponse save(Article article, ArticleRequest request) {
        article.update(request.title(), request.body(), request.author(), request.publicationDate());
        return ArticleResponse.from(repository.save(article));
    }
}
