package net.alex9849.cocktailpi.endpoints;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import net.alex9849.cocktailpi.payload.dto.wifi.WifiDto;
import net.alex9849.cocktailpi.service.wifi.WifiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Admins, and while the hotspot runs also the default user at the machine (see {@link WifiService#mayManage}): checked
 * in code, as the rule depends on the request. The state (hotspot, status, saved networks) comes over the WebSocket
 * ({@link net.alex9849.cocktailpi.service.WebSocketService#WS_WIFI_DESTINATION}), actions answer with the status.
 */
@RestController
@RequestMapping("/api/wifi/")
public class WifiEndpoint {

    @Autowired
    private WifiService wifiService;

    @RequestMapping(value = "networks", method = RequestMethod.GET)
    public ResponseEntity<?> scan(Authentication authentication, HttpServletRequest request) {
        checkAccess(authentication, request);
        return ResponseEntity.ok(wifiService.scan());
    }

    @RequestMapping(value = "known/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> forget(@PathVariable String id, Authentication authentication, HttpServletRequest request) {
        checkAccess(authentication, request);
        wifiService.forget(id);
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "connect", method = RequestMethod.POST)
    public ResponseEntity<?> connect(@Valid @RequestBody WifiDto.Request.Connect dto, Authentication authentication,
                                     HttpServletRequest request) {
        checkAccess(authentication, request);
        wifiService.connect(dto.getSsid(), dto.getPassword());
        return ResponseEntity.ok(wifiService.getStatus());
    }

    @RequestMapping(value = "hotspot", method = RequestMethod.PUT)
    public ResponseEntity<?> startHotspot(Authentication authentication, HttpServletRequest request) {
        checkAccess(authentication, request);
        wifiService.startHotspot();
        return ResponseEntity.ok(wifiService.getStatus());
    }

    @RequestMapping(value = "hotspot", method = RequestMethod.DELETE)
    public ResponseEntity<?> stopHotspot(Authentication authentication, HttpServletRequest request) {
        checkAccess(authentication, request);
        wifiService.stopHotspot();
        return ResponseEntity.ok(wifiService.getStatus());
    }

    @RequestMapping(value = "hotspot/password", method = RequestMethod.DELETE)
    public ResponseEntity<?> resetHotspotPassword(Authentication authentication, HttpServletRequest request) {
        checkAccess(authentication, request);
        wifiService.resetHotspotPassword();
        return ResponseEntity.ok(wifiService.getStatus());
    }

    private void checkAccess(Authentication authentication, HttpServletRequest request) {
        if (!wifiService.mayManage(authentication, request)) {
            throw new AccessDeniedException("Access Denied");
        }
    }
}
