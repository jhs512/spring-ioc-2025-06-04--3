package com.ll.standard.util;

public class Ut {
    public static class str {
        public static String Upfirst(String str) {
            if (str == null || str.isEmpty()) {
                return str;
            }

            char firstChar = str.charAt(0);

            if (Character.isUpperCase(firstChar)) {
                return str;
            }

            return Character.toUpperCase(firstChar) + str.substring(1);
        }
    }
}
