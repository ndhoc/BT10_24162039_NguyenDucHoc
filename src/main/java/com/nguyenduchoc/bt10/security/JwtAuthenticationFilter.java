package com.nguyenduchoc.bt10.security;

import com.nguyenduchoc.bt10.service.JwtService;
import com.nguyenduchoc.bt10.service.TokenManager;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService tokens;
    private final UserDetailsService users;
    private final TokenManager sessions;

    public JwtAuthenticationFilter(JwtService tokens, UserDetailsService users, TokenManager sessions) {
        this.tokens = tokens;
        this.users = users;
        this.sessions = sessions;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/auth/login") || path.equals("/auth/signup")
                || path.equals("/auth/refresh") || path.equals("/auth/revoke");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                JwtService.VerifiedAccess access = tokens.verifyAccess(header.substring(7));
                if (!sessions.isAccessActive(access.jti(), access.email())) throw new IllegalArgumentException("Revoked token");
                var details = users.loadUserByUsername(access.email());
                if (!details.isEnabled() || !details.isAccountNonLocked()) throw new IllegalArgumentException("Account disabled");
                var authentication = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired bearer token");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}

