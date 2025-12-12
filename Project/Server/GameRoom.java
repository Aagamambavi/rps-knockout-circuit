package Project.Server;

import Project.Common.Constants;
import Project.Common.GameMode;
import Project.Common.GameSettings;
import Project.Common.LoggerUtil;
import Project.Common.Phase;
import Project.Common.TimedEvent;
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
    private GameSettings gameSettings = new GameSettings();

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
        roundTimer.setTickCallback((time) -> {
            System.out.println("Round Time: " + time);
            sendTimerToAll(time);
        });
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
            .filter(sp -> !sp.isEliminated() && !sp.isAway())
            .forEach(sp -> {
                sp.setLastChoice(sp.getCurrentChoice());
                sp.setCurrentChoice(null);
            });
        
        relay(null, "Round starting! You have 30 seconds to choose. Click Rock, Paper, or Scissors button!");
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
            syncEliminatedStatus(sp);
        });
        
        relay(null, "Click the Ready button when you want to play again!");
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
            .filter(sp -> !sp.isEliminated() && !sp.isAway() && !sp.isSpectator() && sp.getCurrentChoice() != null)
            .collect(Collectors.toList());

        if (activePlayers.size() < 2) {
            return;
        }
        relay(null, "=== Battle Results ===");

        /*
         * UCID: ama346
         * Date: 12/03/2025
         * Summary: If only 2 players remain, battle once. Otherwise do round-robin.
         */
        if (activePlayers.size() == 2) {
            processSingleBattle(activePlayers.get(0), activePlayers.get(1));
        } else {
            for (int i = 0; i < activePlayers.size(); i++) {
                ServerThread attacker = activePlayers.get(i);
                ServerThread defender = activePlayers.get((i + 1) % activePlayers.size());
                processSingleBattle(attacker, defender);
            }
        }

        /*
         * UCID: ama346
         * Date: 12/11/2025
         * Summary: Eliminate player(s) with lowest points after all battles
         */
        eliminateLowestPlayers(activePlayers);
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Eliminate players based on game mode rules
     */
    private void eliminateLowestPlayers(List<ServerThread> players) {
        if (players.isEmpty()) {
            return;
        }

        int maxPoints = players.stream()
            .mapToInt(ServerThread::getPoints)
            .max()
            .orElse(0);
        
        int minPoints = players.stream()
            .mapToInt(ServerThread::getPoints)
            .min()
            .orElse(0);

        // Check if everyone has the same points (complete tie)
        if (maxPoints == minPoints) {
            relay(null, "It's a complete tie! Everyone tied.");
            relay(null, "Returning to ready screen...");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            onSessionEnd();
            return;
        }

        // RPS5: Eliminate all non-winners (only highest survive)
        // RPS3 and Bird/Water/Stone: Eliminate only lowest
        if (gameSettings.getMode() == GameMode.RPS5) {
            players.stream()
                .filter(sp -> sp.getPoints() < maxPoints)
                .forEach(sp -> {
                    sp.setEliminated(true);
                    syncEliminatedStatus(sp);
                    relay(null, String.format("%s was eliminated!", sp.getDisplayName()));
                });
        } else {
            // RPS3 and BIRD_WATER_STONE: Only eliminate players with minimum points
            players.stream()
                .filter(sp -> sp.getPoints() == minPoints)
                .forEach(sp -> {
                    sp.setEliminated(true);
                    syncEliminatedStatus(sp);
                    relay(null, String.format("%s was eliminated!", sp.getDisplayName()));
                });
        }
    }

    private void processSingleBattle(ServerThread attacker, ServerThread defender) {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Processing the one battle based on conditions, gives points but does not eliminate yet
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

        boolean attackerWins = determineWinner(attackChoice, defendChoice);
        if (attackerWins) {
            attacker.addPoint();
            relay(null, String.format("Result: %s wins!", attacker.getDisplayName()));
            relay(null, String.format("%s now has %d points", attacker.getDisplayName(), attacker.getPoints()));
        } else {
            defender.addPoint();
            relay(null, String.format("Result: %s wins!", defender.getDisplayName()));
            relay(null, String.format("%s now has %d points", defender.getDisplayName(), defender.getPoints()));
        }
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Determine winner based on game mode
     */
    private boolean determineWinner(String attackChoice, String defendChoice) {
        switch (gameSettings.getMode()) {
            case RPS5:
                return determineWinnerRPS5(attackChoice, defendChoice);
            case BIRD_WATER_STONE:
                return determineWinnerBirdWaterStone(attackChoice, defendChoice);
            case RPS3:
            default:
                return determineWinnerRPS3(attackChoice, defendChoice);
        }
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: RPS3 win logic
     */
    private boolean determineWinnerRPS3(String attack, String defend) {
        return (attack.equals("r") && defend.equals("s")) ||
               (attack.equals("p") && defend.equals("r")) ||
               (attack.equals("s") && defend.equals("p"));
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: RPS5 win logic with Lizard and Spock
     */
    private boolean determineWinnerRPS5(String attack, String defend) {
        return (attack.equals("r") && (defend.equals("s") || defend.equals("l"))) ||
               (attack.equals("p") && (defend.equals("r") || defend.equals("k"))) ||
               (attack.equals("s") && (defend.equals("p") || defend.equals("l"))) ||
               (attack.equals("l") && (defend.equals("k") || defend.equals("p"))) ||
               (attack.equals("k") && (defend.equals("r") || defend.equals("s")));
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Bird Water Stone win logic
     */
    private boolean determineWinnerBirdWaterStone(String attack, String defend) {
        return (attack.equals("b") && defend.equals("w")) ||
               (attack.equals("w") && defend.equals("s")) ||
               (attack.equals("s") && defend.equals("b"));
    }

    private void checkWinCondition() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Check if game should end - excludes spectators
         */
        List<ServerThread> remaining = clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated() && !sp.isSpectator())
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
        if (choice.equals("lizard")) return "l";
        if (choice.equals("spock")) return "k";
        if (choice.equals("bird")) return "b";
        if (choice.equals("water")) return "w";
        if (choice.equals("stone")) return "s";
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
            case "s": return gameSettings.getMode() == GameMode.BIRD_WATER_STONE ? "Stone" : "Scissors";
            case "l": return "Lizard";
            case "k": return "Spock";
            case "b": return "Bird";
            case "w": return "Water";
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

            if (sender.isAway()) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, "You are away and cannot pick!");
                return;
            }

            if (sender.getCurrentChoice() != null) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, "You already made your choice!");
                return;
            }

            choice = normalizeChoice(choice);
            if (!isValidChoice(choice)) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, 
                    "Invalid choice! Check available options for this mode.");
                return;
            }

            if (gameSettings.isCooldownEnabled() && choice.equals(sender.getLastChoice())) {
                sender.sendMessage(Constants.DEFAULT_CLIENT_ID, 
                    "Cooldown active! You cannot pick the same option twice in a row.");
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
         * Summary: Validate choice based on game mode
         */
        if (choice == null) return false;
        
        switch (gameSettings.getMode()) {
            case RPS5:
                return choice.equals("r") || choice.equals("p") || choice.equals("s") || 
                       choice.equals("l") || choice.equals("k");
            case BIRD_WATER_STONE:
                return choice.equals("b") || choice.equals("w") || choice.equals("s");
            case RPS3:
            default:
                return choice.equals("r") || choice.equals("p") || choice.equals("s");
        }
    }

    private void checkAllChosen() {
        /*
         * UCID: ama346
         * Date: 11/19/2025
         * Summary: Checks if all active (non-eliminated, non-away, non-spectator) players have chosen
         */
        boolean allChosen = clientsInRoom.values().stream()
            .filter(sp -> !sp.isEliminated() && !sp.isAway() && !sp.isSpectator())
            .allMatch(sp -> sp.getCurrentChoice() != null);

        if (allChosen) {
            relay(null, "All players have chosen! Processing battles...");
            resetRoundTimer();
            onRoundEnd();
        }
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Sync elimination status to all clients
     */
    private void syncEliminatedStatus(ServerThread player) {
        clientsInRoom.values().forEach(sp -> {
            sp.sendEliminatedStatus(player.getClientId(), player.isEliminated());
        });
    }

    /*
     * UCID: ama346
     * Date: 12/02/2025
     * Summary: Send timer update to all players in room
     */
    private void sendTimerToAll(int time) {
        clientsInRoom.values().forEach(player -> {
            player.sendTimerUpdate(time);
        });
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Handle away status toggle
     */
    public void handleAway(ServerThread player) {
        player.setAway(!player.isAway());
        clientsInRoom.values().forEach(sp -> {
            sp.sendAwayStatus(player.getClientId(), player.isAway());
        });
        if (player.isAway()) {
            relay(null, String.format("%s is away", player.getDisplayName()));
        } else {
            relay(null, String.format("%s is back", player.getDisplayName()));
        }
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Handle game settings update
     */
    public void handleGameSettings(ServerThread player, GameSettings settings) {
        this.gameSettings = settings;
        clientsInRoom.values().forEach(sp -> {
            sp.sendGameSettings(settings);
        });
        relay(null, String.format("Game mode set to: %s, Cooldown: %s", 
            settings.getMode(), settings.isCooldownEnabled() ? "Enabled" : "Disabled"));
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Override message handling to block spectators
     */
    @Override
    public void handleMessage(ServerThread sender, String message) {
        if (sender.isSpectator()) {
            sender.sendMessage(Constants.DEFAULT_CLIENT_ID, "Spectators cannot send messages");
            return;
        }
        super.handleMessage(sender, message);
    }
}