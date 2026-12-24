package com.app.order.filter;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.app.order.security.AuthUser;
import com.app.order.util.JwtUtils;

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
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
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
		Integer userId = claims.get("userId", Integer.class);
		if (userId == null) {
			// Token issued before auth-service added the claim: the user has to log in again
			log.warn("Rejected request: token has no userId claim");
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
		AuthUser authUser = new AuthUser(userId, claims.getSubject());
		UsernamePasswordAuthenticationToken authentication =
			new UsernamePasswordAuthenticationToken(
				authUser, // principal: who the user is
				token,    // credentials: the raw token, forwarded to product-service by FeignSecurityConfig
				Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
			);

        SecurityContextHolder.getContext().setAuthentication(authentication);
		 filterChain.doFilter(request, response);
		
	}

}
