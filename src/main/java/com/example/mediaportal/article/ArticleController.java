package com.example.mediaportal.article;

import com.example.mediaportal.popularity.PopularityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Статьи")
@RequestMapping(ArticleController.PATH)
public class ArticleController {

    static final String PATH = "/api/articles";

    private final ArticleService service;
    private final PopularityService popularity;

    public ArticleController(ArticleService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ArticleResponse> getAll() {
        return service.getAll();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    public synchronized ArticleResponse getById(@PathVariable Long id, HttpMethod method) {
        ArticleResponse result = service.getById(id);
        if (method == HttpMethod.GET) {
            popularity.recordView(PATH + "/" + id);
        }
        return result;
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    public synchronized ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public synchronized void delete(@PathVariable Long id) {
        service.delete(id);
        popularity.remove(PATH + "/" + id);
    }
}
