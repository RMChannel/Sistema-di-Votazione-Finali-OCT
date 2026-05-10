package com.oct.votazionev3.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@Controller
public class DomainExtractorController {
    private String extractSubdomain(HttpServletRequest request) {
        String host = request.getServerName();

        // Gestione per localhost o IP diretti
        if (host == null || host.equals("localhost") || host.matches(".*\\d$")) {
            return ""; // O null, a seconda della tua logica
        }

        String[] parts = host.split("\\.");

        if (parts.length >= 3) {
            return parts[0];
        }

        return "";
    }

    @RestController
    public class SubdomainController {

        @GetMapping("/api/config/subdomain")
        public Map<String, String> getSubdomain(HttpServletRequest request) {
            String subdomain = extractSubdomain(request);
            return Collections.singletonMap("subdomain", subdomain);
        }
    }
}
