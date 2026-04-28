package com.sneaker.tracker.controller;

import com.sneaker.tracker.model.Sneaker;
import com.sneaker.tracker.repository.SneakerRepository;
import com.sneaker.tracker.service.ScraperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sneakers")
@CrossOrigin(origins = "*")
public class SneakerController {

    @Autowired
    private SneakerRepository repository;

    @Autowired
    private ScraperService scraperService;

    @GetMapping("/latest")
    public List<Sneaker> getLatest() {
        return repository.findTop50ByOrderByScrapedAtDesc();
    }

    @GetMapping("/brand/{brand}")
    public List<Sneaker> getByBrand(@PathVariable String brand) {
        return repository.findByBrandIgnoreCase(brand);
    }

    @GetMapping("/price")
    public List<Sneaker> getByPrice(@RequestParam Double min, @RequestParam Double max) {
        return repository.findByPriceBetween(min, max);
    }

    @GetMapping("/rating/{min}")
    public List<Sneaker> getByRating(@PathVariable Double min) {
        return repository.findByRatingGreaterThanEqual(min);
    }

    @PostMapping("/scrape")
    public String triggerScrape() {
        scraperService.scrapeAndSave();
        return "Scrape triggered!";
    }
}
