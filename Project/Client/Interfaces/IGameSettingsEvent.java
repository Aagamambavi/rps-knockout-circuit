package Project.Client.Interfaces;

import Project.Common.GameSettings;

/*
 * UCID: ama346
 * Date: 12/11/2025
 * Summary: Interface for game settings updates
 */
public interface IGameSettingsEvent extends IGameEvents {
    void onGameSettingsUpdate(GameSettings settings);
}