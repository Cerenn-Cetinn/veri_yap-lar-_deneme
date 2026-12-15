package model;

public class Kullanici {
    private String adSoyad;
    private String eposta;
    private String sifre;
    private String rol;
    private String idToken;

    public Kullanici(String adSoyad, String eposta, String sifre, String rol) {
        this.adSoyad = (adSoyad != null) ? adSoyad.trim() : "";
        this.eposta = (eposta != null) ? eposta.trim() : "";
        this.sifre = (sifre != null) ? sifre : "";
        this.rol = (rol != null && !rol.trim().isEmpty()) ? rol.trim() : "Admin";
        this.idToken = "";
    }

    public String getAdSoyad() { return adSoyad; }
    public void setAdSoyad(String adSoyad) {
        if (adSoyad != null && !adSoyad.trim().isEmpty()) {
            this.adSoyad = adSoyad.trim();
        }
    }

    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }

    public String getSifre() { return sifre; }
    public void setSifre(String sifre) { this.sifre = sifre; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getIdToken() { return idToken; }
    public void setIdToken(String idToken) { this.idToken = (idToken != null) ? idToken : ""; }
}
