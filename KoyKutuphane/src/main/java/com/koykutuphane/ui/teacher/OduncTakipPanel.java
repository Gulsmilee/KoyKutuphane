package com.koykutuphane.ui.teacher;

import com.koykutuphane.db.KitapDAO;
import com.koykutuphane.db.KullaniciDAO;
import com.koykutuphane.db.OduncDAO;
import com.koykutuphane.model.Kitap;
import com.koykutuphane.model.Kullanici;
import com.koykutuphane.model.OduncIslem;
import com.koykutuphane.util.UITheme;
import com.koykutuphane.ui.common.Refreshable;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Ödünç verme, iade alma ve gecikme takibi paneli.
 * Gecikmiş kayıtlar kırmızı, ödünçtekiler normal, iade edilenler soluk gösterilir.
 */
public class OduncTakipPanel extends JPanel implements Refreshable {

    private final OgretmenFrame parent;
    private final OduncDAO     oduncDAO    = new OduncDAO();
    private final KitapDAO     kitapDAO    = new KitapDAO();
    private final KullaniciDAO kullaniciDAO= new KullaniciDAO();

    // Sekmeler: aktif ödünçler / tüm geçmiş
    private JTabbedPane tabPane;

    // Aktif tablo
    private JTable            aktifTable;
    private DefaultTableModel aktifModel;
    private List<OduncIslem>  aktifListe;

    // Gecikme tablo
    private JTable            gecikmeTable;
    private DefaultTableModel gecikmeModel;
    private List<OduncIslem>  gecikmeListe;

    private static final String[] AKTIF_COLS = {
        "ID", "Kitap", "Öğrenci", "Öğrenci No", "Ödünç Tarihi", "Son İade", "Gecikme (gün)"
    };

    public OduncTakipPanel(OgretmenFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PANEL);
        initUI();
        refresh();
    }

    private void initUI() {
        // Başlık + butonlar
        add(buildToolbar(), BorderLayout.NORTH);

        tabPane = new JTabbedPane(JTabbedPane.TOP);
        tabPane.setBackground(UITheme.BG_PANEL);
        tabPane.setForeground(UITheme.TEXT_SECONDARY);

        tabPane.addTab("📚 Aktif Ödünçler",   buildAktifTab());
        tabPane.addTab("🔴 Gecikmeli",          buildGecikmeTab());

        add(tabPane, BorderLayout.CENTER);
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_PANEL);
        bar.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titleRow.setBackground(UITheme.BG_PANEL);
        titleRow.add(UITheme.titleLabel("🔄  Ödünç / İade Takibi"));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(UITheme.BG_PANEL);
        JButton oduncBtn = UITheme.primaryButton("＋ Ödünç Ver");
        JButton iadeBtn  = UITheme.secondaryButton("✓ İade Al");
        JButton yenileBtn= UITheme.secondaryButton("↺ Yenile");

        oduncBtn.addActionListener(e  -> oduncVer());
        iadeBtn.addActionListener(e   -> iadeAl());
        yenileBtn.addActionListener(e -> refresh());

        btnRow.add(oduncBtn); btnRow.add(iadeBtn); btnRow.add(yenileBtn);

        bar.add(titleRow, BorderLayout.WEST);
        bar.add(btnRow,   BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildAktifTab() {
        aktifModel = new DefaultTableModel(AKTIF_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        aktifTable = new JTable(aktifModel);
        aktifTable.setRowHeight(26);
        aktifTable.setShowGrid(false);
        aktifTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        aktifTable.setBackground(UITheme.BG_PANEL);
        UITheme.styleTableHeader(aktifTable);

        int[] w = {40, 280, 160, 100, 110, 110, 100};
        for (int i = 0; i < w.length; i++)
            aktifTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        // Gecikme durumuna göre renklendirme
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (aktifListe == null) return this;
                int mRow = t.convertRowIndexToModel(row);
                if (mRow < aktifListe.size()) {
                    OduncIslem o = aktifListe.get(mRow);
                    if (sel) {
                        setBackground(UITheme.TABLE_SELECT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    } else if (o.isGecikti()) {
                        setBackground(UITheme.DANGER_BG);
                        setForeground(UITheme.DANGER);
                    } else {
                        setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    }
                    // Gecikme günü sütunu vurgulama
                    if (col == 6 && o.gecikmeGunu() > 0) {
                        setForeground(UITheme.DANGER);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        for (int i = 0; i < AKTIF_COLS.length; i++)
            aktifTable.getColumnModel().getColumn(i).setCellRenderer(renderer);

        aktifTable.setAutoCreateRowSorter(true);

        JScrollPane sp = new JScrollPane(aktifTable);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(null);
        return sp;
    }

    private JScrollPane buildGecikmeTab() {
        gecikmeModel = new DefaultTableModel(AKTIF_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        gecikmeTable = new JTable(gecikmeModel);
        gecikmeTable.setRowHeight(26);
        gecikmeTable.setShowGrid(false);
        gecikmeTable.setBackground(UITheme.DANGER_BG);
        gecikmeTable.setForeground(UITheme.DANGER);
        UITheme.styleTableHeader(gecikmeTable);

        int[] w = {40, 280, 160, 100, 110, 110, 100};
        for (int i = 0; i < w.length; i++)
            gecikmeTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer dangerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(sel ? UITheme.TABLE_SELECT : (row % 2 == 0 ? UITheme.DANGER_BG : new Color(0x3A1010)));
                setForeground(sel ? UITheme.TEXT_PRIMARY : UITheme.DANGER);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        for (int i = 0; i < AKTIF_COLS.length; i++)
            gecikmeTable.getColumnModel().getColumn(i).setCellRenderer(dangerRenderer);

        JScrollPane sp = new JScrollPane(gecikmeTable);
        sp.getViewport().setBackground(UITheme.DANGER_BG);
        sp.setBorder(null);
        return sp;
    }

    public void refresh() {
        try {
            aktifListe  = oduncDAO.aktifOduncleriGetir();
            gecikmeListe= oduncDAO.gecikmisList();
            yenilenAktif();
            yenilenGecikme();
            parent.guncelleStatuBar();

            // Sekme başlıklarını güncelle
            tabPane.setTitleAt(0, "📚 Aktif Ödünçler (" + aktifListe.size() + ")");
            tabPane.setTitleAt(1, "🔴 Gecikmeli (" + gecikmeListe.size() + ")");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    private void yenilenAktif() {
        aktifModel.setRowCount(0);
        for (OduncIslem o : aktifListe) {
            long gec = o.gecikmeGunu();
            aktifModel.addRow(new Object[]{
                o.getId(), o.getKitapBaslik(), o.getKullaniciAd(), o.getKullaniciNo(),
                o.getOduncTarihStr(), o.getBeklenenIadeStr(),
                gec > 0 ? "+" + gec : (gec < 0 ? gec : "—")
            });
        }
    }

    private void yenilenGecikme() {
        gecikmeModel.setRowCount(0);
        for (OduncIslem o : gecikmeListe) {
            gecikmeModel.addRow(new Object[]{
                o.getId(), o.getKitapBaslik(), o.getKullaniciAd(), o.getKullaniciNo(),
                o.getOduncTarihStr(), o.getBeklenenIadeStr(), "+" + o.gecikmeGunu()
            });
        }
    }

    // ─── Ödünç Ver Dialog ────────────────────────────────────────────────
    private void oduncVer() {
        JDialog dlg = new JDialog(parent, "Kitap Ödünç Ver", true);
        dlg.setSize(460, 320);
        dlg.setLocationRelativeTo(parent);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Kitap seçimi
        JComboBox<Kitap> kitapCombo = UITheme.styledCombo();
        kitapCombo.setPreferredSize(new Dimension(280, 32));
        try {
            List<Kitap> mevcutKitaplar = kitapDAO.tumKitaplariGetir()
                .stream().filter(Kitap::isMevcut).toList();
            for (Kitap k : mevcutKitaplar) kitapCombo.addItem(k);
        } catch (Exception ignored) {}

        // Öğrenci seçimi
        JComboBox<Kullanici> ogrenciCombo = UITheme.styledCombo();
        ogrenciCombo.setPreferredSize(new Dimension(280, 32));
        try {
            for (Kullanici k : kullaniciDAO.ogrencileriGetir()) ogrenciCombo.addItem(k);
        } catch (Exception ignored) {}

        // İade tarihi (varsayılan: 14 gün)
        JSpinner gunSayisi = new JSpinner(new SpinnerNumberModel(14, 1, 365, 1));
        ((JSpinner.DefaultEditor) gunSayisi.getEditor()).getTextField().setEditable(false);
        gunSayisi.setBackground(UITheme.BG_INPUT);
        gunSayisi.setPreferredSize(new Dimension(80, 32));

        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0.3; form.add(UITheme.infoLabel("Kitap:"), gbc);
        gbc.gridx=1; gbc.weightx=0.7; form.add(kitapCombo, gbc);
        gbc.gridx=0; gbc.gridy=1; gbc.weightx=0.3; form.add(UITheme.infoLabel("Öğrenci:"), gbc);
        gbc.gridx=1; gbc.weightx=0.7; form.add(ogrenciCombo, gbc);
        gbc.gridx=0; gbc.gridy=2; gbc.weightx=0.3; form.add(UITheme.infoLabel("İade Süresi (gün):"), gbc);
        gbc.gridx=1; gbc.weightx=0.7; form.add(gunSayisi, gbc);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnP.setBackground(UITheme.BG_PANEL);
        JButton verBtn  = UITheme.primaryButton("✓ Ödünç Ver");
        JButton iptBtn  = UITheme.secondaryButton("İptal");
        verBtn.addActionListener(e -> {
            Kitap    k = (Kitap)    kitapCombo.getSelectedItem();
            Kullanici u = (Kullanici) ogrenciCombo.getSelectedItem();
            if (k == null || u == null) {
                JOptionPane.showMessageDialog(dlg,
                    "Kitap ve öğrenci seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int gun = (int) gunSayisi.getValue();
            if (gun <= 0) {
                JOptionPane.showMessageDialog(dlg,
                    "İade süresi en az 1 gün olmalıdır.",
                    "Geçersiz Değer", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate iade = LocalDate.now().plusDays(gun);
            try {
                oduncDAO.oduncVer(k.getId(), u.getId(), iade);
                parent.setStatus(u.getTamAd() + " → " + k.getBaslik() + " ödünç verildi.");
                dlg.dispose();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg,
                    ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        iptBtn.addActionListener(e -> dlg.dispose());
        btnP.add(iptBtn); btnP.add(verBtn);

        dlg.setLayout(new BorderLayout());
        JLabel t = UITheme.sectionLabel("  Kitap Ödünç Ver");
        t.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 0));
        dlg.add(t, BorderLayout.NORTH);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.getContentPane().setBackground(UITheme.BG_PANEL);
        dlg.setVisible(true);
    }

    // ─── İade Al ─────────────────────────────────────────────────────────
    private void iadeAl() {
        int viewRow = aktifTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen iade edilecek kaydı seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = aktifTable.convertRowIndexToModel(viewRow);
        OduncIslem secili = aktifListe.get(modelRow);
        int c = JOptionPane.showConfirmDialog(this,
            "\"" + secili.getKitapBaslik() + "\"\n" + secili.getKullaniciAd() + " tarafından iade alınacak.",
            "İade Onayla", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            oduncDAO.iadeEt(secili.getId());
            parent.setStatus(secili.getKitapBaslik() + " iade alındı.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}
