package Project.Client.Interfaces;

/*
 * UCID: ama346
 * Date: 12/03/2025
 * Summary: Interface for elimination status updates
 */
public interface IEliminatedEvent extends IGameEvents {
    void onEliminatedUpdate(long clientId, boolean eliminated);
}