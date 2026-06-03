package com.koykutuphane.ui.common;

import com.koykutuphane.db.KullaniciDAO;
import com.koykutuphane.model.Kullanici;
import com.koykutuphane.util.UITheme;
import com.koykutuphane.ui.teacher.OgretmenFrame;
import com.koykutuphane.ui.student.OgrenciFrame;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Giriş ekranı — "Kütüphane rafı" illüstrasyonu + iki aşamalı rol tanımlama.
 * Özgün tasarım: sol tarafta canvas animasyonu, sağda sade giriş formu.
 */
public class LoginFrame extends JFrame {

    private JTextField      kullaniciNoField;
    private JPasswordField  sifreField;
    private JLabel          mesajLabel;
    private KullaniciDAO    kullaniciDAO;

    // Animasyon
    private BookshelfPanel  bookshelf;
    private Timer           animTimer;

    public LoginFrame() {
        kullaniciDAO = new KullaniciDAO();
        setTitle("Köy Okulu Kütüphane Otomasyonu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        initUI();
        pack();
        setLocationRelativeTo(null);
        startAnimation();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        // Sol: İllüstrasyon paneli
        bookshelf = new BookshelfPanel();
        bookshelf.setPreferredSize(new Dimension(340, 520));
        root.add(bookshelf, BorderLayout.WEST);

        // Sağ: Giriş formu
        root.add(buildFormPanel(), BorderLayout.CENTER);

        // Alt şerit
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(UITheme.BG_DARK);
        JLabel footerLbl = new JLabel("© 2025-2026 İstanbul Arel Üniversitesi · Görsel Programlama");
        footerLbl.setFont(UITheme.FONT_SMALL);
        footerLbl.setForeground(UITheme.TEXT_MUTED);
        footer.add(footerLbl);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UITheme.BG_PANEL);
        outer.setPreferredSize(new Dimension(380, 520));
        outer.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, UITheme.BORDER_LIGHT));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));

        // Logo / başlık
        JLabel iconLbl = new JLabel("📚", SwingConstants.CENTER);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 48));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = UITheme.titleLabel("Kütüphane");
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitleLbl = new JLabel("Köy Okulu Otomasyon Sistemi", SwingConstants.CENTER);
        subtitleLbl.setFont(UITheme.FONT_SUBTITLE);
        subtitleLbl.setForeground(UITheme.TEXT_SECONDARY);
        subtitleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(Box.createVerticalStrut(40));
        form.add(iconLbl);
        form.add(Box.createVerticalStrut(10));
        form.add(titleLbl);
        form.add(Box.createVerticalStrut(4));
        form.add(subtitleLbl);
        form.add(Box.createVerticalStrut(36));
        form.add(UITheme.separator());
        form.add(Box.createVerticalStrut(24));

        // Kullanıcı No
        JLabel noLbl = new JLabel("Kullanıcı No / Öğretmen Kodu");
        noLbl.setFont(UITheme.FONT_HEADER);
        noLbl.setForeground(UITheme.TEXT_SECONDARY);
        noLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        kullaniciNoField = UITheme.styledField(20);
        kullaniciNoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kullaniciNoField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Şifre
        JLabel sifreLbl = new JLabel("Şifre");
        sifreLbl.setFont(UITheme.FONT_HEADER);
        sifreLbl.setForeground(UITheme.TEXT_SECONDARY);
        sifreLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sifreField = UITheme.styledPassword(20);
        sifreField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        sifreField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Hata mesajı
        mesajLabel = new JLabel(" ");
        mesajLabel.setFont(UITheme.FONT_SMALL);
        mesajLabel.setForeground(UITheme.DANGER);
        mesajLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Giriş Butonu
        JButton girisBtn = UITheme.primaryButton("  Giriş Yap  ");
        girisBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        girisBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        girisBtn.setFont(new Font("SansSerif", Font.BOLD, 15));

        // Enter tuşu desteği
        ActionListener girisAction = e -> girisYap();
        girisBtn.addActionListener(girisAction);
        sifreField.addActionListener(girisAction);
        kullaniciNoField.addActionListener(e -> sifreField.requestFocus());

        form.add(noLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(kullaniciNoField);
        form.add(Box.createVerticalStrut(16));
        form.add(sifreLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(sifreField);
        form.add(Box.createVerticalStrut(8));
        form.add(mesajLabel);
        form.add(Box.createVerticalStrut(20));
        form.add(girisBtn);
        form.add(Box.createVerticalStrut(30));
        form.add(UITheme.separator());
        form.add(Box.createVerticalStrut(16));

        // İpucu
        JLabel hintLbl = new JLabel("<html><center><span style='color:#7A6050'>Demo Giriş:<br>"
            + "Öğretmen: <b>ogretmen</b> / <b>1234</b><br>"
            + "Öğrenci: <b>101</b> / <b>ali101</b></span></center></html>");
        hintLbl.setFont(UITheme.FONT_SMALL);
        hintLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(hintLbl);

        outer.add(form);
        return outer;
    }

    private void girisYap() {
        String no    = kullaniciNoField.getText().trim();
        String sifre = new String(sifreField.getPassword());

        if (no.isEmpty() || sifre.isEmpty()) {
            mesajLabel.setText("Kullanıcı no ve şifre gerekli.");
            return;
        }

        try {
            Kullanici kullanici = kullaniciDAO.girisYap(no, sifre);
            if (kullanici == null) {
                mesajLabel.setText("Hatalı kullanıcı no veya şifre.");
                sifreField.setText("");
                return;
            }

            // Başarılı giriş → uygun ekrana yönlendir
            animTimer.stop();
            dispose();
            if (kullanici.isOgretmen()) {
                new OgretmenFrame(kullanici);
            } else {
                new OgrenciFrame(kullanici);
            }
        } catch (Exception ex) {
            mesajLabel.setText("Bağlantı hatası: " + ex.getMessage());
        }
    }

    private void startAnimation() {
        animTimer = new Timer(50, e -> bookshelf.tick());
        animTimer.start();
    }

    // ─── İÇ SINIF: Animasyonlu Kitaplık Paneli ──────────────────────────
    /**
     * Solda gösterilen kütüphane rafı illüstrasyonu.
     * Her "tik"te kitaplar hafifçe sallanır, mum titrer, parçacıklar uçar.
     */
    static class BookshelfPanel extends JPanel {
        private float tick      = 0;
        private float candleFlicker = 0f;
        private final float[] bookOffsets = new float[14];
        private final Color[] bookColors  = {
            new Color(0x8B2020), new Color(0x205080), new Color(0x206020),
            new Color(0x806020), new Color(0x602060), new Color(0x204060),
            new Color(0x803010), new Color(0x305080), new Color(0x208040),
            new Color(0x704020), new Color(0x502070), new Color(0x204080),
            new Color(0x703020), new Color(0x406020)
        };

        public BookshelfPanel() {
            setBackground(UITheme.BG_DARK);
        }

        public void tick() {
            tick += 0.04f;
            candleFlicker = (float)(0.85 + 0.15 * Math.sin(tick * 7 + Math.random() * 0.3));
            for (int i = 0; i < bookOffsets.length; i++)
                bookOffsets[i] = (float)(Math.sin(tick * 0.7 + i * 0.9) * 1.5);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int W = getWidth(), H = getHeight();

            // Arka plan degradesi
            GradientPaint bgGrad = new GradientPaint(
                0, 0, new Color(0x251810),
                0, H, new Color(0x100A06));
            g2.setPaint(bgGrad);
            g2.fillRect(0, 0, W, H);

            drawMumIsigiEfekti(g2, W, H);
            drawRaf(g2, W, H, 1, 14); // üst raf
            drawRaf(g2, W, H, 2, 13); // orta raf
            drawRaf(g2, W, H, 3,  8); // alt raf (eksik kitaplar)
            drawMum(g2, W, H);
            drawBaslik(g2, W, H);

            g2.dispose();
        }

        private void drawMumIsigiEfekti(Graphics2D g2, int W, int H) {
            // Mum ışığı halo efekti
            float alpha = 0.18f * candleFlicker;
            RadialGradientPaint halo = new RadialGradientPaint(
                new Point2D.Float(W / 2f, H - 80),
                200,
                new float[]{0f, 1f},
                new Color[]{
                    new Color(1f, 0.7f, 0.1f, alpha),
                    new Color(0f, 0f, 0f, 0f)
                }
            );
            g2.setPaint(halo);
            g2.fillOval(W / 2 - 200, H - 280, 400, 400);
        }

        private void drawRaf(Graphics2D g2, int W, int H, int rafNo, int kitapSayisi) {
            int rafY = 80 + rafNo * 130;
            int startX = 20;
            int bookW = (W - 40) / 15;

            // Raf tahtası
            g2.setColor(new Color(0x5A3A1A));
            g2.fillRoundRect(10, rafY + 90, W - 20, 14, 4, 4);
            // Raf gölgesi
            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillRect(10, rafY + 100, W - 20, 6);

            for (int i = 0; i < kitapSayisi; i++) {
                float yOffset = bookOffsets[i % bookOffsets.length];
                int bx = startX + i * (bookW + 2);
                int by = (int)(rafY + 5 + yOffset);
                int bh = 78 + (i % 3) * 8;

                // Kitap gövdesi
                Color bc = bookColors[i % bookColors.length];
                g2.setColor(bc);
                g2.fillRoundRect(bx, by, bookW - 2, bh, 2, 2);

                // Kitap kenar çizgisi (cilt)
                g2.setColor(bc.darker());
                g2.drawRoundRect(bx, by, bookW - 2, bh, 2, 2);

                // Kitap üstü vurgu
                g2.setColor(bc.brighter().brighter());
                g2.fillRect(bx + 1, by + 1, bookW - 4, 4);

                // Yatay çizgiler (sayfalar)
                g2.setColor(new Color(1f, 1f, 1f, 0.08f));
                for (int y = by + 10; y < by + bh - 5; y += 8)
                    g2.drawLine(bx + 2, y, bx + bookW - 3, y);
            }
        }

        private void drawMum(Graphics2D g2, int W, int H) {
            int cx = W / 2 + 60, cy = H - 80;

            // Mum gövdesi
            g2.setColor(new Color(0xF0EDD0));
            g2.fillRoundRect(cx - 8, cy - 50, 16, 50, 4, 4);
            // Fitil
            g2.setColor(new Color(0x404040));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(cx, cy - 50, cx, cy - 56);

            // Alev
            float fScale = candleFlicker;
            int fH = (int)(22 * fScale);
            int fW = (int)(12 * fScale);

            // Alev parıltısı
            RadialGradientPaint glow = new RadialGradientPaint(
                new Point2D.Float(cx, cy - 56 - fH / 2f),
                fH + 6,
                new float[]{0f, 1f},
                new Color[]{
                    new Color(1f, 0.85f, 0.2f, 0.6f * fScale),
                    new Color(0f, 0f, 0f, 0f)
                }
            );
            g2.setPaint(glow);
            g2.fillOval(cx - fH - 6, cy - 56 - fH - 6, (fH + 6) * 2, (fH + 6) * 2);

            // Alev şekli
            Path2D flame = new Path2D.Float();
            flame.moveTo(cx, cy - 56 - fH);
            flame.curveTo(cx + fW / 2f, cy - 56 - fH / 2f,
                          cx + fW / 3f, cy - 56,                                                                                         
                          cx, cy - 56);
            flame.curveTo(cx - fW / 3f, cy - 56,
                          cx - fW / 2f, cy - 56 - fH / 2f,
                          cx, cy - 56 - fH);

            GradientPaint flamePaint = new GradientPaint(
                cx, cy - 56 - fH, new Color(0xFFFF80),
                cx, cy - 56, new Color(0xFF4000));
            g2.setPaint(flamePaint);
            g2.fill(flame);
        }

        private void drawBaslik(Graphics2D g2, int W, int H) {
            // Alt kısımda metin
            g2.setFont(new Font("Georgia", Font.ITALIC, 13));
            g2.setColor(new Color(UITheme.TEXT_MUTED.getRed(),
                                   UITheme.TEXT_MUTED.getGreen(),
                                   UITheme.TEXT_MUTED.getBlue(), 180));
            FontMetrics fm = g2.getFontMetrics();
            String[] lines = {"Bilgiye açılan kapı,", "köyde de aynı parlar."};
            for (int i = 0; i < lines.length; i++) {
                int x = (W - fm.stringWidth(lines[i])) / 2;
                g2.drawString(lines[i], x, H - 30 + i * 17);
            }
        }
    }
}
