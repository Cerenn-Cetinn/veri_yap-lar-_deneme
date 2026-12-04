package model;

public enum GorevDurumu {
    YAPILACAK("Yapılacak"),
    DEVAM_EDIYOR("Devam Ediyor"),
    TAMAMLANDI("Tamamlandı");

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
