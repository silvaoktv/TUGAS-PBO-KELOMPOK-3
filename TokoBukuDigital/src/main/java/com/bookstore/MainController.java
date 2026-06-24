package com.bookstore;

import com.bookstore.model.Book;
import com.bookstore.model.CartItem;
import com.bookstore.service.BookService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MainController {

    @FXML
    private GridPane bookGrid;

    @FXML
    private VBox cartBox;

    @FXML
    private Label totalLabel;

    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @FXML
    public void initialize() {
        loadBooks();
        updateCartUI();
    }

    private void loadBooks() {
        List<Book> books = BookService.getBooks();

        int col = 0;
        int row = 0;

        for (Book book : books) {
            VBox card = createBookCard(book);

            bookGrid.add(card, col, row);
            GridPane.setMargin(card, new Insets(12));

            col++;
            if (col == 3) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createBookCard(Book book) {
        VBox card = new VBox(12);
        card.getStyleClass().add("book-card");
        card.setPrefWidth(230);
        card.setPrefHeight(320);

        StackPane coverWrapper = new StackPane();
        coverWrapper.getStyleClass().add("cover-wrapper");

        ImageView imageView = new ImageView();
        try {
            Image image = new Image(getClass().getResourceAsStream(book.getImagePath()));
            imageView.setImage(image);
        } catch (Exception e) {
            System.out.println("Gagal memuat gambar: " + book.getImagePath());
        }

        imageView.setFitWidth(180);
        imageView.setFitHeight(220);
        imageView.setPreserveRatio(false);
        imageView.getStyleClass().add("cover-image");

        coverWrapper.getChildren().add(imageView);

        Label title = new Label(book.getTitle());
        title.getStyleClass().add("book-title");
        title.setWrapText(true);

        Label author = new Label("Penulis: " + book.getAuthor());
        author.getStyleClass().add("book-author");

        Label price = new Label("Rp " + (int) book.getPrice());
        price.getStyleClass().add("book-price");

        Button addButton = new Button("Tambah ke Keranjang");
        addButton.getStyleClass().add("add-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> addToCart(book));

        card.getChildren().addAll(coverWrapper, title, author, price, addButton);
        return card;
    }

    private void addToCart(Book book) {
        if (cart.containsKey(book.getId())) {
            cart.get(book.getId()).increaseQuantity();
        } else {
            cart.put(book.getId(), new CartItem(book, 1));
        }
        updateCartUI();
    }

    private void decreaseItem(Book book) {
        if (!cart.containsKey(book.getId())) return;

        CartItem item = cart.get(book.getId());
        if (item.getQuantity() <= 1) {
            cart.remove(book.getId());
        } else {
            // bikin CartItem baru dengan quantity - 1
            cart.put(book.getId(), new CartItem(book, item.getQuantity() - 1));
        }

        updateCartUI();
    }

    private void increaseItem(Book book) {
        if (cart.containsKey(book.getId())) {
            cart.get(book.getId()).increaseQuantity();
        } else {
            cart.put(book.getId(), new CartItem(book, 1));
        }
        updateCartUI();
    }

    private void removeItem(Book book) {
        cart.remove(book.getId());
        updateCartUI();
    }

    private void updateCartUI() {
        cartBox.getChildren().clear();

        if (cart.isEmpty()) {
            Label empty = new Label("Belum ada buku di keranjang");
            empty.getStyleClass().add("cart-empty");
            cartBox.getChildren().add(empty);
            totalLabel.setText("Total: Rp 0");
            return;
        }

        double total = 0;

        for (CartItem item : cart.values()) {
            HBox row = new HBox(10);
            row.getStyleClass().add("cart-item");
            row.setAlignment(Pos.CENTER_LEFT);

            VBox info = new VBox(4);
            info.setPrefWidth(150);

            Label title = new Label(item.getBook().getTitle());
            title.getStyleClass().add("cart-book-title");
            title.setWrapText(true);

            Label price = new Label(rupiah.format(item.getBook().getPrice()));
            price.getStyleClass().add("cart-book-sub");

            info.getChildren().addAll(title, price);

            // tombol aksi
            Button minusBtn = new Button("−");
            minusBtn.getStyleClass().add("qty-button");
            minusBtn.setOnAction(e -> decreaseItem(item.getBook()));

            Label qtyLabel = new Label(String.valueOf(item.getQuantity()));
            qtyLabel.getStyleClass().add("qty-label");

            Button plusBtn = new Button("+");
            plusBtn.getStyleClass().add("qty-button");
            plusBtn.setOnAction(e -> increaseItem(item.getBook()));

            Button deleteBtn = new Button("🗑");
            deleteBtn.getStyleClass().add("delete-button");
            deleteBtn.setOnAction(e -> removeItem(item.getBook()));

            HBox qtyBox = new HBox(6, minusBtn, qtyLabel, plusBtn);
            qtyBox.setAlignment(Pos.CENTER);

            VBox rightBox = new VBox(8, qtyBox, deleteBtn);
            rightBox.setAlignment(Pos.CENTER_RIGHT);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            row.getChildren().addAll(info, spacer, rightBox);
            cartBox.getChildren().add(row);

            total += item.getSubtotal();
        }

        totalLabel.setText("Total: " + rupiah.format(total));
    }

    @FXML
    private void handleCheckout() {
        if (cart.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Keranjang Kosong");
            alert.setHeaderText("Belum ada buku di keranjang");
            alert.setContentText("Tambahkan buku terlebih dahulu sebelum checkout.");
            alert.showAndWait();
            return;
        }

        showCheckoutDialog();
    }

    private void showCheckoutDialog() {
    Stage dialog = new Stage();
    dialog.initModality(Modality.APPLICATION_MODAL);
    dialog.setTitle("Checkout Premium");

    VBox root = new VBox(18);
    root.setPadding(new Insets(24));
    root.getStyleClass().add("checkout-root");

    Label title = new Label("🧾 Checkout Pesanan");
    title.getStyleClass().add("checkout-title");

    Label subtitle = new Label("Lengkapi data pembelian dan pilih metode pembayaran.");
    subtitle.getStyleClass().add("checkout-subtitle");

    // =========================
    // FORM DATA PEMBELI
    // =========================
    VBox formBox = new VBox(10);
    formBox.getStyleClass().add("summary-box");

    Label formTitle = new Label("Data Pembeli");
    formTitle.getStyleClass().add("checkout-item-title");

    TextField namaField = new TextField();
    namaField.setPromptText("Masukkan nama pembeli");

    TextArea alamatArea = new TextArea();
    alamatArea.setPromptText("Masukkan alamat pengiriman");
    alamatArea.setPrefRowCount(3);
    alamatArea.setWrapText(true);

    ComboBox<String> paymentBox = new ComboBox<>();
    paymentBox.getItems().addAll(
            "COD (Bayar di Tempat)",
            "Transfer Bank",
            "E-Wallet"
    );
    paymentBox.setPromptText("Pilih metode pembayaran");

    Label paymentInfo = new Label("Pilih metode pembayaran terlebih dahulu.");
    paymentInfo.getStyleClass().add("checkout-item-sub");
    paymentInfo.setWrapText(true);

    formBox.getChildren().addAll(
            formTitle,
            new Label("Nama Pembeli"), namaField,
            new Label("Alamat"), alamatArea,
            new Label("Metode Pembayaran"), paymentBox,
            paymentInfo
    );

    // =========================
    // DAFTAR ITEM
    // =========================
    VBox itemsBox = new VBox(12);

    double subtotal = 0;

    for (CartItem item : cart.values()) {
        HBox itemRow = new HBox(12);
        itemRow.getStyleClass().add("checkout-item");
        itemRow.setAlignment(Pos.CENTER_LEFT);

        VBox itemInfo = new VBox(4);

        Label itemTitle = new Label(item.getBook().getTitle());
        itemTitle.getStyleClass().add("checkout-item-title");

        Label itemDetail = new Label(item.getQuantity() + " x " + rupiah.format(item.getBook().getPrice()));
        itemDetail.getStyleClass().add("checkout-item-sub");

        itemInfo.getChildren().addAll(itemTitle, itemDetail);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label itemSubtotal = new Label(rupiah.format(item.getSubtotal()));
        itemSubtotal.getStyleClass().add("checkout-item-price");

        itemRow.getChildren().addAll(itemInfo, spacer, itemSubtotal);
        itemsBox.getChildren().add(itemRow);

        subtotal += item.getSubtotal();
    }

    double adminFee = 5000;
    double total = subtotal + adminFee;

    VBox summaryBox = new VBox(10);
    summaryBox.getStyleClass().add("summary-box");

    HBox rowSubtotal = createSummaryRow("Subtotal", rupiah.format(subtotal), false);
    HBox rowAdmin = createSummaryRow("Biaya Admin", rupiah.format(adminFee), false);
    HBox rowTotal = createSummaryRow("Total Pembayaran", rupiah.format(total), true);

    summaryBox.getChildren().addAll(rowSubtotal, rowAdmin, rowTotal);

    // =========================
    // TOMBOL
    // =========================
    Button cancelBtn = new Button("Batal");
    cancelBtn.getStyleClass().add("cancel-checkout-btn");

    Button payBtn = new Button("Lanjutkan");
    payBtn.getStyleClass().add("pay-button");

    HBox buttonBox = new HBox(12, cancelBtn, payBtn);
    buttonBox.setAlignment(Pos.CENTER_RIGHT);

    // Ubah info sesuai metode pembayaran
    paymentBox.setOnAction(e -> {
        String method = paymentBox.getValue();

        if (method == null) {
            paymentInfo.setText("Pilih metode pembayaran terlebih dahulu.");
            payBtn.setText("Lanjutkan");
            return;
        }

        switch (method) {
            case "COD (Bayar di Tempat)" -> {
                paymentInfo.setText("""
Metode: COD
Pesanan akan dibayar saat buku diterima di alamat tujuan.
Tidak perlu transfer sekarang.
""");
                payBtn.setText("Buat Pesanan");
            }
            case "Transfer Bank" -> {
                paymentInfo.setText("""
Metode: Transfer Bank
Silakan transfer ke:
Bank BCA - 1234567890 a.n. Toko Buku Digital
Setelah transfer, klik Bayar Sekarang.
""");
                payBtn.setText("Bayar Sekarang");
            }
            case "E-Wallet" -> {
                paymentInfo.setText("""
Metode: E-Wallet
Bayar ke:
DANA / OVO / GoPay : 0812-3456-7890
Setelah transfer, klik Bayar Sekarang.
""");
                payBtn.setText("Bayar Sekarang");
            }
        }
    });

    cancelBtn.setOnAction(e -> dialog.close());

    double finalSubtotal = subtotal;
    payBtn.setOnAction(e -> {
        String nama = namaField.getText().trim();
        String alamat = alamatArea.getText().trim();
        String metode = paymentBox.getValue();

        if (nama.isEmpty()) {
            showWarning("Nama pembeli wajib diisi.");
            return;
        }

        if (alamat.isEmpty()) {
            showWarning("Alamat pengiriman wajib diisi.");
            return;
        }

        if (metode == null || metode.isEmpty()) {
            showWarning("Pilih metode pembayaran terlebih dahulu.");
            return;
        }

        dialog.close();
        showSuccessDialog(total, nama, alamat, metode, finalSubtotal, adminFee);
        cart.clear();
        updateCartUI();
    });

    root.getChildren().addAll(title, subtitle, formBox, itemsBox, summaryBox, buttonBox);

    Scene scene = new Scene(root, 620, 720);
    scene.getStylesheets().add(App.class.getResource("/com/bookstore/style.css").toExternalForm());

    dialog.setScene(scene);
    dialog.showAndWait();
}

    private void showWarning(String message) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle("Peringatan");
    alert.setHeaderText("Data belum lengkap");
    alert.setContentText(message);
    alert.showAndWait();
}

    private HBox createSummaryRow(String labelText, String valueText, boolean isTotal) {
        Label label = new Label(labelText);
        Label value = new Label(valueText);

        if (isTotal) {
            label.getStyleClass().add("summary-total-label");
            value.getStyleClass().add("summary-total-value");
        } else {
            label.getStyleClass().add("summary-label");
            value.getStyleClass().add("summary-value");
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, label, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void showSuccessDialog(double total, String nama, String alamat, String metode, double subtotal, double adminFee) {
    Stage dialog = new Stage();
    dialog.initModality(Modality.APPLICATION_MODAL);
    dialog.setTitle("Pembayaran Berhasil");

    VBox root = new VBox(16);
    root.setPadding(new Insets(24));
    root.setAlignment(Pos.TOP_LEFT);
    root.getStyleClass().add("success-root");

    Label icon = new Label("✅");
    icon.getStyleClass().add("success-icon");

    Label title = new Label("Pesanan Berhasil Dibuat");
    title.getStyleClass().add("success-title");

    Label subtitle = new Label("Terima kasih sudah berbelanja di Toko Buku Digital.");
    subtitle.getStyleClass().add("success-subtitle");

    String invoice = "INV-" + (100000 + new Random().nextInt(900000));
    String tanggal = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm"));

    VBox receiptBox = new VBox(10);
    receiptBox.getStyleClass().add("receipt-box");

    receiptBox.getChildren().addAll(
            createReceiptRow("No. Transaksi", invoice),
            createReceiptRow("Tanggal", tanggal),
            createReceiptRow("Nama Pembeli", nama),
            createReceiptRow("Metode Bayar", metode),
            createReceiptRow("Subtotal", rupiah.format(subtotal)),
            createReceiptRow("Biaya Admin", rupiah.format(adminFee)),
            createReceiptRow("Total Bayar", rupiah.format(total)),
            createReceiptRow("Status", metode.equals("COD (Bayar di Tempat)") ? "Menunggu Pembayaran di Tempat" : "Lunas")
    );

    Label alamatLabel = new Label("Alamat Pengiriman:\n" + alamat);
    alamatLabel.setWrapText(true);
    alamatLabel.getStyleClass().add("checkout-item-sub");

    Button doneBtn = new Button("Selesai");
    doneBtn.getStyleClass().add("done-button");
    doneBtn.setOnAction(e -> dialog.close());

    root.getChildren().addAll(icon, title, subtitle, receiptBox, alamatLabel, doneBtn);

    Scene scene = new Scene(root, 500, 520);
    scene.getStylesheets().add(App.class.getResource("/com/bookstore/style.css").toExternalForm());

    dialog.setScene(scene);
    dialog.showAndWait();
}
    private HBox createReceiptRow(String labelText, String valueText) {
        Label label = new Label(labelText);
        label.getStyleClass().add("receipt-label");

        Label value = new Label(valueText);
        value.getStyleClass().add("receipt-value");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, label, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}