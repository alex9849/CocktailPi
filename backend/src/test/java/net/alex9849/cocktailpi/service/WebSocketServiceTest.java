package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.payload.dto.wifi.WifiDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** The WiFi state goes to each subscribed session, with the status only where that session may manage the WiFi. */
class WebSocketServiceTest {
    private static final WifiDto.Response.Update UPDATE = new WifiDto.Response.Update(
            new WifiDto.Response.Hotspot("CocktailPi-97E3", "abcd2345ef", null, false),
            new WifiDto.Response.Status(true, false, null, null, "10.42.0.1", false, null),
            List.of(new WifiDto.Response.KnownNetwork("id", "Home", false)));

    /** the rule for the test: the local sessions */
    private static final BiPredicate<Principal, DefaultUserService.Origin> LOCAL_ONLY =
            (user, origin) -> origin == DefaultUserService.Origin.LOCAL;

    @Test
    @SuppressWarnings("unchecked")
    void sendsTheWifiStatePerSession() {
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
        WebSocketService service = new WebSocketService();
        ReflectionTestUtils.setField(service, "simpMessagingTemplate", template);
        Principal guest = new UsernamePasswordAuthenticationToken("guest", null, List.of());

        // the same user at the machine and on a phone
        service.subscribeWifi("local", guest, DefaultUserService.Origin.LOCAL, () -> UPDATE, LOCAL_ONLY);
        service.subscribeWifi("remote", guest, DefaultUserService.Origin.REMOTE, () -> UPDATE, LOCAL_ONLY);
        service.removeSession("gone");
        service.broadcastWifi(UPDATE, LOCAL_ONLY);
        service.removeSession("remote");
        service.broadcastWifi(UPDATE, LOCAL_ONLY);

        ArgumentCaptor<Object> payloads = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Map<String, Object>> headers = ArgumentCaptor.forClass(Map.class);
        verify(template, times(5)).convertAndSendToUser(eq("guest"), eq(WebSocketService.WS_WIFI_DESTINATION),
                payloads.capture(), headers.capture());
        Map<String, Integer> statusesBySession = new HashMap<>();
        for (int i = 0; i < 5; i++) {
            String session = SimpMessageHeaderAccessor.getSessionId(headers.getAllValues().get(i));
            WifiDto.Response.Update sent = (WifiDto.Response.Update) payloads.getAllValues().get(i);
            assertThat(sent.getHotspot()).isEqualTo(UPDATE.getHotspot());
            assertThat(sent.getStatus() != null).isEqualTo(session.equals("local"));
            assertThat(sent.getKnown() != null).isEqualTo(session.equals("local"));
            statusesBySession.merge(session, 1, Integer::sum);
        }
        assertThat(statusesBySession).containsExactlyInAnyOrderEntriesOf(Map.of("local", 3, "remote", 2));
    }
}
