package com.pharmacy.wicket.client;

import com.pharmacy.wicket.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.*;
import java.util.*;

@Service
public class ApiClient {

    private String baseUrl;

    public ApiClient() {}

    @Value("${backend.base-url}")
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    // Build a fresh WebClient for every call, injecting the session cookie when available
    private WebClient client(String sessionCookie) {
        WebClient.Builder builder = WebClient.builder().baseUrl(baseUrl);
        if (sessionCookie != null && !sessionCookie.isBlank()) {
            builder.defaultHeader("Cookie", sessionCookie);
        }
        return builder.build();
    }

    // Convenience — no cookie (used for sign-in / sign-up only)
    private WebClient client() {
        return client(null);
    }

    // ── Auth ───────────────────────────────────────────────────────
    /**
     * Returns [userData map, JSESSIONID cookie string]
     */
    public Map<String, Object> signIn(String username, String password) {
        Map<String, String> body = Map.of("username", username, "password", password);
        try {
            var response = client()
                .post().uri("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .toEntity(Map.class)
                .block();

            if (response == null)
                throw new RuntimeException("No response from server.");

            // Extract Set-Cookie header so we can replay it on future requests
            String cookie = "";
            List<String> cookies = response.getHeaders().get("Set-Cookie");
            if (cookies != null) {
                for (String c : cookies) {
                    if (c.startsWith("JSESSIONID")) {
                        cookie = c.split(";")[0]; // just "JSESSIONID=abc123"
                        break;
                    }
                }
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.getBody();
            if (data == null) throw new RuntimeException("Empty response.");

            data.put("_cookie", cookie); // smuggle cookie into result map
            return data;

        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error " + e.getStatusCode().value()
                + ": " + e.getResponseBodyAsString());
        }
    }

    public Map<String, Object> signUp(String username, String password,
                                       String fullName, String email, String role) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("fullName", fullName);
        body.put("email",    email != null ? email : "");
        body.put("role",     role  != null ? role  : "PHARMACIST");
        return postForMap("/api/auth/signup", body, null);
    }

    public void signOut(String sessionCookie) {
        try {
            client(sessionCookie).post().uri("/api/auth/signout")
                .retrieve().toBodilessEntity().block();
        } catch (Exception ignored) {}
    }

    // ── Medicines ──────────────────────────────────────────────────
    public List<MedicineDto> getAllMedicines(String cookie) {
        return client(cookie).get().uri("/api/medicines").retrieve()
            .bodyToFlux(MedicineDto.class).collectList().block();
    }
    public List<MedicineDto> searchMedicines(String name, String cookie) {
        return client(cookie).get()
            .uri(u -> u.path("/api/medicines/search").queryParam("name", name).build())
            .retrieve().bodyToFlux(MedicineDto.class).collectList().block();
    }
    public List<MedicineDto> getLowStock(String cookie) {
        return client(cookie).get().uri("/api/medicines/low-stock?threshold=50")
            .retrieve().bodyToFlux(MedicineDto.class).collectList().block();
    }
    public List<MedicineDto> getExpiringSoon(String cookie) {
        return client(cookie).get().uri("/api/medicines/expiring-soon")
            .retrieve().bodyToFlux(MedicineDto.class).collectList().block();
    }
    public MedicineDto getMedicine(Long id, String cookie) {
        return client(cookie).get().uri("/api/medicines/" + id)
            .retrieve().bodyToMono(MedicineDto.class).block();
    }
    public MedicineDto saveMedicine(Map<String, Object> body, String cookie) {
        return post("/api/medicines", body, MedicineDto.class, cookie);
    }
    public MedicineDto updateMedicine(Long id, Map<String, Object> body, String cookie) {
        return put("/api/medicines/" + id, body, MedicineDto.class, cookie);
    }
    public void deleteMedicine(Long id, String cookie) {
        delete("/api/medicines/" + id, cookie);
    }
    public StatsDto getMedicineStats(String cookie) {
        return client(cookie).get().uri("/api/medicines/stats")
            .retrieve().bodyToMono(StatsDto.class).block();
    }

    // ── Sales ──────────────────────────────────────────────────────
    public List<SaleDto> getRecentSales(String cookie) {
        return client(cookie).get().uri("/api/sales/recent").retrieve()
            .bodyToFlux(SaleDto.class).collectList().block();
    }
    public SaleDto processSale(Map<String, Object> body, String cookie) {
        return post("/api/sales", body, SaleDto.class, cookie);
    }
    @SuppressWarnings("unchecked")
    public Map<String, Object> getSaleStats(String cookie) {
        try {
            return client(cookie).get().uri("/api/sales/stats")
                .retrieve().bodyToMono(Map.class).block();
        } catch (Exception e) {
            return Map.of("todayRevenue", 0, "todayCount", 0);
        }
    }

    // ── Suppliers ──────────────────────────────────────────────────
    public List<SupplierDto> getAllSuppliers(String cookie) {
        return client(cookie).get().uri("/api/suppliers").retrieve()
            .bodyToFlux(SupplierDto.class).collectList().block();
    }
    public SupplierDto saveSupplier(Map<String, String> body, String cookie) {
        return post("/api/suppliers", body, SupplierDto.class, cookie);
    }
    public void deleteSupplier(Long id, String cookie) {
        delete("/api/suppliers/" + id, cookie);
    }

    // ── Categories ─────────────────────────────────────────────────
    public List<CategoryDto> getAllCategories(String cookie) {
        return client(cookie).get().uri("/api/categories").retrieve()
            .bodyToFlux(CategoryDto.class).collectList().block();
    }
    public CategoryDto saveCategory(Map<String, String> body, String cookie) {
        return post("/api/categories", body, CategoryDto.class, cookie);
    }
    public void deleteCategory(Long id, String cookie) {
        delete("/api/categories/" + id, cookie);
    }

    // ── Activity Log ───────────────────────────────────────────────
    public List<ActivityLogDto> getActivityLog(String cookie) {
        return client(cookie).get().uri("/api/activity").retrieve()
            .bodyToFlux(ActivityLogDto.class).collectList().block();
    }

    // ── Users ──────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getAllUsers(String cookie) {
        return client(cookie).get().uri("/api/users").retrieve()
            .bodyToFlux(Map.class)
            .map(m -> (Map<String, Object>) m)
            .collectList().block();
    }

    // ── Helpers ────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Map<String, Object> postForMap(String uri, Object body, String cookie) {
        try {
            return client(cookie).post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body).retrieve()
                .bodyToMono(Map.class)
                .map(m -> (Map<String, Object>) m)
                .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error " + e.getStatusCode().value()
                + ": " + e.getResponseBodyAsString());
        }
    }

    private <T> T post(String uri, Object body, Class<T> type, String cookie) {
        try {
            return client(cookie).post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON).bodyValue(body)
                .retrieve().bodyToMono(type).block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error " + e.getStatusCode().value()
                + ": " + e.getResponseBodyAsString());
        }
    }

    private <T> T put(String uri, Object body, Class<T> type, String cookie) {
        try {
            return client(cookie).put().uri(uri)
                .contentType(MediaType.APPLICATION_JSON).bodyValue(body)
                .retrieve().bodyToMono(type).block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error " + e.getStatusCode().value()
                + ": " + e.getResponseBodyAsString());
        }
    }

    private void delete(String uri, String cookie) {
        try {
            client(cookie).delete().uri(uri)
                .retrieve().toBodilessEntity().block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error " + e.getStatusCode().value()
                + ": " + e.getResponseBodyAsString());
        }
    }
}
