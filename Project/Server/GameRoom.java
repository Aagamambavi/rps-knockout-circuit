package Project.Server;

import Project.Common.LoggerUtil;
import Project.Common.Phase;
import Project.Common.TimedEvent;
import Project.Common.Constants;
import java.util.List;
import java.util.stream.Collectors;

public class GameRoom extends BaseGameRoom {
    /*
     * UCID: ama346
     * Date: 11/18/2025
     * Summary: GameRoom implementation for Rock Paper Scissors game
     */

    private TimedEvent roundTimer = null;
    private TimedEvent turnTimer = null;

    public GameRoom(String name) {
        super(name);
    }

    protected void onClientAdded(ServerThread sp) {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Game synced for new client
         */
        syncCurrentPhase(sp);
        syncReadyStatus(sp);
    }

    protected void onClientRemoved(ServerThread sp) {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: For removing client or cleanup if it's empty
         */
        LoggerUtil.INSTANCE.info("Player Removed, remaining: " + clientsInRoom.size());
        if (clientsInRoom.isEmpty()) {
            resetReadyTimer();
            resetTurnTimer();
            resetRoundTimer();
            onSessionEnd();
        }
    }

    private void startRoundTimer() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Timer for round (30 seconds)
         */
        roundTimer = new TimedEvent(30, () -> onRoundEnd());
        roundTimer.setTickCallback((time) -> System.out.println("Round Time: " + time));
    }

    private void resetRoundTimer() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Cancel and reset round timer
         */
        if (roundTimer != null) {
            roundTimer.cancel();
            roundTimer = null;
        }
    }

    private void startTurnTimer() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Starting timer for turn
         */
        turnTimer = new TimedEvent(30, () -> onTurnEnd());
        turnTimer.setTickCallback((time) -> System.out.println("Turn Time: " + time));
    }

    private void resetTurnTimer() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Cancel and reset turn timer
         */
        if (turnTimer != null) {
            turnTimer.cancel();
            turnTimer = null;
        }
    }


    protected void onSessionStart() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Starting new game session from the beginning 
         */
        LoggerUtil.INSTANCE.info("onSessionStart() start");
        clientsInRoom.values().forEach(sp -> {
            sp.setCurrentChoice(null);
            sp.setPoints(0);
            sp.setEliminated(false);
        });
        
        changePhase(Phase.IN_PROGRESS);
        relay(null, "Rock Paper Scissors Game Starting!");
        
        LoggerUtil.INSTANCE.info("onSessionStart() end");
        onRoundStart();
    }

    protected void onRoundStart() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Starting new round with everything reset to beginning
         */
        LoggerUtil.INSTANCE.info("onRoundStart() start");
        changePhase(Phase.CHOOSING);
        clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated())
            .forEach(sp -> sp.setCurrentChoice(null));
        
        relay(null, "Round starting! You have 30 seconds to choose. Use /pick <r,p,s>");
        resetRoundTimer();
        startRoundTimer();

        LoggerUtil.INSTANCE.info("onRoundStart() end");
    }

    protected void onTurnStart() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Starting new turn
         */
        LoggerUtil.INSTANCE.info("onTurnStart() start");
        resetTurnTimer();
        startTurnTimer();
        LoggerUtil.INSTANCE.info("onTurnStart() end");
    }

    protected void onTurnEnd() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Turn ends
         */
        LoggerUtil.INSTANCE.info("onTurnEnd() start");
        resetTurnTimer();
        LoggerUtil.INSTANCE.info("onTurnEnd() end");
    }

    protected void onRoundEnd() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Round ends and all conditions are checked, elimination of clients
         */
        LoggerUtil.INSTANCE.info("onRoundEnd() start");
        
        resetRoundTimer();
        changePhase(Phase.PROCESSING);
        eliminateNonChoosers();
        processBattles();
        checkWinCondition();
        LoggerUtil.INSTANCE.info("onRoundEnd() end");
    }

    protected void onSessionEnd() {
        /*
         * UCID: ama346
         * Date: 11/18/2025
         * Summary: Game session ends. All rounds are done
         */
        LoggerUtil.INSTANCE.info("onSessionEnd() start");
        resetReadyStatus();
        changePhase(Phase.READY);
        clientsInRoom.values().forEach(sp -> {
            sp.setCurrentChoice(null);
            sp.setPoints(0);
            sp.setEliminated(false);
        });
        
        relay(null, "Type /ready when you want to play again!");
        LoggerUtil.INSTANCE.info("onSessionEnd() end");
    }

    private void eliminateNonChoosers() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Players get eliminated if choice not picked
         */
        clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated() && sp.getCurrentChoice() == null)
            .forEach(sp -> {
                sp.setEliminated(true);
                relay(null, String.format("%s was eliminated for not choosing!", sp.getDisplayName()));
            });
    }

    private void processBattles() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Process battles between all active players one by one
         */
        List<ServerThread> activePlayers = clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated() && sp.getCurrentChoice() != null)
            .collect(Collectors.toList());

        if (activePlayers.size() < 2) {
            return;
        }
        relay(null, "=== Battle Results ===");

        for (int i = 0; i < activePlayers.size(); i++) {
            ServerThread attacker = activePlayers.get(i);
            ServerThread defender = activePlayers.get((i + 1) % activePlayers.size());
            processSingleBattle(attacker, defender);
        }
    }

    private void processSingleBattle(ServerThread attacker, ServerThread defender) {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Processing the one battle based on conditions, gives points and eliminated client whos losing
         */
        String attackChoice = normalizeChoice(attacker.getCurrentChoice());
        String defendChoice = normalizeChoice(defender.getCurrentChoice());

        relay(null, String.format("%s [%s] vs %s [%s]",
            attacker.getDisplayName(), getChoiceName(attackChoice),
            defender.getDisplayName(), getChoiceName(defendChoice)));
        if (attackChoice.equals(defendChoice)) {
            relay(null, "Result: Tie!");
            return;
        }

        boolean attackerWins = 
            (attackChoice.equals("r") && defendChoice.equals("s")) ||
            (attackChoice.equals("p") && defendChoice.equals("r")) ||
            (attackChoice.equals("s") && defendChoice.equals("p"));
        if (attackerWins) {
            attacker.addPoint();
            relay(null, String.format("Result: %s wins!", attacker.getDisplayName()));
            relay(null, String.format("%s now has %d points", attacker.getDisplayName(), attacker.getPoints()));
            defender.setEliminated(true);
            relay(null, String.format("%s was eliminated!", defender.getDisplayName()));
        } else {
            defender.addPoint();
            relay(null, String.format("Result: %s wins!", defender.getDisplayName()));
            relay(null, String.format("%s now has %d points", defender.getDisplayName(), defender.getPoints()));
            attacker.setEliminated(true);
            relay(null, String.format("%s was eliminated!", attacker.getDisplayName()));
        }
    }

    private void checkWinCondition() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Check if game should end or continue to happen depending on players still active
         */
        List<ServerThread> remaining = clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated())
            .collect(Collectors.toList());

        if (remaining.size() == 1) {
            ServerThread winner = remaining.get(0);
            relay(null, String.format("GAME OVER! %s wins!", winner.getDisplayName()));
            showScoreboard();
            onSessionEnd();
        } else if (remaining.size() == 0) {
            relay(null, "GAME OVER! It's a tie!");
            showScoreboard();
            onSessionEnd();
        } else {
            relay(null, String.format("%d players remaining. Next round starting soon...", remaining.size()));
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            onRoundStart();
        }
    }

    private void showScoreboard() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Showing scoreboard of points between different players
         */
        relay(null, "=== FINAL SCOREBOARD ===");
        
        List<ServerThread> sorted = clientsInRoom.values().stream()
            .sorted((a, b) -> Integer.compare(b.getPoints(), a.getPoints()))
            .collect(Collectors.toList());

        for (int i = 0; i < sorted.size(); i++) {
            ServerThread sp = sorted.get(i);
            relay(null, String.format("%d. %s - %d points", 
                i + 1, sp.getDisplayName(), sp.getPoints()));
        }
    }

    private String normalizeChoice(String choice) {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Convert full words to single letters and make lowercase
         */
        if (choice == null) return null;
        choice = choice.toLowerCase();
        if (choice.equals("rock")) return "r";
        if (choice.equals("paper")) return "p";
        if (choice.equals("scissors")) return "s";
        return choice;
    }

    private String getChoiceName(String choice) {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Letter inputs translate to actual moves shown in game
         */
        choice = normalizeChoice(choice);
        if (choice == null) return "None";
        switch (choice) {
            case "r": return "Rock";
            case "p": return "Paper";
            case "s": return "Scissors";
            default: return choice;
        }
    }

    public void handlePick(ServerThread sender, String choice) {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Make sure the input is correct and follows the instructions of the game
         */
        try {
            checkCurrentPhase(sender, Phase.CHOOSING);
            checkPlayerInRoom(sender);

            if (sender.isEliminated()) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, "You are eliminated and cannot pick!");
                return;
            }

            if (sender.getCurrentChoice() != null) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, "You already made your choice!");
                return;
            }

            choice = normalizeChoice(choice);
            if (!isValidChoice(choice)) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, 
                    "Invalid choice! Use: r (rock), p (paper), or s (scissors)");
                return;
            }

            sender.setCurrentChoice(choice);
            relay(null, String.format("%s has made their choice!", sender.getDisplayName()));

            checkAllChosen();

        } catch (Exception e) {
            LoggerUtil.INSTANCE.severe("handlePick exception", e);
        }
    }

    private boolean isValidChoice(String choice) {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Make sure than input is either: r, p ,s
         */
        return choice != null && 
               (choice.equals("r") || choice.equals("p") || choice.equals("s"));
    }

    private void checkAllChosen() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Checks if everyone playing the game has made their choice
         */
        boolean allChosen = clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated())
            .allMatch(sp -> sp.getCurrentChoice() != null);

        if (allChosen) {
            relay(null, "All players have chosen! Processing battles...");
            resetRoundTimer();
            onRoundEnd();
        }
    }
}