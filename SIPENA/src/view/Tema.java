package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

// [ATRIBUSI AI] Kerangka tema tampilan dibuat dengan bantuan Claude (Anthropic).
// Dipusatkan di satu kelas agar semua warna dan gaya mudah diubah dari satu tempat.
public final class Tema {
    // Warna utama
    public static final Color SIDEBAR = new Color(0x0F2F2B);
    public static final Color SIDEBAR_UJUNG = new Color(0x0B3D3A);
    public static final Color SIDEBAR_AKTIF = new Color(0x175850);
    public static final Color AKSEN = new Color(0x2DD4BF);
    public static final Color AKSEN_GELAP = new Color(0x0F766E);
    public static final Color LATAR = new Color(0xF4F7F6);
    public static final Color KARTU = Color.WHITE;
    public static final Color GARIS = new Color(0xE3EBE8);
    public static final Color TEKS = new Color(0x0F2F2B);
    public static final Color TEKS_PUDAR = new Color(0x64748B);
    public static final Color MASUK = new Color(0x059669);
    public static final Color KELUAR = new Color(0xE11D48);
    public static final Color PERINGATAN = new Color(0xF59E0B);

    // Warna tambahan
    public static final Color BELANG = new Color(0xF8FAF9);
    public static final Color TEKS_HEADER = new Color(0xCFE8E2);
    public static final Color JALUR_BILAH = new Color(0xE5ECE9);
    public static final Color BILAH_AMAN = new Color(0x10B981);

    // Warna untuk sidebar dan login (hijau hutan, lime, butter pucat)
    public static final Color LIME = new Color(0xC6F35B);
    public static final Color BUTTER = new Color(0xF3E6A8);
    public static final Color BUTTER_PUDAR = new Color(0xE9E2B4);
    public static final Color SIDEBAR_KARTU = new Color(0x1C4A43);
    public static final Color PIL_AKTIF = new Color(0x14B8A6);
    public static final Color LATAR_LOGIN = new Color(0xF0FCF6);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_TEBAL = FONT.deriveFont(Font.BOLD);
    public static final Font FONT_JUDUL = FONT.deriveFont(Font.BOLD, 24f);
    public static final Font FONT_ANGKA = FONT.deriveFont(Font.BOLD, 22f);
    public static final Font FONT_KECIL = FONT.deriveFont(12f);

    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    static {
        RUPIAH.setMaximumFractionDigits(0);
        RUPIAH.setMinimumFractionDigits(0);
    }

    private Tema() { }

    public static String rupiah(BigDecimal nilai) {
        return RUPIAH.format(nilai);
    }

    public static JLabel label(String teks, Font font, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font);
        l.setForeground(warna);
        return l;
    }

    // Warna bilah/teks sesuai status anggaran: AMAN, MENDEKATI BATAS, MELEWATI BATAS
    public static Color warnaStatus(String status) {
        if (status.startsWith("MELEWATI")) {
            return KELUAR;
        }
        if (status.startsWith("MENDEKATI")) {
            return PERINGATAN;
        }
        return BILAH_AMAN;
    }

    private static Color warnaBaris(int baris) {
        return baris % 2 == 0 ? Color.WHITE : BELANG;
    }

    public static void gayaiField(JTextField f) {
        f.setFont(FONT);
        f.setForeground(TEKS);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xCBD5D1), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    public static void gayaiTabel(JTable tabel) {
        tabel.setFont(FONT);
        tabel.setForeground(TEKS);
        tabel.setRowHeight(40);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(GARIS);
        tabel.setSelectionBackground(new Color(0xCCF2EC));
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);

        // sel biasa: jarak teks sama dengan header + baris belang
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean terpilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, terpilih, false, baris, kolom);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!terpilih) {
                    setBackground(warnaBaris(baris));
                }
                return this;
            }
        });

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean terpilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, terpilih, fokus, baris, kolom);
                setBackground(SIDEBAR);
                setForeground(TEKS_HEADER);
                setFont(FONT_TEBAL);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                // header ikut rata kiri/kanan sesuai isi kolomnya
                int rata = SwingConstants.LEFT;
                TableCellRenderer r = t.getColumnModel().getColumn(kolom).getCellRenderer();
                if (r instanceof DefaultTableCellRenderer) {
                    rata = ((DefaultTableCellRenderer) r).getHorizontalAlignment();
                }
                setHorizontalAlignment(rata);
                return this;
            }
        });
    }

    public static class Tombol extends JButton {
        private final Color dasar;

        public Tombol(String teks, Color dasar) {
            super(teks);
            this.dasar = dasar;
            setFont(FONT_TEBAL);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color warna;
            if (!isEnabled()) {
                warna = new Color(0xB8C2C0);
            } else if (getModel().isPressed()) {
                warna = dasar.darker().darker();
            } else if (getModel().isRollover()) {
                warna = dasar.darker();
            } else {
                warna = dasar;
            }
            g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class Kartu extends JPanel {
        public Kartu() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(GARIS);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(KARTU);
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Logo aplikasi: kotak lime membulat berisi huruf S gelap. */
    public static class Logo implements Icon {
        private final int ukuran;

        public Logo(int ukuran) {
            this.ukuran = ukuran;
        }

        @Override
        public int getIconWidth() {
            return ukuran;
        }

        @Override
        public int getIconHeight() {
            return ukuran;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(LIME);
            g2.fillRoundRect(0, 0, ukuran, ukuran, ukuran * 3 / 10, ukuran * 3 / 10);
            g2.setColor(SIDEBAR);
            g2.setFont(FONT.deriveFont(Font.BOLD, ukuran * 0.55f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("S", (ukuran - fm.stringWidth("S")) / 2,
                    (ukuran - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // Lencana berbentuk pil, mis. untuk status AMAN / MENDEKATI BATAS / MELEWATI BATAS
    public static class Lencana extends JLabel {
        private final Color latar;

        public Lencana(String teks, Color latar, Color tulisan) {
            super(teks, SwingConstants.CENTER);
            this.latar = latar;
            setOpaque(false);
            setFont(FONT_KECIL.deriveFont(Font.BOLD));
            setForeground(tulisan);
            setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static Lencana lencanaStatus(String status) {
        if (status.startsWith("MELEWATI")) {
            return new Lencana(status, new Color(0xFFE4E6), new Color(0x9F1239));
        }
        if (status.startsWith("MENDEKATI")) {
            return new Lencana(status, new Color(0xFEF3C7), new Color(0x92400E));
        }
        return new Lencana(status, new Color(0xD1FAE5), new Color(0x065F46));
    }

    // Bilah progres sendiri, warnanya selalu mengikuti setWarna (tidak dibatalkan Look and Feel)
    public static class BilahProgres extends JComponent {
        private int persen;
        private Color warna = BILAH_AMAN;

        public BilahProgres() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 10));
        }

        public void setPersen(int persen) {
            this.persen = Math.max(0, Math.min(100, persen));
            repaint();
        }

        public void setWarna(Color warna) {
            this.warna = warna;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int tinggi = getHeight();
            g2.setColor(JALUR_BILAH);
            g2.fillRoundRect(0, 0, getWidth(), tinggi, tinggi, tinggi);
            if (persen > 0) {
                int isi = Math.max(tinggi, getWidth() * persen / 100);
                g2.setColor(warna);
                g2.fillRoundRect(0, 0, isi, tinggi, tinggi, tinggi);
            }
            g2.dispose();
        }
    }

    public static class RendererNominal extends DefaultTableCellRenderer {
        public RendererNominal() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai,
                boolean terpilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, terpilih, false, baris, kolom);
            String teks = String.valueOf(nilai);
            if (!terpilih) {
                setForeground(teks.startsWith("+") ? MASUK : teks.startsWith("-") ? KELUAR : TEKS);
                setBackground(warnaBaris(baris));
            }
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return this;
        }
    }
}