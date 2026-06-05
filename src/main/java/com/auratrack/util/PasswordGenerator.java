package com.auratrack.util;
import org.springframework.stereotype.Component;
import java.security.SecureRandom;
@Component
public class PasswordGenerator {
    private static final String U="ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String L="abcdefghijklmnopqrstuvwxyz";
    private static final String D="0123456789";
    private static final String S="@#!$";
    private static final String ALL=U+L+D+S;
    private final SecureRandom rand = new SecureRandom();
    public String generate(int len) {
        StringBuilder sb = new StringBuilder();
        sb.append(U.charAt(rand.nextInt(U.length())));
        sb.append(L.charAt(rand.nextInt(L.length())));
        sb.append(D.charAt(rand.nextInt(D.length())));
        sb.append(S.charAt(rand.nextInt(S.length())));
        for (int i=4;i<len;i++) sb.append(ALL.charAt(rand.nextInt(ALL.length())));
        char[] a = sb.toString().toCharArray();
        for (int i=a.length-1;i>0;i--) { int j=rand.nextInt(i+1); char t=a[i];a[i]=a[j];a[j]=t; }
        return new String(a);
    }
}
