package com.example.mediaportal.video;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class VideoServiceTest {

    private final VideoRepository repository = mock(VideoRepository.class);
    private final VideoService service = new VideoService(repository);

    @Test
    void deletesSelectedVideo() {
        Video video = new Video();
        when(repository.findById(3L)).thenReturn(Optional.of(video));

        service.delete(3L);

        verify(repository).delete(video);
    }

    @Test
    void doesNotDeleteMissingVideo() {
        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(EntityNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
