package com.alfonso.OAuthDemo.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        String code = "unknown_error";
        String message = "Error de autenticación";

        if (exception instanceof OAuth2AuthenticationException oauthEx) {
            code = oauthEx.getError().getErrorCode();
            message = oauthEx.getMessage();
        }

        String value = URLEncoder.encode(code + "|" + message, StandardCharsets.UTF_8);

        response.addHeader(
                "Set-Cookie",
                "oauth_error=" + value +
                        "; Path=/" +
                        "; Max-Age=10" +
                        "; SameSite=None" +
                        "; Secure"
        );

        response.sendRedirect("http://localhost:9000");
    }

}

