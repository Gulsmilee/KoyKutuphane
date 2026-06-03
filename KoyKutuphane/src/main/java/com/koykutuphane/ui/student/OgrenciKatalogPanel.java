package com.koykutuphane.ui.student;

import com.koykutuphane.db.KitapDAO;
import com.koykutuphane.model.Kitap;
import com.koykutuphane.ui.common.Refreshable;
import com.koykutuphane.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Öğrencinin tüm kitapları arayıp mevcudiyetini anlık görebildiği katalog.
 * Dinamik arama: her harf girişinde JTable süzülür.
 * Kategori filtresi: JComboBox.
 * Mevcudiyet: yeşil = rafta, kırmızı = ödünçte.
 */
public class OgrenciKatalogPanel extends JPanel implements Refreshable {

    private final KitapDAO kitapDAO = new KitapDAO();

    private JTextField       aramaField;
    private JComboBox<String> kategoriCombo;
    private JLabel           sonucLbl;
    private JLabel           detayLbl;

    private JTable            table;
    private DefaultTableModel model;
    private List<Kitap>       liste;

    private static final String[] COLS = {
        "Başlık", "Yazar", "Kategori", "Yıl", "Durum", "Raf"
    };

    public OgrenciKatalogPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PANEL);
        initUI();
        refresh();
    }

    private void initUI() {
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildDetay(),   BorderLayout.SOUTH);
    }

    // ─── Araç Çubuğu ────────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel outer = new JPanel(new BorderLayout(0, 4));
        outer.setBackground(UITheme.BG_PANEL);
        outer.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titleRow.setBackground(UITheme.BG_PANEL);
        titleRow.add(UITheme.titleLabel("🔍  Kitap Ara"));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterRow.setBackground(UITheme.BG_PANEL);

        // Arama alanı — dinamik filtreleme
        aramaField = UITheme.styledField(28);
        aramaField.setToolTipText("Başlık veya yazar adıyla anlık filtrele…");
        aramaField.putClientProperty("JTextField.placeholderText", "Kitap adı veya yazar yaz…");
        aramaField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { filtrele(); }
            public void removeUpdate(DocumentEvent e)  { filtrele(); }
            public void changedUpdate(DocumentEvent e) { filtrele(); }
        });

        // Kategori filtresi
        kategoriCombo = UITheme.styledCombo();
        kategoriCombo.setPreferredSize(new Dimension(140, 32));
        kategoriCombo.addActionListener(e -> filtrele());
        yukleKategoriler();

        // Sadece mevcut filtresi
        JCheckBox sadeceMevcutChk = new JCheckBox("Sadece Mevcut");
        sadeceMevcutChk.setBackground(UITheme.BG_PANEL);
        sadeceMevcutChk.setForeground(UITheme.TEXT_SECONDARY);
        sadeceMevcutChk.setFont(UITheme.FONT_BODY);
        sadeceMevcutChk.addActionListener(e -> filtreleChk(sadeceMevcutChk.isSelected()));

        JButton temizleBtn = UITheme.secondaryButton("✕ Temizle");
        temizleBtn.addActionListener(e -> {
            aramaField.setText("");
            kategoriCombo.setSelectedIndex(0);
            sadeceMevcutChk.setSelected(false);
            refresh();
        });

        filterRow.add(UITheme.infoLabel("🔎"));
        filterRow.add(aramaField);
        filterRow.add(UITheme.infoLabel("Kategori:"));
        filterRow.add(kategoriCombo);
        filterRow.add(sadeceMevcutChk);
        filterRow.add(temizleBtn);

        sonucLbl = UITheme.infoLabel("0 kitap");
        JPanel altRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        altRow.setBackground(UITheme.BG_PANEL);
        altRow.add(sonucLbl);

        outer.add(titleRow,  BorderLayout.NORTH);
        outer.add(filterRow, BorderLayout.CENTER);
        outer.add(altRow,    BorderLayout.SOUTH);
        return outer;
    }

    // ─── Tablo ──────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(UITheme.BG_PANEL);
        table.setAutoCreateRowSorter(true);
        UITheme.styleTableHeader(table);

        int[] w = {280, 190, 110, 50, 90, 60};
        for (int i = 0; i < w.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        // Mevcudiyet renklendirme renderer
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (liste == null) return this;
                int mRow = t.convertRowIndexToModel(row);
                if (mRow >= liste.size()) return this;
                Kitap k = liste.get(mRow);

                if (sel) {
                    setBackground(UITheme.TABLE_SELECT);
                    setForeground(UITheme.TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                    setForeground(k.isMevcut() ? UITheme.TEXT_PRIMARY : UITheme.TEXT_MUTED);
                }

                // Durum sütununa özel renk ve ikon
                if (col == 4) {
                    if (k.isMevcut()) {
                        setText("✓ Rafta");
                        setForeground(UITheme.SUCCESS);
                    } else {
                        setText("✗ Ödünçte");
                        setForeground(UITheme.DANGER);
                    }
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        for (int i = 0; i < COLS.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(r);

        // Seçim değişince detay göster
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) gosterDetay();
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        return sp;
    }

    // ─── Alt Detay Çubuğu ────────────────────────────────────────────────
    private JPanel buildDetay() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        detayLbl = new JLabel("Bir kitap seçerek detaylarını görün.");
        detayLbl.setFont(UITheme.FONT_SMALL);
        detayLbl.setForeground(UITheme.TEXT_MUTED);
        p.add(detayLbl);
        return p;
    }

    private void gosterDetay() {
        int row = table.getSelectedRow();
        if (row < 0 || liste == null) return;
        int mRow = table.convertRowIndexToModel(row);
        if (mRow >= liste.size()) return;
        Kitap k = liste.get(mRow);

        String durum = k.isMevcut()
            ? "✓ Rafta  |  " + k.getMevcutAdet() + "/" + k.getToplamAdet() + " mevcut"
            : "✗ Tüm nüshalar ödünçte (" + k.getToplamAdet() + " nüsha)";

        String aciklama = (k.getAciklama() != null && !k.getAciklama().isBlank())
            ? "  —  📝 " + k.getAciklama() : "";

        detayLbl.setText(String.format(
            "📖 %s  —  ✍ %s  —  Kategori: %s  —  Yıl: %d  —  Raf: %s  —  %s%s",
            k.getBaslik(), k.getYazar(), k.getKategori(),
            k.getYayinYili(), k.getRafNo() != null ? k.getRafNo() : "—",
            durum, aciklama
        ));
        detayLbl.setForeground(k.isMevcut() ? UITheme.SUCCESS : UITheme.DANGER);
    }
    // ─── Veri İşlemleri ──────────────────────────────────────────────────
    @Override
    public void refresh() {
        try {
            liste = kitapDAO.tumKitaplariGetir();
            yenilenModel(liste);
            yukleKategoriler();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void filtrele() {
        try {
            String arama    = aramaField.getText();
            String kategori = (String) kategoriCombo.getSelectedItem();
            liste = kitapDAO.ara(arama, kategori);
            yenilenModel(liste);
        } catch (Exception ignored) {}
    }

    private void filtreleChk(boolean sadeceMevcut) {
        try {
            String arama    = aramaField.getText();
            String kategori = (String) kategoriCombo.getSelectedItem();
            List<Kitap> tumListe = kitapDAO.ara(arama, kategori);
            liste = sadeceMevcut
                ? tumListe.stream().filter(Kitap::isMevcut).toList()
                : tumListe;
            yenilenModel(liste);
        } catch (Exception ignored) {}
    }

    private void yenilenModel(List<Kitap> l) {
        model.setRowCount(0);
        for (Kitap k : l) {
            model.addRow(new Object[]{
                k.getBaslik(), k.getYazar(), k.getKategori(),
                k.getYayinYili(),
                k.isMevcut() ? "Rafta" : "Ödünçte",
                k.getRafNo()
            });
        }
        sonucLbl.setText(l.size() + " kitap listeleniyor");
    }

    private void yukleKategoriler() {
        try {
            Object secili = kategoriCombo.getSelectedItem();
            kategoriCombo.removeAllItems();
            for (String kat : kitapDAO.kategorileriGetir())
                kategoriCombo.addItem(kat);
            if (secili != null) kategoriCombo.setSelectedItem(secili);
        } catch (Exception ignored) {}
    }
}
