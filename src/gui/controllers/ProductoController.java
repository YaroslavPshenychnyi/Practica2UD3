package src.gui.controllers;

import org.hibernate.Session;
import src.app.Producto;
import src.app.Proveedor;
import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.ProductoForm;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

public class ProductoController
        extends Controller<WrappedModel<Application>, WrappedView<ProductoForm>> {

    private DefaultListModel<Producto> listModel = new DefaultListModel<>();

    public ProductoController(Controller<?, ?> parent,
                              WrappedModel<Application> model) {
        super(parent, model, new WrappedView<>(new ProductoForm()));

        initController();
        if (!Application.getInstance().isConnected()) {
            return;
        }
        loadProveedores();
        loadProductos();
    }

    public void loadProveedores() {

        ProductoForm form = getView().get();
        form.getProveedorBox().removeAllItems();

        List<Proveedor> proveedores =
                Application.getInstance().executeInTransaction((Function<Session, List<Proveedor>>) session ->
                        session.createQuery("from Proveedor", Proveedor.class)
                                .list()
                );

        for (Proveedor p : proveedores) {
            form.getProveedorBox().addItem(p);
        }
    }

    public void loadProductos() {

        ProductoForm form = getView().get();
        listModel.clear();

        List<Producto> productos =
                Application.getInstance().executeInTransaction((Function<Session, List<Producto>>) session ->
                        session.createQuery("from Producto", Producto.class)
                                .list()
                );

        for (Producto p : productos) {
            listModel.addElement(p);
        }

        form.getList().setModel(listModel);
    }

    public void initController() {

        ProductoForm form = getView().get();

        form.getCreateButton().addActionListener(e -> {

            String name = form.getNameField().getText();
            String developer = form.getDeveloperField().getText();
            String type = form.getTypeBox().getSelectedItem().toString();
            Double price = Double.parseDouble(form.getPriceField().getText());
            Proveedor proveedor =
                    (Proveedor) form.getProveedorBox().getSelectedItem();

            if (proveedor == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select proveedor",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Producto producto = new Producto();
            producto.setProductName(name);
            producto.setDeveloper(developer);
            producto.setProductType(type);
            producto.setPrice(BigDecimal.valueOf(price));
            producto.setProveedor(proveedor);

            Application.getInstance().executeInTransaction(session -> {
                session.persist(producto);
                return null;
            });

            loadProductos();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getDeleteButton().addActionListener(e -> {

            Producto selected = form.getList().getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select product to delete",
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

            loadProductos();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });
    }

    private void clearForm() {
        ProductoForm form = getView().get();
        form.getNameField().setText("");
        form.getDeveloperField().setText("");
        form.getPriceField().setText("");
        form.getTypeBox().setSelectedIndex(0);
        form.getProveedorBox().setSelectedIndex(-1);
    }
}