package ca.abdullahr2.weather_api.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ca.abdullahr2.weather_api.dto.WeatherRequestInput;
import ca.abdullahr2.weather_api.dto.WeatherRequestResponse;
import ca.abdullahr2.weather_api.service.WeatherRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * RESTful CRUD for saved weather requests. The resource is the noun (/api/requests),
 * the HTTP method is the verb, and status codes say what happened:
 *
 *   POST   /api/requests        create     → 201 Created + Location header
 *   GET    /api/requests        list all   → 200
 *   GET    /api/requests/{id}   read one   → 200, or 404
 *   PUT    /api/requests/{id}   update     → 200, or 400 / 404
 *   DELETE /api/requests/{id}   delete     → 204 No Content, or 404
 */
@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class WeatherRequestController {

    private final WeatherRequestService service;

    @PostMapping
    public ResponseEntity<WeatherRequestResponse> create(@Valid @RequestBody WeatherRequestInput input) {
        WeatherRequestResponse created = service.create(input);
        return ResponseEntity.created(URI.create("/api/requests/" + created.id())).body(created);
    }

    @GetMapping
    public List<WeatherRequestResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public WeatherRequestResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public WeatherRequestResponse update(@PathVariable Long id, @Valid @RequestBody WeatherRequestInput input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
