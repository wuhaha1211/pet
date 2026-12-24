package day04;

import java.util.Arrays;

public class ValidAnagram {
    public static boolean bySorting(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        char[] a = s.toCharArray();
        char[] b = t.toCharArray();
        Arrays.sort(a);
        Arrays.sort(b);
        return Arrays.equals(a, b);
    }

    // 输入只包含小写英文字母。下标代表字母，格子里的值代表次数差。
    public static boolean byCounting(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;
        }
        for (int i = 0; i < t.length(); i++) {
            count[t.charAt(i) - 'a']--;
        }
        for (int difference : count) {
            if (difference != 0) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        check("aab", "aba", true);
        check("aab", "abb", false);
        check("java", "avaj", true);
        check("pet", "pets", false);
        check("rat", "car", false);
        check("az", "za", true);
        check("", "", true);
    }

    private static void check(String s, String t, boolean expected) {
        boolean sorted = bySorting(s, t);
        boolean counted = byCounting(s, t);
        if (sorted != expected || counted != expected) {
            throw new AssertionError(s + ", " + t + " -> " + sorted + ", " + counted);
        }
        System.out.printf("PASS [%s] [%s] -> %b%n", s, t, expected);
    }
}
