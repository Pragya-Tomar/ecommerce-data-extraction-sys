package com.sneaker.tracker.repository;

import com.sneaker.tracker.model.Sneaker;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SneakerRepository extends JpaRepository<Sneaker, Long> {
    List<Sneaker> findByBrandIgnoreCase(String brand);
    List<Sneaker> findByPriceBetween(Double min, Double max);
    List<Sneaker> findByRatingGreaterThanEqual(Double rating);
    List<Sneaker> findTop50ByOrderByScrapedAtDesc();
}
