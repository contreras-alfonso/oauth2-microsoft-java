package com.alfonso.OAuthDemo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {
    @GetMapping("/public")
    public String publicApi() {
        return "This is a public API";
    }

    @GetMapping("/private")
    public String privateApi() {
        return "This is a PRIVATE API, AUTHENTICATED";
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {

        OidcUser principal = (OidcUser) authentication.getPrincipal();

        return Map.of(
                "email", principal.getEmail(),
                "roles", authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String adminPanel() {
        return "solo admins";
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public String userPanel() {
        return "solo users";
    }

}
