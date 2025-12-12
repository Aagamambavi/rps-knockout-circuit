package Project.Client;

import Project.Client.Interfaces.*;
import Project.Common.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/*
 * UCID: ama346
 * Date: 12/02/2025
 * Summary: Client modified for UI integration with event listeners
 */
public enum Client {
    INSTANCE;

    private Socket server = null;
    private ObjectOutputStream out = null;
    private ObjectInputStream in = null;
    private volatile boolean isRunning = false;
    private final ConcurrentHashMap<Long, User> knownClients = new ConcurrentHashMap<>();
    private User myUser = new User();
    private boolean isSpectator = false;
    private String currentRoom = "";

    private List<IConnectionEvents> connectionListeners = new ArrayList<>();
    private List<IMessageEvents> messageListeners = new ArrayList<>();
    private List<IRoomEvents> roomListeners = new ArrayList<>();
    private List<IClientEvents> clientListeners = new ArrayList<>();
    private List<IReadyEvent> readyListeners = new ArrayList<>();
    private List<IPhaseEvent> phaseListeners = new ArrayList<>();
    private List<ITimeEvents> timeListeners = new ArrayList<>();
    private List<IEliminatedEvent> eliminatedListeners = new ArrayList<>();
    private List<IGameSettingsEvent> gameSettingsListeners = new ArrayList<>();
    private List<IAwayEvent> awayListeners = new ArrayList<>();

    private Client() {
        System.out.println("Client Created");
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Register callback for all event types
     */
    public void registerCallback(Object listener) {
        if (listener instanceof IConnectionEvents) {
            connectionListeners.add((IConnectionEvents) listener);
        }
        if (listener instanceof IMessageEvents) {
            messageListeners.add((IMessageEvents) listener);
        }
        if (listener instanceof IRoomEvents) {
            roomListeners.add((IRoomEvents) listener);
        }
        if (listener instanceof IClientEvents) {
            clientListeners.add((IClientEvents) listener);
        }
        if (listener instanceof IReadyEvent) {
            readyListeners.add((IReadyEvent) listener);
        }
        if (listener instanceof IPhaseEvent) {
            phaseListeners.add((IPhaseEvent) listener);
        }
        if (listener instanceof ITimeEvents) {
            timeListeners.add((ITimeEvents) listener);
        }
        if (listener instanceof IEliminatedEvent) {
            eliminatedListeners.add((IEliminatedEvent) listener);
        }
        if (listener instanceof IGameSettingsEvent) {
            gameSettingsListeners.add((IGameSettingsEvent) listener);
        }
        if (listener instanceof IAwayEvent) {
            awayListeners.add((IAwayEvent) listener);
        }
    }

    public boolean isConnected() {
        if (server == null) {
            return false;
        }
        return server.isConnected() && !server.isClosed() && !server.isInputShutdown() && !server.isOutputShutdown();
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Connect to server with username
     */
    public boolean connect(String address, int port, String username, boolean isSpectator) {
        myUser.setClientName(username);
        try {
        this.isSpectator = isSpectator;
            server = new Socket(address, port);
            out = new ObjectOutputStream(server.getOutputStream());
            in = new ObjectInputStream(server.getInputStream());
            isRunning = true;
            System.out.println("Client connected to " + address + ":" + port);
            
            CompletableFuture.runAsync(this::listenToServer);
            
            sendConnect(isSpectator);
            
            return true;
        } catch (UnknownHostException e) {
            System.err.println("Unknown host: " + address);
            return false;
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
            return false;
        }
    }

    // Backward compatibility - defaults to not spectator
    public boolean connect(String address, int port, String username) {
        return connect(address, port, username, false);
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Disconnect from server
     */
    public void sendDisconnect() throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.DISCONNECT);
        sendToServer(payload);
        cleanup();
    }

    private void cleanup() {
        isRunning = false;
        try {
            if (out != null) {
                out.close();
            }
            if (in != null) {
                in.close();
            }
            if (server != null) {
                server.close();
            }
        } catch (IOException e) {
            System.err.println("Cleanup error: " + e.getMessage());
        }
        
        long clientId = myUser.getClientId();
        
        for (IConnectionEvents listener : connectionListeners) {
            listener.onClientDisconnect(clientId);
        }
        
        myUser.reset();
    }

    private void listenToServer() {
        try {
            while (isRunning) {
                Payload payload = (Payload) in.readObject();
                if (payload != null) {
                    processPayload(payload);
                }
            }
        } catch (Exception e) {
            if (isRunning) {
                System.err.println("Connection lost: " + e.getMessage());
            }
        } finally {
            cleanup();
        }
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Process incoming payloads from server
     */
    private void processPayload(Payload payload) {
        System.out.println("Received payload: " + payload.getPayloadType());
        
        switch (payload.getPayloadType()) {
            case CLIENT_ID:
                handleClientId((ConnectionPayload) payload);
                break;
            case SYNC_CLIENT:
            case ROOM_JOIN:
                handleClientSync((ConnectionPayload) payload);
                break;
            case ROOM_LEAVE:
                handleClientLeave((ConnectionPayload) payload);
                break;
            case MESSAGE:
                handleMessage(payload);
                break;
            case DISCONNECT:
                handleDisconnect(payload);
                break;
            case READY:
            case SYNC_READY:
                handleReady((ReadyPayload) payload);
                break;
            case RESET_READY:
                handleResetReady();
                break;
            case PHASE:
                handlePhase(payload);
                break;
            case TIMER:
                handleTimer(payload);
                break;
            case ELIMINATED:
                handleEliminated(payload);
                break;
            case GAME_SETTINGS:
                handleGameSettings((GameSettingsPayload) payload);
                break;
            case AWAY:
                handleAway(payload);
                break;
            default:
                System.out.println("Unknown payload type: " + payload.getPayloadType());
                break;
        }
    }

    private void handleClientId(ConnectionPayload payload) {
        myUser.setClientId(payload.getClientId());
        if (payload.getClientName() != null && !payload.getClientName().isEmpty()) {
            myUser.setClientName(payload.getClientName());
        }
        System.out.println("My client info: " + myUser.getDisplayName());
        
        for (IConnectionEvents listener : connectionListeners) {
            listener.onReceiveClientId(myUser.getClientId());
        }
    }

    private void handleClientSync(ConnectionPayload payload) {
        User user = new User();
        user.setClientId(payload.getClientId());
        user.setClientName(payload.getClientName());
        knownClients.put(user.getClientId(), user);
        
        for (IRoomEvents listener : roomListeners) {
            listener.onRoomAction(user.getClientId(), currentRoom, true, false);
        }
    }

    private void handleClientLeave(ConnectionPayload payload) {
        User user = knownClients.remove(payload.getClientId());
        
        for (IRoomEvents listener : roomListeners) {
            listener.onRoomAction(payload.getClientId(), currentRoom, false, false);
        }
    }

    private void handleMessage(Payload payload) {
        for (IMessageEvents listener : messageListeners) {
            listener.onMessageReceive(payload.getClientId(), payload.getMessage());
        }
    }

    private void handleDisconnect(Payload payload) {
        knownClients.remove(payload.getClientId());
        for (IConnectionEvents listener : connectionListeners) {
            listener.onClientDisconnect(payload.getClientId());
        }
    }

    private void handleReady(ReadyPayload payload) {
        for (IReadyEvent listener : readyListeners) {
            listener.onReceiveReady(payload.getClientId(), payload.isReady(), false);
        }
    }

    private void handleResetReady() {
        for (IReadyEvent listener : readyListeners) {
            listener.onReceiveReady(Constants.DEFAULT_CLIENT_ID, false, false);
        }
    }

    private void handlePhase(Payload payload) {
        String phaseName = payload.getMessage();
        Phase phase = Phase.valueOf(phaseName);
        for (IPhaseEvent listener : phaseListeners) {
            listener.onReceivePhase(phase);
        }
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Handle timer updates from server for UI display
     */
    private void handleTimer(Payload payload) {
        String message = payload.getMessage();
        try {
            int time = Integer.parseInt(message);
            for (ITimeEvents listener : timeListeners) {
                listener.onTimerUpdate(TimerType.ROUND, time);
            }
        } catch (NumberFormatException e) {
            System.err.println("Invalid timer value: " + message);
        }
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Handle elimination status updates from server
     */
    private void handleEliminated(Payload payload) {
        long clientId = payload.getClientId();
        boolean eliminated = Boolean.parseBoolean(payload.getMessage());
        for (IEliminatedEvent listener : eliminatedListeners) {
            listener.onEliminatedUpdate(clientId, eliminated);
        }
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Handle game settings updates from server
     */
    private void handleGameSettings(GameSettingsPayload payload) {
        for (IGameSettingsEvent listener : gameSettingsListeners) {
            listener.onGameSettingsUpdate(payload.getSettings());
        }
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Handle away status updates from server
     */
    private void handleAway(Payload payload) {
        long clientId = payload.getClientId();
        boolean isAway = Boolean.parseBoolean(payload.getMessage());
        for (IAwayEvent listener : awayListeners) {
            listener.onAwayUpdate(clientId, isAway);
        }
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Send chat message
     */
    public void sendMessage(String message) throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.MESSAGE);
        payload.setMessage(message);
        sendToServer(payload);
    }

    private void sendConnect(boolean isSpectator) throws IOException {
        ConnectionPayload payload = new ConnectionPayload();
        payload.setPayloadType(PayloadType.CLIENT_CONNECT);
        payload.setClientName(myUser.getClientName());
        payload.setSpectator(isSpectator);
        sendToServer(payload);
    }

    // Backward compatibility
    private void sendConnect() throws IOException {
        sendConnect(false);
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Send ready status
     */
    public void sendReady() throws IOException {
        ReadyPayload payload = new ReadyPayload();
        payload.setReady(true);
        sendToServer(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Send RPS choice
     */
    public void sendPick(String choice) throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.PICK);
        payload.setMessage(choice);
        sendToServer(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Send game settings to server
     */
    public void sendGameSettings(GameSettings settings) throws IOException {
        GameSettingsPayload payload = new GameSettingsPayload();
        payload.setSettings(settings);
        sendToServer(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Toggle away status
     */
    public void sendAway() throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.AWAY);
        sendToServer(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Send room action
     */
    public void sendRoomAction(String roomName, RoomAction action) throws IOException {
        Payload payload = new Payload();
        switch (action) {
            case CREATE:
                payload.setPayloadType(PayloadType.ROOM_CREATE);
                currentRoom = roomName;
                break;
            case JOIN:
                payload.setPayloadType(PayloadType.ROOM_JOIN);
                currentRoom = roomName;
                break;
            case LEAVE:
                payload.setPayloadType(PayloadType.ROOM_LEAVE);
                currentRoom = Constants.LOBBY;
                break;
            case LIST:
                payload.setPayloadType(PayloadType.ROOM_LIST);
                break;
        }
        payload.setMessage(roomName);
        sendToServer(payload);
        
        if (action == RoomAction.JOIN || action == RoomAction.CREATE) {
            for (IRoomEvents listener : roomListeners) {
                listener.onReceiveRoomList(new ArrayList<>(), "Joined " + roomName);
            }
        }
    }

    public void sendDoTurn(String data) throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.MESSAGE);
        payload.setMessage(data);
        sendToServer(payload);
    }

    private void sendToServer(Payload payload) throws IOException {
        if (!isConnected()) {
            throw new IOException("Not connected to server");
        }
        out.writeObject(payload);
        out.flush();
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Check if client is spectator
     */
    public boolean isSpectator() {
        return isSpectator;
    }

    public User getMyUser() {
        return myUser;
    }

    public boolean isMyClientIdSet() {
        return myUser.getClientId() != Constants.DEFAULT_CLIENT_ID;
    }

    public boolean isMyClientId(long clientId) {
        return myUser.getClientId() == clientId;
    }

    public String getDisplayNameFromId(long clientId) {
        if (isMyClientId(clientId)) {
            return myUser.getDisplayName();
        }
        User user = knownClients.get(clientId);
        if (user != null) {
            return user.getDisplayName();
        }
        return "Unknown#" + clientId;
    }

    public List<User> getKnownClients() {
        return new ArrayList<>(knownClients.values());
    }
}