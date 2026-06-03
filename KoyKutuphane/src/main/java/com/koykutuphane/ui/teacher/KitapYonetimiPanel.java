package com.koykutuphane.ui.teacher;

import com.koykutuphane.db.KitapDAO;
import com.koykutuphane.model.Kitap;
import com.koykutuphane.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Vector;

import com.koykutuphane.ui.common.Refreshable;

/**
 * Kitap ekleme, silme, güncelleme, listeleme ve anlık arama paneli.
 */
public class KitapYonetimiPanel extends JPanel implements Refreshable {

    private final OgretmenFrame parent;
    private final KitapDAO     kitapDAO = new KitapDAO();

    // Tablo
    private JTable              table;
    private DefaultTableModel   model;
    private List<Kitap>         mevcutListe;

    // Filtreler
    private JTextField  aramaField;
    private JComboBox<String> kategoriCombo;

    // Durum
    private JLabel kayitSayisiLbl;

    private static final String[] SUTUNLAR = {
        "ID", "Başlık", "Yazar", "Kategori", "Yıl", "Toplam", "Mevcut", "Raf"
    };

    public KitapYonetimiPanel(OgretmenFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PANEL);
        initUI();
        refresh();
    }

    private void initUI() {
        // Üst araç çubuğu
        add(buildToolbar(), BorderLayout.NORTH);

        // Tablo
        add(buildTable(), BorderLayout.CENTER);
    }

    // ─── Araç Çubuğu ────────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel outer = new JPanel(new BorderLayout(0, 8));
        outer.setBackground(UITheme.BG_PANEL);
        outer.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

        // Başlık
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setBackground(UITheme.BG_PANEL);
        titleRow.add(UITheme.titleLabel("📖  Kitap Yönetimi"));
        outer.add(titleRow, BorderLayout.NORTH);

        // Arama + filtre + butonlar
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setBackground(UITheme.BG_PANEL);

        // Dinamik arama alanı
        JLabel aramaLbl = UITheme.infoLabel("Arama:");
        aramaField = UITheme.styledField(20);
        aramaField.setToolTipText("Başlık veya yazar adıyla anlık filtrele");
        // Anlık filtreleme
        aramaField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { filtrele(); }
            public void removeUpdate(DocumentEvent e)  { filtrele(); }
            public void changedUpdate(DocumentEvent e) { filtrele(); }
        });

        // Kategori filtresi
        JLabel katLbl = UITheme.infoLabel("Kategori:");
        kategoriCombo = UITheme.styledCombo();
        kategoriCombo.setPreferredSize(new Dimension(140, 32));
        kategoriCombo.addActionListener(e -> filtrele());
        yukleKategoriler();

        row.add(aramaLbl);
        row.add(aramaField);
        row.add(Box.createHorizontalStrut(8));
        row.add(katLbl);
        row.add(kategoriCombo);

        // Sağ: Butonlar
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnRow.setBackground(UITheme.BG_PANEL);
        JButton ekleBtn    = UITheme.primaryButton("＋ Kitap Ekle");
        JButton duzenleBtn = UITheme.secondaryButton("✎ Düzenle");
        JButton silBtn     = UITheme.dangerButton("✕ Sil");
        JButton yenileBtn  = UITheme.secondaryButton("↺ Yenile");

        ekleBtn.addActionListener(e    -> kitapEkleDialog(null));
        duzenleBtn.addActionListener(e -> kitapDuzenle());
        silBtn.addActionListener(e     -> kitapSil());
        yenileBtn.addActionListener(e  -> refresh());

        btnRow.add(ekleBtn); btnRow.add(duzenleBtn); btnRow.add(silBtn); btnRow.add(yenileBtn);

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setBackground(UITheme.BG_PANEL);
        bottomRow.add(row,    BorderLayout.WEST);
        bottomRow.add(btnRow, BorderLayout.EAST);

        // Kayıt sayısı
        kayitSayisiLbl = UITheme.infoLabel("0 kitap");
        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        countRow.setBackground(UITheme.BG_PANEL);
        countRow.add(kayitSayisiLbl);

        outer.add(bottomRow, BorderLayout.CENTER);
        outer.add(countRow,  BorderLayout.SOUTH);
        return outer;
    }

    // ─── Tablo ──────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        model = new DefaultTableModel(SUTUNLAR, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return (c == 0 || c == 4 || c == 5 || c == 6) ? Integer.class : String.class;
            }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(UITheme.BG_PANEL);
        table.setForeground(UITheme.TEXT_PRIMARY);
        UITheme.styleTableHeader(table);

        // Sütun genişlikleri
        int[] widths = {40, 260, 180, 110, 50, 60, 60, 60};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Renderer (alternatif satır + mevcut/ödünç rengi)
        DefaultTableCellRenderer stripedRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                int mevcutIdx = convertRowToModel(row);
                if (mevcutIdx >= 0 && mevcutIdx < mevcutListe.size()) {
                    Kitap k = mevcutListe.get(mevcutIdx);
                    if (sel) {
                        setBackground(UITheme.TABLE_SELECT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    } else if (!k.isMevcut()) {
                        setBackground(UITheme.DANGER_BG);
                        setForeground(UITheme.TEXT_SECONDARY);
                    } else {
                        setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
            private int convertRowToModel(int row) {
                try { return table.convertRowIndexToModel(row); } catch (Exception e) { return row; }
            }
        };
        for (int i = 0; i < SUTUNLAR.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(stripedRenderer);

        // Sıralama
        table.setAutoCreateRowSorter(true);

        // Çift tıklama ile düzenleme
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) kitapDuzenle();
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(UITheme.BG_PANEL);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        return sp;
    }

    // ─── Veri Yükleme ────────────────────────────────────────────────────
    public void refresh() {
        try {
            String arama    = aramaField != null ? aramaField.getText() : "";
            String kategori = kategoriCombo != null ? (String) kategoriCombo.getSelectedItem() : "Tümü";
            mevcutListe = kitapDAO.ara(arama, kategori);
            yenilenModel();
            parent.guncelleStatuBar();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrele() {
        try {
            String arama    = aramaField.getText();
            String kategori = (String) kategoriCombo.getSelectedItem();
            mevcutListe = kitapDAO.ara(arama, kategori);
            yenilenModel();
        } catch (Exception e) { /* sessiz */ }
    }

    private void yenilenModel() {
        model.setRowCount(0);
        for (Kitap k : mevcutListe) {
            model.addRow(new Object[]{
                k.getId(), k.getBaslik(), k.getYazar(), k.getKategori(),
                k.getYayinYili(), k.getToplamAdet(), k.getMevcutAdet(), k.getRafNo()
            });
        }
        if (kayitSayisiLbl != null)
            kayitSayisiLbl.setText(mevcutListe.size() + " kitap listeleniyor");
    }

    private void yukleKategoriler() {
        try {
            kategoriCombo.removeAllItems();
            for (String kat : kitapDAO.kategorileriGetir())
                kategoriCombo.addItem(kat);
        } catch (Exception e) { /* sessiz */ }
    }

    // ─── Seçili Kitabı Al ────────────────────────────────────────────────
    private Kitap seciliKitap() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        return modelRow < mevcutListe.size() ? mevcutListe.get(modelRow) : null;
    }

    // ─── Dialog: Ekle / Düzenle ──────────────────────────────────────────
    private void kitapEkleDialog(Kitap mevcut) {
        boolean isEdit = mevcut != null;
        JDialog dlg = new JDialog(parent, isEdit ? "Kitap Düzenle" : "Yeni Kitap Ekle", true);
        dlg.setSize(480, 520);
        dlg.setLocationRelativeTo(parent);
        dlg.getContentPane().setBackground(UITheme.BG_PANEL);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Alanlar
        JTextField baslikF   = UITheme.styledField(25);
        JTextField yazarF    = UITheme.styledField(25);
        JTextField isbnF     = UITheme.styledField(25);
        JTextField kategoriF = UITheme.styledField(25);
        JTextField yilF      = UITheme.styledField(6);
        JTextField adetF     = UITheme.styledField(6);
        JTextField rafF      = UITheme.styledField(10);
        JTextArea  aciklamaF = new JTextArea(3, 25);
        aciklamaF.setBackground(UITheme.BG_INPUT);
        aciklamaF.setForeground(UITheme.TEXT_PRIMARY);
        aciklamaF.setFont(UITheme.FONT_BODY);
        aciklamaF.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT));
        aciklamaF.setLineWrap(true);

        if (isEdit) {
            baslikF.setText(mevcut.getBaslik());
            yazarF.setText(mevcut.getYazar());
            isbnF.setText(mevcut.getIsbn());
            kategoriF.setText(mevcut.getKategori());
            yilF.setText(String.valueOf(mevcut.getYayinYili()));
            adetF.setText(String.valueOf(mevcut.getToplamAdet()));
            rafF.setText(mevcut.getRafNo());
            if (mevcut.getAciklama() != null) aciklamaF.setText(mevcut.getAciklama());
        }

        String[][] fields = {
            {"Başlık *", ""}, {"Yazar *", ""}, {"ISBN", ""}, {"Kategori *", ""},
            {"Yayın Yılı", ""}, {"Toplam Adet *", ""}, {"Raf No", ""}, {"Açıklama", ""}
        };
        JTextField[] tfArr = {baslikF, yazarF, isbnF, kategoriF, yilF, adetF, rafF, null};

        int row = 0;
        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
            form.add(UITheme.infoLabel(fields[i][0]), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            if (i == 7) form.add(new JScrollPane(aciklamaF), gbc);
            else        form.add(tfArr[i], gbc);
            row++;
        }

        // Butonlar
        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnP.setBackground(UITheme.BG_PANEL);
        JButton kaydetBtn = UITheme.primaryButton(isEdit ? "💾 Güncelle" : "＋ Ekle");
        JButton iptalBtn  = UITheme.secondaryButton("İptal");

        kaydetBtn.addActionListener(e -> {
            try {
                String baslik   = baslikF.getText().trim();
                String yazar    = yazarF.getText().trim();
                String kategori = kategoriF.getText().trim();
                if (baslik.isEmpty() || yazar.isEmpty() || kategori.isEmpty())
                    throw new IllegalArgumentException("Başlık, yazar ve kategori zorunludur.");
                int yil  = yilF.getText().trim().isEmpty() ? 0 : Integer.parseInt(yilF.getText().trim());
                int adet = adetF.getText().trim().isEmpty() ? 1 : Integer.parseInt(adetF.getText().trim());

                if (isEdit) {
                    mevcut.setBaslik(baslik); mevcut.setYazar(yazar);
                    mevcut.setIsbn(isbnF.getText().trim()); mevcut.setKategori(kategori);
                    mevcut.setYayinYili(yil); mevcut.setToplamAdet(adet);
                    mevcut.setRafNo(rafF.getText().trim());
                    mevcut.setAciklama(aciklamaF.getText().trim());
                    kitapDAO.guncelle(mevcut);
                    parent.setStatus("Kitap güncellendi: " + baslik);
                } else {
                    Kitap yeni = new Kitap(0, isbnF.getText().trim(), baslik, yazar,
                        kategori, yil, adet, adet, rafF.getText().trim(),
                        aciklamaF.getText().trim(), "");
                    kitapDAO.ekle(yeni);
                    parent.setStatus("Kitap eklendi: " + baslik);
                }
                dlg.dispose();
                refresh();
                yukleKategoriler();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Yıl ve adet sayı olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        iptalBtn.addActionListener(e -> dlg.dispose());

        btnP.add(iptalBtn); btnP.add(kaydetBtn);

        dlg.setLayout(new BorderLayout());
        JLabel dlgTitle = UITheme.sectionLabel(isEdit ? "  Kitap Düzenle" : "  Yeni Kitap Ekle");
        dlgTitle.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 0));
        dlg.add(dlgTitle, BorderLayout.NORTH);
        dlg.add(new JScrollPane(form) {{
            setBackground(UITheme.BG_PANEL); getViewport().setBackground(UITheme.BG_PANEL);
            setBorder(null);
        }}, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void kitapDuzenle() {
        Kitap secili = seciliKitap();
        if (secili == null) {
            JOptionPane.showMessageDialog(this, "Lütfen bir kitap seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kitapEkleDialog(secili);
    }

    private void kitapSil() {
        Kitap secili = seciliKitap();
        if (secili == null) {
            JOptionPane.showMessageDialog(this, "Lütfen bir kitap seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int c = JOptionPane.showConfirmDialog(this,
            "\"" + secili.getBaslik() + "\" silinecek. Emin misiniz?",
            "Sil", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            kitapDAO.sil(secili.getId());
            parent.setStatus("Silindi: " + secili.getBaslik());
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}
