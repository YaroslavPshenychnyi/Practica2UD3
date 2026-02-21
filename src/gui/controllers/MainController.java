package src.gui.controllers;

import src.util.Util;
import src.gui.*;
import src.gui.forms.MainForm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.SQLException;

public class MainController extends Controller<WrappedModel<Application>, WrappedView<MainForm>> implements WindowListener {
    private ProductoController dc;
    private ClientController cc;
    private ProductoController pc;
    private SettingsController scp;

    public MainController(){
        super(null, new WrappedModel<Application>(Application.getInstance()),
                new WrappedView<MainForm>(new MainForm()));
        this.getView().get().getWindow().addWindowListener(this);
    }

    public void initController() {
        MainForm view = getView().get();

        dc = new ProductoController(this, getModel());
        cc = new ClientController(this, getModel());
        pc = new ProductoController(this, getModel());
        scp = new SettingsController(this, getModel());

        dc.initController();
        cc.initController();
        scp.initController();

        view.getSuppliersContainer().add(pc.getView().get().getMainPanel(), BorderLayout.CENTER);
        view.getClientsContainer().add(cc.getView().get().getMainPanel(), BorderLayout.CENTER);
        view.getSettingsContainer().add(scp.getView().get().getMainPanel(), BorderLayout.CENTER);

        addChild(dc);
        addChild(cc);
        addChild(scp);

        view.getWindow().setVisible(true);
    }

    public void refreshTables() {
        dc.loadTable();
        cc.loadTable();
    }

    @Override
    public void windowOpened(WindowEvent e) {

    }

    @Override
    public void windowClosing(WindowEvent e) {
        int resp = Util.mensajeConfirmacion("¿Desea cerrar la ventana?", "Salir");
        if (resp == JOptionPane.OK_OPTION) {
            System.exit(0);
        }
    }

    @Override
    public void windowClosed(WindowEvent e) {

    }

    @Override
    public void windowIconified(WindowEvent e) {

    }

    @Override
    public void windowDeiconified(WindowEvent e) {

    }

    @Override
    public void windowActivated(WindowEvent e) {

    }

    @Override
    public void windowDeactivated(WindowEvent e) {

    }
}
