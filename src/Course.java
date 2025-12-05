public final class Course {
    private final String sifra;
    private final String naziv;
    private final int ects;

    private Course(Builder b) {
        this.sifra = b.sifra;
        this.naziv = b.naziv;
        this.ects = b.ects;
    }

    public String getSifra() { return sifra; }
    public String getNaziv() { return naziv; }
    public int getEcts() { return ects; }

    public static class Builder {
        private String sifra;
        private String naziv;
        private int ects;

        public Builder sifra(String v){ this.sifra = v; return this; }
        public Builder naziv(String v){ this.naziv = v; return this; }
        public Builder ects(int v){ this.ects = v; return this; }

        public Course build(){ return new Course(this); }
    }

    @Override public String toString() {
        return (naziv == null ? "" : naziv) + " (" + (sifra == null ? "" : sifra) + ") " + ects + " ECTS";
    }
}
