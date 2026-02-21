package src.gui.controllers;

import org.hibernate.Session;
import src.app.Cliente;
import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.ClientForm;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.util.List;
import java.util.function.Function;

public class ClientController
        extends Controller<WrappedModel<Application>, WrappedView<ClientForm>> {

    public ClientController(Controller<?, ?> parent,
                            WrappedModel<Application> model) {
        super(parent, model, new WrappedView<>(new ClientForm()));
        initController();

        if (!Application.getInstance().isConnected()) {
            return;
        }
        loadTable();
    }


    public void loadTable() {
        ClientForm form = getView().get();
        DefaultTableModel tableModel =
                (DefaultTableModel) form.getTable().getModel();
        tableModel.setRowCount(0);

        List<Cliente> clientes =
                Application.getInstance().executeInTransaction((Function<Session, List<Cliente>>) session ->
                        session.createQuery("from Cliente", Cliente.class)
                                .list()
                );

        for (Cliente c : clientes) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getNombre(),
                    c.getEmail(),
                    c.getTipo(),
                    c.getActivo()
            });
        }
    }

    public void initController() {

        ClientForm form = getView().get();

        form.getCreateButton().addActionListener(e -> {

            String nombre = form.getNombre().getText();
            String email = form.getEmail().getText();
            String tipo = form.getTipo().getSelectedItem().toString();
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

            loadTable();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        // DELETE
        form.getDeleteButton().addActionListener(e -> {

            int row = form.getTable().getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Choose client for delete",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            int id = (int) form.getTable().getValueAt(row, 0);

            Application.getInstance().executeInTransaction(session -> {
                Cliente cliente = session.get(Cliente.class, id);
                if (cliente != null) {
                    session.remove(cliente);
                }
                return null;
            });

            loadTable();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        TableModel model = form.getTable().getModel();

        model.addTableModelListener(new TableModelListener() {

            @Override
            public void tableChanged(TableModelEvent e) {

                if (e.getType() != TableModelEvent.UPDATE) return;

                int row = e.getFirstRow();
                int column = e.getColumn();

                if (row < 0 || column < 0) return;

                int id = (int) model.getValueAt(row, 0);

                Application.getInstance().executeInTransaction(session -> {

                    Cliente cliente =
                            session.get(Cliente.class, id);

                    if (cliente == null) return null;

                    Object value = model.getValueAt(row, column);

                    switch (column) {
                        case 1:
                            cliente.setNombre((String) value);
                            break;
                        case 2:
                            cliente.setEmail((String) value);
                            break;
                        case 3:
                            cliente.setTipo((String) value);
                        case 4:
                            cliente.setActivo(
                                    Boolean.parseBoolean(value.toString())
                            );
                            break;
                    }

                    session.merge(cliente);
                    return null;
                });
                MainController parent = (MainController) getParent();
                parent.refreshTables();
            }
        });
    }
}