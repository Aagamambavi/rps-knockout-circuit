package Project.Common;

/*
 * UCID: ama346
 * Date: 12/03/2025
 * Summary: Added spectator flag to connection payload
 */
public class ConnectionPayload extends Payload {
    private String clientName;
    private boolean isSpectator = false;

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public boolean isSpectator() {
        return isSpectator;
    }

    public void setSpectator(boolean spectator) {
        this.isSpectator = spectator;
    }

    @Override
    public String toString() {
        return super.toString() +
                String.format(" ClientName: [%s] Spectator: [%s]",
                        getClientName(), isSpectator);
    }
}