package net.alex9849.cocktailpi.payload.dto.wifi;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WifiDto {
    private interface Id { String getId(); }
    private interface Ssid { @NotBlank @Size(max = 32) String getSsid(); }
    /** WPA: 8 - 63 characters, null: open network or the stored password */
    private interface Password { @Size(min = 8, max = 63) String getPassword(); }
    private interface Signal { Integer getSignal(); }
    private interface Active { boolean isActive(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Request {
        @Getter @Setter @EqualsAndHashCode
        public static class Connect implements Ssid, Password {
            String ssid;
            String password;
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Response {
        @Getter @Setter @EqualsAndHashCode @AllArgsConstructor
        public static class Status implements Ssid, Signal {
            boolean available;
            boolean wifiConnected;
            String ssid;
            Integer signal;
            String wifiIp;
            boolean lanConnected;
            String lanIp;
        }

        @Getter @Setter @EqualsAndHashCode @AllArgsConstructor
        public static class Network implements Ssid, Signal, Active {
            String ssid;
            Integer signal;
            boolean secured;
            boolean active;
        }

        @Getter @Setter @EqualsAndHashCode @AllArgsConstructor
        public static class KnownNetwork implements Id, Ssid, Active {
            String id;
            String ssid;
            boolean active;
        }

        /** Public while it runs: whoever reaches the machine is on the hotspot or at the machine anyway. */
        @Getter @Setter @EqualsAndHashCode @AllArgsConstructor
        public static class Hotspot implements Ssid, Password {
            String ssid;
            String password;
            String setupUrl;
            boolean manual;
            boolean canManage;
        }
    }
}
