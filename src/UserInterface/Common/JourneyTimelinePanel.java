/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UserInterface.Common;

import Business.Tracking.OrganJourney;
import Business.Tracking.OrganJourney.Stage;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Draws an organ's milestones as a row of connected dots:
 * filled = done, ringed = where it is now, grey = still to come.
 */
public class JourneyTimelinePanel extends JPanel {

    private static final Color DONE = new Color(0, 128, 128);      // teal
    private static final Color CURRENT = new Color(230, 126, 34);  // orange
    private static final Color TODO = new Color(190, 190, 190);    // grey
    private static final Color EXPIRED = new Color(192, 57, 43);   // red

    private OrganJourney journey;

    public JourneyTimelinePanel() {
        setPreferredSize(new Dimension(700, 110));
        setOpaque(false);
    }

    /** Show a new organ's journey (or null to clear) and redraw. */
    public void setJourney(OrganJourney journey) {
        this.journey = journey;
        repaint();   // asks Swing to call paintComponent again soon
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (journey == null) return;

        Graphics2D g2 = (Graphics2D) g.create();   // a copy, so our settings don't leak to other components
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Stage[] stages = Stage.values();
        Stage current = journey.currentStage();
        boolean expired = journey.isExpired();

        int margin = 50;
        int y = 40;
        int r = 11;
        int gap = (getWidth() - 2 * margin) / (stages.length - 1);

        // 1. the line behind the dots: teal between two reached stages, grey otherwise
        g2.setStroke(new BasicStroke(4));
        for (int i = 0; i < stages.length - 1; i++) {
            int x1 = margin + i * gap, x2 = margin + (i + 1) * gap;
            g2.setColor(journey.reached(stages[i]) && journey.reached(stages[i + 1]) ? DONE : TODO);
            g2.drawLine(x1, y, x2, y);
        }

        // 2. one dot and one label per stage
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < stages.length; i++) {
            Stage s = stages[i];
            int x = margin + i * gap;
            boolean isCurrent = (s == current);
            boolean isDone = journey.reached(s);

            if (isCurrent) {
                Color ring = expired ? EXPIRED : CURRENT;
                g2.setColor(ring);
                g2.fillOval(x - r - 4, y - r - 4, 2 * (r + 4), 2 * (r + 4));
                g2.setColor(Color.WHITE);
                g2.fillOval(x - r + 2, y - r + 2, 2 * (r - 2), 2 * (r - 2));
                g2.setColor(ring);
                g2.fillOval(x - r + 5, y - r + 5, 2 * (r - 5), 2 * (r - 5));
            } else if (isDone) {
                g2.setColor(DONE);
                g2.fillOval(x - r, y - r, 2 * r, 2 * r);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillOval(x - r, y - r, 2 * r, 2 * r);
                g2.setColor(TODO);
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(x - r, y - r, 2 * r, 2 * r);
            }

            String label = s.toString();
            g2.setColor(isDone || isCurrent ? Color.BLACK : Color.GRAY);
            g2.drawString(label, x - fm.stringWidth(label) / 2, y + r + 22);
        }

        // 3. a red banner when the organ ran out of time
        if (expired) {
            String msg = "EXPIRED BEFORE TRANSPLANT";
            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
            g2.setColor(EXPIRED);
            g2.drawString(msg, getWidth() - margin - g2.getFontMetrics().stringWidth(msg), y + r + 46);
        }
        g2.dispose();
    }
}
