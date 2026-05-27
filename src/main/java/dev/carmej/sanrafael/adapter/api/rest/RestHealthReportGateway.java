package dev.carmej.sanrafael.adapter.api.rest;

import dev.carmej.sanrafael.core.constant.Condition;
import dev.carmej.sanrafael.core.dto.ReportDTO;
import dev.carmej.sanrafael.core.entity.Event;
import dev.carmej.sanrafael.core.port.HealthReportGateway;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class RestHealthReportGateway implements HealthReportGateway {

    private final HttpClient httpClient;

    public RestHealthReportGateway() {
        this.httpClient = HttpClient.newHttpClient();
    }

    @Override
    public ReportDTO getHealthReport(URL url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url.toString()))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();

            int ramPercentage  = extractJsonInt(body, "ramPercentage", 0);
            int diskPercentage = extractJsonInt(body, "diskPercentage", 0);
            List<Event> events = extractEvents(body);

            return new ReportDTO(new Date(), events, ramPercentage, diskPercentage);

        } catch (Exception e) {
            List<Event> events = new ArrayList<>();
            events.add(new Event(
                    UUID.randomUUID().toString(),
                    Condition.CONDITION_ERROR,
                    "No fue posible consultar el endpoint /health"
            ));
            return new ReportDTO(new Date(), events, 0, 0);
        }
    }

    /**
     * Extrae el array "events" del JSON y lo convierte a List<Event>.
     * Los contenedores Docker devuelven: { "condition": "ERROR", "description": "..." }
     * (sin prefijo CONDITION_). Se mapea explícitamente al enum interno.
     */
    private List<Event> extractEvents(String json) {
        List<Event> events = new ArrayList<>();

        int arrayStart = json.indexOf("\"events\"");
        if (arrayStart == -1) return events;

        int bracketOpen  = json.indexOf("[", arrayStart);
        int bracketClose = json.indexOf("]", bracketOpen);
        if (bracketOpen == -1 || bracketClose == -1) return events;

        String eventsArray = json.substring(bracketOpen + 1, bracketClose).trim();
        if (eventsArray.isEmpty()) return events;

        // Recorre cada objeto { ... } dentro del array
        int cursor = 0;
        while (cursor < eventsArray.length()) {
            int objStart = eventsArray.indexOf("{", cursor);
            int objEnd   = eventsArray.indexOf("}", cursor);
            if (objStart == -1 || objEnd == -1) break;

            String obj = eventsArray.substring(objStart + 1, objEnd);
            String conditionStr = extractJsonString(obj, "condition", "WARNING");
            String description  = extractJsonString(obj, "description", "");

            // Los contenedores Docker envían "ERROR", "WARNING" o "ACTIVE" (sin prefijo)
            Condition condition;
            if ("ERROR".equals(conditionStr) || "CONDITION_ERROR".equals(conditionStr)) {
                condition = Condition.CONDITION_ERROR;
            } else if ("ACTIVE".equals(conditionStr) || "CONDITION_ACTIVE".equals(conditionStr)) {
                condition = Condition.CONDITION_ACTIVE;
            } else {
                condition = Condition.CONDITION_WARNING;
            }

            events.add(new Event(UUID.randomUUID().toString(), condition, description));
            cursor = objEnd + 1;
        }

        return events;
    }

    /** Extrae el valor de un campo String de un JSON plano: {"key":"value"} */
    private String extractJsonString(String json, String key, String defaultValue) {
        String search = "\"" + key + "\"";
        int keyIdx = json.indexOf(search);
        if (keyIdx == -1) return defaultValue;
        int colon = json.indexOf(":", keyIdx);
        if (colon == -1) return defaultValue;
        int open = json.indexOf("\"", colon);
        if (open == -1) return defaultValue;
        int close = json.indexOf("\"", open + 1);
        if (close == -1) return defaultValue;
        return json.substring(open + 1, close);
    }

    /** Extrae el valor de un campo numérico de un JSON plano: {"key":42} */
    private int extractJsonInt(String json, String key, int defaultValue) {
        String search = "\"" + key + "\"";
        int keyIdx = json.indexOf(search);
        if (keyIdx == -1) return defaultValue;
        int colon = json.indexOf(":", keyIdx);
        if (colon == -1) return defaultValue;
        int start = colon + 1;
        while (start < json.length() && json.charAt(start) == ' ') start++;
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        if (start == end) return defaultValue;
        try {
            return Integer.parseInt(json.substring(start, end));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
