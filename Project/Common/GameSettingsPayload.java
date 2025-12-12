package Project.Common;

/*
 * UCID: ama346
 * Date: 12/03/2025
 * Summary: Payload for game settings transmission
 */
public class GameSettingsPayload extends Payload {
    private GameSettings settings;

    public GameSettings getSettings() {
        return settings;
    }

    public void setSettings(GameSettings settings) {
        this.settings = settings;
        setPayloadType(PayloadType.GAME_SETTINGS);
    }
}