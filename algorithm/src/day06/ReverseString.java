package day06;

public class ReverseString {
    public static void reverseString(char[] chars) {
        reverse(chars, false);
    }

    private static void reverse(char[] chars, boolean trace) {
        int left = 0;
        int right = chars.length - 1;
        while (left < right) {
            char temp = chars[left];
            chars[left] = chars[right];
            chars[right] = temp;
            if (trace) {
                System.out.printf("left=%d right=%d -> %s%n", left, right, new String(chars));
            }
            left++;
            right--;
        }
    }

    private static void check(String input, String expected) {
        char[] chars = input.toCharArray();
        reverseString(chars);
        if (!expected.equals(new String(chars))) {
            throw new AssertionError(input);
        }
    }

    public static void main(String[] args) {
        reverse("ABCDEF".toCharArray(), true);
        check("", "");
        check("A", "A");
        check("AB", "BA");
        check("hello", "olleh");
        check("ABCDEF", "FEDCBA");
        check("ABBA", "ABBA");
        System.out.println("6 tests passed");
    }
}
