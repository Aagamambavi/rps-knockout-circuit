package Project.Client.Views;

import Project.Client.Client;
import Project.Common.GameMode;
import Project.Common.GameSettings;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/*
 * UCID: ama346
 * Date: 12/02/2025
 * Summary: ReadyView with clean organized layout
 */
public class ReadyView extends JPanel {
    private final JComboBox<String> modeSelector;
    private final JCheckBox cooldownCheckbox;

    public ReadyView() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label
        JLabel label = new JLabel("Select Game Mode:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(label, gbc);

        // Dropdown
        modeSelector = new JComboBox<>(new String[]{
            "RPS3 (Rock/Paper/Scissors)",
            "RPS5 (Rock/Paper/Scissors/Lizard/Spock)",
            "Bird/Water/Stone"
        });
        gbc.gridy = 1;
        add(modeSelector, gbc);

        // Checkbox
        cooldownCheckbox = new JCheckBox("Enable Cooldown (can't pick same twice)");
        gbc.gridy = 2;
        add(cooldownCheckbox, gbc);

        // Ready button
        JButton readyButton = new JButton("Ready");
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        add(readyButton, gbc);

        readyButton.addActionListener(_ -> {
            try {
                GameSettings settings = new GameSettings();
                
                switch (modeSelector.getSelectedIndex()) {
                    case 0:
                        settings.setMode(GameMode.RPS3);
                        break;
                    case 1:
                        settings.setMode(GameMode.RPS5);
                        break;
                    case 2:
                        settings.setMode(GameMode.BIRD_WATER_STONE);
                        break;
                }
                
                settings.setCooldownEnabled(cooldownCheckbox.isSelected());
                
                Client.INSTANCE.sendGameSettings(settings);
                Client.INSTANCE.sendReady();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        });
    }
}