package ma.enset.incidents.common;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(int status, String message, Map<String, String> fields) {
    public ApiError(int status, String message) { this(status, message, Map.of()); }
}
