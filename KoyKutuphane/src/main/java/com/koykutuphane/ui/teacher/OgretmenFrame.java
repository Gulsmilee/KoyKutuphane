package com.koykutuphane.ui.teacher;

import com.koykutuphane.model.Kullanici;
import com.koykutuphane.util.UITheme;
import com.koykutuphane.ui.common.LoginFrame;
import com.koykutuphane.db.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Öğretmen ana penceresi.
 * Üst kısımda dekoratif başlık, sol kenar çubuğu navigasyon,
 * sağ içerik paneli — tek JFrame içinde kart değişimi.
 */
public class OgretmenFrame extends JFrame {

    private final Kullanici kullanici;
    private JLabel statusBar;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Alt paneller
    private KitapYonetimiPanel  kitapPanel;
    private OduncTakipPanel     oduncPanel;
    private UyeKayitPanel       uyePanel;
    private RaporlamaPanel      raporPanel;

    // Durum etiketleri
    private JLabel toplamKitapLbl;
    private JLabel oduncteSayiLbl;

    public OgretmenFrame(Kullanici kullanici) {
        this.kullanici = kullanici;
        setTitle("Kütüphane Yönetim Paneli — Öğretmen: " + kullanici.getTamAd());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setPreferredSize(new Dimension(1280, 780));

        UITheme.apply();
        initUI();
        pack();
        setLocationRelativeTo(null);
        guncelleStatuBar();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);

        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ─── Üst Başlık Çubuğu ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_DARK);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT_DIM),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // Sol: Logo + başlık
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(UITheme.BG_DARK);
        JLabel logoLbl = new JLabel("📚");
        logoLbl.setFont(new Font("SansSerif", Font.PLAIN, 28));
        JLabel titleLbl = UITheme.titleLabel("Köy Okulu Kütüphanesi");
        JLabel roleLbl  = UITheme.badgeLabel("ÖĞRETMEN", UITheme.ACCENT, UITheme.BG_DARK);
        left.add(logoLbl);
        left.add(titleLbl);
        left.add(Box.createHorizontalStrut(8));
        left.add(roleLbl);

        // Sağ: Kullanıcı + çıkış
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(UITheme.BG_DARK);
        JLabel userLbl = UITheme.infoLabel("👤 " + kullanici.getTamAd());
        JButton cikisBtn = UITheme.secondaryButton("Çıkış");
        cikisBtn.addActionListener(e -> cikisYap());
        right.add(userLbl);
        right.add(cikisBtn);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─── Sol Navigasyon Çubuğu ───────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UITheme.BG_PANEL);
        side.setPreferredSize(new Dimension(200, 0));
        side.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 2, UITheme.BORDER),
            BorderFactory.createEmptyBorder(20, 0, 20, 0)
        ));

        JLabel menuLbl = UITheme.sectionLabel("  MENÜ");
        menuLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(menuLbl);
        side.add(Box.createVerticalStrut(10));
        side.add(UITheme.separator());
        side.add(Box.createVerticalStrut(10));

        String[][] menuItems = {
            {"📖", "Kitap Yönetimi",   "kitap"},
            {"🔄", "Ödünç / İade",     "odunc"},
            {"👥", "Üye Kayıt",        "uye"},
            {"📊", "Raporlama",        "rapor"}
        };

        ButtonGroup group = new ButtonGroup();
        for (String[] item : menuItems) {
            JToggleButton btn = buildNavButton(item[0] + "  " + item[1], item[2]);
            group.add(btn);
            side.add(btn);
            side.add(Box.createVerticalStrut(4));
            if (item[2].equals("kitap")) btn.setSelected(true);
        }

        side.add(Box.createVerticalGlue());
        // Alt bilgi
        JLabel verLbl = new JLabel("  v1.0 — 2026", SwingConstants.LEFT);
        verLbl.setFont(UITheme.FONT_SMALL);
        verLbl.setForeground(UITheme.TEXT_MUTED);
        verLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(verLbl);

        return side;
    }

    private JToggleButton buildNavButton(String text, String card) {
        JToggleButton btn = new JToggleButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.TEXT_SECONDARY);
        btn.setBackground(UITheme.BG_PANEL);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 8));

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, card);
            refreshCurrentPanel(card);
        });

        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setBackground(UITheme.TABLE_SELECT);
                btn.setForeground(UITheme.ACCENT);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.ACCENT),
                    BorderFactory.createEmptyBorder(8, 17, 8, 8)
                ));
            } else {
                btn.setBackground(UITheme.BG_PANEL);
                btn.setForeground(UITheme.TEXT_SECONDARY);
                btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 8));
            }
        });

        return btn;
    }

    // ─── İçerik Paneli (CardLayout) ─────────────────────────────────────
    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BG_PANEL);

        kitapPanel = new KitapYonetimiPanel(this);
        oduncPanel = new OduncTakipPanel(this);
        uyePanel   = new UyeKayitPanel(this);
        raporPanel = new RaporlamaPanel(this);

        contentPanel.add(kitapPanel, "kitap");
        contentPanel.add(oduncPanel, "odunc");
        contentPanel.add(uyePanel,   "uye");
        contentPanel.add(raporPanel, "rapor");

        return contentPanel;
    }

    // ─── Alt Durum Çubuğu ────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        bar.setBackground(UITheme.BG_DARK);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        toplamKitapLbl = new JLabel("Toplam: —");
        toplamKitapLbl.setFont(UITheme.FONT_SMALL);
        toplamKitapLbl.setForeground(UITheme.TEXT_SECONDARY);

        oduncteSayiLbl = new JLabel("Ödünçte: —");
        oduncteSayiLbl.setFont(UITheme.FONT_SMALL);
        oduncteSayiLbl.setForeground(UITheme.WARNING);

        statusBar = new JLabel("Hazır");
        statusBar.setFont(UITheme.FONT_SMALL);
        statusBar.setForeground(UITheme.TEXT_MUTED);

        bar.add(new JLabel("●  ") {{
            setForeground(UITheme.SUCCESS); setFont(UITheme.FONT_SMALL);
        }});
        bar.add(toplamKitapLbl);
        bar.add(new JSeparator(JSeparator.VERTICAL) {{
            setPreferredSize(new Dimension(1, 14));
            setForeground(UITheme.BORDER_LIGHT);
        }});
        bar.add(oduncteSayiLbl);
        bar.add(new JSeparator(JSeparator.VERTICAL) {{
            setPreferredSize(new Dimension(1, 14));
            setForeground(UITheme.BORDER_LIGHT);
        }});
        bar.add(statusBar);

        return bar;
    }

    // ─── Yardımcı Metotlar ────────────────────────────────────────────────
    private void refreshCurrentPanel(String card) {
        switch (card) {
            case "kitap" -> kitapPanel.refresh();
            case "odunc" -> oduncPanel.refresh();
            case "uye"   -> uyePanel.refresh();
            case "rapor" -> raporPanel.refresh();
        }
    }

    /** Durum çubuğunu güncel istatistiklerle doldurur. */
    public void guncelleStatuBar() {
        if (statusBar == null || toplamKitapLbl == null || oduncteSayiLbl == null) return;
        try {
            int[] stats = new KitapDAO().istatistikGetir();
            int oduncte = new OduncDAO().aktifOduncSayisi();
            toplamKitapLbl.setText("Toplam Kitap: " + stats[0]);
            oduncteSayiLbl.setText("Ödünçte: " + oduncte);
        } catch (Exception e) {
            statusBar.setText("İstatistik alınamadı: " + e.getMessage());
        }
    }

    /** İşlem mesajı göster. */
    public void setStatus(String msg) {
        if (statusBar == null) return;
        statusBar.setText(msg);
    }
    public Kullanici getKullanici() { return kullanici; }

    private void cikisYap() {
        int c = JOptionPane.showConfirmDialog(this,
            "Çıkmak istediğinizden emin misiniz?",
            "Çıkış", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame();
        }
    }
}
