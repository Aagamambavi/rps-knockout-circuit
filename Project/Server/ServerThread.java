package Project.Server;

import Project.Common.ConnectionPayload;
import Project.Common.Constants;
import Project.Common.GameSettings;
import Project.Common.GameSettingsPayload;
import Project.Common.Payload;
import Project.Common.PayloadType;
import Project.Common.Phase;
import Project.Common.ReadyPayload;
import Project.Common.RoomAction;
import Project.Common.TextFX;
import Project.Common.TextFX.Color;
import java.net.Socket;
import java.util.Objects;
import java.util.function.Consumer;

public class ServerThread extends BaseServerThread {
    /*
     * UCID: ama346
     * Date: 11/26/2025
     * Summary: ServerThread updated with game-related fields and methods
     * for tracking ready status, RPS choices, points, and elimination status
     */
    
    private Consumer<ServerThread> onInitializationComplete;
    private boolean isReady = false;
    private String currentChoice = null;
    private String lastChoice = null;
    private int points = 0;
    private boolean isEliminated = false;
    private boolean isAway = false;
    private boolean isSpectator = false;

    protected void info(String message) {
        System.out.println(TextFX.colorize(String.format("Thread[%s]: %s", this.getClientId(), message), Color.CYAN));
    }

    protected ServerThread(Socket myClient, Consumer<ServerThread> onInitializationComplete) {
        Objects.requireNonNull(myClient, "Client socket cannot be null");
        Objects.requireNonNull(onInitializationComplete, "callback cannot be null");
        info("ServerThread created");
        this.client = myClient;
        this.onInitializationComplete = onInitializationComplete;
    }

    public boolean isReady() {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Get ready status for the player
         */
        return isReady;
    }

    public void setReady(boolean isReady) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Set ready status for the player
         */
        this.isReady = isReady;
    }

    public String getCurrentChoice() {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Get current RPS choice (r(Rock), p(Paper), or s(Scissors))
         */
        return currentChoice;
    }

    public void setCurrentChoice(String choice) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Set current RPS choice
         */
        this.currentChoice = choice;
    }

    public int getPoints() {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Get current points for the player
         */
        return points;
    }

    public void setPoints(int points) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Set points for the player
         */
        this.points = points;
    }

    public void addPoint() {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Add a point to player's score
         */
        this.points++;
    }

    public boolean isEliminated() {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Check if player is eliminated or not
         */
        return isEliminated;
    }

    public void setEliminated(boolean eliminated) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Set elimination status for the player
         */
        this.isEliminated = eliminated;
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Get last choice for cooldown tracking
     */
    public String getLastChoice() {
        return lastChoice;
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Set last choice for cooldown tracking
     */
    public void setLastChoice(String choice) {
        this.lastChoice = choice;
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Check if player is away
     */
    public boolean isAway() {
        return isAway;
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Set away status
     */
    public void setAway(boolean away) {
        this.isAway = away;
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Check if player is spectator
     */
    public boolean isSpectator() {
        return isSpectator;
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Set spectator status
     */
    public void setSpectator(boolean spectator) {
        this.isSpectator = spectator;
    }

    protected boolean sendDisconnect(long clientId) {
        Payload payload = new Payload();
        payload.setClientId(clientId);
        payload.setPayloadType(PayloadType.DISCONNECT);
        return sendToClient(payload);
    }

    protected boolean sendResetUserList() {
        return sendClientInfo(Constants.DEFAULT_CLIENT_ID, null, RoomAction.JOIN);
    }

    protected boolean sendClientInfo(long clientId, String clientName, RoomAction action) {
        return sendClientInfo(clientId, clientName, action, false);
    }

    protected boolean sendClientInfo(long clientId, String clientName, RoomAction action, boolean isSync) {
        ConnectionPayload payload = new ConnectionPayload();
        switch (action) {
            case JOIN:
                payload.setPayloadType(PayloadType.ROOM_JOIN);
                break;
            case LEAVE:
                payload.setPayloadType(PayloadType.ROOM_LEAVE);
                break;
            default:
                break;
        }
        if (isSync) {
            payload.setPayloadType(PayloadType.SYNC_CLIENT);
        }
        payload.setClientId(clientId);
        payload.setClientName(clientName);
        return sendToClient(payload);
    }

    protected boolean sendClientId() {
        ConnectionPayload payload = new ConnectionPayload();
        payload.setPayloadType(PayloadType.CLIENT_ID);
        payload.setClientId(getClientId());
        payload.setClientName(getClientName());
        return sendToClient(payload);
    }

    protected boolean sendMessage(long clientId, String message) {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.MESSAGE);
        payload.setMessage(message);
        payload.setClientId(clientId);
        return sendToClient(payload);
    }

    protected boolean sendCurrentPhase(Phase phase) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Send current game phase to the client
         */
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.PHASE);
        payload.setMessage(phase.name());
        return sendToClient(payload);
    }

    protected boolean sendReadyStatus(long clientId, boolean isReady) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Send ready status to the client
         */
        return sendReadyStatus(clientId, isReady, false);
    }

    protected boolean sendReadyStatus(long clientId, boolean isReady, boolean isSync) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Send ready status to the client with sync flag
         */
        ReadyPayload payload = new ReadyPayload();
        payload.setClientId(clientId);
        payload.setReady(isReady);
        if (isSync) {
            payload.setPayloadType(PayloadType.SYNC_READY);
        }
        return sendToClient(payload);
    }

    protected boolean sendResetReady() {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Send reset ready trigger to the client
         */
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.RESET_READY);
        return sendToClient(payload);
    }

    protected boolean sendTimerUpdate(int time) {
        /*
         * UCID: ama346
         * Date: 12/02/2025
         * Summary: Send timer update to client for UI display
         */
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.TIMER);
        payload.setMessage(String.valueOf(time));
        return sendToClient(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Send elimination status to client
     */
    protected boolean sendEliminatedStatus(long clientId, boolean eliminated) {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.ELIMINATED);
        payload.setClientId(clientId);
        payload.setMessage(String.valueOf(eliminated));
        return sendToClient(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Send game settings to client
     */
    protected boolean sendGameSettings(GameSettings settings) {
        GameSettingsPayload payload = new GameSettingsPayload();
        payload.setSettings(settings);
        return sendToClient(payload);
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Send away status to client
     */
    protected boolean sendAwayStatus(long clientId, boolean isAway) {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.AWAY);
        payload.setClientId(clientId);
        payload.setMessage(String.valueOf(isAway));
        return sendToClient(payload);
    }


    @Override
    protected void processPayload(Payload incoming) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Process incoming payloads for the games
         */
        switch (incoming.getPayloadType()) {
            case CLIENT_CONNECT:
                ConnectionPayload cp = (ConnectionPayload) incoming;
                setClientName(cp.getClientName().trim());
                setSpectator(cp.isSpectator());
                if (cp.isSpectator()) {
                    currentRoom.relay(null, String.format("%s joined as spectator", getDisplayName()));
                }
                break;
            case DISCONNECT:
                currentRoom.handleDisconnect(this);
                break;
            case MESSAGE:
                currentRoom.handleMessage(this, incoming.getMessage());
                break;
            case REVERSE:
                currentRoom.handleReverseText(this, incoming.getMessage());
                break;
            case ROOM_CREATE:
                currentRoom.handleCreateRoom(this, incoming.getMessage());
                break;
            case ROOM_JOIN:
                currentRoom.handleJoinRoom(this, incoming.getMessage());
                break;
            case ROOM_LEAVE:
                currentRoom.handleJoinRoom(this, Room.LOBBY);
                break;
            case READY:
                if (currentRoom instanceof GameRoom) {
                    ((GameRoom) currentRoom).handleReady(this);
                }
                break;
            case PICK:
                if (currentRoom instanceof GameRoom) {
                    ((GameRoom) currentRoom).handlePick(this, incoming.getMessage());
                }
                break;
            case AWAY:
                if (currentRoom instanceof GameRoom) {
                    ((GameRoom) currentRoom).handleAway(this);
                }
                break;
            case GAME_SETTINGS:
                if (currentRoom instanceof GameRoom) {
                    GameSettingsPayload gsp = (GameSettingsPayload) incoming;
                    ((GameRoom) currentRoom).handleGameSettings(this, gsp.getSettings());
                }
                break;
            default:
                System.out.println(TextFX.colorize("Unknown payload type received", Color.RED));
                break;
        }
    }

    @Override
    protected void onInitialized() {
        onInitializationComplete.accept(this);
    }
}