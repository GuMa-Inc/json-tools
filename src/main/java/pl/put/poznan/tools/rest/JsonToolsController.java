package pl.put.poznan.tools.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pl.put.poznan.tools.logic.JsonOutput;
import pl.put.poznan.tools.logic.JsonTransformer;
import pl.put.poznan.tools.logic.JsonTransformerFactory;
import pl.put.poznan.tools.logic.TransformOptions;
import pl.put.poznan.tools.logic.model.InvalidJsonException;
import pl.put.poznan.tools.logic.model.JsonDocument;
import pl.put.poznan.tools.logic.model.JsonLoader;

@RestController
@RequestMapping("/api")
public class JsonToolsController {

    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);

    private final JsonLoader loader = new JsonLoader();
    private final JsonTransformerFactory transformerFactory = new JsonTransformerFactory();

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
}