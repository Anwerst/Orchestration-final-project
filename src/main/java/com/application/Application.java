package com.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@RestController
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @GetMapping("/api/sentiment")
    public Map<String, String> analyze(@RequestParam(defaultValue = "") String text) {
        String lower = text.toLowerCase();
        List<String> positiveWords = List.of("good", "great", "awesome", "hello", "love", "excellent", "happy");
        List<String> negativeWords = List.of("bad", "terrible", "awful", "hate", "sad", "poor", "error");

        long posScore = positiveWords.stream().filter(lower::contains).count();
        long negScore = negativeWords.stream().filter(lower::contains).count();

        String sentiment = "neutral";
        if (posScore > negScore) sentiment = "positive";
        else if (negScore > posScore) sentiment = "negative";

        return Map.of("text", text, "sentiment", sentiment);
    }
}

