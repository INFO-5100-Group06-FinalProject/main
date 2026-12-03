package UserInterface;

import Business.UserAccount.UserAccount;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Temporary screen every role returns until its owner builds the real one.
 * It lets login and routing be tested before any work area exists.
 */
public class PlaceholderWorkAreaJPanel extends JPanel {

    public PlaceholderWorkAreaJPanel(JPanel container, UserAccount account) {
        setLayout(new BorderLayout());
        String where = account.getOrganization().getName();
        if (account.getEnterprise() != null && account.getEnterprise() != account.getOrganization()) {
            where = account.getEnterprise().getName() + " > " + where;
        }
        add(new JLabel("<html><center><h2>" + account.getRole().getName() + " work area</h2>"
                + "Signed in as " + account.getUsername() + "<br>" + where
                + "<br><br>(Placeholder: this role's screen is not built yet.)</center></html>",
                SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
