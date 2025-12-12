package Project.Common;

import java.io.Serializable;

/*
 * UCID: ama346
 * Date: 12/11/2025
 * Summary: Game settings for mode and cooldown configuration
 */
public class GameSettings implements Serializable {
    private GameMode mode = GameMode.RPS3;
    private boolean cooldownEnabled = false;

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = mode;
    }

    public boolean isCooldownEnabled() {
        return cooldownEnabled;
    }

    public void setCooldownEnabled(boolean enabled) {
        this.cooldownEnabled = enabled;
    }
}