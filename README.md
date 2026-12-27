# Lucky Block VPB — Forge 1.20.1

**VPB 枪械盲盒幸运方块**

**Lucky Block VPB** 是专为 **[VPB] Vic's Point Blank** 打造的幸运方块附属：挖掉幸运方块，随机弹出 VPB 的枪械、配件与方块。

---

## 核心特性

*   **VPB 掉落池**：61 把 VPB 枪械（每种枪是独立物品 `pointblank:<名字>`，无需 NBT；掉落时与对应 VPB 弹药配对发放）、50 种配件、4 种杂物、2 个方块（`printer` / `workstation`）。
*   **原版兜底**：附带约 60 种原版物品条目，未装 VPB 时兜底池仍可用。
*   **五档稀有度**：COMMON / UNCOMMON / RARE / EPIC / LEGENDARY，双层加权滚动（`tiers` 与 `rarity` 配置段）。
*   **多方块大奖**：短时间内在附近破坏多个幸运方块触发额外奖励、全服公告与升级音效。
*   **5 个进度**：root / first_gun / first_epic / jackpot / collector。
*   **方块实体渲染**：幸运方块上方悬浮一本旋转、上下浮动的幸运方块物品。
*   **轻量**：不添加多余物品，对整合包友好。

---

## 前置要求

*   **[VPB] Vic's Point Blank** `2.2.0+`（**必需**）
*   Minecraft 1.20.1 / Forge 47.x / Java 17

---

## 如何使用

1. 获得幸运方块：`/give @p luckyblockvpb:lucky_block_vpb`
2. 放置并破坏它。
3. 享受你的军火盲盒！

---

## 与 LuckyBlockTACZ 共存 (Coexistence)

**Lucky Block VPB 与 LuckyBlockTACZ 可以同时安装**，两者各管各的掉落池：

*   **Lucky Block VPB**（本模组）：只掉原版 + VPB 内容（VPB 枪械与对应弹药、VPB 配件、VPB 方块与杂物，外加原版物品），前置为 VPB。不包含 TACZ 物品。
*   **LuckyBlockTACZ**：只掉原版 + TACZ 内容，前置为 TACZ。不包含 VPB 物品。
*   **共享标签页**：同时安装 LuckyBlockTACZ 时，本模组**不会**注册自己的 `luckyblockvpb:lucky_block_vpb_tab` 标签页，而是把幸运方块添加到 LuckyBlockTACZ 的共享标签页（`luckyblocktacz:lucky_block_tacz_tab`）中；只装本模组（未安装 LuckyBlockTACZ）时，本模组正常创建自己的标签页。

---

## 命令

`/lbvpb` 需要权限等级 2（`info` 除外）。

| 命令 | 说明 |
| --- | --- |
| `/lbvpb info` | 模组版本、掉落集数量 |
| `/lbvpb stats` | 当前掉落缓存的稀有度分布 |
| `/lbvpb list [rarity]` | 列出掉落集键，可按稀有度过滤 |
| `/lbvpb give <targets> [sets]` | 给玩家 `sets`（1–64）组随机掉落 |
| `/lbvpb reload` | 重载配置后重建掉落缓存 |

---

## 配置

`config/luckyblockvpb-common.toml`，`/lbvpb reload` 或配置重载时生效：

*   `[general]` — `drop_enabled`、`drop_sets_per_break`、`drop_chances`、`scatter_radius`、`vanilla_items_enabled`、`vanilla_weight`
*   `[tiers]` — `tier_chances`、`tier1..4_weights`
*   `[rarity]` — 各稀有度默认值与 `id_overrides`
*   `[jackpot]` — `enabled`、`min_blocks`、`radius`、`window_seconds`、`reward_sets`、`reward_tier`、`announce`、`sound`
*   `[advancements]` — `advancements_enabled`
*   `[rendering]` — `render_enabled`、`render_scale`、`render_spin`、`render_bob`

---

## 说明

*   本模组为 **非官方** VPB 附属。
*   掉落池只包含原版 + VPB 内容，不并入 TACZ 物品。
*   VPB 枪械为独立物品，掉落时不带 NBT。

---

## 许可证

MIT + NO CLAUDE License (MITNC-1.0)（SPDX: `LicenseRef-MITNC-1.0`）。

Copyright © 2026 The Shop

完整文本见 [LICENSE](LICENSE)。

---

## English

**Lucky Block VPB** is a Lucky Block add-on for **[VPB] Vic's Point Blank**: break the lucky block to get a random VPB gun, attachment or block.

### Features
* **VPB loot pool**: 61 VPB firearms (each is a standalone `pointblank:<name>` item, no NBT; each drops together with its matching VPB ammo), 50 attachments, 4 misc items, 2 blocks (`printer` / `workstation`).
* **Vanilla fallback pool**: ~60 vanilla entries, usable even when VPB is absent.
* **Five rarity tiers** (COMMON / UNCOMMON / RARE / EPIC / LEGENDARY) with two-layer weighted rolls (`tiers` and `rarity` config sections).
* **Multi-block jackpot**: break several lucky blocks nearby in a short window for bonus drops, a server-wide announcement and a level-up sound.
* **5 advancements**: root / first_gun / first_epic / jackpot / collector.
* **Block entity renderer**: a spinning, bobbing lucky block item floats above the block.
* **Lightweight**: adds no unnecessary items; modpack-friendly.

### Requirements
* **[VPB] Vic's Point Blank** `2.2.0+` (required)
* Minecraft 1.20.1, Forge 47.x, Java 17

### How to use
1. Get a lucky block: `/give @p luckyblockvpb:lucky_block_vpb`
2. Place it and break it.
3. Enjoy your arms loot box!

### Coexistence with LuckyBlockTACZ

**Lucky Block VPB and LuckyBlockTACZ can be installed together** — each manages its own loot pool:

* **Lucky Block VPB** (this mod): only drops vanilla + VPB content (VPB guns with matching ammo, VPB attachments, VPB blocks and misc, plus vanilla items); requires VPB. TACZ items are not included.
* **LuckyBlockTACZ**: only drops vanilla + TACZ content; requires TACZ. VPB items are not included.
* **Shared creative tab**: when LuckyBlockTACZ is also installed, this mod does **not** register its own `luckyblockvpb:lucky_block_vpb_tab`; it appends its lucky block to LuckyBlockTACZ's shared tab (`luckyblocktacz:lucky_block_tacz_tab`) instead. When only this mod is installed (no LuckyBlockTACZ), it registers its own tab normally.

### Commands
`/lbvpb` requires permission level 2 except `info`.

| Command | Description |
| --- | --- |
| `/lbvpb info` | mod version, loot set count |
| `/lbvpb stats` | rarity distribution of the current loot cache |
| `/lbvpb list [rarity]` | list loot set keys, optionally filtered by rarity |
| `/lbvpb give <targets> [sets]` | give `sets` (1–64) random drop sets to players |
| `/lbvpb reload` | reload config and rebuild the loot cache |

### Config
`config/luckyblockvpb-common.toml`, applied via `/lbvpb reload` or config reload:
`[general]`, `[tiers]`, `[rarity]`, `[jackpot]`, `[advancements]`, `[rendering]` — same keys as the Chinese section above.

### Notes
* This mod is an **unofficial** VPB add-on.
* The loot pool only contains vanilla + VPB content; TACZ items are not included.
* VPB firearms are standalone items and drop without NBT.

### License
MIT + NO CLAUDE License (MITNC-1.0) (SPDX: `LicenseRef-MITNC-1.0`). Copyright © 2026 The Shop. See [LICENSE](LICENSE).
