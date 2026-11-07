package vn.ptit.movie.web;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.service.PlaybackService;

@RestController
@RequestMapping("/api")
public class PlaybackController {
  private final PlaybackService service;

  public PlaybackController(PlaybackService service) {
    this.service = service;
  }

  @PostMapping("/movies/{id}/playback")
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  public PlaybackStartDto start(@PathVariable Long id) {
    return service.start(id);
  }

  @GetMapping("/playback/{id}")
  public PlaybackStateDto state(
      @PathVariable UUID id,
      @RequestHeader(value = "X-Playback-Key", required = false) String key) {
    return service.getState(id, key);
  }

  @PutMapping("/playback/{id}/state")
  public PlaybackStateDto update(
      @PathVariable UUID id,
      @RequestHeader(value = "X-Playback-Key", required = false) String key,
      @Valid @RequestBody PlaybackEventDto event) {
    return service.update(id, key, event);
  }
}
