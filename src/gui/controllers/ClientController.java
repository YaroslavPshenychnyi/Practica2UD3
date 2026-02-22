package src.gui.controllers;

import org.hibernate.Session;
import src.app.Cliente;
import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.ClientForm;

import javax.swing.*;

import java.util.List;
import java.util.function.Function;

public class ClientController
        extends Controller<WrappedModel<Application>, WrappedView<ClientForm>> {

    private DefaultListModel<Cliente> listModel = new DefaultListModel<>();

    public ClientController(Controller<?, ?> parent,
                            WrappedModel<Application> model) {
        super(parent, model, new WrappedView<>(new ClientForm()));
        initController();

        if (!Application.getInstance().isConnected()) return;

        loadClientes();
    }

    public void loadClientes() {
        ClientForm form = getView().get();
        listModel.clear();

        List<Cliente> clientes = Application.getInstance().executeInTransaction(
                (Function<Session, List<Cliente>>) session ->
                        session.createQuery("from Cliente", Cliente.class).list()
        );

        for (Cliente c : clientes) {
            listModel.addElement(c);
        }

        form.getListClientes().setModel(listModel);
    }

    public void initController() {
        ClientForm form = getView().get();

        form.getListClientes().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Cliente selected = (Cliente) form.getListClientes().getSelectedValue();
                if (selected != null) {
                    form.getNombre().setText(selected.getNombre());
                    form.getEmail().setText(selected.getEmail());
                    form.getTipo().setSelectedItem(selected.getTipo());
                    form.getActivo().setSelected(selected.getActivo());
                }
            }
        });

        form.getCreateButton().addActionListener(e -> {
            if (!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String nombre = form.getNombre().getText();
            String email = form.getEmail().getText();
            String tipo = (String) form.getTipo().getSelectedItem();
            boolean activo = form.getActivo().isSelected();

            Cliente cliente = new Cliente();
            cliente.setNombre(nombre);
            cliente.setEmail(email);
            cliente.setTipo(tipo);
            cliente.setActivo(activo);

            Application.getInstance().executeInTransaction(session -> {
                session.persist(cliente);
                return null;
            });

            loadClientes();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getDeleteButton().addActionListener(e -> {
            if (!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Cliente selected = (Cliente) form.getListClientes().getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select client to delete",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.getInstance().executeInTransaction(session -> {
                Cliente managed = session.get(Cliente.class, selected.getId());
                if (managed != null) session.remove(managed);
                return null;
            });

            loadClientes();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getUpdateButton().addActionListener(e -> {
            if (!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Cliente selected = (Cliente) form.getListClientes().getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select client to update",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String nombre = form.getNombre().getText();
            String email = form.getEmail().getText();
            String tipo = (String) form.getTipo().getSelectedItem();
            boolean activo = form.getActivo().isSelected();

            Application.getInstance().executeInTransaction(session -> {
                Cliente managed = session.get(Cliente.class, selected.getId());
                if (managed != null) {
                    managed.setNombre(nombre);
                    managed.setEmail(email);
                    managed.setTipo(tipo);
                    managed.setActivo(activo);
                }
                return null;
            });

            loadClientes();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });
    }

    public void clearForm() {
        ClientForm form = getView().get();
        form.getNombre().setText("");
        form.getEmail().setText("");
        form.getTipo().setSelectedIndex(0);
        form.getActivo().setSelected(false);
        form.getListClientes().clearSelection();
    }

    public void clearAll() {
        clearForm();
        listModel.clear();
    }
}