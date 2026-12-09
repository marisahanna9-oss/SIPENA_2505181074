package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// [ATRIBUSI AI] Kerangka tema tampilan dibuat dengan bantuan Claude (Anthropic). Dipusatkan di satu kelas agar semua
public final class Tema {
    public static final Color SIDEBAR = new Color(0x0F2D2A);
    public static final Color SIDEBAR_AKTIF = new Color(0x1B4D47);
    public static final Color AKSEN = new Color(0x14B8A6);
    public static final Color AKSEN_GELAP = new Color(0x0F766E);
    public static final Color LATAR = new Color(0xF3F6F5);
    public static final Color KARTU = Color.WHITE;
    public static final Color GARIS = new Color(0xE2E8E6);
    public static final Color TEKS = new Color(0x1F2937);
    public static final Color TEKS_PUDAR = new Color(0x6B7280);
    public static final Color MASUK = new Color(0x16A34A);
    public static final Color KELUAR = new Color(0xDC2626);
    public static final Color PERINGATAN = new Color(0xD97706);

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
        tabel.setRowHeight(32);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(GARIS);
        tabel.setSelectionBackground(new Color(0xCCF2EC));
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean terpilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, terpilih, fokus, baris, kolom);
                setBackground(SIDEBAR);
                setForeground(Color.WHITE);
                setFont(FONT_TEBAL);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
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
    public static class RendererNominal extends DefaultTableCellRenderer {
        public RendererNominal() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai,
                boolean terpilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, terpilih, fokus, baris, kolom);
            String teks = String.valueOf(nilai);
            if (!terpilih) {
                setForeground(teks.startsWith("+") ? MASUK : teks.startsWith("-") ? KELUAR : TEKS);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }
    }
