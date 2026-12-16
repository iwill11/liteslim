package com.example.liteslim.ml

/**
 * 识别标签 → 每份估算热量/营养素。
 *
 * 分两类：
 *  1) ImageNet 通用模型真正能识别的食物类（英文标签，下划线/连字符归一）；
 *  2) 自建中餐模型可能输出的中文标签（预留）。
 *
 * 估算按常见份量（约 150-300g），用户可在确认页手动修正。
 */
data class NutritionEstimate(
    val displayName: String,
    val calories: Int,
    val carbs: Int,
    val protein: Int,
    val fat: Int
)

object FoodCalorieMap {
    private val map: Map<String, NutritionEstimate> = buildMap {
        // ===== ImageNet-1K 中可被 EfficientNet-Lite0 识别的食物 =====
        put("pizza", NutritionEstimate("披萨", 285, 36, 12, 10))
        put("cheeseburger", NutritionEstimate("芝士汉堡", 320, 30, 16, 16))
        put("hot_dog", NutritionEstimate("热狗", 240, 20, 11, 14))
        put("burrito", NutritionEstimate("墨西哥卷饼", 340, 45, 14, 12))
        put("pot_pie", NutritionEstimate("馅饼", 320, 32, 12, 16))
        put("carbonara", NutritionEstimate("意式培根蛋面", 420, 48, 18, 17))
        put("spaghetti", NutritionEstimate("意大利面", 330, 55, 12, 8))
        put("mashed_potato", NutritionEstimate("土豆泥", 180, 28, 4, 6))
        put("ice_cream", NutritionEstimate("冰淇淋", 200, 24, 4, 11))
        put("bagel", NutritionEstimate("贝果", 250, 48, 10, 3))
        put("pretzel", NutritionEstimate("椒盐卷饼", 165, 33, 5, 2))
        put("trifle", NutritionEstimate("水果奶油蛋糕", 300, 42, 5, 12))
        put("chocolate_syrup", NutritionEstimate("巧克力酱", 90, 22, 1, 1))
        put("honeycomb", NutritionEstimate("蜂蜜", 60, 17, 0, 0))
        put("eggnog", NutritionEstimate("蛋奶酒", 130, 12, 3, 7))
        put("red_wine", NutritionEstimate("红酒", 85, 3, 0, 0))
        put("beer", NutritionEstimate("啤酒", 105, 9, 1, 0))
        // 水果
        put("banana", NutritionEstimate("香蕉", 95, 24, 1, 0))
        put("orange", NutritionEstimate("橙子", 65, 16, 1, 0))
        put("lemon", NutritionEstimate("柠檬", 20, 6, 0, 0))
        put("pineapple", NutritionEstimate("菠萝", 85, 22, 1, 0))
        put("custard_apple", NutritionEstimate("释迦果", 130, 30, 2, 1))
        put("pomegranate", NutritionEstimate("石榴", 85, 19, 2, 1))
        put("strawberry", NutritionEstimate("草莓", 50, 12, 1, 0))
        put("fig", NutritionEstimate("无花果", 70, 18, 1, 0))
        put("acorn", NutritionEstimate("橡子", 70, 15, 1, 2))
        put("horse_chestnut_seed", NutritionEstimate("板栗", 150, 33, 3, 1))
        // 蔬菜 / 菌菇
        put("broccoli", NutritionEstimate("西兰花", 55, 11, 4, 0))
        put("cauliflower", NutritionEstimate("花椰菜", 50, 10, 4, 0))
        put("zucchini", NutritionEstimate("西葫芦", 35, 7, 2, 0))
        put("spaghetti_squash", NutritionEstimate("意大利南瓜", 45, 10, 1, 0))
        put("acorn_squash", NutritionEstimate("橡子南瓜", 45, 10, 1, 0))
        put("butternut_squash", NutritionEstimate("白胡桃南瓜", 45, 11, 1, 0))
        put("cucumber", NutritionEstimate("黄瓜", 30, 7, 1, 0))
        put("artichoke", NutritionEstimate("洋蓟", 60, 13, 3, 0))
        put("bell_pepper", NutritionEstimate("甜椒", 40, 9, 1, 0))
        put("mushroom", NutritionEstimate("蘑菇", 40, 6, 4, 0))
        put("corn", NutritionEstimate("玉米", 90, 20, 3, 1))
        put("ear_of_corn", NutritionEstimate("玉米棒", 100, 22, 3, 1))
        put("stinkhorn_mushroom", NutritionEstimate("菌菇", 40, 6, 4, 0))
        // 海鲜（ImageNet 里多为整只蟹/龙虾，按可食部估算）
        put("Dungeness_crab", NutritionEstimate("螃蟹", 110, 0, 22, 2))
        put("rock_crab", NutritionEstimate("螃蟹", 110, 0, 22, 2))
        put("red_king_crab", NutritionEstimate("帝王蟹", 130, 0, 25, 3))
        put("American_lobster", NutritionEstimate("龙虾", 120, 0, 24, 2))
        put("spiny_lobster", NutritionEstimate("龙虾", 120, 0, 24, 2))
        put("coho_salmon", NutritionEstimate("三文鱼", 208, 0, 20, 13))
        // ===== 自建中餐模型预留（标签需为中文）=====
        put("宫保鸡丁", NutritionEstimate("宫保鸡丁", 320, 22, 24, 16))
        put("红烧肉", NutritionEstimate("红烧肉", 480, 20, 18, 38))
        put("番茄炒蛋", NutritionEstimate("番茄炒蛋", 180, 12, 12, 11))
        put("麻婆豆腐", NutritionEstimate("麻婆豆腐", 220, 12, 16, 14))
        put("炒饭", NutritionEstimate("炒饭", 320, 48, 10, 10))
        put("包子", NutritionEstimate("包子", 220, 34, 8, 6))
        put("饺子", NutritionEstimate("饺子", 280, 38, 12, 9))
        put("馒头", NutritionEstimate("馒头", 210, 44, 7, 1))
        put("粥", NutritionEstimate("粥", 90, 20, 2, 0))
        put("米饭", NutritionEstimate("米饭", 230, 51, 5, 0))
        put("面条", NutritionEstimate("面条", 280, 56, 8, 1))
        put("沙拉", NutritionEstimate("沙拉", 150, 15, 5, 8))
    }

    /** 归一化：小写、去空格、下划线/连字符统一为下划线。 */
    private fun norm(s: String) = s.lowercase().trim()
        .replace(' ', '_').replace('-', '_').replace("__", "_")

    /**
     * 按标签查估算值。
     * 1) 精确匹配；2) 标签是"xxx_yyy"时逐段匹配；3) 已知食物词包含匹配。
     * 未知食物给中性估算并保留原标签，提示用户手动修正。
     */
    fun lookup(label: String): NutritionEstimate {
        val n = norm(label)
        map[n]?.let { return it }

        // 下划线分词后精确匹配任一段（如 granny_smith_apple -> apple 段）
        val segments = n.split('_')
        for (seg in segments) {
            map[seg]?.let { return it }
        }

        // 已知短食物词包含匹配（仅当标签包含明确的食物词，避免误伤）
        val foodWords = listOf(
            "pizza", "cheeseburger", "hotdog", "burrito", "carbonara", "ice_cream",
            "bagel", "pretzel", "mashed_potato", "banana", "orange", "strawberry",
            "pineapple", "broccoli", "cauliflower", "mushroom", "corn", "salmon", "crab", "lobster"
        )
        for (w in foodWords) {
            if (n.contains(w)) map[w]?.let { return it }
        }

        // 非食物（如识别到猫、汽车、餐具）：给出"未识别到食物"的提示性估算
        return NutritionEstimate(label.replace('_', ' '), 0, 0, 0, 0)
    }

    /** 是否为已知食物（用于 UI 提示用户修正）。 */
    fun isKnownFood(label: String): Boolean {
        val n = norm(label)
        if (map.containsKey(n)) return true
        if (n.split('_').any { map.containsKey(it) }) return true
        return false
    }
}
