package day01;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

// 找到和为 target 的两个不同下标。练习约定：无解时返回空数组。
public class TwoSum {
    public static int[] bruteForce(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            // 只看右边的数，避免重复配对或使用自己。
            for (int j = i + 1; j < nums.length; j++) {
                if ((long) nums[i] + nums[j] == target) {
                    return new int[]{i, j};
                }
            }
        }
        return new int[0];
    }

    public static int[] twoSum(int[] nums, int target) {
        // 键是之前见过的数字，值是它的下标。用 long 避免加减法溢出。
        Map<Long, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            long current = nums[i];
            long need = target - current;
            Integer previous = seen.get(need);
            if (previous != null) {
                return new int[]{previous, i};
            }
            // 先查再存，保证匹配到的下标小于 i。
            seen.put(current, i);
        }
        return new int[0];
    }

    private static void check(int[] nums, int target, int... expected) {
        int[] first = bruteForce(nums, target);
        int[] second = twoSum(nums, target);
        if (!Arrays.equals(first, expected) || !Arrays.equals(second, expected)) {
            throw new AssertionError("结果不符：" + Arrays.toString(first) + " / " + Arrays.toString(second));
        }
        System.out.println(Arrays.toString(nums) + " target=" + target + " -> " + Arrays.toString(second));
    }

    public static void main(String[] args) {
        check(new int[]{2, 7, 11, 15}, 9, 0, 1);
        check(new int[]{3, 2, 4}, 6, 1, 2);
        check(new int[]{3, 3}, 6, 0, 1);
        check(new int[]{-5, 1, 7}, 2, 0, 2);
        check(new int[]{3}, 6);
        check(new int[]{Integer.MAX_VALUE, 1}, Integer.MIN_VALUE);
    }
}
