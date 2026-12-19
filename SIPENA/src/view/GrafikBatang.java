package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

// [ATRIBUSI AI] Kerangka Grafik Batang di buat dengan bantuan Claude (Anthropic). 
public class GrafikBatang extends JComponent {
    private static final Color[] WARNA = {
        new Color(0x14B8A6), new Color(0x0F766E), new Color(0x38BDF8),
        new Color(0xF59E0B), new Color(0xA78BFA)
    };
    private static final int TINGGI_BATANG = 14;
    private static final int LEBAR_LABEL = 110;
    private static final int LEBAR_ANGKA = 120;

    private List<String> nama = new ArrayList<>();
    private List<BigDecimal> nilai = new ArrayList<>();

    public GrafikBatang() {
        setPreferredSize(new Dimension(300, 150));
        setOpaque(false);
    }

    public void setData(List<String> nama, List<BigDecimal> nilai) {
        this.nama = new ArrayList<>(nama);
        this.nilai = new ArrayList<>(nilai);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Tema.FONT);
        FontMetrics fm = g2.getFontMetrics();

        if (nilai.isEmpty()) {
            g2.setColor(Tema.TEKS_PUDAR);
            String pesan = "Belum ada pengeluaran bulan ini";
            g2.drawString(pesan, (getWidth() - fm.stringWidth(pesan)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }

        double terbesar = nilai.get(0).doubleValue();
        for (BigDecimal n : nilai) {
            terbesar = Math.max(terbesar, n.doubleValue());
        }
        int tinggiBaris = Math.min(34, getHeight() / nilai.size());
        int lebarMaks = Math.max(20, getWidth() - LEBAR_LABEL - LEBAR_ANGKA - 12);

        for (int i = 0; i < nilai.size(); i++) {
            int yTengah = i * tinggiBaris + tinggiBaris / 2;
            int panjang = (int) Math.max(4, lebarMaks * nilai.get(i).doubleValue() / terbesar);

            g2.setColor(Tema.TEKS);
            g2.drawString(potong(nama.get(i), fm, LEBAR_LABEL - 8), 0,
                    yTengah + fm.getAscent() / 2 - 1);

            g2.setColor(WARNA[i % WARNA.length]);
            g2.fillRoundRect(LEBAR_LABEL, yTengah - TINGGI_BATANG / 2, panjang, TINGGI_BATANG, 8, 8);

            g2.setColor(Tema.TEKS_PUDAR);
            g2.drawString(Tema.rupiah(nilai.get(i)), LEBAR_LABEL + panjang + 8,
                    yTengah + fm.getAscent() / 2 - 1);
        }
        g2.dispose();
    }

    private static String potong(String teks, FontMetrics fm, int lebarMaks) {
        if (fm.stringWidth(teks) <= lebarMaks) {
            return teks;
        }
        String hasil = teks;
        while (hasil.length() > 1 && fm.stringWidth(hasil + "...") > lebarMaks) {
            hasil = hasil.substring(0, hasil.length() - 1);
        }
        return hasil + "...";
    }
}