package ca.abdullahr2.weather_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ca.abdullahr2.weather_api.entity.WeatherRequest;

/**
 * Spring Data writes the SQL for these from the method names.
 * JpaRepository already provides save, findById, existsById, deleteById, etc.
 */
public interface WeatherRequestRepository extends JpaRepository<WeatherRequest, Long> {

    /**
     * Newest first. @EntityGraph loads each request's temperatures in the same query,
     * avoiding the "N+1 problem" (1 query for the list + 1 more per request).
     */
    @EntityGraph(attributePaths = "temperatures")
    List<WeatherRequest> findAllByOrderByCreatedAtDesc();

    /** Same as findById, but with the temperatures loaded too. */
    @EntityGraph(attributePaths = "temperatures")
    Optional<WeatherRequest> findWithTemperaturesById(Long id);
}
