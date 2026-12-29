package com.example.paymentapproval.agent;

final class EvidenceMasker {
    private EvidenceMasker() { }
    static String beneficiaryReference(String value) {
        if(value==null||value.isBlank())return "not supplied";
        if(value.length()<=4)return "[masked]";
        String visible=value.substring(value.length()-4);
        return "[masked; ending " + visible + "]";
    }
}
