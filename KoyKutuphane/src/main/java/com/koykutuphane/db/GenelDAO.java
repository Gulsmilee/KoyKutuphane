package com.koykutuphane.db;

import java.sql.SQLException;
import java.util.List;

/**
 * Tüm DAO sınıflarının uygulaması gereken genel CRUD sözleşmesi.
 * T → işlem yapılan model sınıfı (Kitap, Kullanici vb.)
 */
public interface GenelDAO<T> {
    int      ekle(T entity)       throws SQLException;
    void     guncelle(T entity)   throws SQLException;
    void     sil(int id)          throws SQLException;
    T        idIleGetir(int id)   throws SQLException;
    List<T>  tumunuGetir()        throws SQLException;
}
