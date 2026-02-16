package UAS;

public class Product {

    private int id;
    private String nama;
    private int harga;
    private String gambar;

    public Product(int id, String nama, int harga, String gambar) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.gambar = gambar;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getHarga() {
        return harga;
    }

    public String getGambar() {
        return gambar;
    }
}
