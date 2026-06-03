package com.koykutuphane.model;

/**
 * Kütüphanedeki bir kitabı temsil eder.
 */
public class Kitap {

    private int    id;
    private String isbn;
    private String baslik;
    private String yazar;
    private String kategori;
    private int    yayinYili;
    private int    toplamAdet;
    private int    mevcutAdet;
    private String rafNo;
    private String aciklama;
    private String eklemeTarih;

    public Kitap(int id, String isbn, String baslik, String yazar,
                 String kategori, int yayinYili, int toplamAdet,
                 int mevcutAdet, String rafNo, String aciklama, String eklemeTarih) {
        this.id           = id;
        this.isbn         = isbn;
        this.baslik       = baslik;
        this.yazar        = yazar;
        this.kategori     = kategori;
        this.yayinYili    = yayinYili;
        this.toplamAdet   = toplamAdet;
        this.mevcutAdet   = mevcutAdet;
        this.rafNo        = rafNo;
        this.aciklama     = aciklama;
        this.eklemeTarih  = eklemeTarih;
    }

    // ─── Getters ────────────────────────────────────────────────────────────
    public int    getId()           { return id; }
    public String getIsbn()         { return isbn; }
    public String getBaslik()       { return baslik; }
    public String getYazar()        { return yazar; }
    public String getKategori()     { return kategori; }
    public int    getYayinYili()    { return yayinYili; }
    public int    getToplamAdet()   { return toplamAdet; }
    public int    getMevcutAdet()   { return mevcutAdet; }
    public String getRafNo()        { return rafNo; }
    public String getAciklama()     { return aciklama; }
    public String getEklemeTarih()  { return eklemeTarih; }
    public boolean isMevcut()       { return mevcutAdet > 0; }

    // ─── Setters ────────────────────────────────────────────────────────────
    public void setIsbn(String isbn)            { this.isbn = isbn; }
    public void setBaslik(String baslik)        { this.baslik = baslik; }
    public void setYazar(String yazar)          { this.yazar = yazar; }
    public void setKategori(String kategori)    { this.kategori = kategori; }
    public void setYayinYili(int yil)           { this.yayinYili = yil; }
    public void setToplamAdet(int adet)         { this.toplamAdet = adet; }
    public void setMevcutAdet(int adet)         { this.mevcutAdet = adet; }
    public void setRafNo(String rafNo)          { this.rafNo = rafNo; }
    public void setAciklama(String aciklama)    { this.aciklama = aciklama; }

    @Override
    public String toString() { return baslik + " / " + yazar; }
}
