package com.koykutuphane.ui.teacher;

import com.koykutuphane.db.KullaniciDAO;
import com.koykutuphane.model.Kullanici;
import com.koykutuphane.util.UITheme;
import com.koykutuphane.ui.common.Refreshable;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Öğrenci ve öğretmen üye kayıt, listeleme, düzenleme, aktif/pasif toggle paneli.
 */
public class UyeKayitPanel extends JPanel implements Refreshable {

    private final OgretmenFrame parent;
    private final KullaniciDAO  kullaniciDAO = new KullaniciDAO();

    private JTable            table;
    private DefaultTableModel model;
    private List<Kullanici>   mevcutListe;

    private JTextField aramaField;
    private JLabel     kayitSayisiLbl;

    // *** Sınıf değişkeni — buildTable() içinden erişilebilir ***
    private JButton durumBtn;

    private static final String[] COLS = {
        "ID", "Kullanıcı No", "Ad Soyad", "Rol", "Sınıf", "Durum"
    };

    public UyeKayitPanel(OgretmenFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_PANEL);
        initUI();
        refresh();
    }

    private void initUI() {
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
    }

    // ─── Araç Çubuğu ─────────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel outer = new JPanel(new BorderLayout(0, 8));
        outer.setBackground(UITheme.BG_PANEL);
        outer.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titleRow.setBackground(UITheme.BG_PANEL);
        titleRow.add(UITheme.titleLabel("👥  Üye Kayıt"));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setBackground(UITheme.BG_PANEL);
        aramaField = UITheme.styledField(20);
        aramaField.setToolTipText("Ad, soyad veya numara ile filtrele");
        aramaField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrele(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrele(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrele(); }
        });
        row.add(UITheme.infoLabel("Ara:")); row.add(aramaField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnRow.setBackground(UITheme.BG_PANEL);

        JButton ekleBtn    = UITheme.primaryButton("＋ Üye Ekle");
        JButton duzenleBtn = UITheme.secondaryButton("✎ Düzenle");
        JButton sifreBtn   = UITheme.secondaryButton("🔑 Şifre Değiştir");
        JButton yenileBtn  = UITheme.secondaryButton("↺");

        // durumBtn sınıf değişkeni olarak atanıyor
        durumBtn = UITheme.dangerButton("⊘ Pasife Al");

        ekleBtn.addActionListener(e    -> uyeEkleDialog(null));
        duzenleBtn.addActionListener(e -> uyeDuzenle());
        durumBtn.addActionListener(e   -> uyeDurumToggle());
        sifreBtn.addActionListener(e   -> sifreDegistir());
        yenileBtn.addActionListener(e  -> refresh());

        btnRow.add(ekleBtn); btnRow.add(duzenleBtn);
        btnRow.add(sifreBtn); btnRow.add(durumBtn); btnRow.add(yenileBtn);

        kayitSayisiLbl = UITheme.infoLabel("0 üye");

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setBackground(UITheme.BG_PANEL);
        bottomRow.add(row,    BorderLayout.WEST);
        bottomRow.add(btnRow, BorderLayout.EAST);

        outer.add(titleRow,       BorderLayout.NORTH);
        outer.add(bottomRow,      BorderLayout.CENTER);
        outer.add(kayitSayisiLbl, BorderLayout.SOUTH);
        return outer;
    }

    // ─── Tablo ───────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(UITheme.BG_PANEL);
        UITheme.styleTableHeader(table);
        table.setAutoCreateRowSorter(true);

        int[] w = {40, 110, 200, 90, 80, 80};
        for (int i = 0; i < w.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (mevcutListe != null && row < mevcutListe.size()) {
                    Kullanici k = mevcutListe.get(t.convertRowIndexToModel(row));
                    if (sel) {
                        setBackground(UITheme.TABLE_SELECT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    } else if (!k.isAktif()) {
                        setBackground(new Color(0x2A2010));
                        setForeground(UITheme.TEXT_MUTED);
                    } else {
                        setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        for (int i = 0; i < COLS.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(r);

        // Çift tıklama ile düzenle
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) uyeDuzenle();
            }
        });

        // *** Burada ekliyoruz — table artık hazır, durumBtn de sınıf değişkeni ***
        table.getSelectionModel().addListSelectionListener(ev -> {
            if (ev.getValueIsAdjusting()) return;
            guncellemeDurumButonu();
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        return sp;
    }

    /** Seçili kullanıcıya göre durumBtn metnini ve rengini günceller */
    private void guncellemeDurumButonu() {
        if (durumBtn == null) return;
        Kullanici k = seciliKullanici();
        if (k != null && !k.isAktif()) {
            durumBtn.setText("✓ Aktife Al");
            durumBtn.setBackground(UITheme.SUCCESS);
        } else {
            durumBtn.setText("⊘ Pasife Al");
            durumBtn.setBackground(UITheme.DANGER);
        }
    }

    // ─── Veri ────────────────────────────────────────────────────────────
    @Override
    public void refresh() {
        try {
            mevcutListe = kullaniciDAO.tumKullanicilariGetir();
            yenilenModel(mevcutListe);
            guncellemeDurumButonu();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void filtrele() {
        if (mevcutListe == null) return;
        String arama = aramaField.getText().toLowerCase();
        var filtered = mevcutListe.stream()
            .filter(k -> k.getTamAd().toLowerCase().contains(arama)
                      || k.getKullaniciNo().toLowerCase().contains(arama))
            .toList();
        yenilenModel(filtered);
    }

    private void yenilenModel(List<Kullanici> liste) {
        model.setRowCount(0);
        for (Kullanici k : liste) {
            model.addRow(new Object[]{
                k.getId(), k.getKullaniciNo(), k.getTamAd(),
                k.getRol() == Kullanici.Rol.OGRETMEN ? "Öğretmen" : "Öğrenci",
                k.getSinif() != null ? k.getSinif() : "—",
                k.isAktif() ? "Aktif" : "Pasif"
            });
        }
        if (kayitSayisiLbl != null)
            kayitSayisiLbl.setText(liste.size() + " üye listeleniyor");
    }

    private Kullanici seciliKullanici() {
        if (table == null) return null;
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int mRow = table.convertRowIndexToModel(row);
        if (mevcutListe == null || mRow >= mevcutListe.size()) return null;
        return mevcutListe.get(mRow);
    }

    // ─── Aktif / Pasif Toggle ─────────────────────────────────────────────
    private void uyeDurumToggle() {
        Kullanici k = seciliKullanici();
        if (k == null) {
            JOptionPane.showMessageDialog(this, "Önce bir üye seçin.",
                "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean suanAktif = k.isAktif();
        String mesaj = suanAktif
            ? k.getTamAd() + " pasife alınacak. Devam?"
            : k.getTamAd() + " tekrar aktive edilecek. Devam?";
        int c = JOptionPane.showConfirmDialog(this, mesaj,
            suanAktif ? "Pasife Al" : "Aktife Al", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            if (suanAktif) {
                kullaniciDAO.pasifYap(k.getId());
                parent.setStatus(k.getTamAd() + " pasife alındı.");
            } else {
                kullaniciDAO.aktifYap(k.getId());
                parent.setStatus(k.getTamAd() + " aktive edildi.");
            }
            refresh();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─── Üye Ekle / Düzenle Dialog ───────────────────────────────────────
    private void uyeEkleDialog(Kullanici mevcut) {
        boolean isEdit = mevcut != null;
        JDialog dlg = new JDialog(parent, isEdit ? "Üye Düzenle" : "Yeni Üye Ekle", true);
        dlg.setSize(420, 400);
        dlg.setLocationRelativeTo(parent);
        dlg.getContentPane().setBackground(UITheme.BG_PANEL);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField     noF    = UITheme.styledField(15);
        JTextField     adF    = UITheme.styledField(15);
        JTextField     soyadF = UITheme.styledField(15);
        JTextField     sinifF = UITheme.styledField(10);
        JPasswordField sifreF = UITheme.styledPassword(15);
        JComboBox<String> rolCombo = UITheme.styledCombo();
        rolCombo.addItem("Öğrenci"); rolCombo.addItem("Öğretmen");

        if (isEdit) {
            noF.setText(mevcut.getKullaniciNo()); noF.setEnabled(false);
            adF.setText(mevcut.getAd());
            soyadF.setText(mevcut.getSoyad());
            if (mevcut.getSinif() != null) sinifF.setText(mevcut.getSinif());
            rolCombo.setSelectedItem(mevcut.isOgretmen() ? "Öğretmen" : "Öğrenci");
            rolCombo.setEnabled(false);
        }

        Object[][] rows = {
            {"Kullanıcı No *", noF},
            {"Ad *",           adF},
            {"Soyad *",        soyadF},
            {"Rol *",          rolCombo},
            {"Sınıf",          sinifF},
            {isEdit ? "Yeni Şifre (boş=değişmez)" : "Şifre *", sifreF}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.35;
            form.add(UITheme.infoLabel((String) rows[i][0]), gbc);
            gbc.gridx = 1; gbc.weightx = 0.65;
            form.add((JComponent) rows[i][1], gbc);
        }

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnP.setBackground(UITheme.BG_PANEL);
        JButton kaydetBtn = UITheme.primaryButton(isEdit ? "💾 Güncelle" : "＋ Ekle");
        JButton iptalBtn  = UITheme.secondaryButton("İptal");

        kaydetBtn.addActionListener(e -> {
            try {
                String ad    = adF.getText().trim();
                String soyad = soyadF.getText().trim();
                String sifre = new String(sifreF.getPassword());
                if (ad.isEmpty() || soyad.isEmpty())
                    throw new IllegalArgumentException("Ad ve soyad zorunludur.");
                if (!isEdit && sifre.isEmpty())
                    throw new IllegalArgumentException("Şifre zorunludur.");

                Kullanici.Rol rol = "Öğretmen".equals(rolCombo.getSelectedItem())
                    ? Kullanici.Rol.OGRETMEN : Kullanici.Rol.OGRENCI;

                if (isEdit) {
                    mevcut.setAd(ad); mevcut.setSoyad(soyad);
                    mevcut.setSinif(sinifF.getText().trim());
                    kullaniciDAO.guncelle(mevcut);
                    if (!sifre.isEmpty()) kullaniciDAO.sifreDegistir(mevcut.getId(), sifre);
                    parent.setStatus("Güncellendi: " + mevcut.getTamAd());
                } else {
                    Kullanici yeni = new Kullanici(0, noF.getText().trim(),
                        ad, soyad, rol, sinifF.getText().trim(), true);
                    kullaniciDAO.ekle(yeni, sifre);
                    parent.setStatus("Yeni üye eklendi: " + yeni.getTamAd());
                }
                dlg.dispose();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        iptalBtn.addActionListener(e -> dlg.dispose());
        btnP.add(iptalBtn); btnP.add(kaydetBtn);

        dlg.setLayout(new BorderLayout());
        JLabel t = UITheme.sectionLabel(isEdit ? "  Üye Düzenle" : "  Yeni Üye Ekle");
        t.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 0));
        dlg.add(t,    BorderLayout.NORTH);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void uyeDuzenle() {
        Kullanici k = seciliKullanici();
        if (k == null) {
            JOptionPane.showMessageDialog(this, "Önce bir üye seçin.",
                "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        uyeEkleDialog(k);
    }

    private void sifreDegistir() {
        Kullanici k = seciliKullanici();
        if (k == null) {
            JOptionPane.showMessageDialog(this, "Önce bir üye seçin.",
                "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JPasswordField pf = UITheme.styledPassword(20);
        int res = JOptionPane.showConfirmDialog(this, pf,
            k.getTamAd() + " için yeni şifre girin:", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;
        String yeniSifre = new String(pf.getPassword());
        if (yeniSifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Şifre boş olamaz.");
            return;
        }
        try {
            kullaniciDAO.sifreDegistir(k.getId(), yeniSifre);
            JOptionPane.showMessageDialog(this, "Şifre güncellendi.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}