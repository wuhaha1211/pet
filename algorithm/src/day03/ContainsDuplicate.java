package day03;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ContainsDuplicate {
    public static boolean containsDuplicate(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        for (int num : nums) {
            if (!seen.add(num)) {
                return true; // 已经见过这个数，后面的元素无需检查
            }
        }
        return false; // 全部都是第一次出现
    }

    public static void main(String[] args) {
        check(true, 5, 3, 8, 3, 9);
        check(false, 5, 3, 8, 9);
        check(true, 1, 1);
        check(true, -2, 0, -2);
        check(true, 1000, 2000, 1000);
        check(false, 7);
        check(false);
    }

    private static void check(boolean expected, int... nums) {
        boolean actual = containsDuplicate(nums);
        if (actual != expected) {
            throw new AssertionError(Arrays.toString(nums) + " expected " + expected);
        }
        System.out.println(Arrays.toString(nums) + " -> " + actual);
    }
}
