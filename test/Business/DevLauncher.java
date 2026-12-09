/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business;

import Business.UserAccount.UserAccount;
import java.awt.CardLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Developer shortcut: open any demo user's work area without the login screen. */
public class DevLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DevLauncher::start);
    }

    private static void start() {
        EcoSystem system = ConfigureASystem.configure();

        List<String> users = List.of(
                "rcoord", "tsurgeon", "tnurse",      // Recipient Hospital (Member 2)
                "dcoord", "psurgeon", "labtech",    // Donor Hospital (Member 1)
                "courier", "customs",               // Logistics (Member 3)
                "sysadmin", "donoradmin", "recipadmin", "logadmin");
        JComboBox<String> picker = new JComboBox<>(users.toArray(new String[0]));
        int choice = JOptionPane.showConfirmDialog(null, picker, "Open work area as...",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        UserAccount account = system.authenticate((String) picker.getSelectedItem(),
                ConfigureASystem.DEMO_PASSWORD);
        if (account == null) {
            JOptionPane.showMessageDialog(null, "Demo login failed. Check ConfigureASystem.");
            return;
        }

        JPanel container = new JPanel(new CardLayout());
        JPanel workArea = account.getRole().createWorkArea(container, account,
                account.getOrganization(), account.getEnterprise(), system);
        container.add(workArea, "workArea");

        JFrame frame = new JFrame("DEV - " + account.getRole() + " (" + account.getUsername() + ")");
        frame.add(container);
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
    
}
