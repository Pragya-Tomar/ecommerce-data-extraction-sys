package com.sneaker.tracker.service;

import com.sneaker.tracker.model.Sneaker;
import com.sneaker.tracker.repository.SneakerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Service
public class ScraperService {

    private static final Logger log = Logger.getLogger(ScraperService.class.getName());

    @Autowired
    private SneakerRepository repository;

    @Value("${serpapi.key:demo}")
    private String serpapiKey;

    @Scheduled(cron = "0 0 8,20 * * *")
    public void scheduledScrape() {
        log.info("Scheduled scrape started at " + LocalDateTime.now());
        scrapeAndSave();
    }

    public void scrapeAndSave() {
        try {
            log.info("Fetching sneaker data from SerpApi...");
            List<Sneaker> sneakers = fetchFromSerpApi();
            if (sneakers.isEmpty()) throw new Exception("Empty results");
            repository.saveAll(sneakers);
            log.info("Saved " + sneakers.size() + " sneakers to DB");
        } catch (Exception e) {
            log.severe("SerpApi failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private List<Sneaker> fetchFromSerpApi() throws Exception {
        HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

        String url = "https://serpapi.com/search.json"
            + "?engine=google_shopping"
            + "&q=sneakers+shoes"
            + "&num=50"
            + "&gl=us"
            + "&hl=en"
            + "&api_key=" + serpapiKey;

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("User-Agent", "Mozilla/5.0")
            .header("Accept", "application/json")
            .GET()
            .build();

        log.info("Sending request to SerpApi...");
        HttpResponse<String> response = client.send(request,
            HttpResponse.BodyHandlers.ofString());

        log.info("SerpApi response status: " + response.statusCode());

        if (response.statusCode() != 200) {
            throw new Exception("HTTP " + response.statusCode() + ": " + response.body().substring(0, Math.min(200, response.body().length())));
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        // Log response keys for debugging
        log.info("Response keys: " + root.fieldNames().next());

        JsonNode results = root.path("shopping_results");
        if (results.isMissingNode() || !results.isArray() || results.size() == 0) {
            log.warning("No shopping_results. Full response: " + response.body().substring(0, Math.min(500, response.body().length())));
            throw new Exception("No shopping_results found");
        }

        List<Sneaker> list = new ArrayList<>();
        for (JsonNode item : results) {
            if (list.size() >= 50) break;
            Sneaker s = new Sneaker();
            s.setProductName(item.path("title").asText("Unknown"));
            s.setBrand(extractBrand(item.path("title").asText("")));
            s.setPrice(parsePrice(item.path("price").asText("0")));
            s.setColor("N/A");
            s.setRating(item.path("rating").asDouble(0.0));
            s.setWebsite(item.path("source").asText("Google Shopping"));
            s.setProductUrl(item.path("product_link").asText(item.path("link").asText("N/A")));
            s.setScrapedAt(LocalDateTime.now());
            list.add(s);
        }
        log.info("Parsed " + list.size() + " sneakers");
        return list;
    }

    private String extractBrand(String title) {
        String[] brands = {"Nike","Adidas","Puma","Reebok","New Balance",
                           "Converse","Vans","Skechers","ASICS","Under Armour"};
        for (String b : brands) {
            if (title.toLowerCase().contains(b.toLowerCase())) return b;
        }
        return "Other";
    }

    private Double parsePrice(String priceStr) {
        try {
            return Double.parseDouble(priceStr.replaceAll("[^0-9.]", ""));
        } catch (Exception e) { return 0.0; }
    }
}
