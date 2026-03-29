package com.roomsync.user.infrastructure;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@Slf4j
public class GeoIpClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String apiUrl;

    public GeoIpClient(@Value("${GEOIP_API_URL:http://ip-api.com/json}") String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public GeoIpResult detect(String ip) {
        try {
            // For local dev where ip might be 0:0:0:0:0:0:0:1 or 127.0.0.1
            if ("0:0:0:0:0:0:0:1".equals(ip) || "127.0.0.1".equals(ip) || ip == null) {
                return defaultResult();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(apiUrl + "/" + ip, Map.class);
            if (response != null && "success".equals(response.get("status"))) {
                return new GeoIpResult(
                        (String) response.get("country"),
                        (String) response.get("countryCode"),
                        resolveCurrencyCode((String) response.get("countryCode")),
                        resolveCurrencySymbol((String) response.get("countryCode"))
                );
            }
        } catch (Exception e) {
            log.warn("GeoIP detection failed for IP {}: {}", ip, e.getMessage());
        }
        return defaultResult();
    }

    private GeoIpResult defaultResult() {
        return new GeoIpResult("Nigeria", "NG", "NGN", "₦");
    }

    private String resolveCurrencyCode(String countryCode) {
        if ("NG".equalsIgnoreCase(countryCode)) return "NGN";
        if ("GH".equalsIgnoreCase(countryCode)) return "GHS";
        if ("KE".equalsIgnoreCase(countryCode)) return "KES";
        if ("ZA".equalsIgnoreCase(countryCode)) return "ZAR";
        return "USD";
    }

    private String resolveCurrencySymbol(String countryCode) {
        if ("NG".equalsIgnoreCase(countryCode)) return "₦";
        if ("GH".equalsIgnoreCase(countryCode)) return "₵";
        if ("KE".equalsIgnoreCase(countryCode)) return "KSh";
        if ("ZA".equalsIgnoreCase(countryCode)) return "R";
        return "$";
    }

    public record GeoIpResult(String countryName, String countryCode, String currencyCode, String currencySymbol) {}
}
