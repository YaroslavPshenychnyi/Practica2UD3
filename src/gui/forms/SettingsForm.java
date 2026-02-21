package src.gui.forms;

import javax.swing.*;

public class SettingsForm {
    private JPanel mainPanel;
    private JTextArea ip;
    private JTextArea port;
    private JTextArea dbname;
    private JTextArea username;
    private JTextArea password;
    private JButton savePropertiesButton;
    private JButton refreshDatabaseButton;
    private JButton createDatabaseButton;
    private JButton deleteDatabaseButton;

    public SettingsForm() {

    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public JTextArea getIp() {
        return ip;
    }

    public JTextArea getPort() {
        return port;
    }

    public JTextArea getDBName() {
        return dbname;
    }

    public JTextArea getUsername() {
        return username;
    }

    public JTextArea getPassword() {
        return password;
    }

    public JButton getSavePropertiesButton() {
        return savePropertiesButton;
    }

    public JButton getRefreshDatabaseButton() {
        return refreshDatabaseButton;
    }

    public JButton getCreateDatabaseButton() {
        return createDatabaseButton;
    }

    public JButton getDeleteDatabaseButton() {
        return deleteDatabaseButton;
    }

}
