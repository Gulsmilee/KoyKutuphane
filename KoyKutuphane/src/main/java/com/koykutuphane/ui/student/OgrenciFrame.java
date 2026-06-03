package com.koykutuphane.ui.student;

import com.koykutuphane.model.Kullanici;
import com.koykutuphane.util.UITheme;
import com.koykutuphane.ui.common.LoginFrame;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Öğrenci ana penceresi — kısıtlı yetki.
 * Sekmeler: Profilim | Katalog Ara
 */
public class OgrenciFrame extends JFrame {

    private final Kullanici kullanici;
    private OgrenciProfilPanel  profilPanel;
    private OgrenciKatalogPanel katalogPanel;

    public OgrenciFrame(Kullanici kullanici) {
        this.kullanici = kullanici;
        setTitle("Kütüphane — " + kullanici.getTamAd());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setPreferredSize(new Dimension(1050, 680));

        UITheme.apply();
        initUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_DARK);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT_DIM),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(UITheme.BG_DARK);
        JLabel logo = new JLabel("📚");
        logo.setFont(new Font("SansSerif", Font.PLAIN, 26));
        left.add(logo);
        left.add(UITheme.titleLabel("Köy Okulu Kütüphanesi"));
        left.add(UITheme.badgeLabel("ÖĞRENCİ", new Color(0x1A3A1A), UITheme.SUCCESS));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(UITheme.BG_DARK);

        String sinif = kullanici.getSinif() != null ? "  " + kullanici.getSinif() : "";
        right.add(UITheme.infoLabel("👤 " + kullanici.getTamAd() + sinif));

        JButton cikisBtn = UITheme.secondaryButton("Çıkış");
        cikisBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        right.add(cikisBtn);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JTabbedPane buildContent() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(UITheme.BG_PANEL);

        profilPanel  = new OgrenciProfilPanel(kullanici);
        katalogPanel = new OgrenciKatalogPanel();

        tabs.addTab("👤  Profilim & Ödünçlerim", profilPanel);
        tabs.addTab("🔍  Kitap Ara",              katalogPanel);

        // Sekme değişince refresh
        tabs.addChangeListener(e -> {
            int i = tabs.getSelectedIndex();
            if (i == 0) profilPanel.refresh();
            else        katalogPanel.refresh();
        });

        return tabs;
    }

    private JPanel buildFooter() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        bar.setBackground(UITheme.BG_DARK);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        JLabel hint = new JLabel("💡 Kitap aramak için 'Kitap Ara' sekmesini kullanabilirsiniz.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_MUTED);
        bar.add(hint);
        return bar;
    }
}
