package com.company.security.util;

public class DataMaskingUtil {

    public static String maskEmail(String email) {
        return email.replaceAll("(^.).*(@.*$)", "$1****$2");
    }

    public static String maskMobile(String mobile) {
        return "******" + mobile.substring(6);
    }
}

