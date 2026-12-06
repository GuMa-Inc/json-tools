package pl.put.poznan.tools.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the JSON tools Spring Boot application.
 */

@SpringBootApplication(scanBasePackages = {"pl.put.poznan.tools.rest", "pl.put.poznan.tools.web"})
public class JsonToolsApplication {
    /**
     * Starts the application server.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(JsonToolsApplication.class, args);
    }
}
