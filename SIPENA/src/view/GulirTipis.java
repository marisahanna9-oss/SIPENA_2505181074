package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

public final class GulirTipis extends BasicScrollBarUI {
    public static final boolean SEMBUNYIKAN = true;

    private static final int LEBAR = 8;

    // dipanggil oleh UIManager lewat nama kelas, jadi harus public static
    public static ComponentUI createUI(JComponent c) {
        return new GulirTipis();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return tombolKosong();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return tombolKosong();
    }

    private static JButton tombolKosong() {
        JButton tombol = new JButton();
        Dimension nol = new Dimension(0, 0);
        tombol.setPreferredSize(nol);
        tombol.setMinimumSize(nol);
        tombol.setMaximumSize(nol);
        tombol.setFocusable(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(false);
        return tombol;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        int ukuran = SEMBUNYIKAN ? 0 : LEBAR + 6;
        return new Dimension(ukuran, ukuran);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(24, 24);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle batas) {
        // jalur dibiarkan transparan
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle batas) {
        if (SEMBUNYIKAN || batas.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isThumbRollover() || isDragging ? new Color(0x94A3B8) : new Color(0xCBD5D1));
        int tepi = 3;
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            g2.fillRoundRect(batas.x + tepi, batas.y + 1, batas.width - 2 * tepi,
                    batas.height - 2, LEBAR, LEBAR);
        } else {
            g2.fillRoundRect(batas.x + 1, batas.y + tepi, batas.width - 2,
                    batas.height - 2 * tepi, LEBAR, LEBAR);
        }
        g2.dispose();
    }
}