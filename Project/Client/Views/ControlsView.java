package Project.Client.Views;

import Project.Client.Client;
import Project.Client.Interfaces.IPhaseEvent;
import Project.Common.Phase;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JPanel;

/*
 * UCID: ama346
 * Date: 12/03/2025
 * Summary: Controls panel with away button
 */
public class ControlsView extends JPanel implements IPhaseEvent {
    private final JButton awayButton;

    public ControlsView() {
        setLayout(new FlowLayout(FlowLayout.CENTER));
        Client.INSTANCE.registerCallback(this);

        awayButton = new JButton("Mark Away");
        awayButton.addActionListener(_ -> {
            try {
                Client.INSTANCE.sendAway();
                if (awayButton.getText().equals("Mark Away")) {
                    awayButton.setText("Mark Back");
                } else {
                    awayButton.setText("Mark Away");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        add(awayButton);
        awayButton.setVisible(false);
    }

    @Override
    public void onReceivePhase(Phase phase) {
        // Spectators can't mark away
        if (Client.INSTANCE.isSpectator()) {
            awayButton.setVisible(false);
            return;
        }
        
        awayButton.setVisible(phase == Phase.IN_PROGRESS || phase == Phase.CHOOSING);
    }
}