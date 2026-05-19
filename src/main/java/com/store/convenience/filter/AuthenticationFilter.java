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
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {
    private final CookieHelper cookieHelper;

    /***
     * Key redis note
     */
    //    token:version:{userId} = giá trị version token
    private final String keyVersionRedis = "token:version:";
    private final JWTHelper jWTHelper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String path = request.getServletPath();
        if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
        }
        String token = cookieHelper.getAccessToken(request).orElse(null);

        // Không có token coi như chưa login
        if (token == null) {
            filterChain.doFilter(request, response);
        }

        JwtUserDTO jwtUserDTO = jWTHelper.verifyAccessToken(token, keyVersionRedis, response);
        if (jwtUserDTO != null) {
            List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
            GrantedAuthority grantedAuthority = new SimpleGrantedAuthority("ROLE_" + jwtUserDTO.getRole());
            grantedAuthorities.add(grantedAuthority);


            CustomUserDetails customUserDetails = CustomUserDetails.builder()
                    .userId(jwtUserDTO.getUserId())
                    .authorities(grantedAuthorities)
                    .build();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(customUserDetails, "", grantedAuthorities);

            SecurityContext securityContext = SecurityContextHolder.getContext();
            securityContext.setAuthentication(authentication);

        } else {
            throw new RuntimeException("Token không hợp lệ");
        }


    }


    /**
     * Public APIs – KHÔNG cần JWT
     */
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/google",
            "/api/auth/google/callback",
            "/api/auth/login",
            "/api/auth/register"
    );
}
