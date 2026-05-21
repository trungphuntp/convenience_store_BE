package com.store.convenience.filter;

import com.store.convenience.config.CustomUserDetails;
import com.store.convenience.dto.JwtUserDTO;
import com.store.convenience.utils.CookieHelper;
import com.store.convenience.utils.JWTHelper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

    private final CookieHelper cookieHelper;
    private final JWTHelper jWTHelper;

    private static final String KEY_VERSION_REDIS = "token:version:";

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/google",
            "/api/auth/google/callback",
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh",
            "/api/auth/logout"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getServletPath();

        if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = cookieHelper.getAccessToken(request).orElse(null);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            JwtUserDTO jwtUserDTO = jWTHelper.verifyAccessToken(token, KEY_VERSION_REDIS, response);

            List<GrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + jwtUserDTO.getRole())
            );

            CustomUserDetails userDetails = CustomUserDetails.builder()
                    .userId(jwtUserDTO.getUserId())
                    .authorities(authorities)
                    .build();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, "", authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (RuntimeException e) {
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, e.getMessage());
        }
    }

    private void sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String safeMessage = (message != null ? message : "Unauthorized").replace("\"", "\\\"");
        response.getWriter().write(
                "{\"code\":" + status + ",\"message\":\"" + safeMessage + "\",\"data\":null}"
        );
    }
}
