package day05;

import java.util.Arrays;

public class MoveZeroes {
    public static void moveZeroes(int[] nums) {
        // slow 指向下一个非零元素的写入位置。
        int slow = 0;
        for (int fast = 0; fast < nums.length; fast++) {
            if (nums[fast] != 0) {
                nums[slow++] = nums[fast];
            }
        }
        while (slow < nums.length) {
            nums[slow++] = 0;
        }
    }

    private static void check(int[] input, int... expected) {
        moveZeroes(input);
        if (!Arrays.equals(input, expected)) {
            throw new AssertionError(Arrays.toString(input));
        }
    }

    public static void main(String[] args) {
        check(new int[]{});
        check(new int[]{0, 0}, 0, 0);
        check(new int[]{3, 1}, 3, 1);
        check(new int[]{0, 5, 0, 2, 0, 8}, 5, 2, 8, 0, 0, 0);
        check(new int[]{4, 0, 7, 0, 1}, 4, 7, 1, 0, 0);
        check(new int[]{0, -1, -1, 0}, -1, -1, 0, 0);
        System.out.println("6 tests passed");
    }
}
