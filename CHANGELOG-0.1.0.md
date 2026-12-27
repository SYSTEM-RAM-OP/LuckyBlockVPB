# Lucky Block VPB 0.1.0 — NeoForge 1.21.1

## 概述
**改为"共存 + 共享标签页"策略：各管各的掉落池。** Lucky Block VPB 只负责原版 + VPB 内容，移除全部 TACZ 交叉掉落条目；与 LuckyBlockTACZ 可同时安装。

## 变更
- **移除 TACZ 交叉掉落**：掉落池不再并入 TACZ 枪械/弹药/配件（移除 70 把 TACZ 枪械及其弹药 + 117 个 TACZ 配件）。掉落池只包含：原版物品、VPB 枪械与对应弹药、VPB 配件、VPB 方块与杂物。
- **移除 `cross_mod_weight` 配置**：交叉模组概率加权不再需要，配置项删除。
- **共享标签页**：检测到 LuckyBlockTACZ 时不注册自己的 `luckyblockvpb:lucky_block_vpb_tab`，而是把幸运方块添加到 `luckyblocktacz:lucky_block_tacz_tab`（LuckyBlockTACZ 的共享标签页）；只装本模组时正常创建自己的标签页。
- **依赖清理**：neoforge.mods.toml 不再声明 TACZ 可选依赖；前置只有 VPB。
- **API 精简**：`api/LuckyBlockApi.java` 只保留命令扩展与只读掉落辅助方法，移除跨模组桥（共享大奖计数、掉落贡献等）。

## 说明
- Lucky Block VPB 与 LuckyBlockTACZ **可以同时安装**，各管各的掉落池，互不交叉也不会重复掉落。
- 只装本模组时掉落池只有原版 + VPB 内容。

## 依赖
- NeoForge 21.1.x（基于 21.1.249 构建）、Minecraft 1.21.1、Java 21
- VPB (Vic's Point Blank) 2.2.0+（必需）

---

# Lucky Block VPB 0.1.0 — NeoForge 1.21.1

## Overview
**Switched to the "coexist + shared creative tab" model: each mod owns its own loot pool.** Lucky Block VPB now only manages vanilla + VPB content; all TACZ cross-mod loot entries are removed, and it can run alongside LuckyBlockTACZ.

## Changed
- **Removed TACZ cross-mod loot**: the loot pool no longer merges TACZ guns/ammo/attachments (70 TACZ guns with ammo + 117 TACZ attachments removed). The pool only contains: vanilla items, VPB guns with matching ammo, VPB attachments, VPB blocks and misc.
- **Removed the `cross_mod_weight` config**: cross-mod weighting no longer applies.
- **Shared creative tab**: when LuckyBlockTACZ is loaded this mod does not register its own `luckyblockvpb:lucky_block_vpb_tab`; it appends its lucky block to `luckyblocktacz:lucky_block_tacz_tab` (LuckyBlockTACZ's shared tab) instead. When installed alone it registers its own tab.
- **Dependency cleanup**: neoforge.mods.toml no longer declares TACZ as an optional dependency; VPB is the only required mod.
- **API cleanup**: `api/LuckyBlockApi.java` keeps only the command extension and read-only loot helpers; the cross-mod bridge (shared jackpot counter, loot contributions, etc.) is removed.

## Notes
- Lucky Block VPB and LuckyBlockTACZ **can be installed together**; each manages its own loot pool with no cross entries and no duplicate drops.
- With only this mod installed the pool is vanilla + VPB content.

## Requirements
- NeoForge 21.1.x (built against 21.1.249), Minecraft 1.21.1, Java 21
- VPB (Vic's Point Blank) 2.2.0+ (required)
