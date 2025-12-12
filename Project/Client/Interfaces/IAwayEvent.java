package Project.Client.Interfaces;

/*
 * UCID: ama346
 * Date: 12/03/2025
 * Summary: Interface for away status updates
 */
public interface IAwayEvent extends IGameEvents {
    void onAwayUpdate(long clientId, boolean isAway);
}