package com.koykutuphane.ui.teacher;

import com.koykutuphane.db.KullaniciDAO;
import com.koykutuphane.db.OduncDAO;
import com.koykutuphane.model.Kullanici;
import com.koykutuphane.model.OduncIslem;
import com.koykutuphane.report.ReportExporter;
import com.koykutuphane.ui.common.Refreshable;
import com.koykutuphane.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Raporlama paneli:
 *   1. Ayın Kitap Kurdu — SQL sorgusuyla otomatik bulur, tablo + ödül rozeti
 *   2. Öğrenci Karnesi  — seçili öğrencinin yıllık okumaları, TXT/CSV export
 */
public class RaporlamaPanel extends JPanel implements Refreshable {

    private final OgretmenFrame  parent;
    private final OduncDAO       oduncDAO     = new OduncDAO();
    private final KullaniciDAO   kullaniciDAO = new KullaniciDAO();

    // ─── Ayın Kitap Kurdu bileşenleri ────────────────────────────────────
    private JComboBox<String>    ayCombo;
    private JComboBox<Integer>   yilCombo;
    private JTable               kurduTable;
    private DefaultTableModel    kurduModel;
    private JLabel               birinci;     // büyük ödül etiketi

    // ─── Öğrenci Karnesi bileşenleri ────────────────────────────────────
    private JComboBox<Kullanici> ogrenciCombo;
    private JComboBox<Integer>   karneYilCombo;
    private JTable               karneTable;
    private DefaultTableModel    karneModel;
    private List<OduncIslem>     karneListe;
    private JLabel               karneOzetLbl;

    private static final String[] AYLAR = {
        "Ocak","Şubat","Mart","Nisan","Mayıs","Haziran",
        "Temmuz","Ağustos","Eylül","Ekim","Kasım","Aralık"
    };

    public RaporlamaPanel(OgretmenFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PANEL);
        initUI();
        refresh();
    }

    private void initUI() {
        // Başlık
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titleBar.setBackground(UITheme.BG_PANEL);
        titleBar.setBorder(BorderFactory.createEmptyBorder(16, 16, 4, 16));
        titleBar.add(UITheme.titleLabel("📊  Raporlama"));
        add(titleBar, BorderLayout.NORTH);

        // Ana split: üst = ayın kitap kurdu, alt = öğrenci karnesi
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            buildKurdupanel(), buildKarnePanel());
        split.setDividerLocation(300);
        split.setDividerSize(6);
        split.setBackground(UITheme.BG_DARK);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    // ════════════════════════════════════════════════════════════
    //  BÖLÜM 1 — Ayın Kitap Kurdu
    // ════════════════════════════════════════════════════════════
    private JPanel buildKurdupanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(UITheme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));

        // Kontroller
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        ctrl.setBackground(UITheme.BG_PANEL);
        ctrl.add(UITheme.sectionLabel("🏆  Ayın Kitap Kurdu"));
        ctrl.add(Box.createHorizontalStrut(20));

        ayCombo = UITheme.styledCombo();
        for (String ay : AYLAR) ayCombo.addItem(ay);
        ayCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        ayCombo.setPreferredSize(new Dimension(100, 30));

        yilCombo = UITheme.styledCombo();
        int buYil = LocalDate.now().getYear();
        for (int y = buYil; y >= buYil - 5; y--) yilCombo.addItem(y);
        yilCombo.setPreferredSize(new Dimension(80, 30));

        JButton sorgula = UITheme.primaryButton("  Sorgula  ");
        sorgula.addActionListener(e -> sorgulaKurdu());

        ctrl.add(UITheme.infoLabel("Ay:"));
        ctrl.add(ayCombo);
        ctrl.add(UITheme.infoLabel("Yıl:"));
        ctrl.add(yilCombo);
        ctrl.add(sorgula);

        // Birinci rozeti
        birinci = new JLabel("", SwingConstants.CENTER);
        birinci.setFont(new Font("SansSerif", Font.BOLD, 13));
        birinci.setForeground(UITheme.ACCENT);
        birinci.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        JPanel ctrlRow = new JPanel(new BorderLayout());
        ctrlRow.setBackground(UITheme.BG_PANEL);
        ctrlRow.add(ctrl,     BorderLayout.WEST);
        ctrlRow.add(birinci,  BorderLayout.CENTER);
        p.add(ctrlRow, BorderLayout.NORTH);

        // Tablo
        String[] cols = {"Sıra", "Öğrenci Adı", "Numara", "Sınıf", "Okunan Kitap"};
        kurduModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        kurduTable = new JTable(kurduModel);
        kurduTable.setRowHeight(26);
        kurduTable.setShowGrid(false);
        kurduTable.setBackground(UITheme.BG_PANEL);
        UITheme.styleTableHeader(kurduTable);

        // Birinci satır altın, ikinci gümüş, üçüncü bronz
        kurduTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        kurduTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        kurduTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        kurduTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        kurduTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        DefaultTableCellRenderer madalyaRenderer = new DefaultTableCellRenderer() {
            private final Color[] rozetRenk = {
                new Color(0x4A3000), new Color(0x2A2A2A), new Color(0x3A1A00)
            };
            private final Color[] rozetFg = {
                UITheme.ACCENT, new Color(0xC0C0C0), new Color(0xCD7F32)
            };
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(UITheme.TABLE_SELECT);
                    setForeground(UITheme.TEXT_PRIMARY);
                } else if (row < 3) {
                    setBackground(rozetRenk[row]);
                    setForeground(rozetFg[row]);
                    setFont(getFont().deriveFont(row == 0 ? Font.BOLD : Font.PLAIN));
                } else {
                    setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                    setForeground(UITheme.TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        for (int i = 0; i < cols.length; i++)
            kurduTable.getColumnModel().getColumn(i).setCellRenderer(madalyaRenderer);

        JScrollPane sp = new JScrollPane(kurduTable);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        p.add(sp, BorderLayout.CENTER);

        return p;
    }

    private void sorgulaKurdu() {
        int ay  = ayCombo.getSelectedIndex() + 1;
        int yil = (int) yilCombo.getSelectedItem();
        try {
            List<Object[]> sonuc = oduncDAO.ayinKitapKurdu(yil, ay);
            kurduModel.setRowCount(0);
            int sira = 1;
            for (Object[] row : sonuc) {
                String rozet = sira == 1 ? "🥇" : sira == 2 ? "🥈" : sira == 3 ? "🥉" : String.valueOf(sira);
                kurduModel.addRow(new Object[]{
                    rozet,
                    row[0],   // isim
                    row[1],   // numara
                    row[2] != null ? row[2] : "—", // sınıf
                    row[3] + " kitap"
                });
                sira++;
            }
            if (!sonuc.isEmpty()) {
                Object[] ilk = sonuc.get(0);
                birinci.setText("🏆  " + AYLAR[ay - 1] + " " + yil + " Kitap Kurdu: "
                    + ilk[0] + "  (" + ilk[3] + " kitap)");
            } else {
                birinci.setText("Bu ay için kayıt bulunamadı.");
            }
            parent.setStatus("Kitap kurdu sorgusu: " + AYLAR[ay - 1] + " " + yil);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  BÖLÜM 2 — Öğrenci Karnesi
    // ════════════════════════════════════════════════════════════
    private JPanel buildKarnePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(UITheme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(8, 16, 12, 16));

        // Kontroller
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        ctrl.setBackground(UITheme.BG_PANEL);
        ctrl.add(UITheme.sectionLabel("📋  Öğrenci Karnesi"));
        ctrl.add(Box.createHorizontalStrut(16));

        ogrenciCombo = UITheme.styledCombo();
        ogrenciCombo.setPreferredSize(new Dimension(200, 30));

        karneYilCombo = UITheme.styledCombo();
        int buYil = LocalDate.now().getYear();
        for (int y = buYil; y >= buYil - 5; y--) karneYilCombo.addItem(y);
        karneYilCombo.setPreferredSize(new Dimension(80, 30));

        JButton goruntule = UITheme.primaryButton("  Görüntüle  ");
        JButton txtExport = UITheme.secondaryButton("💾 TXT");
        JButton csvExport = UITheme.secondaryButton("📊 CSV");

        goruntule.addActionListener(e -> karneGoruntule());
        txtExport.addActionListener(e -> karneExport(false));
        csvExport.addActionListener(e -> karneExport(true));

        ctrl.add(UITheme.infoLabel("Öğrenci:"));
        ctrl.add(ogrenciCombo);
        ctrl.add(UITheme.infoLabel("Yıl:"));
        ctrl.add(karneYilCombo);
        ctrl.add(goruntule);
        ctrl.add(txtExport);
        ctrl.add(csvExport);

        karneOzetLbl = UITheme.infoLabel("  ");
        karneOzetLbl.setForeground(UITheme.ACCENT);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(UITheme.BG_PANEL);
        topRow.add(ctrl,         BorderLayout.WEST);
        topRow.add(karneOzetLbl, BorderLayout.SOUTH);
        p.add(topRow, BorderLayout.NORTH);

        // Tablo
        String[] cols = {"No", "Kitap Adı", "Ödünç Tarihi", "Beklenen İade", "Gerçek İade", "Durum"};
        karneModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        karneTable = new JTable(karneModel);
        karneTable.setRowHeight(26);
        karneTable.setShowGrid(false);
        karneTable.setBackground(UITheme.BG_PANEL);
        UITheme.styleTableHeader(karneTable);
        karneTable.setAutoCreateRowSorter(true);

        int[] w = {36, 280, 110, 110, 110, 90};
        for (int i = 0; i < w.length; i++)
            karneTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer durumRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (karneListe != null && row < karneListe.size()) {
                    OduncIslem o = karneListe.get(t.convertRowIndexToModel(row));
                    boolean iade = o.getDurum() == OduncIslem.Durum.IADE_EDILDI;
                    if (sel) {
                        setBackground(UITheme.TABLE_SELECT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    } else {
                        setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                        setForeground(iade ? UITheme.TEXT_SECONDARY : UITheme.WARNING);
                    }
                    if (col == 5) {
                        setForeground(iade ? UITheme.SUCCESS : UITheme.WARNING);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        for (int i = 0; i < cols.length; i++)
            karneTable.getColumnModel().getColumn(i).setCellRenderer(durumRenderer);

        JScrollPane sp = new JScrollPane(karneTable);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        p.add(sp, BorderLayout.CENTER);

        return p;
    }

    private void karneGoruntule() {
        Kullanici secili = (Kullanici) ogrenciCombo.getSelectedItem();
        if (secili == null) {
            JOptionPane.showMessageDialog(this, "Öğrenci seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int yil = (int) karneYilCombo.getSelectedItem();
        try {
            karneListe = oduncDAO.ogrenciYillikKarnesii(secili.getId(), yil);
            karneModel.setRowCount(0);
            int sira = 1;
            for (OduncIslem o : karneListe) {
                String durum = o.getDurum() == OduncIslem.Durum.IADE_EDILDI ? "✓ İade" : "⏳ Ödünçte";
                karneModel.addRow(new Object[]{
                    sira++,
                    o.getKitapBaslik(),
                    o.getOduncTarihStr(),
                    o.getBeklenenIadeStr(),
                    o.getGercekIadeStr().isEmpty() ? "—" : o.getGercekIadeStr(),
                    durum
                });
            }
            long okunan = karneListe.stream()
                .filter(o -> o.getDurum() == OduncIslem.Durum.IADE_EDILDI).count();
            karneOzetLbl.setText(String.format(
                "  %s  |  %d yılı  |  Toplam: %d kitap  |  Tamamlanan: %d  |  Devam eden: %d",
                secili.getTamAd(), yil, karneListe.size(), okunan, karneListe.size() - okunan));
            parent.setStatus(secili.getTamAd() + " karnesi yüklendi — " + yil);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void karneExport(boolean csv) {
        Kullanici secili = (Kullanici) ogrenciCombo.getSelectedItem();
        if (secili == null || karneListe == null || karneListe.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Önce bir öğrenci seçip Görüntüle'ye basın.",
                "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int yil = (int) karneYilCombo.getSelectedItem();

        JFileChooser fc = new JFileChooser();
        String ext = csv ? ".csv" : ".txt";
        fc.setDialogTitle(csv ? "CSV olarak kaydet" : "TXT olarak kaydet");
        fc.setSelectedFile(new java.io.File(
            "karne_" + secili.getKullaniciNo() + "_" + yil + ext));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        java.io.File hedef = fc.getSelectedFile();
        if (!hedef.getName().endsWith(ext))
            hedef = new java.io.File(hedef.getAbsolutePath() + ext);

        try {
            if (csv) ReportExporter.csvYaz(hedef, secili, yil, karneListe);
            else     ReportExporter.txtYaz(hedef, secili, yil, karneListe);
            JOptionPane.showMessageDialog(this,
                "Kaydedildi:\n" + hedef.getAbsolutePath(),
                "Tamam", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Hata: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        try {
            // Öğrenci combobox'ı güncelle
            Kullanici mevcutSecili = (Kullanici) ogrenciCombo.getSelectedItem();
            ogrenciCombo.removeAllItems();
            for (Kullanici k : kullaniciDAO.ogrencileriGetir())
                ogrenciCombo.addItem(k);
            if (mevcutSecili != null) ogrenciCombo.setSelectedItem(mevcutSecili);

            // Otomatik bu ayın sorgusunu yap
            sorgulaKurdu();
        } catch (Exception e) {
            // sessiz — ilk açılışta DAO hazır olmayabilir
        }
    }
}
