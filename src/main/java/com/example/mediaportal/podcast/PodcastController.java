package com.example.mediaportal.podcast;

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
@Tag(name = "Подкасты")
@RequestMapping(PodcastController.PATH)
public class PodcastController {

    static final String PATH = "/api/podcasts";

    private final PodcastService service;
    private final PopularityService popularity;

    public PodcastController(PodcastService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<PodcastResponse> getAll() {
        return service.getAll();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    public synchronized PodcastResponse getById(@PathVariable Long id, HttpMethod method) {
        PodcastResponse result = service.getById(id);
        if (method == HttpMethod.GET) {
            popularity.recordView(PATH + "/" + id);
        }
        return result;
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    public synchronized PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public synchronized void delete(@PathVariable Long id) {
        service.delete(id);
        popularity.remove(PATH + "/" + id);
    }
}
