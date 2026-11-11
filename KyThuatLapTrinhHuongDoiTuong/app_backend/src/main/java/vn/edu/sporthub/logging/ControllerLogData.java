package vn.edu.sporthub.logging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Component
@RequiredArgsConstructor
class ControllerLogData {
    private static final int MAX_LENGTH = 2048;
    private static final Set<String> VISIBLE_FIELDS = Set.of(
            "id", "courtId", "equipmentTypeId", "role", "status", "paymentStatus", "success",
            "startsAt", "endsAt", "rentalItems", "quantity", "available", "totalQuantity",
            "active", "hourlyPrice", "rentalPrice", "courtAmount", "rentalAmount", "totalAmount",
            "content", "page", "size", "totalPages", "totalElements", "booking", "created",
            "code", "requestId");

    private final ObjectMapper mapper;

    String request(Method method, Object[] args) {
        var values = new LinkedHashMap<String, Object>();
        var parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            var parameter = parameters[i];
            if (parameter.isAnnotationPresent(RequestBody.class)) {
                // Webhooks carry arbitrary third-party data and payment credentials.
                values.put(parameter.getName(), args[i] instanceof JsonNode ? "[REDACTED]" : args[i]);
            } else if (parameter.isAnnotationPresent(PathVariable.class)
                    || parameter.isAnnotationPresent(RequestParam.class)) {
                values.put(parameter.getName(), args[i]);
            }
        }
        try {
            var result = mapper.createObjectNode();
            values.forEach((name, value) -> result.set(name, redact(mapper.valueToTree(value))));
            return format(result);
        } catch (JsonProcessingException | RuntimeException e) {
            return "[unavailable]";
        }
    }

    String response(Object result) {
        Object body = result instanceof ResponseEntity<?> entity ? entity.getBody() : result;
        try {
            return format(redact(mapper.valueToTree(body)));
        } catch (JsonProcessingException | RuntimeException e) {
            return "[unavailable]";
        }
    }

    private JsonNode redact(JsonNode node) {
        if (node.isObject()) {
            var safe = mapper.createObjectNode();
            node.properties().forEach(field -> {
                if (VISIBLE_FIELDS.contains(field.getKey())) {
                    safe.set(field.getKey(), redact(field.getValue()));
                } else {
                    safe.put(field.getKey(), "[REDACTED]");
                }
            });
            return safe;
        }
        if (node.isArray()) {
            ArrayNode safe = mapper.createArrayNode();
            for (int i = 0; i < Math.min(node.size(), 10); i++) {
                safe.add(redact(node.get(i)));
            }
            if (node.size() > 10) safe.add("...");
            return safe;
        }
        return node;
    }

    private String format(JsonNode node) throws JsonProcessingException {
        var printer = new DefaultPrettyPrinter();
        var indenter = new DefaultIndenter("  ", "\n");
        printer.indentObjectsWith(indenter);
        printer.indentArraysWith(indenter);
        return limit(mapper.writer(printer).writeValueAsString(node));
    }

    private String limit(String text) {
        return text.length() <= MAX_LENGTH ? text : text.substring(0, MAX_LENGTH) + "...";
    }
}
