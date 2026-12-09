package vn.edu.sporthub.logging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

// Định dạng JSON và che các trường nhạy cảm trước khi ghi log.
@Component
@RequiredArgsConstructor
class ControllerLogData {
    private static final Set<String> INVISIBLE_FIELDS = Set.of(
            "passwordhash", "password", "currentpassword", "oldpassword", "newpassword", "confirmpassword",
            "secret", "secretkey", "ipnsecret", "apikey", "authorization", "accesstoken", "refreshtoken");

    private final ObjectMapper mapper;

    // Trích xuất tham số request sang chuỗi JSON đã che trường mật.
    String request(Method method, Object[] args) {
        var values = new LinkedHashMap<String, Object>();
        var parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            var parameter = parameters[i];
            if (parameter.isAnnotationPresent(RequestBody.class)) {
                values.put(parameter.getName(), args[i]);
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

    // Chuyển dữ liệu phản hồi sang chuỗi JSON đã che trường mật.
    String response(Object result) {
        Object body = result instanceof ResponseEntity<?> entity ? entity.getBody() : result;
        try {
            return format(redact(mapper.valueToTree(body)));
        } catch (JsonProcessingException | RuntimeException e) {
            return "[unavailable]";
        }
    }

    // Thay thế giá trị các trường nhạy cảm bằng [REDACTED].
    private JsonNode redact(JsonNode node) {
        if (node.isObject()) {
            var safe = mapper.createObjectNode();
            node.properties().forEach(field -> {
                String name = field.getKey().replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
                if (!INVISIBLE_FIELDS.contains(name)) {
                    safe.set(field.getKey(), redact(field.getValue()));
                } else {
                    safe.put(field.getKey(), "[REDACTED]");
                }
            });
            return safe;
        }
        if (node.isArray()) {
            ArrayNode safe = mapper.createArrayNode();
            node.forEach(item -> safe.add(redact(item)));
            return safe;
        }
        return node;
    }

    private String format(JsonNode node) throws JsonProcessingException {
        var printer = new DefaultPrettyPrinter();
        var indenter = new DefaultIndenter("  ", "\n");
        printer.indentObjectsWith(indenter);
        printer.indentArraysWith(indenter);
        return mapper.writer(printer).writeValueAsString(node);
    }
}
