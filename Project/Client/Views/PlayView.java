package Project.Client.Views;

import Project.Client.Client;
import Project.Client.Interfaces.IGameSettingsEvent;
import Project.Client.Interfaces.IPhaseEvent;
import Project.Common.GameMode;
import Project.Common.GameSettings;
import Project.Common.Phase;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JPanel;

/*
 * UCID: ama346
 * Date: 12/11/2025
 * Summary: PlayView with clean button layout
 */
public class PlayView extends JPanel implements IPhaseEvent, IGameSettingsEvent {
    private final JPanel buttonPanel = new JPanel();
    private final Map<String, JButton> buttons = new HashMap<>();
    private GameSettings currentSettings = new GameSettings();
    private String lastChoice = null;

    public PlayView(String name) {
        this.setName(name);
        setLayout(new FlowLayout(FlowLayout.CENTER));
        
        Client.INSTANCE.registerCallback(this);
        
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        createButtons(GameMode.RPS3);
        this.add(buttonPanel);
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Create buttons based on game mode
     */
    private void createButtons(GameMode mode) {
        buttonPanel.removeAll();
        buttons.clear();

        switch (mode) {
            case RPS5:
                addButton("Rock", "r");
                addButton("Paper", "p");
                addButton("Scissors", "s");
                addButton("Lizard", "l");
                addButton("Spock", "k");
                break;
            case BIRD_WATER_STONE:
                addButton("Bird", "b");
                addButton("Water", "w");
                addButton("Stone", "s");
                break;
            case RPS3:
            default:
                addButton("Rock", "r");
                addButton("Paper", "p");
                addButton("Scissors", "s");
                break;
        }

        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Add a button with choice handler
     */
    private void addButton(String label, String choice) {
        JButton button = new JButton(label);
        
        button.addActionListener(_ -> {
            try {
                Client.INSTANCE.sendPick(choice);
                lastChoice = choice;
                disableButtons();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        buttons.put(choice, button);
        buttonPanel.add(button);
    }

    /*
     * UCID: ama346
     * Date: 12/11/2025
     * Summary: Enable all buttons with cooldown check
     */
    private void enableButtons() {
        buttons.values().forEach(btn -> btn.setEnabled(true));
        
        if (currentSettings.isCooldownEnabled() && lastChoice != null) {
            JButton lastButton = buttons.get(lastChoice);
            if (lastButton != null) {
                lastButton.setEnabled(false);
            }
        }
    }

    /*
     * UCID: ama346
     * Date: 12/03/2025
     * Summary: Disable all buttons
     */
    private void disableButtons() {
        buttons.values().forEach(btn -> btn.setEnabled(false));
    }

    @Override
    public void onReceivePhase(Phase phase) {
        // If spectator, never show buttons
        if (Client.INSTANCE.isSpectator()) {
            buttonPanel.setVisible(false);
            return;
        }
        
        switch (phase) {
            case READY:
                buttonPanel.setVisible(false);
                lastChoice = null;
                break;
            case IN_PROGRESS:
            case CHOOSING:
                buttonPanel.setVisible(true);
                enableButtons();
                break;
            case PROCESSING:
                disableButtons();
                break;
        }
    }

    @Override
    public void onGameSettingsUpdate(GameSettings settings) {
        this.currentSettings = settings;
        createButtons(settings.getMode());
        buttonPanel.setVisible(false);
    }
}