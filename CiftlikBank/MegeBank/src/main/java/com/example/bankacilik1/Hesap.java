    package com.example.bankacilik1;

    public class Hesap
    {
        protected  String TCK;
        protected  String sifre;
        protected  String isim;
        protected  String soyisim;
        protected  long KrediBakiye;
        protected  long KrediLimit;
        protected  long Bakiye;
        protected  String IBAN;
        protected Boolean krediDurumu;
        protected int YasaBagilSinif;

        public Hesap(long bakiye, String IBAN, String isim, long krediBakiye, Boolean krediDurumu, long krediLimit, String sifre, String soyisim, String TCK, int yasaBagilSinif) {
            Bakiye = bakiye;
            this.IBAN = IBAN;
            this.isim = isim;
            KrediBakiye = krediBakiye;
            this.krediDurumu = krediDurumu;
            KrediLimit = krediLimit;
            this.sifre = sifre;
            this.soyisim = soyisim;
            this.TCK = TCK;
            YasaBagilSinif = yasaBagilSinif;
        }

        public long getBakiye() {
            return Bakiye;
        }

        public void setBakiye(long bakiye) {
            Bakiye = bakiye;
        }

        public String getIBAN() {
            return IBAN;
        }

        public void setIBAN(String IBAN) {
            this.IBAN = IBAN;
        }

        public String getIsim() {
            return isim;
        }

        public void setIsim(String isim) {
            this.isim = isim;
        }

        public long getKrediBakiye() {
            return KrediBakiye;
        }

        public void setKrediBakiye(long krediBakiye) {
            KrediBakiye = krediBakiye;
        }

        public Boolean getKrediDurumu() {
            return krediDurumu;
        }

        public void setKrediDurumu(Boolean krediDurumu) {
            this.krediDurumu = krediDurumu;
        }

        public long getKrediLimit() {
            return KrediLimit;
        }

        public void setKrediLimit(long krediLimit) {
            KrediLimit = krediLimit;
        }

        public String getSifre() {
            return sifre;
        }

        public void setSifre(String sifre) {
            this.sifre = sifre;
        }

        public String getSoyisim() {
            return soyisim;
        }

        public void setSoyisim(String soyisim) {
            this.soyisim = soyisim;
        }

        public String getTCK() {
            return TCK;
        }

        public void setTCK(String TCK) {
            this.TCK = TCK;
        }

        public int getYasaBagilSinif() {
            return YasaBagilSinif;
        }

        public void setYasaBagilSinif(int yasaBagilSinif) {
            YasaBagilSinif = yasaBagilSinif;
        }

        @Override
        public String toString() {
            return "Hesap{" +
                    "Bakiye=" + Bakiye +
                    ", TCK='" + TCK + '\'' +
                    ", sifre='" + sifre + '\'' +
                    ", isim='" + isim + '\'' +
                    ", soyisim='" + soyisim + '\'' +
                    ", KrediBakiye=" + KrediBakiye +
                    ", KrediLimit=" + KrediLimit +
                    ", IBAN='" + IBAN + '\'' +
                    ", krediDurumu=" + krediDurumu +
                    ", YasaBagilSinif=" + YasaBagilSinif +
                    '}';
        }
        Hesap()
        {

        }
    }
