package com.koykutuphane.db;

import com.koykutuphane.model.Kullanici;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Kullanicilar tablosu CRUD ve kimlik doğrulama işlemleri.
 */
public class KullaniciDAO implements GenelDAO<Kullanici> {

    private final Connection conn;

    public KullaniciDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─── GenelDAO<Kullanici> sözleşmesi ─────────────────────────────────
    @Override
    public List<Kullanici> tumunuGetir() throws SQLException {
        return tumKullanicilariGetir();
    }

    @Override
    public Kullanici idIleGetir(int id) throws SQLException {
        String sql = "SELECT * FROM kullanicilar WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        }
    }

    @Override
    public int ekle(Kullanici k) throws SQLException {
        return ekle(k, k.getKullaniciNo()); // şifre ayrıca set edilmeli
    }

    @Override
    public void guncelle(Kullanici k) throws SQLException {
        String sql = "UPDATE kullanicilar SET ad=?,soyad=?,sinif=?,aktif=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getAd());
            ps.setString(2, k.getSoyad());
            ps.setString(3, k.getSinif());
            ps.setInt(4,    k.isAktif() ? 1 : 0);
            ps.setInt(5,    k.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void sil(int id) throws SQLException {
        pasifYap(id);
    }

    // ─── Giriş doğrulama ────────────────────────────────────────────────
    public Kullanici girisYap(String kullaniciNo, String sifre) throws SQLException {
        String sql = """
            SELECT * FROM kullanicilar
            WHERE kullanici_no = ? AND sifre_hash = ? AND aktif = 1""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kullaniciNo.trim());
            ps.setString(2, DatabaseManager.hashPassword(sifre));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    // ─── Tüm kullanıcılar ────────────────────────────────────────────────
    public List<Kullanici> tumKullanicilariGetir() throws SQLException {
        return executeQuery("SELECT * FROM kullanicilar ORDER BY ad");
    }

    // ─── Öğrencileri getir ───────────────────────────────────────────────
    public List<Kullanici> ogrencileriGetir() throws SQLException {
        return executeQuery(
            "SELECT * FROM kullanicilar WHERE rol='OGRENCI' AND aktif=1 ORDER BY ad");
    }

    // ─── Şifreli ekle (UI'dan çağrılan) ──────────────────────────────────
    public int ekle(Kullanici k, String sifreDuz) throws SQLException {
        if (mevcutMu(k.getKullaniciNo()))
            throw new SQLException(
                "Bu kullanıcı numarası zaten kayıtlı: " + k.getKullaniciNo());

        String sql = """
            INSERT INTO kullanicilar(kullanici_no,ad,soyad,sifre_hash,rol,sinif)
            VALUES(?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getKullaniciNo());
            ps.setString(2, k.getAd());
            ps.setString(3, k.getSoyad());
            ps.setString(4, DatabaseManager.hashPassword(sifreDuz));
            ps.setString(5, k.getRol().name());
            ps.setString(6, k.getSinif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    // ─── Şifre değiştir ──────────────────────────────────────────────────
    public void sifreDegistir(int id, String yeniSifre) throws SQLException {
        String sql = "UPDATE kullanicilar SET sifre_hash=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DatabaseManager.hashPassword(yeniSifre));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    // ─── Pasif yap ────────────────────────────────────────────────────────
    public void pasifYap(int id) throws SQLException {
        String sql = "UPDATE kullanicilar SET aktif=0 WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    
    public void aktifYap(int id) throws SQLException {
        String sql = "UPDATE kullanicilar SET aktif=1 WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private boolean mevcutMu(String no) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kullanicilar WHERE kullanici_no=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, no);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private List<Kullanici> executeQuery(String sql) throws SQLException {
        List<Kullanici> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Kullanici map(ResultSet rs) throws SQLException {
        return new Kullanici(
            rs.getInt("id"),
            rs.getString("kullanici_no"),
            rs.getString("ad"),
            rs.getString("soyad"),
            Kullanici.Rol.valueOf(rs.getString("rol")),
            rs.getString("sinif"),
            rs.getInt("aktif") == 1
        );
    }
}