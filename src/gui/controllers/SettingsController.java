package src.gui.controllers;

import src.util.Settings;
import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.SettingsForm;

import javax.swing.*;
import java.sql.SQLException;

public class SettingsController extends Controller<WrappedModel<Application>, WrappedView<SettingsForm>> {

    public SettingsController(Controller<?, ?> parent, WrappedModel<Application> model) {
        super(parent, model, new WrappedView<>(new SettingsForm()));
    }

    public void initController() {
        SettingsForm view = getView().get();

        view.getSavePropertiesButton().addActionListener(e -> {
            Settings.saveProperties(
                    view.getIp().getText().trim(),
                    view.getPort().getText().trim(),
                    view.getDBName().getText().trim(),
                    view.getUsername().getText().trim(),
                    view.getPassword().getText().trim()
            );

            JOptionPane.showMessageDialog(
                    view.getMainPanel(),
                    "Settings saved successfully"
            );
        });

        view.getRefreshDatabaseButton().addActionListener(e -> {

        });

        view.getCreateDatabaseButton().addActionListener(e -> {

        });

        view.getDeleteDatabaseButton().addActionListener(e -> {
        });

        view.getIp().setText(Settings.getIp());
        view.getPort().setText(Settings.getPort());
        view.getDBName().setText(Settings.getDbname());
        view.getUsername().setText(Settings.getUser());
        view.getPassword().setText(Settings.getPassword());
    }
}
