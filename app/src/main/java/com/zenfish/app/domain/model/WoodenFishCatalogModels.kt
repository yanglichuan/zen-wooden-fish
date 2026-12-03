package com.zenfish.app.domain.model

/**
 * Visual theme skins for the sculpted wooden fish stage.
 */
enum class WoodenFishSkin(
    val storageKey: String,
    val displayName: String,
    val subtitle: String,
    val badge: String,
    val unlockCost: Int,
    val recommendedTimbre: SoundTimbre
) {
    SANDALWOOD(
        storageKey = "sandalwood",
        displayName = "檀香古木",
        subtitle = "温润老山檀木，沉稳醇厚木韵",
        badge = "经典",
        unlockCost = 0,
        recommendedTimbre = SoundTimbre.TEMPLE_WOOD
    ),
    CYBER_NEON(
        storageKey = "cyber_neon",
        displayName = "赛博霓虹",
        subtitle = "全息光路铭文，数字禅意共鸣",
        badge = "潮玩",
        unlockCost = 0,
        recommendedTimbre = SoundTimbre.CYBER_SYNTH
    ),
    JADE_LOTUS(
        storageKey = "jade_lotus",
        displayName = "碧玉琉璃",
        subtitle = "通透翡翠冰种，清心明澈如水",
        badge = "温润",
        unlockCost = 30,
        recommendedTimbre = SoundTimbre.ZEN_BOWL
    ),
    IMPERIAL_GOLD(
        storageKey = "imperial_gold",
        displayName = "鎏金紫檀",
        subtitle = "皇家朱漆描金，万丈功德祥光",
        badge = "华贵",
        unlockCost = 80,
        recommendedTimbre = SoundTimbre.CRISP_BAMBOO
    ),
    NEBULA_COSMIC(
        storageKey = "nebula_cosmic",
        displayName = "星云幻境",
        subtitle = "深空星尘流转，宇宙浩瀚回响",
        badge = "幻彩",
        unlockCost = 150,
        recommendedTimbre = SoundTimbre.CAVE_DROPLET
    ),
    PIXEL_RETRO(
        storageKey = "pixel_retro",
        displayName = "像素复古",
        subtitle = "8-Bit 像素方阵，快乐直接加倍",
        badge = "复古",
        unlockCost = 220,
        recommendedTimbre = SoundTimbre.RETRO_CHIP
    );

    companion object {
        /** Resolves a persisted key into [WoodenFishSkin], defaulting to [SANDALWOOD]. */
        fun fromStorageKey(rawKey: String?): WoodenFishSkin {
            return entries.firstOrNull { it.storageKey == rawKey } ?: SANDALWOOD
        }
    }
}

/**
 * Synthesized acoustic timbres generated on-device without external audio assets.
 */
enum class SoundTimbre(
    val storageKey: String,
    val displayName: String,
    val description: String
) {
    TEMPLE_WOOD("temple_wood", "古刹檀木", "浑厚空腔木鱼本音"),
    CRISP_BAMBOO("crisp_bamboo", "清脆竹梆", "清亮俐落竹节轻敲"),
    ZEN_BOWL("zen_bowl", "空灵铜磬", "泛音绵长静心颂钵"),
    CYBER_SYNTH("cyber_synth", "赛博电音", "脉冲合成器未来律动"),
    RETRO_CHIP("retro_chip", "8-Bit 像素", "经典红白机金币反馈"),
    CAVE_DROPLET("cave_droplet", "空谷水滴", "深山幽谷清泉回响");

    companion object {
        /** Resolves a persisted key into [SoundTimbre], defaulting to [TEMPLE_WOOD]. */
        fun fromStorageKey(rawKey: String?): SoundTimbre {
            return entries.firstOrNull { it.storageKey == rawKey } ?: TEMPLE_WOOD
        }
    }
}

/**
 * Continuous procedural ambient soundscapes layered behind wooden fish taps.
 */
enum class AmbientSound(
    val storageKey: String,
    val displayName: String,
    val description: String
) {
    NONE("none", "关闭环境音", "静享纯粹清脆敲击"),
    GENTLE_RAIN("gentle_rain", "夜雨芭蕉", "舒缓粉红噪雨落声"),
    TEMPLE_WIND("temple_wind", "古刹风铃", "山间微风伴随清铃"),
    DEEP_OM("deep_om", "深沉梵音", "温暖低频共振冥想声");

    companion object {
        /** Resolves a persisted key into [AmbientSound], defaulting to [NONE]. */
        fun fromStorageKey(rawKey: String?): AmbientSound {
            return entries.firstOrNull { it.storageKey == rawKey } ?: NONE
        }
    }
}

/**
 * Interactive tapping modes available on the sanctuary stage.
 */
enum class TapMode(
    val displayName: String,
    val shortHint: String
) {
    FREE("自由静敲", "随心敲击，连击触发狂热"),
    AUTO("自动挂机", "设定节拍，自动积累功德"),
    GOAL_108("定数持诵", "百八念珠，圆满回向祝福"),
    BREATH_RHYTHM("呼吸禅修", "随光环收放节奏敲击 +3");
}

/**
 * Configurable tactile vibration intensity levels.
 */
enum class HapticStrength(
    val storageKey: String,
    val displayName: String
) {
    OFF("off", "关闭"),
    LIGHT("light", "轻柔"),
    MEDIUM("medium", "适中"),
    STRONG("strong", "铿锵");

    companion object {
        /** Resolves a persisted key into [HapticStrength], defaulting to [MEDIUM]. */
        fun fromStorageKey(rawKey: String?): HapticStrength {
            return entries.firstOrNull { it.storageKey == rawKey } ?: MEDIUM
        }
    }
}

/**
 * Curated floating mantra packs with customizable phrases.
 */
enum class MantraCategory(
    val storageKey: String,
    val displayName: String,
    val phrases: List<String>
) {
    CLASSIC("classic", "佛系经典", listOf("功德", "烦恼 -", "静心", "福气", "祥和")),
    PROGRAMMER("programmer", "码农护体", listOf("Bug -", "编译通过", "需求不改", "发量", "上线顺利")),
    WEALTH("wealth", "暴富锦鲤", listOf("财运", "加薪", "暴富", "好运", "贵人")),
    EXAM("exam", "考神上岸", listOf("智慧", "上岸", "全会", "稳过", "金榜")),
    CUSTOM("custom", "自定义词库", emptyList());

    companion object {
        /** Resolves a persisted key into [MantraCategory], defaulting to [CLASSIC]. */
        fun fromStorageKey(rawKey: String?): MantraCategory {
            return entries.firstOrNull { it.storageKey == rawKey } ?: CLASSIC
        }
    }
}

/**
 * Progressive spiritual cultivation ranks unlocked as total merit accumulates.
 */
enum class CultivationRank(
    val level: Int,
    val title: String,
    val description: String,
    val requiredTotalMerit: Int
) {
    NOVICE(1, "初入禅门", "一念清净，初叩木鱼", 0),
    BELL_KEEPER(2, "晨钟暮鼓", "心息相依，声声入耳", 60),
    MIND_TAMER(3, "心猿驯服", "念起即觉，杂念渐消", 200),
    CYBER_ASCETIC(4, "赛博行者", "代码生莲，动静皆禅", 500),
    GRAND_COMPLETION(5, "功德圆满", "万象归心，福慧双修", 1200),
    DIGITAL_SAGE(6, "数字活佛", "电子木鱼化境，功德无量", 3000);

    companion object {
        /** Determines the highest [CultivationRank] achieved for [totalMerit]. */
        fun forTotalMerit(totalMerit: Int): CultivationRank {
            return entries.lastOrNull { totalMerit >= it.requiredTotalMerit } ?: NOVICE
        }

        /** Returns the next rank after [current], or null when already maxed. */
        fun nextRank(current: CultivationRank): CultivationRank? {
            val nextOrdinal = current.ordinal + 1
            return entries.getOrNull(nextOrdinal)
        }
    }
}
