@echo off
chcp 65001 >nul
echo ============================================
echo   Koy Okulu Kutuphane - Derleme Scripti
echo ============================================

REM SQLite JAR varlık kontrolü
if not exist "lib\sqlite-jdbc.jar" (
    echo HATA: lib\sqlite-jdbc.jar bulunamadi!
    echo sqlite-jdbc-x.x.x.jar dosyasini lib klasorune koyun
    echo ve adini sqlite-jdbc.jar olarak degistirin.
    pause
    exit /b 1
)

REM Çıktı klasörü
if not exist "out" mkdir out

echo [1/3] Kaynak dosyalar derleniyor...
dir /s /b src\main\java\*.java > kaynak_listesi.txt

javac -encoding UTF-8 ^
      -cp "lib\sqlite-jdbc.jar" ^
      -d out ^
      @kaynak_listesi.txt

del kaynak_listesi.txt

if errorlevel 1 (
    echo DERLEME HATASI! Yukaridaki hatalari inceleyin.
    pause
    exit /b 1
)

echo [2/3] Derleme basarili.

echo [3/3] Uygulama baslatiliyor...
java -cp "out;lib\sqlite-jdbc.jar" ^
     -Dfile.encoding=UTF-8 ^
     com.koykutuphane.Main

pause
