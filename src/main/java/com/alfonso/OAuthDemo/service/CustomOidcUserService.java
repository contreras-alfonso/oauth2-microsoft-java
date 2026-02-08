 package com.alfonso.OAuthDemo.service;

 import com.alfonso.OAuthDemo.model.User;
 import com.alfonso.OAuthDemo.repository.UserRepository;
 import lombok.RequiredArgsConstructor;
 import org.springframework.security.core.GrantedAuthority;
 import org.springframework.security.core.authority.SimpleGrantedAuthority;
 import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
 import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
 import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
 import org.springframework.security.oauth2.core.OAuth2Error;
 import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
 import org.springframework.security.oauth2.core.oidc.user.OidcUser;
 import org.springframework.stereotype.Service;

 import java.util.Collection;
 import java.util.List;

 @Service
 @RequiredArgsConstructor
 public class CustomOidcUserService extends OidcUserService {

     private final UserRepository userRepository;

     @Override
     public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {

         OidcUser oidcUser = super.loadUser(request);

         String email = oidcUser.getEmail();

         User user = userRepository.findByEmail(email)
                 .orElseThrow(() ->
                         new OAuth2AuthenticationException(
                                 new OAuth2Error("user_not_allowed"),
                                 "No tienes permisos para acceder a esta aplicación"
                         )
                 );

         if (!user.isEnabled()) {
             throw new OAuth2AuthenticationException(
                     new OAuth2Error("user_disabled"),
                     "Tu cuenta está deshabilitada"
             );
         }

         Collection<GrantedAuthority> authorities = List.of(
                 new SimpleGrantedAuthority("ROLE_" + user.getRole())
         );

         return new DefaultOidcUser(
                 authorities,
                 oidcUser.getIdToken(),
                 oidcUser.getUserInfo()
         );
     }
 }
