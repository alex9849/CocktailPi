package net.alex9849.cocktailpi.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WebSocketServiceTest {

    @Test
    void recognizesAdminsByTheirAuthority() {
        assertThat(WebSocketService.isAdmin(new UsernamePasswordAuthenticationToken("admin", null,
                List.of(new SimpleGrantedAuthority("USER"), new SimpleGrantedAuthority("ADMIN"))))).isTrue();
        assertThat(WebSocketService.isAdmin(new UsernamePasswordAuthenticationToken("user", null,
                List.of(new SimpleGrantedAuthority("USER"), new SimpleGrantedAuthority("DEFAULT_USER_SESSION"))))).isFalse();
        assertThat(WebSocketService.isAdmin(() -> "anonymous")).isFalse();
    }
}
