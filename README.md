# Lucky Block VPB — NeoForge 1.21.1

**VPB 枪械盲盒幸运方块**

**Lucky Block VPB** is a Lucky Block add-on for **[VPB] Vic's Point Blank** (`pointblank`): break the lucky block to get a random VPB gun, attachment or block.

---

## Features / 核心特性

* **VPB loot pool (VPB 掉落池)**: 61 VPB firearms (`pointblank:<name>`, standalone items, no NBT; each drops together with its matching VPB ammo), 50 attachments, 4 misc items, 2 blocks (`printer` / `workstation`).
* **Vanilla fallback pool (原版兜底)**: ~60 vanilla entries, usable even when VPB is absent.
* **Five rarity tiers (五档稀有度)**: COMMON / UNCOMMON / RARE / EPIC / LEGENDARY, two-layer weighted rolls.
* **Multi-block jackpot (多方块大奖)**: break several lucky blocks nearby in a short window for bonus drops, a server-wide announcement and a level-up sound.
* **5 advancements (进度)**: root / first_gun / first_epic / jackpot / collector.
* **Block entity renderer (方块实体渲染)**: a spinning, bobbing lucky block item floats above the block.
* **Lightweight (轻量)**: adds no unnecessary items; modpack-friendly.

## Requirements / 前置要求

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x (built against 21.1.249) |
| Java | 21 |
| VPB (Vic's Point Blank) | `2.2.0+` (required) |

## How to use / 如何使用

1. Get a lucky block: `/give @p luckyblockvpb:lucky_block_vpb`
2. Place it and break it.
3. Enjoy your arms loot box!

## Coexistence with LuckyBlockTACZ / 与 LuckyBlockTACZ 共存

**Lucky Block VPB and LuckyBlockTACZ can be installed together** — each manages its own loot pool.
**Lucky Block VPB 与 LuckyBlockTACZ 可以同时安装**，两者各管各的掉落池。

* **Lucky Block VPB** (this mod): only drops vanilla + VPB content (VPB guns with matching ammo, VPB attachments, VPB blocks and misc, plus vanilla items); requires VPB. TACZ items are not included.
  **Lucky Block VPB**（本模组）：只掉原版 + VPB 内容（VPB 枪械与对应弹药、VPB 配件、VPB 方块与杂物，外加原版物品），前置为 VPB；不包含 TACZ 物品。
* **LuckyBlockTACZ**: only drops vanilla + TACZ content; requires TACZ. VPB items are not included.
  **LuckyBlockTACZ**：只掉原版 + TACZ 内容，前置为 TACZ；不包含 VPB 物品。
* **Shared creative tab**: when LuckyBlockTACZ is also installed, this mod does **not** register its own `luckyblockvpb:lucky_block_vpb_tab`; it appends its lucky block to LuckyBlockTACZ's shared tab (`luckyblocktacz:lucky_block_tacz_tab`) instead. When only this mod is installed, it registers its own tab normally.
  **共享标签页**：同时安装 LuckyBlockTACZ 时，本模组**不会**注册自己的 `luckyblockvpb:lucky_block_vpb_tab`，而是把幸运方块添加到 LuckyBlockTACZ 的共享标签页（`luckyblocktacz:lucky_block_tacz_tab`）；只装本模组时正常创建自己的标签页。

## Commands / 命令

`/lbvpb` requires permission level 2 except `info` (`/lbvpb` 需要权限等级 2，`info` 除外).

| Command | Description |
| --- | --- |
| `/lbvpb info` | mod version, loot set count |
| `/lbvpb stats` | rarity distribution of the current loot cache |
| `/lbvpb list [rarity]` | list loot set keys, optionally filtered by rarity |
| `/lbvpb give <targets> [sets]` | give `sets` (1–64) random drop sets to players |
| `/lbvpb reload` | reload config and rebuild the loot cache |

## Config / 配置

`config/luckyblockvpb-common.toml`, applied via `/lbvpb reload` or config reload:
`[general]`, `[tiers]`, `[rarity]`, `[jackpot]`, `[advancements]`, `[rendering]`.

`[general]` — `drop_enabled`, `drop_sets_per_break`, `drop_chances`, `scatter_radius`, `vanilla_items_enabled`, `vanilla_weight`
`[tiers]` — `tier_chances`, `tier1..4_weights`
`[rarity]` — per-rarity defaults and `id_overrides`
`[jackpot]` — `enabled`, `min_blocks`, `radius`, `window_seconds`, `reward_sets`, `reward_tier`, `announce`, `sound`
`[advancements]` — `advancements_enabled`
`[rendering]` — `render_enabled`, `render_scale`, `render_spin`, `render_bob`

## Notes / 说明

* This mod is an **unofficial** VPB add-on. / 本模组为 **非官方** VPB 附属。
* The loot pool only contains vanilla + VPB content; TACZ items are not included. / 掉落池只包含原版 + VPB 内容，不并入 TACZ 物品。
* VPB firearms are standalone items and drop without NBT. / VPB 枪械为独立物品，掉落时不带 NBT。

## License / 许可证

MIT + NO CLAUDE License (MITNC-1.0) (SPDX: `LicenseRef-MITNC-1.0`). Copyright © 2026 The Shop. See [LICENSE](LICENSE).
