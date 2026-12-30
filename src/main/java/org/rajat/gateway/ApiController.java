package org.rajat.gateway;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearer")
public class ApiController {

    @GetMapping("/me")
    public Map<String, Object> me(Authentication a) {
        return Map.of("username", a.getName(), "roles", a.getAuthorities().toString());
    }

    @GetMapping("/admin/status")
    public Map<String, String> adminStatus() {
        return Map.of("status", "Admin access granted");
    }
}
