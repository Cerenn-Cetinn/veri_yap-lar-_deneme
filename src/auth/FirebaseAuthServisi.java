package auth;

import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class FirebaseAuthServisi {

    private static final String API_KEY = "AIzaSyDTQyt1N-yB6yXE6fvz158og8ief8ftPNE";
    private static final String BASE_URL = "https://identitytoolkit.googleapis.com/v1/accounts:";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    public static boolean enAzAltiKarakter(String sifre) {
        return sifre != null && sifre.length() >= 6;
    }

    public static boolean buyukHarfVarMi(String sifre) {
        if (sifre == null) return false;
        for (int i = 0; i < sifre.length(); i++) {
            if (Character.isUpperCase(sifre.charAt(i))) return true;
        }
        return false;
    }

    public static boolean kucukHarfVarMi(String sifre) {
        if (sifre == null) return false;
        for (int i = 0; i < sifre.length(); i++) {
            if (Character.isLowerCase(sifre.charAt(i))) return true;
        }
        return false;
    }

    public static boolean rakamVarMi(String sifre) {
        if (sifre == null) return false;
        for (int i = 0; i < sifre.length(); i++) {
            if (Character.isDigit(sifre.charAt(i))) return true;
        }
        return false;
    }

    public static boolean sifreGecerliMi(String sifre) {
        return enAzAltiKarakter(sifre)
                && buyukHarfVarMi(sifre)
                && kucukHarfVarMi(sifre)
                && rakamVarMi(sifre);
    }

    public static class AuthSonuc {
        public final boolean basarili;
        public final boolean dogrulamaGerekli;
        public final String mesaj;
        public final String idToken;
        public final String eposta;
        public final String adSoyad;

        public AuthSonuc(boolean basarili, boolean dogrulamaGerekli, String mesaj,
                         String idToken, String eposta, String adSoyad) {
            this.basarili = basarili;
            this.dogrulamaGerekli = dogrulamaGerekli;
            this.mesaj = mesaj;
            this.idToken = idToken;
            this.eposta = eposta;
            this.adSoyad = adSoyad;
        }
    }

    public AuthSonuc kayitOl(String adSoyad, String eposta, String sifre) {
        if (!sifreGecerliMi(sifre)) {
            return new AuthSonuc(false, false,
                    "Şifre en az 6 karakter olmalı; en az 1 büyük harf, 1 küçük harf ve 1 rakam içermelidir.",
                    null, eposta, adSoyad);
        }

        String govde = "{\"email\":\"" + jsonTemizle(eposta)
                + "\",\"password\":\"" + jsonTemizle(sifre)
                + "\",\"returnSecureToken\":true}";

        HttpYanit yanit = post("signUp", govde);
        if (!yanit.basarili) {
            return new AuthSonuc(false, false, hataMesajiCevir(yanit.govde), null, eposta, adSoyad);
        }

        String idToken = jsonMetinOku(yanit.govde, "idToken");
        if (idToken.isEmpty()) {
            return new AuthSonuc(false, false, "Firebase oturum anahtarı alınamadı.", null, eposta, adSoyad);
        }

        adSoyadGuncelle(idToken, adSoyad);

        AuthSonuc dogrulama = dogrulamaMailiGonder(idToken);
        if (!dogrulama.basarili) {
            return new AuthSonuc(false, false,
                    "Hesap oluşturuldu ancak doğrulama e-postası gönderilemedi: " + dogrulama.mesaj,
                    idToken, eposta, adSoyad);
        }

        return new AuthSonuc(true, true,
                eposta + " adresine doğrulama bağlantısı gönderildi. E-postanızı doğruladıktan sonra giriş yapabilirsiniz.",
                idToken, eposta, adSoyad);
    }

    public AuthSonuc girisYap(String eposta, String sifre) {
        String govde = "{\"email\":\"" + jsonTemizle(eposta)
                + "\",\"password\":\"" + jsonTemizle(sifre)
                + "\",\"returnSecureToken\":true}";

        HttpYanit yanit = post("signInWithPassword", govde);
        if (!yanit.basarili) {
            return new AuthSonuc(false, false, hataMesajiCevir(yanit.govde), null, eposta, "");
        }

        String idToken = jsonMetinOku(yanit.govde, "idToken");
        String isim = jsonMetinOku(yanit.govde, "displayName");

        HttpYanit profilYanit = post("lookup", "{\"idToken\":\"" + jsonTemizle(idToken) + "\"}");
        if (!profilYanit.basarili) {
            return new AuthSonuc(false, false, "Kullanıcı doğrulama durumu kontrol edilemedi.", null, eposta, isim);
        }

        boolean dogrulandi = jsonBooleanOku(profilYanit.govde, "emailVerified");
        String guncelIsim = jsonMetinOku(profilYanit.govde, "displayName");
        if (!guncelIsim.isEmpty()) {
            isim = guncelIsim;
        }
        if (isim.isEmpty()) {
            int at = eposta.indexOf('@');
            isim = (at > 0) ? eposta.substring(0, at) : eposta;
        }

        if (!dogrulandi) {
            return new AuthSonuc(false, true,
                    "E-posta adresiniz henüz doğrulanmamış. Lütfen gelen kutunuzdaki (veya spam klasöründeki) doğrulama bağlantısına tıklayın.",
                    idToken, eposta, isim);
        }

        return new AuthSonuc(true, false, "Giriş başarılı.", idToken, eposta, isim);
    }

    public AuthSonuc dogrulamaMailiGonder(String idToken) {
        if (idToken == null || idToken.trim().isEmpty()) {
            return new AuthSonuc(false, false, "Oturum anahtarı eksik.", null, "", "");
        }
        String govde = "{\"requestType\":\"VERIFY_EMAIL\",\"idToken\":\"" + jsonTemizle(idToken) + "\"}";
        HttpYanit yanit = post("sendOobCode", govde);
        if (!yanit.basarili) {
            return new AuthSonuc(false, false, hataMesajiCevir(yanit.govde), idToken, "", "");
        }
        return new AuthSonuc(true, true, "Doğrulama e-postası gönderildi.", idToken, "", "");
    }

    public AuthSonuc sifreSifirlamaMailiGonder(String eposta) {
        String govde = "{\"requestType\":\"PASSWORD_RESET\",\"email\":\"" + jsonTemizle(eposta) + "\"}";
        HttpYanit yanit = post("sendOobCode", govde);
        if (!yanit.basarili) {
            return new AuthSonuc(false, false, hataMesajiCevir(yanit.govde), null, eposta, "");
        }
        return new AuthSonuc(true, false,
                eposta + " adresine şifre sıfırlama maili gönderildi. Maildeki bağlantıyı açarak veya bağlantıyı aşağıdaki alana yapıştırarak kurallara uygun yeni şifrenizi belirleyebilirsiniz.",
                null, eposta, "");
    }

    public AuthSonuc sifreSifirlamayiOnayla(String linkVeyaKod, String yeniSifre) {
        if (!sifreGecerliMi(yeniSifre)) {
            return new AuthSonuc(false, false,
                    "Yeni şifre en az 6 karakter olmalı; en az 1 büyük harf, 1 küçük harf ve 1 rakam içermelidir.",
                    null, "", "");
        }
        String oobCode = oobKoduAyikla(linkVeyaKod);
        if (oobCode.isEmpty()) {
            return new AuthSonuc(false, false, "Geçerli bir sıfırlama bağlantısı veya kodu girin.", null, "", "");
        }
        String govde = "{\"oobCode\":\"" + jsonTemizle(oobCode)
                + "\",\"newPassword\":\"" + jsonTemizle(yeniSifre) + "\"}";
        HttpYanit yanit = post("resetPassword", govde);
        if (!yanit.basarili) {
            return new AuthSonuc(false, false, hataMesajiCevir(yanit.govde), null, "", "");
        }
        String eposta = jsonMetinOku(yanit.govde, "email");
        return new AuthSonuc(true, false,
                "Şifreniz başarıyla güncellendi. Artık yeni şifrenizle giriş yapabilirsiniz.",
                null, eposta, "");
    }

    public static String oobKoduAyikla(String giris) {
        if (giris == null) return "";
        String temiz = giris.trim();
        int idx = temiz.indexOf("oobCode=");
        if (idx >= 0) {
            int bas = idx + "oobCode=".length();
            int son = temiz.indexOf('&', bas);
            String parca = (son >= 0) ? temiz.substring(bas, son) : temiz.substring(bas);
            try {
                return URLDecoder.decode(parca, StandardCharsets.UTF_8).trim();
            } catch (Exception e) {
                return parca.trim();
            }
        }
        return temiz;
    }

    public boolean adSoyadGuncelle(String idToken, String yeniAdSoyad) {
        if (idToken == null || idToken.trim().isEmpty() || yeniAdSoyad == null || yeniAdSoyad.trim().isEmpty()) {
            return false;
        }
        String govde = "{\"idToken\":\"" + jsonTemizle(idToken)
                + "\",\"displayName\":\"" + jsonTemizle(yeniAdSoyad.trim())
                + "\",\"returnSecureToken\":true}";
        HttpYanit yanit = post("update", govde);
        return yanit.basarili;
    }

    private static class HttpYanit {
        final boolean basarili;
        final String govde;

        HttpYanit(boolean basarili, String govde) {
            this.basarili = basarili;
            this.govde = govde;
        }
    }

    private HttpYanit post(String islem, String jsonGovde) {
        try {
            HttpRequest istek = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + islem + "?key=" + API_KEY))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("X-Firebase-Locale", "tr")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonGovde, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> cevap = http.send(istek, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            boolean ok = cevap.statusCode() >= 200 && cevap.statusCode() < 300;
            return new HttpYanit(ok, cevap.body() != null ? cevap.body() : "");
        } catch (Exception e) {
            return new HttpYanit(false, "{\"error\":{\"message\":\"NETWORK_ERROR:" + e.getMessage() + "\"}}");
        }
    }

    private String hataMesajiCevir(String json) {
        String kod = jsonMetinOku(json, "message");
        if (kod.startsWith("NETWORK_ERROR")) {
            return "Firebase sunucusuna bağlanılamadı. İnternet bağlantınızı kontrol edin.";
        }
        if (kod.contains("EMAIL_EXISTS")) {
            return "Bu e-posta adresi zaten kayıtlı.";
        }
        if (kod.contains("INVALID_EMAIL")) {
            return "Geçersiz e-posta adresi biçimi.";
        }
        if (kod.contains("WEAK_PASSWORD") || kod.contains("PASSWORD_DOES_NOT_MEET_REQUIREMENTS")) {
            return "Şifre kurallara uymuyor (en az 6 karakter, 1 büyük harf, 1 küçük harf ve 1 rakam).";
        }
        if (kod.contains("EXPIRED_OOB_CODE")) {
            return "Sıfırlama bağlantısının süresi dolmuş. Yeni bir sıfırlama maili isteyin.";
        }
        if (kod.contains("INVALID_OOB_CODE")) {
            return "Sıfırlama bağlantısı/kodu geçersiz veya daha önce kullanılmış.";
        }
        if (kod.contains("INVALID_LOGIN_CREDENTIALS") || kod.contains("INVALID_PASSWORD") || kod.contains("EMAIL_NOT_FOUND")) {
            return "E-posta adresi veya şifre hatalı.";
        }
        if (kod.contains("USER_DISABLED")) {
            return "Bu hesap devre dışı bırakılmış.";
        }
        if (kod.contains("TOO_MANY_ATTEMPTS_TRY_LATER")) {
            return "Çok fazla deneme yapıldı. Lütfen biraz sonra tekrar deneyin.";
        }
        if (kod.contains("OPERATION_NOT_ALLOWED") || kod.contains("PASSWORD_LOGIN_DISABLED")) {
            return "Firebase konsolunda E-posta/Şifre girişi henüz etkinleştirilmemiş (Authentication > Sign-in method > E-posta/Şifre).";
        }
        if (!kod.isEmpty()) {
            return "İşlem başarısız (" + kod + ").";
        }
        return "Firebase doğrulama hatası oluştu.";
    }

    private String jsonTemizle(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') sb.append("\\\\");
            else if (c == '"') sb.append("\\\"");
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c == '\t') sb.append("\\t");
            else sb.append(c);
        }
        return sb.toString();
    }

    private String jsonMetinOku(String json, String anahtar) {
        if (json == null || json.isEmpty()) return "";
        String aranan = "\"" + anahtar + "\"";
        int idx = json.indexOf(aranan);
        if (idx < 0) return "";
        int ikiNokta = json.indexOf(':', idx + aranan.length());
        if (ikiNokta < 0) return "";
        int bas = json.indexOf('"', ikiNokta + 1);
        if (bas < 0) return "";
        StringBuilder sb = new StringBuilder();
        boolean kacis = false;
        for (int i = bas + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (kacis) {
                if (c == 'n') sb.append('\n');
                else if (c == 'r') sb.append('\r');
                else if (c == 't') sb.append('\t');
                else if (c == 'u' && i + 4 < json.length()) {
                    try {
                        sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                        i += 4;
                    } catch (NumberFormatException ignored) {
                    }
                } else {
                    sb.append(c);
                }
                kacis = false;
            } else if (c == '\\') {
                kacis = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private boolean jsonBooleanOku(String json, String anahtar) {
        if (json == null || json.isEmpty()) return false;
        String aranan = "\"" + anahtar + "\"";
        int idx = json.indexOf(aranan);
        if (idx < 0) return false;
        int ikiNokta = json.indexOf(':', idx + aranan.length());
        if (ikiNokta < 0) return false;
        int i = ikiNokta + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        return json.startsWith("true", i);
    }
}
