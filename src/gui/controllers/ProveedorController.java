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
        loadProveedores();
    }


    private void loadProveedores() {

        proveedorModel.clear();

        List<Proveedor> proveedores =
                Application.getInstance().executeInTransaction((Function<Session, List<Proveedor>>) session ->
                        session.createQuery("from Proveedor", Proveedor.class)
                                .list()
                );

        for (Proveedor p : proveedores) {
            proveedorModel.addElement(p);
        }

        getView().get().getProveedorList().setModel(proveedorModel);
    }

    private void loadProductos(Proveedor proveedor) {

        productoModel.clear();

        if (proveedor == null) return;

        List<Producto> productos =
                (List<Producto>) Application.getInstance().executeInTransaction(session -> {

                    Proveedor managed =
                            session.get(Proveedor.class, proveedor.getId());

                    return managed.getProductos();
                });

        for (Producto p : productos) {
            productoModel.addElement(p);
        }

        getView().get().getProductosList().setModel(productoModel);
    }


    private void initController() {

        ProveedorForm form = getView().get();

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
        });

        form.getDeleteButton().addActionListener(e -> {

            Proveedor selected =
                    (Proveedor) form.getProveedorList().getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select proveedor",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.getInstance().executeInTransaction(session -> {

                Proveedor managed =
                        session.get(Proveedor.class, selected.getId());

                if (managed != null) {
                    session.remove(managed);
                }

                return null;
            });

            loadProveedores();
            productoModel.clear();
        });

        form.getProveedorList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Proveedor selected =
                        (Proveedor) form.getProveedorList().getSelectedValue();
                loadProductos(selected);
            }
        });

        form.getDeleteProductoButton().addActionListener(e -> {

            Producto selected =
                    (Producto) form.getProductosList().getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select producto",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.getInstance().executeInTransaction(session -> {

                Producto managed =
                        session.get(Producto.class, selected.getId());

                if (managed != null) {
                    session.remove(managed);
                }

                return null;
            });

            Proveedor proveedor =
                    (Proveedor) form.getProveedorList().getSelectedValue();

            loadProductos(proveedor);
        });
    }

    private void clearForm() {
        ProveedorForm form = getView().get();
        form.getNombre().setText("");
        form.getEmail().setText("");
    }
}
