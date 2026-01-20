package dao;

public class DatabaseConnection {
    // JSON modu aktif
    public static final boolean JSON_MODU = true;

    public static void main(String[] args) {
        System.out.println("✅ JSON MODU AKTİF!");
        System.out.println("💾 Veriler masaüstünde PersonelData/personeller.json dosyasında saklanacak");

        // Klasör yolunu göster
        String masaustuYolu = System.getProperty("user.home") + "/Desktop/PersonelData";
        System.out.println("📁 Klasör yolu: " + masaustuYolu);
    }
}