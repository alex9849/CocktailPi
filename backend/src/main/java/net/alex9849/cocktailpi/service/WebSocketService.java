package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.cocktail.CocktailProgress;
import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import net.alex9849.cocktailpi.model.eventaction.EventActionInformation;
import net.alex9849.cocktailpi.model.eventaction.RunningAction;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.PumpJobState;
import net.alex9849.cocktailpi.model.system.DispensingAreaState;
import net.alex9849.cocktailpi.payload.dto.cocktail.CocktailProgressDto;
import net.alex9849.cocktailpi.payload.dto.cocktail.OrderQueueEntryDto;
import net.alex9849.cocktailpi.payload.dto.eventaction.EventActionDto;
import net.alex9849.cocktailpi.payload.dto.pump.PumpDto;
import net.alex9849.cocktailpi.payload.dto.wifi.WifiDto;
import net.alex9849.cocktailpi.payload.response.DispensingAreaStateDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Controller
@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private SimpUserRegistry simpUserRegistry;

    public static final String WS_COCKTAIL_DESTINATION = "/topic/cocktailprogress";
    public static final String WS_PUMP_LAYOUT_DESTINATION = "/topic/pump/layout";
    public static final String WS_ACTIONS_STATUS_DESTINATION = "/topic/eventactionstatus";
    public static final String WS_ACTIONS_LOG_DESTINATION = "/topic/eventactionlog";
    public static final String WS_DISPENSING_AREA = "/topic/dispensingarea";
    public static final String WS_PUMP_RUNNING_STATE_DESTINATION = "/topic/pump/runningstate";
    public static final String WS_UI_STATE_INFOS =  "/topic/uistateinfos";
    public static final String WS_WIFI_DESTINATION = "/topic/wifi";
    public static final String WS_ORDER_QUEUE_DESTINATION = "/topic/orderqueue";

    public synchronized void broadcastCurrentCocktailProgress(@Nullable CocktailProgress cocktailprogress) {
        Object cocktailprogressDto = "DELETE";
        if(cocktailprogress != null) {
            cocktailprogressDto = new CocktailProgressDto.Response.Detailed(cocktailprogress);
        }
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_COCKTAIL_DESTINATION, cocktailprogressDto);
        }
    }

    public synchronized void sendCurrentCocktailProgessToUser(@Nullable CocktailProgress cocktailProgress, String name) {
        Object cocktailProgressDto = "DELETE";
        if(cocktailProgress != null) {
            cocktailProgressDto = new CocktailProgressDto.Response.Detailed(cocktailProgress);
        }
        simpMessagingTemplate.convertAndSendToUser(name, WS_COCKTAIL_DESTINATION, cocktailProgressDto);
    }

    public synchronized void invalidateRecipeScrollCaches() {
        String message = "INVALIDATE_CACHED_RECIPES";
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_UI_STATE_INFOS, message);
        }
    }

    /** The clients reload the global settings (e.g. the event mode changed) and their recipes. */
    public synchronized void invalidateGlobalSettings() {
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_UI_STATE_INFOS, "INVALIDATE_GLOBAL_SETTINGS");
        }
    }

    public synchronized void broadcastOrderQueue(List<OrderQueueEntry> queue) {
        for (SimpUser user : simpUserRegistry.getUsers()) {
            sendOrderQueueToUser(queue, user.getName());
        }
    }

    public synchronized void sendOrderQueueToUser(List<OrderQueueEntry> queue, String username) {
        simpMessagingTemplate.convertAndSendToUser(username, WS_ORDER_QUEUE_DESTINATION,
                queue.stream().map(OrderQueueEntryDto.Response.Detailed::new).toList());
    }

    public synchronized void broadcastPumpLayout(List<Pump> pumps) {
        List<PumpDto.Response.Detailed> pumpDtos = pumps.stream().map(PumpDto.Response.Detailed::toDto).collect(Collectors.toList());
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_PUMP_LAYOUT_DESTINATION, pumpDtos);
        }
    }

    public synchronized void sendPumpLayoutToUser(List<Pump> pumps, String username) {
        simpMessagingTemplate.convertAndSendToUser(username, WS_PUMP_LAYOUT_DESTINATION,
                pumps.stream().map(PumpDto.Response.Detailed::toDto).collect(Collectors.toList()));
    }

    public synchronized void broadcastRunningEventActionsStatus(List<EventActionInformation> eai) {
        List<EventActionDto.Response.RunInformation> pumpDtos = eai.stream()
                .map(EventActionDto.Response.RunInformation::new).collect(Collectors.toList());
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_ACTIONS_STATUS_DESTINATION, pumpDtos);
        }
    }

    public synchronized void sendRunningEventActionsStatusToUser(List<EventActionInformation> eai, String username) {
        simpMessagingTemplate.convertAndSendToUser(username, WS_ACTIONS_STATUS_DESTINATION,
                eai.stream().map(EventActionDto.Response.RunInformation::new).collect(Collectors.toList()));
    }

    public synchronized void broadcastClearEventActionLog(long runningActionId) {
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_ACTIONS_LOG_DESTINATION + "/" + runningActionId, "DELETE");
        }
    }
    public synchronized void broadcastEventActionLog(long runningActionId, List<RunningAction.LogEntry> logEntries) {
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_ACTIONS_LOG_DESTINATION + "/" + runningActionId, logEntries);
        }
    }

    public synchronized void sendEventActionLogToUser(long runningActionId, List<RunningAction.LogEntry> logEntries, String username) {
        simpMessagingTemplate.convertAndSendToUser(username, WS_ACTIONS_LOG_DESTINATION + "/" + runningActionId,
                logEntries);
    }

    public synchronized void sendPumpRunningStateToUser(long pumpId, PumpJobState runningState, String username) {
        simpMessagingTemplate.convertAndSendToUser(username, WS_PUMP_RUNNING_STATE_DESTINATION + "/" + pumpId,
                runningState);
    }


    public synchronized void broadcastPumpRunningState(long pumpId, PumpJobState runningState) {
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            simpMessagingTemplate.convertAndSendToUser(username, WS_PUMP_RUNNING_STATE_DESTINATION + "/" + pumpId, runningState);
        }
    }

    public synchronized void sendDetectedGlassToUser(DispensingAreaState dispensingAreaState, String username) {
        DispensingAreaStateDto dto = new DispensingAreaStateDto(dispensingAreaState);
        simpMessagingTemplate.convertAndSendToUser(username, WS_DISPENSING_AREA, dto);
    }

    public void broadcastDetectedGlass(DispensingAreaState dispensingAreaState) {
        List<String> subscribers = simpUserRegistry.getUsers().stream()
                .map(SimpUser::getName).toList();
        for(String username : subscribers) {
            sendDetectedGlassToUser(dispensingAreaState, username);
        }
    }

    /** A WebSocket session subscribed to the WiFi state: who it is and where it connects from */
    record WifiSubscriber(String sessionId, Principal user, DefaultUserService.Origin origin) {
    }

    /** By session id: the rule who sees the WiFi status is per session (its origin), not per user */
    private final Map<String, WifiSubscriber> wifiSubscribers = new ConcurrentHashMap<>();

    /**
     * Registers the session and sends it the current WiFi state.
     * @param update must not wait for the WiFi service (it is called while sends are serialized)
     */
    public synchronized void subscribeWifi(String sessionId, Principal user, DefaultUserService.Origin origin,
                                           Supplier<WifiDto.Response.Update> update,
                                           BiPredicate<Principal, DefaultUserService.Origin> mayManage) {
        if (user == null) {
            return;
        }
        WifiSubscriber subscriber = new WifiSubscriber(sessionId, user, origin);
        wifiSubscribers.put(sessionId, subscriber);
        sendWifi(subscriber, update.get(), mayManage);
    }

    public void removeSession(String sessionId) {
        wifiSubscribers.remove(sessionId);
    }

    /** To every subscribed session: the status and the saved networks only where the session may manage the WiFi */
    public synchronized void broadcastWifi(WifiDto.Response.Update update,
                                           BiPredicate<Principal, DefaultUserService.Origin> mayManage) {
        for (WifiSubscriber subscriber : wifiSubscribers.values()) {
            sendWifi(subscriber, update, mayManage);
        }
    }

    private void sendWifi(WifiSubscriber subscriber, WifiDto.Response.Update update,
                          BiPredicate<Principal, DefaultUserService.Origin> mayManage) {
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headers.setSessionId(subscriber.sessionId());
        headers.setLeaveMutable(true);
        simpMessagingTemplate.convertAndSendToUser(subscriber.user().getName(), WS_WIFI_DESTINATION,
                update.forUser(mayManage.test(subscriber.user(), subscriber.origin())), headers.getMessageHeaders());
    }
}
