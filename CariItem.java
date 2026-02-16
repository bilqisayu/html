package UAS;

public class CariItem {

    private Product product;
    private int qty;

    public CariItem(Product product) {
        this.product = product;
        this.qty = 1;
    }

    public Product getProduct() {
        return product;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public int getSubtotal() {
        return product.getHarga() * qty;
    }
}
