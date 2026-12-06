package pl.put.poznan.tools.rest;

import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pl.put.poznan.tools.logic.ComparisonResult;
import pl.put.poznan.tools.logic.FilterMode;
import pl.put.poznan.tools.logic.JsonOutput;
import pl.put.poznan.tools.logic.JsonTransformer;
import pl.put.poznan.tools.logic.JsonTransformerFactory;
import pl.put.poznan.tools.logic.TextComparator;
import pl.put.poznan.tools.logic.TransformOptions;
import pl.put.poznan.tools.logic.model.InvalidJsonException;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

/**
 * REST controller exposing JSON transformation endpoints under {@code /api}.
 */
@RestController
@RequestMapping("/api")
public class JsonToolsController {

    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformerFactory transformerFactory = new JsonTransformerFactory();
    private final TextComparator textComparator = new TextComparator();

    /**
     * Minifies a JSON document by removing all non-essential whitespace.
     *
     * @param json raw JSON input payload
     * @return compact single-line JSON representation
     * @throws ResponseStatusException with HTTP 400 if the input is empty or invalid JSON
     */
    @Operation(summary = "Minify JSON", description = "Returns a compact single-line JSON without unnecessary whitespace.")
    @RequestMapping(value = "/minimize", method = RequestMethod.POST, produces = "application/json")
    public String minimize(@RequestBody String json) {
        logger.debug("POST /api/minimize received (inputLength={})", json.length());

        try {
            JsonDocument document = loader.load(json);
            JsonTransformer transformer = transformerFactory.create(TransformOptions.minify());
            JsonOutput output = transformer.transform(document);
            String result = output.render();
            logger.debug("POST /api/minimize succeeded (outputLength={})", result.length());
            return result;
        } catch (InvalidJsonException e) {
            logger.warn("POST /api/minimize rejected: invalid JSON (line={}, column={})", e.getLine(), e.getColumn());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    /**
     * Filters a JSON document to retain only the specified property paths.
     *
     * @param json JSON object containing {@code data} and a {@code properties} array
     * @return filtered JSON document containing only the requested fields
     * @throws ResponseStatusException with HTTP 400 if the payload is invalid JSON or has invalid parameters
     */
    @Operation(summary = "Include JSON fields", description = "Retains only the specified property paths in the provided JSON document.")
    @RequestMapping(value = "/filter/include", method = RequestMethod.POST, produces = "application/json")
    public String filterInclude(@RequestBody String json) {
        return filter(json, FilterMode.INCLUDE);
    }

    /**
     * Filters a JSON document by removing the specified property paths.
     *
     * @param json JSON object containing {@code data} and a {@code properties} array
     * @return filtered JSON document with the specified fields removed
     * @throws ResponseStatusException with HTTP 400 if the payload is invalid JSON or has invalid parameters
     */
    @Operation(summary = "Exclude JSON fields", description = "Removes the specified property paths from the provided JSON document.")
    @RequestMapping(value = "/filter/exclude", method = RequestMethod.POST, produces = "application/json")
    public String filterExclude(@RequestBody String json) {
        return filter(json, FilterMode.EXCLUDE);
    }

    /**
     * Compares two texts line by line and returns all differing lines.
     *
     * @param json JSON object containing {@code text1} and {@code text2} string fields
     * @return comparison result listing 1-based line numbers and differing line contents
     * @throws ResponseStatusException with HTTP 400 if the input is invalid JSON or misses required string fields
     */
    @Operation(summary = "Compare two texts", description = "Compares 'text1' and 'text2' line by line and returns differing lines.")
    @RequestMapping(value = "/diff", method = RequestMethod.POST, produces = "application/json")
    public ComparisonResult diff(@RequestBody String json) {
        logger.debug("POST /api/diff received (inputLength={})", json.length());

        try {
            JsonDocument requestDoc = loader.load(json);
            DiffRequest request = DiffRequest.from(requestDoc);
            ComparisonResult result = textComparator.compare(request.getText1(), request.getText2());
            logger.debug("POST /api/diff succeeded (differencesCount={})", result.getDifferences().size());
            return result;
        } catch (InvalidJsonException e) {
            logger.warn("POST /api/diff rejected: invalid JSON (line={}, column={})", e.getLine(), e.getColumn());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            logger.warn("POST /api/diff rejected: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    private String filter(String json, FilterMode mode) {
        String endpoint = (mode == FilterMode.INCLUDE) ? "/api/filter/include" : "/api/filter/exclude";
        logger.debug("POST {} received (inputLength={})", endpoint, json.length());

        try {
            JsonDocument requestDoc = loader.load(json);
            FilterRequest request = FilterRequest.from(requestDoc);

            TransformOptions options = (mode == FilterMode.INCLUDE)
                    ? TransformOptions.include(request.getProperties())
                    : TransformOptions.exclude(request.getProperties());

            JsonTransformer transformer = transformerFactory.create(options);
            JsonOutput output = transformer.transform(request.getData());
            String result = output.render();
            logger.debug("POST {} succeeded (propertiesCount={}, outputLength={})",
                    endpoint, request.getProperties().size(), result.length());
            return result;
        } catch (InvalidJsonException e) {
            logger.warn("POST {} rejected: invalid JSON (line={}, column={})", endpoint, e.getLine(), e.getColumn());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            logger.warn("POST {} rejected: {}", endpoint, e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }
}