package pl.put.poznan.tools.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the JSON tools Spring Boot application.
 */

@SpringBootApplication(scanBasePackages = {"pl.put.poznan.tools.rest", "pl.put.poznan.tools.web"})
public class JsonToolsApplication {
    /** Logger for application startup. */
    private static final Logger logger = LoggerFactory.getLogger(JsonToolsApplication.class);

    /**
     * Starts the application server.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(JsonToolsApplication.class, args);
        logger.info("JSON tools started");
    }
}
