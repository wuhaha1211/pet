package day02;

import java.util.Arrays;

public class RemoveDuplicates {
    // 输入按非递减顺序排列。原地去重，时间 O(n)，额外空间 O(1)。
    public static int removeDuplicates(int[] nums) {
        if (nums.length == 0) {
            return 0;
        }

        int slow = 0; // 第一个元素已保留，slow 指向最后一个有效元素
        for (int fast = 1; fast < nums.length; fast++) {
            if (nums[fast] != nums[slow]) {
                slow++; // 先移到下一个写入位置，保留原来的有效元素
                nums[slow] = nums[fast];
            }
        }
        return slow + 1; // 下标从 0 开始，加 1 得到数量
    }

    public static void main(String[] args) {
        check(new int[]{1, 1, 2, 2, 3, 4, 4}, 1, 2, 3, 4);
        check(new int[]{});
        check(new int[]{7}, 7);
        check(new int[]{2, 2, 2}, 2);
        check(new int[]{1, 2, 3}, 1, 2, 3);
        check(new int[]{-2, -2, 0, 0, 5}, -2, 0, 5);
        check(new int[]{0, 0, 1, 1, 1, 2, 2, 3, 3, 4}, 0, 1, 2, 3, 4);
    }

    private static void check(int[] nums, int... expected) {
        int k = removeDuplicates(nums);
        // 只在测试中复制有效部分，末尾的值不参与判断。
        if (k != expected.length || !Arrays.equals(Arrays.copyOf(nums, k), expected)) {
            throw new AssertionError("k=" + k + ", nums=" + Arrays.toString(nums));
        }
        System.out.println("PASS k=" + k + ", " + Arrays.toString(expected));
    }
}
