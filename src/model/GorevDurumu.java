package model;

public enum GorevDurumu {
    BASLAMADI("Başlamadı"),
    YAPILIYOR("Yapılıyor"),
    BITTI("Bitti");

    private final String etiket;

    GorevDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }

    @Override
    public String toString() {
        return etiket;
    }
}
