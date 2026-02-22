package src.app;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "developer", length = 100)
    private String developer;

    @Lob
    @Column(name = "product_type")
    private String productType;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @OneToMany(mappedBy = "producto",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<LineaPedido> lineas = new ArrayList<>();

    public List<LineaPedido> getLineas() {
        return lineas;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Producto producto = (Producto) o;
        return Objects.equals(productName, producto.productName) && Objects.equals(developer, producto.developer) && Objects.equals(productType, producto.productType) && Objects.equals(price, producto.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productName, developer, productType, price);
    }

    @Override
    public String toString() {
        return "Producto{" +
                "productName='" + productName + '\'' +
                ", developer='" + developer + '\'' +
                ", productType='" + productType + '\'' +
                ", price=" + price +
                ", proveedor=" + proveedor +
                '}';
    }
}