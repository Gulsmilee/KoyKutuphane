package com.koykutuphane.db;

import com.koykutuphane.model.OduncIslem;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Ödünç işlemleri (zimmet / iade) veritabanı işlemleri.
 */
public class OduncDAO implements GenelDAO<OduncIslem> {

    private final Connection conn;

    public OduncDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─── GenelDAO<OduncIslem> sözleşmesi ────────────────────────────────
    @Override
    public int ekle(OduncIslem o) throws SQLException {
        oduncVer(o.getKitapId(), o.getKullaniciId(), o.getBeklenenIade());
        return -1; // id dönmek gerekmez
    }
    @Override
    public void guncelle(OduncIslem o) throws SQLException {
        if (o.getDurum() == OduncIslem.Durum.IADE_EDILDI) iadeEt(o.getId());
    }
    @Override
    public void sil(int id) throws SQLException { iadeEt(id); }
    @Override
    public OduncIslem idIleGetir(int id) throws SQLException {
        String sql = joinSql() + " WHERE o.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            List<OduncIslem> list = mapResultSet(ps.executeQuery());
            return list.isEmpty() ? null : list.get(0);
        }
    }
    @Override
    public List<OduncIslem> tumunuGetir() throws SQLException {
        return aktifOduncleriGetir();
    }

    // ─── Aktif ödünçler (tüm) ────────────────────────────────────────────
    public List<OduncIslem> aktifOduncleriGetir() throws SQLException {
        String sql = joinSql() + " WHERE o.durum='ODUNCTE' ORDER BY o.beklenen_iade";
        return executeQuery(sql);
    }

    // ─── Belirli kullanıcının aktif ödünçleri ────────────────────────────
    public List<OduncIslem> kullaniciAktifOduncleri(int kullaniciId) throws SQLException {
        String sql = joinSql() + " WHERE o.durum='ODUNCTE' AND o.kullanici_id=? ORDER BY o.beklenen_iade";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            return mapResultSet(ps.executeQuery());
        }
    }

    // ─── Belirli kullanıcının tüm geçmişi ────────────────────────────────
    public List<OduncIslem> kullaniciTumGecmisi(int kullaniciId) throws SQLException {
        String sql = joinSql() + " WHERE o.kullanici_id=? ORDER BY o.odunc_tarih DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            return mapResultSet(ps.executeQuery());
        }
    }

    // ─── Gecikmiş ödünçler ───────────────────────────────────────────────
    public List<OduncIslem> gecikmisList() throws SQLException {
        String sql = joinSql()
            + " WHERE o.durum='ODUNCTE' AND o.beklenen_iade < date('now') ORDER BY o.beklenen_iade";
        return executeQuery(sql);
    }

    // ─── Ödünç ver ───────────────────────────────────────────────────────
    public void oduncVer(int kitapId, int kullaniciId, LocalDate beklenenIade) throws SQLException {
        // Zaten ödünçte mi?
        String checkSql = "SELECT COUNT(*) FROM odunc_islemleri WHERE kitap_id=? AND kullanici_id=? AND durum='ODUNCTE'";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, kitapId); ps.setInt(2, kullaniciId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0)
                throw new SQLException("Bu kitap zaten bu kullanıcıda ödünçte!");
        }

        conn.setAutoCommit(false);
        try {
            // İslem ekle
            String insertSql = """
                INSERT INTO odunc_islemleri(kitap_id,kullanici_id,beklenen_iade)
                VALUES(?,?,?)""";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, kitapId);
                ps.setInt(2, kullaniciId);
                ps.setString(3, beklenenIade.toString());
                ps.executeUpdate();
            }
            // Mevcut adedi azalt
            new KitapDAO().mevcutAdetGuncelle(kitapId, -1);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ─── İade et ─────────────────────────────────────────────────────────
    public void iadeEt(int oduncId) throws SQLException {
        // Ödünç kaydını bul
        String findSql = "SELECT kitap_id FROM odunc_islemleri WHERE id=? AND durum='ODUNCTE'";
        int kitapId;
        try (PreparedStatement ps = conn.prepareStatement(findSql)) {
            ps.setInt(1, oduncId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new SQLException("Geçerli bir ödünç kaydı bulunamadı.");
            kitapId = rs.getInt(1);
        }

        conn.setAutoCommit(false);
        try {
            String updateSql = """
                UPDATE odunc_islemleri
                SET durum='IADE_EDILDI', gercek_iade=date('now')
                WHERE id=?""";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, oduncId);
                ps.executeUpdate();
            }
            new KitapDAO().mevcutAdetGuncelle(kitapId, +1);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ─── Ayın Kitap Kurdu ─────────────────────────────────────────────────
    /** O ay en çok kitap iade eden / ödünç alan kullanıcı */
    public List<Object[]> ayinKitapKurdu(int yil, int ay) throws SQLException {
        String sql = """
            SELECT k.ad || ' ' || k.soyad AS isim,
                   k.kullanici_no,
                   k.sinif,
                   COUNT(*) AS adet
            FROM odunc_islemleri o
            JOIN kullanicilar k ON k.id = o.kullanici_id
            WHERE strftime('%Y', o.odunc_tarih) = ?
              AND strftime('%m', o.odunc_tarih) = ?
              AND k.rol = 'OGRENCI'
            GROUP BY o.kullanici_id
            ORDER BY adet DESC
            LIMIT 10""";
        List<Object[]> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.format("%04d", yil));
            ps.setString(2, String.format("%02d", ay));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("isim"),
                    rs.getString("kullanici_no"),
                    rs.getString("sinif"),
                    rs.getInt("adet")
                });
            }
        }
        return list;
    }

    // ─── Öğrenci yıllık özet ─────────────────────────────────────────────
    public List<OduncIslem> ogrenciYillikKarnesii(int kullaniciId, int yil) throws SQLException {
        String sql = joinSql()
            + " WHERE o.kullanici_id=? AND strftime('%Y',o.odunc_tarih)=? ORDER BY o.odunc_tarih";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            ps.setString(2, String.valueOf(yil));
            return mapResultSet(ps.executeQuery());
        }
    }

    // ─── İstatistik ──────────────────────────────────────────────────────
    public int aktifOduncSayisi() throws SQLException {
        String sql = "SELECT COUNT(*) FROM odunc_islemleri WHERE durum='ODUNCTE'";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ─── Yardımcılar ─────────────────────────────────────────────────────
    private String joinSql() {
        return """
            SELECT o.id, o.kitap_id, o.kullanici_id,
                   ki.baslik AS kitap_baslik,
                   ku.ad || ' ' || ku.soyad AS kullanici_ad,
                   ku.kullanici_no,
                   o.odunc_tarih, o.beklenen_iade, o.gercek_iade, o.durum
            FROM odunc_islemleri o
            JOIN kitaplar    ki ON ki.id = o.kitap_id
            JOIN kullanicilar ku ON ku.id = o.kullanici_id""";
    }

    private List<OduncIslem> executeQuery(String sql) throws SQLException {
        List<OduncIslem> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private List<OduncIslem> mapResultSet(ResultSet rs) throws SQLException {
        List<OduncIslem> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    private OduncIslem map(ResultSet rs) throws SQLException {
        return new OduncIslem(
            rs.getInt("id"),
            rs.getInt("kitap_id"),
            rs.getInt("kullanici_id"),
            rs.getString("kitap_baslik"),
            rs.getString("kullanici_ad"),
            rs.getString("kullanici_no"),
            rs.getString("odunc_tarih"),
            rs.getString("beklenen_iade"),
            rs.getString("gercek_iade"),
            rs.getString("durum")
        );
    }
}
