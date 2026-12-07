package io.github.shaonialife.cardeck.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 两段黑幕合并为一层 scrim 的合成语义（dock / 仪表盘卡 = 专属暗幕 + 全局壁纸暗度）。
 *
 * 公式 = 透光率相乘：1-(1-a)(1-b)——两层黑幕叠加后透过的光是各自透过率之积。
 * 钉死三个边界，防止后人「想当然」改成相加或取最大值（相加会过早全黑、
 * 取最大值会让全局暗度在 dock 上完全失效）。
 */
class WallpaperDimTest {
    @Test
    fun zeroContributesNothing() {
        // 默认全局暗度 0 = 既有观感不变（升级后行为不变，勿回归）
        assertEquals(0, WallpaperStore.combinedScrimAlpha(0, 0))
        assertEquals(
            "全局暗度 0 时只剩 dock 专属暗幕",
            (20 * 255 / 100),
            WallpaperStore.combinedScrimAlpha(20, 0),
        )
        assertEquals(
            "dock 专属 0 时只剩全局暗度",
            (20 * 255 / 100),
            WallpaperStore.combinedScrimAlpha(0, 20),
        )
    }

    @Test
    fun eitherFullIsOpaque() {
        assertEquals(255, WallpaperStore.combinedScrimAlpha(100, 0))
        assertEquals(255, WallpaperStore.combinedScrimAlpha(0, 100))
        assertEquals(255, WallpaperStore.combinedScrimAlpha(100, 100))
    }

    @Test
    fun multiplicativeNotAdditive() {
        // 50% + 50% 相加会得 100%（全黑）；透光率相乘应为 75% 遮光。
        val alpha = WallpaperStore.combinedScrimAlpha(50, 50)
        assertEquals((0.75f * 255f).toInt(), alpha)
        // 20% + 20%：遮光 1-(0.8*0.8)=0.36 → 91.8
        assertEquals((0.36f * 255f).toInt(), WallpaperStore.combinedScrimAlpha(20, 20))
    }

    @Test
    fun outOfRangeIsClamped() {
        // 防御性：偏好被外部写坏/越界时不得溢出成负或超过 255
        assertEquals(0, WallpaperStore.combinedScrimAlpha(-10, -10))
        assertEquals(255, WallpaperStore.combinedScrimAlpha(150, 150))
        assertEquals(255, WallpaperStore.combinedScrimAlpha(-10, 100))
    }
}
