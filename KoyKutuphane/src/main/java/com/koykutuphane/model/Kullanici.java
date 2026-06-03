package com.koykutuphane.model;

/**
 * Sisteme giriş yapan kullanıcıyı temsil eder (öğretmen veya öğrenci).
 */
public class Kullanici {

    public enum Rol { OGRETMEN, OGRENCI }

    private int    id;
    private String kullaniciNo;
    private String ad;
    private String soyad;
    private Rol    rol;
    private String sinif;
    private boolean aktif;

    public Kullanici(int id, String kullaniciNo, String ad, String soyad,
                     Rol rol, String sinif, boolean aktif) {
        this.id           = id;
        this.kullaniciNo  = kullaniciNo;
        this.ad           = ad;
        this.soyad        = soyad;
        this.rol          = rol;
        this.sinif        = sinif;
        this.aktif        = aktif;
    }

    public int     getId()           { return id; }
    public String  getKullaniciNo()  { return kullaniciNo; }
    public String  getAd()           { return ad; }
    public String  getSoyad()        { return soyad; }
    public String  getTamAd()        { return ad + " " + soyad; }
    public Rol     getRol()          { return rol; }
    public String  getSinif()        { return sinif; }
    public boolean isAktif()         { return aktif; }
    public boolean isOgretmen()      { return rol == Rol.OGRETMEN; }

    public void setAd(String ad)                   { this.ad = ad; }
    public void setSoyad(String soyad)             { this.soyad = soyad; }
    public void setSinif(String sinif)             { this.sinif = sinif; }
    public void setAktif(boolean aktif)            { this.aktif = aktif; }
    public void setKullaniciNo(String no)          { this.kullaniciNo = no; }

    @Override
    public String toString() {
        return kullaniciNo + " - " + getTamAd();
    }
}
