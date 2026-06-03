package com.koykutuphane.ui.student;

import com.koykutuphane.db.OduncDAO;
import com.koykutuphane.model.Kullanici;
import com.koykutuphane.model.OduncIslem;
import com.koykutuphane.ui.common.Refreshable;
import com.koykutuphane.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Öğrencinin kendi profilini ve aktif ödünçlerini gördüğü panel.
 */
public class OgrenciProfilPanel extends JPanel implements Refreshable {

    private final Kullanici  kullanici;
    private final OduncDAO   oduncDAO = new OduncDAO();

    // Profil kartı etiketleri
    private JLabel toplamOkuLbl;
    private JLabel aktifOduncLbl;

    // Tablo
    private JTable            table;
    private DefaultTableModel model;
    private List<OduncIslem>  liste;

    public OgrenciProfilPanel(Kullanici kullanici) {
        this.kullanici = kullanici;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG_PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        initUI();
        refresh();
    }

    private void initUI() {
        add(buildProfilKarti(), BorderLayout.NORTH);
        add(buildTable(),       BorderLayout.CENTER);
    }

    // ─── Profil Kartı ────────────────────────────────────────────────────
    private JPanel buildProfilKarti() {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridLayout(1, 4, 24, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_LIGHT),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        card.add(buildStatKutu("👤", "Öğrenci", kullanici.getTamAd()));
        card.add(buildStatKutu("🔢", "Numara",  kullanici.getKullaniciNo()));
        card.add(buildStatKutu("🏫", "Sınıf",
            kullanici.getSinif() != null ? kullanici.getSinif() : "—"));

        // Dinamik istatistikler
        JPanel statP = new JPanel(new GridLayout(2, 1, 0, 6));
        statP.setBackground(UITheme.BG_CARD);
        toplamOkuLbl  = buildDinamikStat("📚", "Toplam Ödünç", "—");
        aktifOduncLbl = buildDinamikStat("⏳", "Aktif Ödünç",  "—");
        statP.add(toplamOkuLbl);
        statP.add(aktifOduncLbl);
        card.add(statP);

        return card;
    }

    private JPanel buildStatKutu(String ikon, String baslik, String deger) {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 2));
        p.setBackground(UITheme.BG_CARD);

        JLabel ikonLbl = new JLabel(ikon + "  " + baslik);
        ikonLbl.setFont(UITheme.FONT_SMALL);
        ikonLbl.setForeground(UITheme.TEXT_MUTED);

        JLabel degerLbl = new JLabel(deger);
        degerLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        degerLbl.setForeground(UITheme.TEXT_PRIMARY);

        p.add(ikonLbl);
        p.add(degerLbl);
        p.add(new JLabel());
        return p;
    }

    private JLabel buildDinamikStat(String ikon, String baslik, String deger) {
        JLabel lbl = new JLabel(ikon + "  " + baslik + ":  " + deger);
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        return lbl;
    }

    // ─── Ödünç Tablosu ───────────────────────────────────────────────────
    private JScrollPane buildTable() {
        String[] cols = {"No", "Kitap Adı", "Ödünç Tarihi", "Son İade", "Durum"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(UITheme.BG_PANEL);
        UITheme.styleTableHeader(table);

        int[] w = {36, 320, 120, 120, 100};
        for (int i = 0; i < w.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (liste != null && row < liste.size()) {
                    OduncIslem o = liste.get(row);
                    if (sel) {
                        setBackground(UITheme.TABLE_SELECT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    } else if (o.isGecikti()) {
                        setBackground(UITheme.DANGER_BG);
                        setForeground(UITheme.DANGER);
                    } else if (o.getDurum() == OduncIslem.Durum.IADE_EDILDI) {
                        setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                        setForeground(UITheme.TEXT_MUTED);
                    } else {
                        setBackground(row % 2 == 0 ? UITheme.BG_PANEL : UITheme.TABLE_ROW_ALT);
                        setForeground(UITheme.TEXT_PRIMARY);
                    }
                    if (col == 4) {
                        boolean iade = o.getDurum() == OduncIslem.Durum.IADE_EDILDI;
                        setForeground(iade ? UITheme.SUCCESS : (o.isGecikti() ? UITheme.DANGER : UITheme.WARNING));
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        for (int i = 0; i < cols.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(r);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(UITheme.BG_PANEL);
        JLabel baslikLbl = UITheme.sectionLabel("📖  Ödünç Geçmişim");
        baslikLbl.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        tableContainer.add(baslikLbl, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(UITheme.BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        tableContainer.add(sp, BorderLayout.CENTER);

        return sp;
    }

    @Override
    public void refresh() {
        try {
            liste = oduncDAO.kullaniciTumGecmisi(kullanici.getId());
            model.setRowCount(0);
            int sira = 1;
            for (OduncIslem o : liste) {
                String durum = switch (o.getDurum()) {
                    case IADE_EDILDI -> "✓ İade Edildi";
                    case ODUNCTE     -> o.isGecikti()
                        ? "⚠ Gecikti (" + o.gecikmeGunu() + " gün)"
                        : "⏳ Ödünçte";
                };
                model.addRow(new Object[]{
                    sira++,
                    o.getKitapBaslik(),
                    o.getOduncTarihStr(),
                    o.getBeklenenIadeStr(),
                    durum
                });
            }
            // İstatistikleri güncelle
            long aktif = liste.stream()
                .filter(o -> o.getDurum() == OduncIslem.Durum.ODUNCTE).count();
            toplamOkuLbl.setText("📚  Toplam Ödünç:  " + liste.size());
            aktifOduncLbl.setText("⏳  Aktif Ödünç:  " + aktif);
            aktifOduncLbl.setForeground(aktif > 0 ? UITheme.WARNING : UITheme.SUCCESS);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }
}
