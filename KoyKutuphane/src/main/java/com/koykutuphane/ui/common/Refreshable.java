package com.koykutuphane.ui.common;

/**
 * Veri yenilenebilir panellerin ortak sözleşmesi.
 * OgretmenFrame, sekme değiştiğinde sadece ((Refreshable) panel).refresh() der.
 */
public interface Refreshable {
    void refresh();
}
