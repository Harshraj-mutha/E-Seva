package com.app.product.filter;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.app.product.utils.JwtUtils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class JwtauthenticationFilter extends OncePerRequestFilter {
	
	private JwtUtils jwtUtils;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authHeader = request.getHeader("Authorization");
		if(authHeader ==null || !authHeader.startsWith("Bearer ")) {
			log.warn("Rejected request: no bearer token");
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
		String token = authHeader.substring(7);

		Claims claims;
		try {
			// Verifies the signature and expiry; throws for malformed, tampered or expired tokens
			claims = jwtUtils.getClaims(token);
		} catch (JwtException ex) {
			log.warn("Rejected request: invalid token ({})", ex.getMessage());
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
        String username = claims.getSubject(); 
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                username,
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
            );

        SecurityContextHolder.getContext().setAuthentication(authentication);
		 filterChain.doFilter(request, response);
		
		
	}

}
