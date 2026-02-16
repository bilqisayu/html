package UAS;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MarketplaceFrame extends JFrame {

    private JPanel panelProduk, panelKeranjang;
    private DefaultListModel<String> keranjangModel;
    private List<CariItem> keranjangItems;
    private String currentUser = "Guest";  

    public MarketplaceFrame() {
        keranjangItems = new ArrayList<>();

        setTitle("Marketplace App");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
 
        JPanel topPanel = new JPanel(new BorderLayout());
        
        JLabel judul = new JLabel("BILQISHOP", SwingConstants.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 26));
        topPanel.add(judul, BorderLayout.NORTH);
         
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JLabel lblCari = new JLabel("Cari Produk:");
        lblCari.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JTextField txtCari = new JTextField(30);
        txtCari.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton btnCari = new JButton("Cari");
        btnCari.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton btnReset = new JButton("Reset");
        btnReset.setFont(new Font("Arial", Font.PLAIN, 14));
        
        searchPanel.add(lblCari);
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);
        
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        panelProduk = new JPanel(new GridLayout(0, 3, 10, 10));
        JScrollPane scrollProduk = new JScrollPane(panelProduk);
        add(scrollProduk, BorderLayout.CENTER);

        keranjangModel = new DefaultListModel<>();
        JList<String> listKeranjang = new JList<>(keranjangModel);
        panelKeranjang = new JPanel(new BorderLayout());
        panelKeranjang.setPreferredSize(new Dimension(250, 0));
        panelKeranjang.add(new JLabel("Keranjang", SwingConstants.CENTER), BorderLayout.NORTH);
        panelKeranjang.add(new JScrollPane(listKeranjang), BorderLayout.CENTER);

        JButton btnCheckout = new JButton("Checkout");
        btnCheckout.addActionListener(e -> checkout());
        panelKeranjang.add(btnCheckout, BorderLayout.SOUTH);

        add(panelKeranjang, BorderLayout.EAST);

        loadProdukFromDB();
         
        btnCari.addActionListener(e -> cariProduk(txtCari.getText().trim()));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            loadProdukFromDB();
        });
         
        txtCari.addActionListener(e -> cariProduk(txtCari.getText().trim()));
    }

    public MarketplaceFrame(String username) {
        this();
        this.currentUser = username;
    }

    private void loadProdukFromDB() {
        panelProduk.removeAll();
        
        try (Connection conn = KoneksiOracle.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM produk")) {

            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                int harga = rs.getInt("harga");
                String gambar = rs.getString("gambar");

                Product prod = new Product(id, nama, harga, gambar);
                addProductCard(prod);
            }
            
            if (!found) {
                JLabel lblNoData = new JLabel("Tidak ada produk", SwingConstants.CENTER);
                lblNoData.setFont(new Font("Arial", Font.PLAIN, 16));
                panelProduk.add(lblNoData);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load produk: " + e.getMessage());
        }
        
        panelProduk.revalidate();
        panelProduk.repaint();
    }
    
    private void cariProduk(String keyword) {
        panelProduk.removeAll();
        
        if (keyword.isEmpty()) {
            loadProdukFromDB();
            return;
        }
        
        try (Connection conn = KoneksiOracle.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM produk WHERE LOWER(nama) LIKE LOWER(?)")) {
            
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                int harga = rs.getInt("harga");
                String gambar = rs.getString("gambar");

                Product prod = new Product(id, nama, harga, gambar);
                addProductCard(prod);
            }
            
            if (!found) {
                JLabel lblNoResult = new JLabel("Produk tidak ditemukan", SwingConstants.CENTER);
                lblNoResult.setFont(new Font("Arial", Font.PLAIN, 16));
                lblNoResult.setForeground(Color.RED);
                panelProduk.add(lblNoResult);
            }
            
            rs.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari produk: " + e.getMessage());
        }
        
        panelProduk.revalidate();
        panelProduk.repaint();
    }
    
    private void addProductCard(Product prod) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
 
        JLabel img = new JLabel("📦", SwingConstants.CENTER);
        img.setFont(new Font("Arial", Font.PLAIN, 60));
        img.setPreferredSize(new Dimension(120, 120));
        img.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JLabel lblNama = new JLabel(prod.getNama(), SwingConstants.CENTER);
        JLabel lblHarga = new JLabel("Rp " + String.format("%,d", prod.getHarga()), SwingConstants.CENTER);

        JButton btnAdd = new JButton("Tambah ke Keranjang");
        btnAdd.addActionListener(e -> {
            boolean found = false;
            for (CariItem item : keranjangItems) {
                if (item.getProduct().getId() == prod.getId()) {
                    item.setQty(item.getQty() + 1);
                    found = true;
                    break;
                }
            }
            if (!found) keranjangItems.add(new CariItem(prod));
            refreshKeranjang();
        });

        JPanel southPanel = new JPanel(new GridLayout(2, 1));
        southPanel.add(lblHarga);
        southPanel.add(btnAdd);

        card.add(img, BorderLayout.NORTH);
        card.add(lblNama, BorderLayout.CENTER);
        card.add(southPanel, BorderLayout.SOUTH);

        panelProduk.add(card);
    }

    private void refreshKeranjang() {
        keranjangModel.clear();
        for (CariItem item : keranjangItems) {
            keranjangModel.addElement(item.getProduct().getNama() + " x" + item.getQty() + " = Rp " + item.getSubtotal());
        }
    }

    private void checkout() {
        if (keranjangItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!", "Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int total = 0;
        for (CariItem item : keranjangItems) {
            total += item.getSubtotal();
        }
 
        String metodePembayaran = pilihMetodePembayaran(total);
        
        if (metodePembayaran != null) { 
            tampilkanNota(total, metodePembayaran); 
            keranjangItems.clear();
            refreshKeranjang();
        }
    }

    private String pilihMetodePembayaran(int total) {
        JDialog paymentDialog = new JDialog(this, "Pilih Metode Pembayaran", true);
        paymentDialog.setSize(450, 400);
        paymentDialog.setLocationRelativeTo(this);
        paymentDialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
 
        JLabel lblTitle = new JLabel("Pilih Metode Pembayaran");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(lblTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel lblTotal = new JLabel(String.format("Total: Rp %,d", total));
        lblTotal.setFont(new Font("Arial", Font.PLAIN, 14));
        lblTotal.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(lblTotal);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
 
        ButtonGroup group = new ButtonGroup();
        JRadioButton[] radioButtons = new JRadioButton[8];
        String[] metodePembayaranList = {
            "COD (Cash on Delivery)",
            "Transfer Bank BCA",
            "Transfer Bank Mandiri",
            "Transfer Bank BRI",
            "GoPay",
            "OVO",
            "Dana",
            "ShopeePay"
        };

        JPanel radioPanel = new JPanel();
        radioPanel.setLayout(new GridLayout(8, 1, 5, 5));

        for (int i = 0; i < metodePembayaranList.length; i++) {
            radioButtons[i] = new JRadioButton(metodePembayaranList[i]);
            radioButtons[i].setFont(new Font("Arial", Font.PLAIN, 14));
            group.add(radioButtons[i]);
            radioPanel.add(radioButtons[i]);
        }
 
        radioButtons[0].setSelected(true);

        mainPanel.add(radioPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        paymentDialog.add(mainPanel, BorderLayout.CENTER);
 
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnKonfirmasi = new JButton("Konfirmasi");
        JButton btnBatal = new JButton("Batal");

        final String[] selectedMethod = {null};

        btnKonfirmasi.addActionListener(e -> {
            for (int i = 0; i < radioButtons.length; i++) {
                if (radioButtons[i].isSelected()) {
                    selectedMethod[0] = metodePembayaranList[i];
                    break;
                }
            }
            paymentDialog.dispose();
        });

        btnBatal.addActionListener(e -> {
            selectedMethod[0] = null;
            paymentDialog.dispose();
        });

        buttonPanel.add(btnKonfirmasi);
        buttonPanel.add(btnBatal);
        paymentDialog.add(buttonPanel, BorderLayout.SOUTH);

        paymentDialog.setVisible(true);
        return selectedMethod[0];
    }

    private void tampilkanNota(int total, String metodePembayaran) {
        JDialog notaDialog = new JDialog(this, "Nota Transaksi", true);
        notaDialog.setSize(450, 550);
        notaDialog.setLocationRelativeTo(this);
        notaDialog.setLayout(new BorderLayout(10, 10));
 
        JPanel notaPanel = new JPanel();
        notaPanel.setLayout(new BoxLayout(notaPanel, BoxLayout.Y_AXIS));
        notaPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        notaPanel.setBackground(Color.WHITE);
 
        JLabel lblHeader = new JLabel("NOTA TRANSAKSI");
        lblHeader.setFont(new Font("Arial", Font.BOLD, 20));
        lblHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        notaPanel.add(lblHeader);
        notaPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel lblSubHeader = new JLabel("Marketplace Sederhana");
        lblSubHeader.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        notaPanel.add(lblSubHeader);
        notaPanel.add(Box.createRigidArea(new Dimension(0, 20)));
 
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String tanggal = sdf.format(new Date());
        
        JLabel lblTanggal = new JLabel("Tanggal: " + tanggal);
        lblTanggal.setFont(new Font("Monospaced", Font.PLAIN, 12));
        notaPanel.add(lblTanggal);
        
        JLabel lblKasir = new JLabel("Kasir: " + currentUser);
        lblKasir.setFont(new Font("Monospaced", Font.PLAIN, 12));
        notaPanel.add(lblKasir);
        
        notaPanel.add(Box.createRigidArea(new Dimension(0, 15)));
         
        JSeparator separator1 = new JSeparator();
        separator1.setMaximumSize(new Dimension(400, 1));
        notaPanel.add(separator1);
        notaPanel.add(Box.createRigidArea(new Dimension(0, 10)));
 
        JTextArea txtDetail = new JTextArea();
        txtDetail.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDetail.setEditable(false);
        txtDetail.setBackground(Color.WHITE);
        
        StringBuilder detail = new StringBuilder();
        detail.append(String.format("%-20s %5s %10s %12s\n", "Produk", "Qty", "Harga", "Subtotal"));
        detail.append("-------------------------------------------------------\n");
        
        for (CariItem item : keranjangItems) {
            detail.append(String.format("%-20s %5d %,10d %,12d\n",
                truncate(item.getProduct().getNama(), 20),
                item.getQty(),
                item.getProduct().getHarga(),
                item.getSubtotal()));
        }
        
        txtDetail.setText(detail.toString());
        notaPanel.add(txtDetail);
        
        notaPanel.add(Box.createRigidArea(new Dimension(0, 10)));
         
        JSeparator separator2 = new JSeparator();
        separator2.setMaximumSize(new Dimension(400, 1));
        notaPanel.add(separator2);
        notaPanel.add(Box.createRigidArea(new Dimension(0, 10)));
 
        JLabel lblTotal = new JLabel(String.format("TOTAL: Rp %,d", total));
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setAlignmentX(Component.CENTER_ALIGNMENT);
        notaPanel.add(lblTotal);
        
        notaPanel.add(Box.createRigidArea(new Dimension(0, 15)));
         
        JLabel lblMetode = new JLabel("Metode Pembayaran: " + metodePembayaran);
        lblMetode.setFont(new Font("Arial", Font.BOLD, 14));
        lblMetode.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMetode.setForeground(new Color(0, 100, 0));
        notaPanel.add(lblMetode);
        
        notaPanel.add(Box.createRigidArea(new Dimension(0, 20)));
         
        JLabel lblFooter = new JLabel("Terima kasih atas pembelian Anda!");
        lblFooter.setFont(new Font("Arial", Font.ITALIC, 12));
        lblFooter.setAlignmentX(Component.CENTER_ALIGNMENT);
        notaPanel.add(lblFooter);
 
        JScrollPane scrollPane = new JScrollPane(notaPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        notaDialog.add(scrollPane, BorderLayout.CENTER);
 
        JPanel buttonPanel = new JPanel();
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> notaDialog.dispose());
        buttonPanel.add(btnTutup);
        notaDialog.add(buttonPanel, BorderLayout.SOUTH);

        notaDialog.setVisible(true);
    }

    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}