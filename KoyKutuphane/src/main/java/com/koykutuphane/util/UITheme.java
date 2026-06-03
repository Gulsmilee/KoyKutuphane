package com.koykutuphane.util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Uygulamanın tüm renk, font ve bileşen stillerini yöneten merkezi tema sınıfı.
 * Tasarım fikri: "Kütüphane Ahşap Rafı" – koyu kahverengi zemin, krem metin,
 * vurgu rengi olarak sıcak amber/altın. Modern + sıcak + özgün.
 */
public class UITheme {

    // ─── Palet ──────────────────────────────────────────────────────────
    public static final Color BG_DARK       = new Color(0x1C1410);   // derin espresso
    public static final Color BG_PANEL      = new Color(0x2A1F18);   // koyu kahve
    public static final Color BG_CARD       = new Color(0x332519);   // orta kahve
    public static final Color BG_INPUT      = new Color(0x3D2D20);   // açık kahve
    public static final Color ACCENT        = new Color(0xD4A843);   // altın amber
    public static final Color ACCENT_HOVER  = new Color(0xF0C060);   // açık altın
    public static final Color ACCENT_DIM    = new Color(0x8A6A28);   // soluk altın
    public static final Color TEXT_PRIMARY  = new Color(0xF0E6D3);   // krem
    public static final Color TEXT_SECONDARY= new Color(0xA89070);   // açık kahve metin
    public static final Color TEXT_MUTED    = new Color(0x7A6050);   // soluk metin
    public static final Color DANGER        = new Color(0xE05050);   // kırmızı uyarı
    public static final Color DANGER_BG     = new Color(0x3D1515);   // kırmızı arka plan
    public static final Color SUCCESS       = new Color(0x5CB85C);   // yeşil başarı
    public static final Color SUCCESS_BG    = new Color(0x1A3A1A);   // yeşil arka plan
    public static final Color WARNING       = new Color(0xF0A030);   // turuncu uyarı
    public static final Color BORDER        = new Color(0x4A3520);   // kenarlık
    public static final Color BORDER_LIGHT  = new Color(0x6A5030);   // açık kenarlık
    public static final Color TABLE_ROW_ALT = new Color(0x2F2218);   // tablo satır alt
    public static final Color TABLE_SELECT  = new Color(0x5A3D1A);   // tablo seçili

    // ─── Fontlar ────────────────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("Georgia", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Georgia", Font.ITALIC, 14);
    public static final Font FONT_HEADER   = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BODY     = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO     = new Font("Monospaced", Font.PLAIN, 12);
    public static final Font FONT_BADGE    = new Font("SansSerif", Font.BOLD, 11);

    // ─── Global Look & Feel ──────────────────────────────────────────────
    public static void apply() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        UIManager.put("Panel.background",           BG_PANEL);
        UIManager.put("OptionPane.background",      BG_PANEL);
        UIManager.put("OptionPane.messageForeground",TEXT_PRIMARY);
        UIManager.put("Button.background",          BG_CARD);
        UIManager.put("Button.foreground",          TEXT_PRIMARY);
        UIManager.put("Button.focus",               new Color(0,0,0,0));
        UIManager.put("TextField.background",       BG_INPUT);
        UIManager.put("TextField.foreground",       TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",  ACCENT);
        UIManager.put("TextField.border",           BorderFactory.createLineBorder(BORDER));
        UIManager.put("TextArea.background",        BG_INPUT);
        UIManager.put("TextArea.foreground",        TEXT_PRIMARY);
        UIManager.put("ComboBox.background",        BG_INPUT);
        UIManager.put("ComboBox.foreground",        TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground",TABLE_SELECT);
        UIManager.put("ComboBox.selectionForeground",TEXT_PRIMARY);
        UIManager.put("List.background",            BG_CARD);
        UIManager.put("List.foreground",            TEXT_PRIMARY);
        UIManager.put("List.selectionBackground",   TABLE_SELECT);
        UIManager.put("List.selectionForeground",   TEXT_PRIMARY);
        UIManager.put("ScrollBar.background",       BG_DARK);
        UIManager.put("ScrollBar.thumb",            BORDER_LIGHT);
        UIManager.put("ScrollBar.track",            BG_PANEL);
        UIManager.put("Label.foreground",           TEXT_PRIMARY);
        UIManager.put("Table.background",           BG_PANEL);
        UIManager.put("Table.foreground",           TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground",  TABLE_SELECT);
        UIManager.put("Table.selectionForeground",  ACCENT);
        UIManager.put("Table.gridColor",            BORDER);
        UIManager.put("TableHeader.background",     BG_CARD);
        UIManager.put("TableHeader.foreground",     ACCENT);
        UIManager.put("PasswordField.background",   BG_INPUT);
        UIManager.put("PasswordField.foreground",   TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", ACCENT);
        UIManager.put("TabbedPane.background",      BG_PANEL);
        UIManager.put("TabbedPane.foreground",      TEXT_SECONDARY);
        UIManager.put("TabbedPane.selected",        BG_CARD);
        UIManager.put("TabbedPane.selectedForeground", ACCENT);
        UIManager.put("TabbedPane.contentAreaColor", BG_PANEL);
        UIManager.put("SplitPane.background",       BG_DARK);
        UIManager.put("Separator.foreground",       BORDER);
        UIManager.put("ToolTip.background",         BG_CARD);
        UIManager.put("ToolTip.foreground",         TEXT_PRIMARY);
        UIManager.put("CheckBox.background",        BG_PANEL);
        UIManager.put("CheckBox.foreground",        TEXT_PRIMARY);
        UIManager.put("RadioButton.background",     BG_PANEL);
        UIManager.put("RadioButton.foreground",     TEXT_PRIMARY);
        UIManager.put("Spinner.background",         BG_INPUT);
        UIManager.put("Spinner.foreground",         TEXT_PRIMARY);
        UIManager.put("Dialog.background",          BG_PANEL);
    }

    // ─── Fabrika Metotları ───────────────────────────────────────────────

    /** Birincil aksiyon butonu (altın) */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, ACCENT, BG_DARK, Font.BOLD);
        return btn;
    }

    /** İkincil / nötr buton */
    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, BG_CARD, TEXT_PRIMARY, Font.PLAIN);
        btn.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        return btn;
    }

    /** Tehlike butonu (kırmızı) */
    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, DANGER, Color.WHITE, Font.BOLD);
        return btn;
    }

    private static void styleButton(JButton btn, Color bg, Color fg, int style) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", style, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        // Hover efekti
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color orig = bg;
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bg.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(orig);
            }
        });
    }

    /** Stil uygulanmış JTextField */
    public static JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    /** Stil uygulanmış JPasswordField */
    public static JPasswordField styledPassword(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        pf.setBackground(BG_INPUT);
        pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(ACCENT);
        pf.setFont(FONT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return pf;
    }

    /** Stil uygulanmış JComboBox */
    public static <T> JComboBox<T> styledCombo() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        return cb;
    }

    /** Başlık etiketi */
    public static JLabel titleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(ACCENT);
        return lbl;
    }

    /** Bölüm başlığı etiketi */
    public static JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_HEADER);
        lbl.setForeground(ACCENT);
        return lbl;
    }

    /** Bilgi etiketi */
    public static JLabel infoLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    /** Kart paneli (gölgeli, yuvarlak köşeli görünüm) */
    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        return p;
    }

    /** Tablo başlığını stillendir */
    public static void styleTableHeader(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_CARD);
        header.setForeground(ACCENT);
        header.setFont(FONT_HEADER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_DIM));
        header.setReorderingAllowed(false);
    }

    /** Alternatif satır renkli tablo renderer */
    public static DefaultTableCellRenderer stripedRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(TABLE_SELECT);
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? BG_PANEL : TABLE_ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
    }

    /** Gecikme durumuna göre renkli satır renderer */
    public static DefaultTableCellRenderer overdueRenderer(java.util.function.IntPredicate isOverdue) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(TABLE_SELECT);
                    setForeground(TEXT_PRIMARY);
                } else if (isOverdue.test(row)) {
                    setBackground(DANGER_BG);
                    setForeground(DANGER);
                } else {
                    setBackground(row % 2 == 0 ? BG_PANEL : TABLE_ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
    }

    /** Durum badge paneli */
    public static JLabel badgeLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(" " + text + " ");
        lbl.setFont(FONT_BADGE);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        return lbl;
    }

    /** Separator çizgisi */
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_LIGHT);
        sep.setBackground(BG_PANEL);
        return sep;
    }
}
