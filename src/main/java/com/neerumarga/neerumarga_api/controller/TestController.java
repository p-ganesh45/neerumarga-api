
package com.neerumarga.neerumarga_api.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    // Accessible to any authenticated user
    @GetMapping("/protected")
    public String protectedApi(Authentication authentication) {
        return "Welcome " + authentication.getName()
                + "! JWT Authentication Successful.";
    }

    // Accessible only to FARMER
    @GetMapping("/farmer")
    @PreAuthorize("hasRole('FARMER')")
    public String farmerApi() {
        return "Welcome Farmer! You can access farmer services.";
    }

    // Accessible only to ADMIN
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminApi() {
        return "Welcome Admin! You can access admin services.";
    }
}
