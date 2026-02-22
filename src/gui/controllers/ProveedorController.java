package src.gui.controllers;

import org.hibernate.Session;
import src.app.Proveedor;
import src.app.Producto;
import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.ProveedorForm;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public class ProveedorController
        extends Controller<WrappedModel<Application>, WrappedView<ProveedorForm>> {

    private DefaultListModel<Proveedor> proveedorModel = new DefaultListModel<>();
    private DefaultListModel<Producto> productoModel = new DefaultListModel<>();

    public ProveedorController(Controller<?, ?> parent,
                               WrappedModel<Application> model) {
        super(parent, model, new WrappedView<>(new ProveedorForm()));
        initController();

        if (!Application.getInstance().isConnected()) return;
        loadProveedores();
    }

    public void loadProveedores() {
        proveedorModel.clear();

        List<Proveedor> proveedores =
                Application.getInstance().executeInTransaction(
                        (Function<Session, List<Proveedor>>) session ->
                                session.createQuery("from Proveedor", Proveedor.class).list()
                );

        for (Proveedor p : proveedores) proveedorModel.addElement(p);
        getView().get().getProveedorList().setModel(proveedorModel);

        productoModel.clear();
        getView().get().getProductosList().setModel(productoModel);
    }

    public void loadProductos(Proveedor proveedor) {
        productoModel.clear();
        if (proveedor == null) return;

        Collection<Producto> productos =
                Application.getInstance().executeInTransaction(session -> {
                    Proveedor managed = session.get(Proveedor.class, proveedor.getId());
                    return managed != null ? new ArrayList<>(managed.getProductos()) : new ArrayList<>();
                });

        for (Producto p : productos) productoModel.addElement(p);
        getView().get().getProductosList().setModel(productoModel);
    }

    // Инициализация контроллера
    private void initController() {
        ProveedorForm form = getView().get();

        form.getProveedorList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Proveedor selected = (Proveedor) form.getProveedorList().getSelectedValue();
                if (selected != null) {
                    form.getNombre().setText(selected.getNombre());
                    form.getEmail().setText(selected.getEmail());
                    loadProductos(selected);
                }
            }
        });

        // CREATE
        form.getCreateButton().addActionListener(e -> {
            String nombre = form.getNombre().getText();
            String email = form.getEmail().getText();

            Proveedor proveedor = new Proveedor();
            proveedor.setNombre(nombre);
            proveedor.setEmail(email);

            Application.getInstance().executeInTransaction(session -> {
                session.persist(proveedor);
                return null;
            });

            loadProveedores();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getDeleteButton().addActionListener(e -> {
            Proveedor selected = (Proveedor) form.getProveedorList().getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select proveedor to delete",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.getInstance().executeInTransaction(session -> {
                Proveedor managed = session.get(Proveedor.class, selected.getId());
                if (managed != null) session.remove(managed);
                return null;
            });

            loadProveedores();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getUpdateButton().addActionListener(e -> {
            Proveedor selected = (Proveedor) form.getProveedorList().getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select proveedor to update",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String nombre = form.getNombre().getText();
            String email = form.getEmail().getText();

            Application.getInstance().executeInTransaction(session -> {
                Proveedor managed = session.get(Proveedor.class, selected.getId());
                if (managed != null) {
                    managed.setNombre(nombre);
                    managed.setEmail(email);
                }
                return null;
            });

            loadProveedores();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });
    }

    private void clearForm() {
        ProveedorForm form = getView().get();
        form.getNombre().setText("");
        form.getEmail().setText("");
        form.getProveedorList().clearSelection();
        form.getProductosList().clearSelection();
    }
}
