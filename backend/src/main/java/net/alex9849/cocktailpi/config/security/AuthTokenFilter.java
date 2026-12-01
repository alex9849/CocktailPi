package net.alex9849.cocktailpi.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.alex9849.cocktailpi.config.JwtUtils;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.service.DefaultUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AuthTokenFilter extends OncePerRequestFilter {
    /** Extra authority of a password-less session: a request without token is the active default user. */
    public static final String DEFAULT_USER_SESSION = "DEFAULT_USER_SESSION";

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private DefaultUserService defaultUserService;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");
            String jwt = jwtUtils.parseJwt(header);
            UsernamePasswordAuthenticationToken authentication = null;
            // Not the websocket handshake: browsers can't send a header there. It stays anonymous and the STOMP CONNECT
            // decides (WebSocketAuthenticationConfig), otherwise an invalid token would end up as the default user.
            if (!StringUtils.hasText(header) && !request.getServletPath().startsWith("/websocket/")) {
                authentication = defaultUserAuthentication(defaultUserService, defaultUserService.originOf(request));
            } else if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                long userId = jwtUtils.getUserIdFromJwtToken(jwt);

                User user = userDetailsService.loadUserById(userId);
                authentication = new UsernamePasswordAuthenticationToken(
                        user, null, user.getAuthorities());
            }
            if (authentication != null) {
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e);
        }

        filterChain.doFilter(request, response);
    }

    /** @return a password-less session of the active default user of the origin or null if there is none */
    public static UsernamePasswordAuthenticationToken defaultUserAuthentication(DefaultUserService defaultUserService,
                                                                                DefaultUserService.Origin origin) {
        return defaultUserService.getActiveDefaultUser(origin).map(user -> {
            List<GrantedAuthority> authorities = new ArrayList<>(user.getAuthorities());
            authorities.add(new SimpleGrantedAuthority(DEFAULT_USER_SESSION));
            return new UsernamePasswordAuthenticationToken(user, null, authorities);
        }).orElse(null);
    }
}
