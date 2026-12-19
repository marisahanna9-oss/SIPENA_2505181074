package view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.plaf.basic.*;
import javax.swing.text.*;

/** Komponen dan gaya Swing bersama: kotak cari, field, combo, spinner, dan dialog form. */
final class ModernUI {
    private static final int RADIUS = 12;
    private static final int TINGGI = 40;

    private ModernUI() { }

    private static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    private static void kotak(Graphics g, int w, int h, boolean fokus) {
        Graphics2D g2 = halus(g);
        g2.setColor(fokus ? Tema.AKSEN : Tema.GARIS);
        g2.setStroke(new BasicStroke(fokus ? 2f : 1f));
        g2.drawRoundRect(1, 1, w - 3, h - 3, RADIUS, RADIUS);
        g2.dispose();
    }

    private static void isiPutih(Graphics g, int w, int h) {
        Graphics2D g2 = halus(g);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(1, 1, w - 2, h - 2, RADIUS, RADIUS);
        g2.dispose();
    }

    // ===== Kotak cari =====

    static class KotakCari extends JTextField {
        private final String petunjuk;

        KotakCari(String petunjuk) {
            this.petunjuk = petunjuk;
            setOpaque(false);
            setFont(Tema.FONT);
            setForeground(Tema.TEKS);
            setCaretColor(Tema.TEKS);
            setBorder(BorderFactory.createEmptyBorder(0, 38, 0, 12));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            isiPutih(g, getWidth(), getHeight());
            super.paintComponent(g);
            Graphics2D g2 = halus(g);
            int y = getHeight() / 2;
            g2.setColor(isFocusOwner() ? Tema.AKSEN_GELAP : Tema.TEKS_PUDAR);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(14, y - 7, 11, 11);
            g2.drawLine(23, y + 2, 28, y + 7);
            if (getText().isEmpty() && !isFocusOwner()) {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(Tema.TEKS_PUDAR);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(petunjuk, getInsets().left, y + (fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            kotak(g, getWidth(), getHeight(), isFocusOwner());
        }
    }

    // ===== Gaya untuk komponen yang sudah ada =====

    /** Memberi bingkai bulat pada field, combo, atau spinner. Komponen lain dikembalikan apa adanya. */
    static JComponent bungkus(JComponent isi) {
        JComponent fokus;
        if (isi instanceof JTextField teks) {
            polos(teks);
            fokus = teks;
        } else if (isi instanceof JComboBox<?> combo) {
            gayaiCombo(combo);
            fokus = combo;
        } else if (isi instanceof JSpinner spinner) {
            fokus = gayaiSpinner(spinner);
        } else {
            return isi;
        }

        JPanel bingkai = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                isiPutih(g, getWidth(), getHeight());
            }

            @Override
            protected void paintBorder(Graphics g) {
                kotak(g, getWidth(), getHeight(), fokus.isFocusOwner());
            }
        };
        bingkai.setOpaque(false);
        bingkai.setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 4));
        bingkai.setPreferredSize(new Dimension(isi.getPreferredSize().width + 8, TINGGI));
        bingkai.add(isi);
        fokus.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                bingkai.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                bingkai.repaint();
            }
        });
        return bingkai;
    }

    private static void polos(JTextField teks) {
        teks.setOpaque(false);
        teks.setFont(Tema.FONT);
        teks.setForeground(Tema.TEKS);
        teks.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
    }

    private static <E> void gayaiCombo(JComboBox<E> combo) {
        combo.setUI(new ComboUI());
        combo.setOpaque(false);
        combo.setFont(Tema.FONT);
        combo.setBorder(BorderFactory.createEmptyBorder());
        ListCellRenderer<? super E> asli = combo.getRenderer();
        combo.setRenderer((daftar, nilai, indeks, dipilih, fokus) -> {
            Component c = asli.getListCellRendererComponent(daftar, nilai, indeks, dipilih, false);
            if (c instanceof JComponent j) {
                j.setOpaque(true);
                j.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
            }
            if (c instanceof JLabel label) {
                if (nilai instanceof model.Dompet d) {
                    label.setText(d.getNamaDompet());
                } else if (nilai instanceof model.Kategori k) {
                    label.setText(k.getNamaKategori());
                }
            }
            c.setBackground(dipilih ? new Color(0xE6F4F1) : Color.WHITE);
            c.setForeground(Tema.TEKS);
            return c;
        });
    }

    private static class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            return new Panah(false);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle area, boolean fokus) { }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle b, boolean fokus) {
            Component c = comboBox.getRenderer().getListCellRendererComponent(
                    listBox, comboBox.getSelectedItem(), -1, false, false);
            if (c instanceof JComponent j) {
                j.setOpaque(false);
            }
            c.setFont(comboBox.getFont());
            currentValuePane.paintComponent(g, c, comboBox, b.x, b.y, b.width, b.height, true);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected Rectangle computePopupBounds(int x, int y, int lebar, int tinggi) {
                    // samakan lebar popup dengan bingkai field
                    return super.computePopupBounds(x - 4, y + 3, lebar + 8, tinggi);
                }
            };
            popup.setOpaque(true); // bawaan BasicComboPopup tembus pandang
            popup.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.GARIS),
                    BorderFactory.createEmptyBorder(4, 4, 4, 4)));
            popup.setBackground(Color.WHITE);
            return popup;
        }
    }

    private static JTextField gayaiSpinner(JSpinner spinner) {
        spinner.setUI(new BasicSpinnerUI() {
            @Override
            protected Component createNextButton() {
                Panah tombol = new Panah(true);
                tombol.setName("Spinner.nextButton");
                installNextButtonListeners(tombol);
                return tombol;
            }

            @Override
            protected Component createPreviousButton() {
                Panah tombol = new Panah(false);
                tombol.setName("Spinner.previousButton");
                installPreviousButtonListeners(tombol);
                return tombol;
            }
        });
        spinner.setOpaque(false);
        spinner.setBorder(BorderFactory.createEmptyBorder());
        JTextField teks = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        spinner.getEditor().setOpaque(false);
        polos(teks);
        teks.setHorizontalAlignment(JTextField.LEFT);
        return teks;
    }

    /** Tombol panah berbentuk chevron. */
    private static class Panah extends JButton {
        private final boolean naik;

        Panah(boolean naik) {
            this.naik = naik;
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder());
            setFocusable(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(28, 16);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int x = getWidth() / 2;
            int y = getHeight() / 2;
            int d = naik ? -2 : 2;
            g2.setColor(Tema.AKSEN_GELAP);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x - 4, y - d, x, y + d);
            g2.drawLine(x, y + d, x + 4, y - d);
            g2.dispose();
        }
    }

    // ===== Format ribuan untuk kolom nominal =====

    private static void formatRibuan(JTextField field) {
        String awal = field.getText();
        if (awal.matches("-?\\d+\\.\\d{1,2}")) { // nilai awal seperti 50000.00
            awal = awal.replace('.', ',').replaceFirst(",0+$", "");
        }
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String teks, AttributeSet a)
                    throws BadLocationException {
                replace(fb, offset, 0, teks, a);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int panjang)
                    throws BadLocationException {
                // menghapus titik berarti menghapus angka di sebelahnya
                if (panjang == 1 && fb.getDocument().getText(offset, 1).equals(".")) {
                    if (field.getCaretPosition() > offset) {
                        offset--;
                    }
                    panjang = 2;
                }
                replace(fb, offset, panjang, "", null);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int panjang, String teks,
                    AttributeSet a) throws BadLocationException {
                String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
                String depan = lama.substring(0, offset) + (teks == null ? "" : teks);
                String hasil = ribuan(depan + lama.substring(offset + panjang));
                int target = bersihkan(depan).length();
                fb.replace(0, lama.length(), hasil, a);

                // kembalikan kursor ke posisi yang sama, tanpa menghitung titik
                int posisi = 0;
                for (int n = 0; posisi < hasil.length() && n < target; posisi++) {
                    if (hasil.charAt(posisi) != '.') {
                        n++;
                    }
                }
                field.setCaretPosition(posisi);
            }
        });
        field.setText(awal);
    }

    private static String bersihkan(String teks) {
        return teks.replaceAll("[^0-9,\\-]", "");
    }

    private static String ribuan(String teks) {
        String s = bersihkan(teks);
        String tanda = s.startsWith("-") ? "-" : "";
        s = s.replace("-", "");
        int koma = s.indexOf(',');
        String bulat = koma < 0 ? s : s.substring(0, koma);
        String desimal = koma < 0 ? "" : "," + s.substring(koma + 1).replace(",", "");
        bulat = bulat.replaceFirst("^0+(?=\\d)", "");
        return tanda + bulat.replaceAll("\\B(?=(\\d{3})+$)", ".") + desimal;
    }

    // ===== Dialog pilih jenis transaksi =====

    /** Mengembalikan 0 (Pemasukan), 1 (Pengeluaran), 2 (Transfer), atau -1 jika batal. */
    static int pilihJenisTransaksi(Component induk) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(induk), "Transaksi Baru",
                Dialog.ModalityType.APPLICATION_MODAL);
        int[] pilihan = {-1};
        String[] nama = {"Pemasukan", "Pengeluaran", "Transfer"};
        String[] ket = {"Uang masuk ke dompet", "Uang keluar dari dompet",
            "Pindahkan uang antar dompet"};
        Color[] warna = {Tema.MASUK, Tema.KELUAR, Tema.AKSEN_GELAP};

        JPanel daftar = new JPanel(new GridLayout(0, 1, 0, 10));
        daftar.setOpaque(false);
        for (int i = 0; i < nama.length; i++) {
            int indeks = i;
            KartuJenis kartu = new KartuJenis(indeks, nama[i], ket[i], warna[i]);
            kartu.addActionListener(e -> {
                pilihan[0] = indeks;
                dialog.dispose();
            });
            daftar.add(kartu);
        }

        Tema.Tombol batal = new Tema.Tombol("Batal", new Color(0x64748B));
        batal.addActionListener(e -> dialog.dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(batal);

        JPanel dasar = new JPanel(new BorderLayout(0, 18));
        dasar.setBackground(Tema.KARTU);
        dasar.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        dasar.add(Tema.label("Pilih jenis transaksi", Tema.FONT.deriveFont(Font.BOLD, 20f),
                Tema.TEKS), BorderLayout.NORTH);
        dasar.add(daftar, BorderLayout.CENTER);
        dasar.add(bawah, BorderLayout.SOUTH);

        dialog.setContentPane(dasar);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(induk);
        dialog.setVisible(true);
        return pilihan[0];
    }

    private static class KartuJenis extends JButton {
        private final int jenis;
        private final String judul;
        private final String keterangan;
        private final Color warna;

        KartuJenis(int jenis, String judul, String keterangan, Color warna) {
            this.jenis = jenis;
            this.judul = judul;
            this.keterangan = keterangan;
            this.warna = warna;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setPreferredSize(new Dimension(340, 66));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName(judul);
            // Enter menekan kartu yang sedang fokus
            getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "pressed");
            getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, true), "released");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean sorot = getModel().isRollover() || isFocusOwner();
            g2.setColor(sorot ? new Color(0xE6F4F1) : Color.WHITE);
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
            kotak(g2, getWidth(), getHeight(), sorot);

            int y = getHeight() / 2;
            g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 30));
            g2.fillOval(14, y - 20, 40, 40);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (jenis == 2) { // dua panah berlawanan
                g2.drawLine(26, y - 5, 42, y - 5);
                g2.drawLine(37, y - 10, 42, y - 5);
                g2.drawLine(42, y + 5, 26, y + 5);
                g2.drawLine(31, y + 10, 26, y + 5);
            } else { // panah turun (masuk) atau naik (keluar)
                int d = jenis == 0 ? 8 : -8;
                g2.drawLine(34, y - d, 34, y + d);
                g2.drawLine(28, y + d / 4, 34, y + d);
                g2.drawLine(40, y + d / 4, 34, y + d);
            }

            g2.setFont(Tema.FONT_TEBAL);
            g2.setColor(Tema.TEKS);
            g2.drawString(judul, 68, y - 4);
            g2.setFont(Tema.FONT_KECIL);
            g2.setColor(Tema.TEKS_PUDAR);
            g2.drawString(keterangan, 68, y + 16);
            g2.dispose();
        }
    }

    // ===== Dialog Tambah / Ubah =====

    /** Menampilkan form modal. Mengembalikan true hanya jika tombol Simpan ditekan. */
    static boolean tampilkanForm(Component induk, String judul, String[] label, JComponent[] isi) {
        String subjudul = judul.startsWith("Ubah")
                ? "Perbarui data di bawah, lalu simpan."
                : "Lengkapi data di bawah, lalu simpan.";
        return tampilkanForm(induk, judul, subjudul, "Simpan", label, isi);
    }

    /** Sama seperti di atas, dengan subjudul dan teks tombol utama sendiri. */
    static boolean tampilkanForm(Component induk, String judul, String subjudul, String teksTombol,
            String[] label, JComponent[] isi) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(induk), judul,
                Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] simpan = {false};

        JPanel kepala = new JPanel(new GridLayout(0, 1, 0, 4));
        kepala.setOpaque(false);
        kepala.add(Tema.label(judul, Tema.FONT.deriveFont(Font.BOLD, 20f), Tema.TEKS));
        kepala.add(Tema.label(subjudul, Tema.FONT_KECIL, Tema.TEKS_PUDAR));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < label.length; i++) {
            JLabel teksLabel = Tema.label(label[i], Tema.FONT_TEBAL, Tema.TEKS);
            teksLabel.setLabelFor(isi[i]);
            gc.insets = new Insets(14, 0, 6, 0);
            form.add(teksLabel, gc);
            gc.insets = new Insets(0, 0, 0, 0);
            if (label[i].contains("(Rp)") && isi[i] instanceof JTextField nominal) {
                formatRibuan(nominal);
            }
            form.add(bungkus(isi[i]), gc);
        }

        Tema.Tombol tombolBatal = new Tema.Tombol("Batal", new Color(0x64748B));
        Tema.Tombol tombolSimpan = new Tema.Tombol(teksTombol, Tema.AKSEN_GELAP);
        tombolBatal.addActionListener(e -> dialog.dispose());
        tombolSimpan.addActionListener(e -> {
            simpan[0] = true;
            dialog.dispose();
        });
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawah.setOpaque(false);
        bawah.add(tombolBatal);
        bawah.add(tombolSimpan);

        JPanel dasar = new JPanel(new BorderLayout(0, 22));
        dasar.setBackground(Tema.KARTU);
        dasar.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        dasar.add(kepala, BorderLayout.NORTH);
        dasar.add(form, BorderLayout.CENTER);
        dasar.add(bawah, BorderLayout.SOUTH);

        JScrollPane gulir = new JScrollPane(dasar);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        dialog.setContentPane(gulir);
        dialog.getRootPane().setDefaultButton(tombolSimpan);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setSize(Math.max(420, dialog.getWidth()), Math.min(640, dialog.getHeight()));
        dialog.setLocationRelativeTo(induk);
        dialog.setVisible(true); // menunggu sampai dialog ditutup
        return simpan[0];
    }
}