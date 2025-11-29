package Project.Server;

import java.net.Socket;
import java.util.Objects;
import java.util.function.Consumer;

import Project.Common.ConnectionPayload;
import Project.Common.Constants;
import Project.Common.Payload;
import Project.Common.PayloadType;
import Project.Common.Phase;
import Project.Common.ReadyPayload;
import Project.Common.RoomAction;
import Project.Common.TextFX;
import Project.Common.TextFX.Color;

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
    private int points = 0;
    private boolean isEliminated = false;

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

    @Override
    protected void processPayload(Payload incoming) {
        /*
         * UCID: ama346
         * Date: 11/26/2025
         * Summary: Process incoming payloads for the games
         */
        switch (incoming.getPayloadType()) {
            case CLIENT_CONNECT:
                setClientName(((ConnectionPayload) incoming).getClientName().trim());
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