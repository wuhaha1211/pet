package day07;

public class ValidPalindrome {
    public static boolean isPalindrome(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right) {
            char a = s.charAt(left);
            char b = s.charAt(right);
            // 遇到标点或空格时，只移动对应一侧。
            if (!Character.isLetterOrDigit(a)) {
                left++;
                continue;
            }
            if (!Character.isLetterOrDigit(b)) {
                right--;
                continue;
            }
            if (Character.toLowerCase(a) != Character.toLowerCase(b)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    private static void check(String input, boolean expected) {
        boolean actual = isPalindrome(input);
        if (actual != expected) {
            throw new AssertionError(input + " expected " + expected + ", got " + actual);
        }
        System.out.printf("\"%s\" -> %b%n", input, actual);
    }

    public static void main(String[] args) {
        check("ABCBA", true);
        check("Java", false);
        check("A,b,a", true);
        check("12321", true);
        check(" ", true);
        check("0P", false);
        check("", true);
        check(".,!", true);
        check("A man, a plan, a canal: Panama", true);
        check("race a car", false);
        check(".,ab", false);
        check("ab!!", false);
    }
}
