import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FoodMath {

    // 1. Factorial helper using BigInteger so large numbers don't overflow
    public static BigInteger factorial(int n) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }

    // 2. Permutations: nPr = n! / (n - r)!
    public static BigInteger permutation(int n, int r) {
        if (r < 0 || r > n) return BigInteger.ZERO;
        return factorial(n).divide(factorial(n - r));
    }

    // 3. Combinations: nCr = n! / (r! * (n - r)!)
    public static BigInteger combination(int n, int r) {
        if (r < 0 || r > n) return BigInteger.ZERO;
        return factorial(n).divide(factorial(r).multiply(factorial(n - r)));
    }

    // 4. Fundamental Counting Principle: multiplies item counts per category
    public static long countingPrinciple(Map<String, List<String>> groupedFoods) {
        if (groupedFoods.isEmpty()) return 0;
        long total = 1;
        for (List<String> items : groupedFoods.values()) {
            if (!items.isEmpty()) {
                total *= items.size();
            }
        }
        return total;
    }

    // 5. Generates all r-item combinations from the distinct food list
    public static List<List<String>> generateCombinations(List<String> foods, int r) {
        List<List<String>> result = new ArrayList<>();
        if (r <= 0 || r > foods.size()) return result;
        backtrackCombinations(foods, r, 0, new ArrayList<>(), result);
        return result;
    }

    private static void backtrackCombinations(List<String> foods, int r, int start,
                                              List<String> current, List<List<String>> result) {
        if (current.size() == r) {
            result.add(new ArrayList<>(current));
            return;
        }
        for (int i = start; i < foods.size(); i++) {
            current.add(foods.get(i));
            backtrackCombinations(foods, r, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    // 6. Generates 1-item-per-category meal combinations (Counting Principle output)
    public static List<String> generateCategoryCombos(Map<String, List<String>> groupedFoods) {
        List<String> results = new ArrayList<>();
        List<String> categories = new ArrayList<>(groupedFoods.keySet());
        if (categories.isEmpty()) return results;
        buildCategoryCombos(groupedFoods, categories, 0, "", results);
        return results;
    }

    private static void buildCategoryCombos(Map<String, List<String>> groupedFoods,
                                            List<String> categories, int index,
                                            String current, List<String> results) {
        if (index == categories.size()) {
            results.add(current);
            return;
        }
        String category = categories.get(index);
        for (String food : groupedFoods.get(category)) {
            String next = current.isEmpty() ? food : current + " + " + food;
            buildCategoryCombos(groupedFoods, categories, index + 1, next, results);
        }
    }
}
