package com.alfonso.OAuthDemo.filter;

import com.alfonso.OAuthDemo.dto.Error;
import com.alfonso.OAuthDemo.model.User;
import com.alfonso.OAuthDemo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class UserEnabledFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public UserEnabledFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof OidcUser oidcUser) {
            String email = oidcUser.getEmail();
            User user = userRepository.findByEmail(email)
                    .orElse(null);

            if (user == null || !user.isEnabled()) {

                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");

                Error error = new Error("user_disabled", "Tu cuenta se encuentra deshabilitada.");

                ObjectMapper mapper = new ObjectMapper();
                response.getWriter().write(mapper.writeValueAsString(error));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}