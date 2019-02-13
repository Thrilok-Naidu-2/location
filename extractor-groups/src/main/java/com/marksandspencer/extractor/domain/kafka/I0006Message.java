package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;


@XStreamAlias("MnSDocument")
public class I0006Message {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    public Header getHeader() {
        return header;
    }

    public Payload getPayload() {
        return payload;
    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }
    }

    public static class Payload {

        @XStreamAlias("CLSMAS03")
        private Clsmas03 clsmas03;

        @XStreamAlias("ZMDE_CLFMAS01EXT001")
        private ZmdeClfmas01Ext001 zmdeClfmas01Ext001;

        public Clsmas03 getClsmas03() {
            return clsmas03;
        }

        public ZmdeClfmas01Ext001 getZmdeClfmas01Ext001() {
            return zmdeClfmas01Ext001;
        }
    }

    public static class Clsmas03 {

        @XStreamImplicit(itemFieldName = "IDOC")
        private List<Idoc> idocList;

        public List<Idoc> getIdocList() {
            return idocList;
        }
    }

    public static class ZmdeClfmas01Ext001 {
        @XStreamImplicit(itemFieldName = "IDOC")
        private List<Idoc> idocList;

        public List<Idoc> getIdocList() {
            return idocList;
        }
    }

    public static class Idoc {

        @XStreamAlias("EDI_DC40")
        private EdiDc40 ediDc40;

        @XStreamAlias("E1KLAHM")
        private E1klahm e1klahm;

        @XStreamAlias("E1OCLFM")
        private E10clfm e10clfm;

        public EdiDc40 getEdiDc40() {
            return ediDc40;
        }

        public E1klahm getE1klahm() {
            return e1klahm;
        }

        public E10clfm getE10clfm() {
            return e10clfm;
        }
    }

    public static class EdiDc40 {

        @XStreamAlias("DOCNUM")
        private String docNum;

        public String getDocNum() {
            return docNum;
        }

        public void setDocNum(final String docNum) {
            this.docNum = docNum;
        }
    }

    public static class E1klahm {

        @XStreamAlias("MSGFN")
        private String msgfn;

        @XStreamAlias("KLAGR")
        private String klagr;

        @XStreamAlias("CLASS")
        private String clazz;

        @XStreamImplicit(itemFieldName = "E1SWORM")
        private List<E1sworm> e1sworm;

        public String getKlagr() {
            return klagr;
        }

        public String getClazz() {
            return clazz;
        }

        public List<E1sworm> getE1sworm() {
            return e1sworm;
        }

        public String getMsgfn() {
            return msgfn;
        }
    }

    public static class E1sworm {

        @XStreamAlias("KSCHL")
        private String kschl;

        @XStreamAlias("SPRAS_ISO")
        private String sprasIso;

        @XStreamAlias("KLPOS")
        private String klpos;

        public String getKschl() {
            return kschl;
        }

        public String getSprasIso() {
            return sprasIso;
        }

        public String getKlpos() {
            return klpos;
        }
    }

    /*public static class E1oclfm {

        @XStreamAlias("MSGFN")
        private String msgfn;

        @XStreamAlias("OBJEK")
        private String objek;

        @XStreamImplicit(itemFieldName = "E1KSSKM")
        private List<E1ksskm> e1ksskmList;

        public String getMsgfn() {
            return msgfn;
        }

        public String getObjek() {
            return objek;
        }

        public List<E1ksskm> getE1ksskmList() {
            return e1ksskmList;
        }
    }*/

    public static class E10clfm {

        @XStreamAlias("MSGFN")
        private String msgfn;

        @XStreamAlias("OBJEK")
        private String objek;

        @XStreamImplicit(itemFieldName = "E1KSSKM")
        private List<E1ksskm> e1ksskmList;

        public String getMsgfn() {
            return msgfn;
        }

        public String getObjek() {
            return objek;
        }

        public List<E1ksskm> getE1ksskmList() {
            return e1ksskmList;
        }
    }

    public static class E1ksskm {

        @XStreamAlias("MSGFN")
        private String msgfn;

        @XStreamAlias("CLASS")
        private String clazz;

        @XStreamAlias("STATU")
        private String statu;

        @XStreamAlias("Z1MD_E1KSSKM001")
        private Z1mdE1ksskm001 z1mdE1ksskm001;

        public String getMsgfn() {
            return msgfn;
        }

        public String getClazz() {
            return clazz;
        }

        public String getStatu() {
            return statu;
        }

        public Z1mdE1ksskm001 getZ1mdE1ksskm001() {
            return z1mdE1ksskm001;
        }
    }

    public static class Z1mdE1ksskm001 {
        @XStreamAlias("KLAGR")
        private String klagr;

        public String getKlagr() {
            return klagr;
        }
    }
}
