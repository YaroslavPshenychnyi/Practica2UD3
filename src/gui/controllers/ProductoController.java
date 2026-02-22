package src.gui.controllers;

import org.hibernate.Session;
import src.app.LineaPedido;
import src.app.Producto;
import src.app.Proveedor;
import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.ProductoForm;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.ArrayList;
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
            if(!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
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
            if(!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Producto selected = form.getList().getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select product to delete",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.getInstance().executeInTransaction(session -> {
                Producto managed = session.find(Producto.class, selected.getId());
                if (managed == null) return null;

                if (managed.getLineas() != null) {
                    for (LineaPedido lp : new ArrayList<>(managed.getLineas())) {
                        if (lp.getPedido() != null) {
                            lp.getPedido().getLineas().remove(lp);
                        }
                        lp.setProducto(null);
                        session.remove(lp);
                    }
                    managed.getLineas().clear();
                }

                if (managed.getProveedor() != null && managed.getProveedor().getProductos() != null) {
                    managed.getProveedor().getProductos().remove(managed);
                }
                managed.setProveedor(null);

                session.remove(managed);

                return null;
            });

            loadProductos();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getUpdateButton().addActionListener(e -> {
            if(!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Producto selected = form.getList().getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select product to update",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String name = form.getNameField().getText();
            String developer = form.getDeveloperField().getText();
            String type = form.getTypeBox().getSelectedItem().toString();
            BigDecimal price;
            try {
                price = new BigDecimal(form.getPriceField().getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Invalid price",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Proveedor proveedor = (Proveedor) form.getProveedorBox().getSelectedItem();
            if (proveedor == null) {
                JOptionPane.showMessageDialog(form.getMainPanel(),
                        "Select proveedor",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.getInstance().executeInTransaction(session -> {
                Producto managed = session.get(Producto.class, selected.getId());
                if (managed != null) {
                    managed.setProductName(name);
                    managed.setDeveloper(developer);
                    managed.setProductType(type);
                    managed.setPrice(price);
                    managed.setProveedor(proveedor);
                }
                return null;
            });

            loadProductos();
            clearForm();
            MainController parent = (MainController) getParent();
            parent.refreshTables();
        });

        form.getList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Producto selected = form.getList().getSelectedValue();
                if (selected != null) {
                    form.getNameField().setText(selected.getProductName());
                    form.getDeveloperField().setText(selected.getDeveloper());
                    form.getPriceField().setText(selected.getPrice().toString());
                    form.getTypeBox().setSelectedItem(selected.getProductType());
                    form.getProveedorBox().setSelectedItem(selected.getProveedor());
                }
            }
        });
    }

    public void clearForm() {
        ProductoForm form = getView().get();
        form.getNameField().setText("");
        form.getDeveloperField().setText("");
        form.getPriceField().setText("");
        form.getTypeBox().setSelectedIndex(0);
        form.getProveedorBox().setSelectedIndex(-1);
    }

    public void clearAll() {
        clearForm();
        listModel.clear();
        getView().get().getProveedorBox().removeAllItems();
    }
}