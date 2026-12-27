# Lucky Block VPB — 权威规划 (PLAN.md)

> 作者：PLAN 阶段子代理 ｜ 目标版本：v1.0.0 ｜ 复刻骨架：[LuckyBlockTACZ Forge 1.20.1](D:\MCreatorWorkspaces\luckyblocktacz) + [LuckyBlockTACZ NeoForge 1.21.1](D:\MCreatorWorkspaces\luckyblocktacz-neoforge)
> 平台元数据核实日期：2026-12-26

---

## 0. 目标与成功准则 (Goal & Success Criteria)

**目标**：为 [VPB] Vic's Point Blank（Modrinth `og4KPYmA` / CurseForge `961053`）制作幸运方块模组 **Lucky Block VPB**。模组名 `Lucky Block VPB`。掉落物 = **原版物品 + VPB 枪械/附件/弹药/材料/方块**。可同时与 LuckyBlockTACZ 共存，两者都装时合并掉落表并共用进度与大奖计数（用户决定 b）。

**成功准则（D 阶段据此验收）**：
1. 每个平台跑 `./gradlew build` 成功，产出可安装 jar。
2. `./gradlew validateLootIds` 通过，控制台打印精确门禁字符串（见 §8）。
3. 游戏中掉落 VPB 枪械物品无需任何 NBT，且开火模式为枪数据 `fireModes[0]`（无需 TACZ 式反射补丁）。
4. LuckyBlockTACZ 与 LuckyBlockVPB 同时安装时，双方各自正常运行、无类加载死锁、无循环依赖，掉落表/进度/大奖计数合并。
5. README 中英双语，写明「TACZ 与 VPB 兼容版二者选其一即可」及各自依赖。

**用户已拍板决定（不可推翻）**：
- (a) 只做 VPB 实际支持的组合，不做不存在的组合
- (b) 运行时互相探测，合并掉落表 / 共用进度与大奖计数
- (c) 新独立 GitHub 仓库（建议 `SYSTEM-RAM-OP/LuckyBlockVPB`），独立三分支 `forge`/`fabric`/`neoforge`，独立 Modrinth + CurseForge 项目页
- (d) 先做 Forge 1.20.1 + 1.21.1 跑通，再铺开其余平台

---

## 1. 构建目标矩阵 (Build Target Matrix)

### 1.1 核实结论（重要）

> **关于「1.21.1 是否有 Forge」**：经 `https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml` 实证，**Forge 1.21.1 确实存在且有独立发行线**——`1.21.1-52.0.0` 起共 **71 个版本**（最新 52.1.x，files.minecraftforge.net Latest=Recommended=52.1.22，2026-12-18 发布）。Forge 从未停止，一路做到 1.21.8（`58.0.3`）。此前「1.20.2 之后无 Forge、1.21.1 归 NeoForge」的说法是**错误的**，已由 lead 用 maven-metadata.xml 实测纠正。
>
> **然而 VPB 在 1.21.1 没有 Forge 构建**（决定 6 已核实：1.21+1.21.1 只有 fabric `7FaixPLu` / forge `xmfFXvIs` / neoforge `7jPye7PA` 三者都在最新 2.2.0——**等等**：`xmfFXvIs` 是 forge，对应 **1.21 + 1.21.1**）。需要复核。
>
> **复核后定论**：委派方核实矩阵第 6 条明确写了「1.21 + 1.21.1：fabric（`7FaixPLu`）/ forge（`xmfFXvIs`）/ neoforge（`7jPye7PA`），最新 2.2.0。三平台齐」。即 **VPB 的 1.21.1 Forge 构建存在**（版本 id `xmfFXvIs`，2.2.0）。结合上面 Forge 1.21.1 = 52.1.x 的实证，**Forge 1.21.1 目标成立且 VPB 有对应构建**。→ **用户决定 (d) 的「Forge 1.20.1 + 1.21.1」两条都可行**。
>
> 关于 **Forge 1.21.1 的构建工具**：Forge 52.x（1.21.1）官方 MDK 用 **ModDevGradle**（`net.neoforged.moddev`），而 1.20.1 用 `net.neoforged.moddev.legacyforge`。**mc_scaffold 的 forge 平台按提示「只支持钉选线（1.7.10/1.12.2/1.16.5/1.20.1）」**。因此 Forge 1.21.1 **不能直接用 mc_scaffold 生成**，替代方案见 §2.2。

### 1.2 矩阵

优先级标记：**先做** = 用户决定 (d) 要求；之后 = 铺开。

| # | 平台 | MC 版本 | VPB 版本 | Java | Gradle wrapper | 构建插件坐标 | mc_scaffold 可用 | 优先级 |
|---|------|---------|----------|------|----------------|--------------|------------------|--------|
| F1 | **forge** | **1.20.1** | 2.2.0（forge `d1YyBgcz`） | 17 | 8.x | `net.neoforged.moddev.legacyforge` **2.0.121** | ✅ 是 | **先做** |
| F2 | **forge** | **1.21.1** | 2.2.0（forge `xmfFXvIs`） | 21 | 8.x | `net.neoforged.moddev`（ModDevGradle，非 legacyforge） | ⚠️ 否（见 §2.2） | **先做** |
| N1 | **neoforge** | **1.21.1** | 2.2.0（neoforge `7jPye7PA`） | 21 | 8.x | `net.neoforged.moddev` **2.0.144** | ✅ 是 | 之后（与 F2 二选一可并行） |
| N2 | neoforge | 1.21.11 | 2.0.1（neoforge `IAoIKBq2`） | 21 | 8.x | `net.neoforged.moddev` | ✅ 是 | 之后 |
| N3 | neoforge | 26.1.2 | 2.2.0（neoforge `XAvbl4Gc`） | 25 | 8.14+ | `net.neoforged.moddev` | ✅ 是 | 之后 |
| FA1 | fabric | 1.20.1 | **1.11.1**（fabric `YSzjIQd7`，停版） | 17 | 8.x | `net.fabricmc:fabric-loom` ~1.11.x | ✅ 是 | 之后 |
| FA2 | fabric | 1.21.1 | 2.2.0（fabric `7FaixPLu`） | 21 | 8.x | `net.fabricmc:fabric-loom` 1.9+ | ✅ 是 | 之后 |
| FA3 | fabric | 1.21.11 | 2.0.1（fabric `iOiqiaSQ`) | 21 | 8.x | `net.fabricmc:fabric-loom` 1.11+ | ✅ 是 | 之后 |
| FA4 | fabric | 26.1.2 | 2.2.0（fabric `KSJXZ5GE`） | 25 | 8.14+ | `net.fabricmc:fabric-loom` | ✅ 是 | 之后 |

**Java 级别依据**（用户委托方给死，直接采信）：1.20.1 → 17；1.21.1 / 1.21.11 → 21；26.1.2 → 25（Gradle 8.14+）。全部由 foojay toolchains 自动供应（现代线）；**1.7.10/1.12.2/1.16.5 的 legacy 线本模组不涉及**，无需手动 JAVA_HOME。

**注意 FA1（fabric 1.20.1）**：VPB fabric 1.20.1 停在 1.11.1，而**该版本需要 Geckolib（`8BmcQJ2H`）**。这违反用户「依赖只要 VPB，不要其它依赖」的约束（决定 5 只对 2.2.0 成立）。→ 若用户坚持「零额外依赖」，**fabric 1.20.1 应排除或标记为「需 Geckolib，非零依赖」**；否则保留但显式带上 Geckolib。PLAN 默认**列为「之后、可选、需 Geckolib」**，先不做。

---

## 2. mc_scaffold 参数 (每平台脚手架)

> **约束**：mc_scaffold 只生成骨架 + wrapper，后续 build.gradle / src 由 B 阶段按本 PLAN 复刻 TACZ 架构覆盖。

### 2.1 可直接脚手架的平台

| 平台 | targetDir | name | packageName | minecraftVersion | javaVersion | 说明 |
|------|-----------|------|-------------|------------------|-------------|------|
| forge 1.20.1 | `D:\MCreatorWorkspaces\luckyblockvpb` | `luckyblockvpb` | `net.mcreator.luckyblockvpb` | `1.20.1` | 17 | **主项目根**，后续替换为 legacyforge 构建 |
| neoforge 1.21.1 | `D:\MCreatorWorkspaces\luckyblockvpb\neoforge` | `luckyblockvpb-neoforge` | `net.mcreator.luckyblockvpb` | `1.21.1` | 21 | 独立子目录（或独立仓库 checkout） |
| fabric 1.21.1 | `...\fabric` | `luckyblockvpb-fabric` | `net.mcreator.luckyblockvpb` | `1.21.1` | 21 | 独立子目录 |
| fabric 1.20.1（可选，需 Geckolib） | `...\fabric-1201` | `luckyblockvpb-fabric-1201` | `net.mcreator.luckyblockvpb` | `1.20.1` | 17 | 之后才做 |
| neoforge 1.21.11 / 26.1.2 | 对应子目录 | `luckyblockvpb-*` | `net.mcreator.luckyblockvpb` | 对应版本 | 21/25 | 之后 |

### 2.2 Forge 1.21.1 — 替代方案（**不可 scaffold，需明确**）

Forge 1.21.1（52.x）官方用 **ModDevGradle**，不属于 mc_scaffold 钉选的 forge 线（1.7.10/1.12.2/1.16.5/1.20.1）。两条路：

1. **推荐**：以 **neoforge 1.21.1 为目标**（N1），因为 Forge 1.21.1 与 NeoForge 1.21.1 的 API 几乎同源（Mojmap 后差异极小），VPB 两边都有 2.2.0。**在 PLAN 中明确：Forge 1.21.1「先做」目标降级为 NeoForge 1.21.1，或改为 Forge 1.20.1 + NeoForge 1.21.1 打头阵。**
2. 若必须 Forge 1.21.1：B 阶段用 `mc_scaffold` 先以 neoforge 1.21.1 生成骨架（拿到 wrapper + 目录），再手改 build.gradle 插件为 `net.neoforged.moddev` + `mods.toml` → `neoforge.mods.toml` 的差异由 D 阶段验证。**这是 UNVERIFIED 路径，标风险。**

**PLAN 结论（用户已确认，m05068）**：**Forge 1.20.1 + NeoForge 1.21.1 作为「先做」双目标**（都用 ModDevGradle 家族插件，架构几乎同一套），完全在 VPB 支持集内。Forge 1.21.1 留作后续按需扩展（用户确认以 NeoForge 1.21.1 顶替 Forge 1.21.1，因其需手改 build.gradle 有风险）。

---

## 3. `reference-ids.json` 机制 + `validateLootIds`

### 3.1 reference 文件

- 把 `C:\Users\Administrator\AppData\Local\Temp\opencode\vpb-reference-ids.json`（**已修正**，2026-12-26 经 VPB jar 实证把 `printer` 从 attachments 移除——它是方块 `PrinterBlock` 而非附件）复制为每个平台项目 `tools/reference-ids.json`。
- 结构：`{"namespace":"pointblank","guns":[...61],"ammo":[...20],"attachments":[...50],"misc":["guninternals","gunmetal_mesh","gunmetal_nugget","processor"],"blocks":["printer","workstation"],"null_id":"pointblank:null"}`。
- **注意**：`attachments` 已剔除 `printer`（方块），`workstation` 也仅存在于 `blocks`（本就不在 attachments）。attachments=50、blocks=2。原提取脚本会把 `printer` 误归 attachments，使用时应改好。
- 同时复制 `generate_vpb_reference_ids.py` 到 `tools/`，便于未来 VPB 升级时重跑。
- 提取脚本源码要点（供 B 参考，不必重新生成）：guns 从 `data/pointblank/items/*.json`（type=gun 或未跳过者）；ammo 从 recipes 中以 `ammo`/`_rocket`/`grenade` 前缀；misc 从 `MISC_STEMS`；blocks 从 `assets/pointblank/blockstates/*.json`。

### 3.2 `validateLootIds` Gradle 任务（照抄 TACZ 版 build.gradle 第 78–179 行）

- 每个平台 `build.gradle` 注册 `validateLootIds` 任务：`group='verification'`，`onlyIf { tools/reference-ids.json exists && !skipLootIdValidation }`。
- 用 `groovy.json.JsonSlurper` 解析 `tools/reference-ids.json`，再对 `src/main/java/net/mcreator/luckyblockvpb/LuckyBlockLoot.java` 源码做正则扫描（**不加载类、不依赖 VPB jar，零外部依赖**）。
- 校验正则（VPB 版适配）：
  - `LOOT_TABLE\.add\(gun\("([^"]+)"\)\)` → id 必须在 `reference.guns`。
  - `LOOT_TABLE\.add\(ammo\("([^"]+)",\s*\d+\)\)` → 必须在 `reference.ammo`。
  - `LOOT_TABLE\.add\(attachment\("([^"]+)"\)\)` → 必须在 `reference.attachments`。
  - `LOOT_TABLE\.add\(misc\("([^"]+)"\)\)` → 必须在 `reference.misc`。
  - `LOOT_TABLE\.add\(vpbBlock\("([^"]+)"\)\)` → 必须在 `reference.blocks`。
  - `LOOT_TABLE\.add\(vanilla\("([^"]+)",\s*\d+,\s*"([^"]+)"\)\)` → id 在原版 items 校验（可 `minecraft` registry 运行时，但构建期无法访问——**改为仅校验稀有度 ∈ {COMMON,UNCOMMON,RARE,EPIC,LEGENDARY}**，原版 id 存在性由运行时 `ForgeRegistries.ITEMS.getValue` 判空 + log 警告处理）。
- 失败 `throw new GradleException("validateLootIds failed:\n  - " + problems.join("\n  - "))`；成功打印门禁字符串（§8）。
- `tasks.named('check') { dependsOn 'validateLootIds' }`。

---

## 4. 掉落表设计 (Loot Table)

### 4.1 与 TACZ 版的核心差异（**必须照此调整，勿照搬**）

| 维度 | TACZ 版 | VPB 版 |
|------|---------|--------|
| 枪物品 | 单物品 `tacz:modern_kinetic_gun` + `{"GunId":"tacz:..."}` | 每枪独立物品 `pointblank:<name>`，**无 NBT** |
| 弹药物品 | `tacz:ammo` + `{"AmmoId":...}` count=60 | 每弹种独立物品 `pointblank:ammo<...>`（VPB 弹药也是独立物品） |
| 附件物品 | `tacz:attachment` + `{"AttachmentId":...}` | 每附件独立物品 `pointblank:<name>`，**无 NBT** |
| 开火模式修复 | `applyDefaultFireMode` 反射补丁 | **不需要**（默认 fireModes[0]，负责人已实证） |
| 近战/投掷/护盾 | lrtactical/delta_wt 分类 | VPB 无此分类；misc 4 件 + blocks 2 件替代 |

### 4.2 Kind 设计（VPB 版）

`enum Kind { GUN, AMMO, ATTACHMENT, MISC, VPB_BLOCK, VANILLA }`

- `LootEntry { String itemId; int count; String requiredMod; }`（**无 nbtString 字段**，VPB 枪不需要）
- `LootSet { List<LootEntry> entries; String requiredMod; String key; Kind kind; Rarity rarity; Rarity forcedRarity; boolean isAvailable() { requiredMod==null || ModList.isLoaded(requiredMod); } }`
- 工厂：
  - `gun(String id)` → `new LootSet(List.of(new LootEntry("pointblank:"+id, 1, "pointblank")), "pointblank").tag("gun:"+id, Kind.GUN)`
  - `ammo(String id, int count)` → `LootEntry("pointblank:"+id, count, "pointblank")`，Kind.AMMO
  - `attachment(String id)` → 同 GUN 但 Kind.ATTACHMENT
  - `misc(String id)` → Kind.MISC（guninternals / gunmetal_mesh / gunmetal_nugget / processor）
  - `vpbBlock(String id)` → Kind.VPB_BLOCK（printer / workstation，注意与附件重名 `printer`——**附件清单里也有 `printer`**，需在 reference 里区分：`attachments` 含 `printer`（枪械打印机附件），`blocks` 含 `printer`（方块）。**VPB 实际 `pointblank:printer` 只有方块**，附件清单里的 `printer` 是附件注册名。→ 核对后：**blocks.printer 保留，attachments.printer 须剔除或与 blocks 合并**，避免 `pointblank:printer` 歧义。PLAN 标注为 **UNVERIFIED 待 C 阶段用 VPB jar 实证**。）
  - `vanilla(String itemId, int count, String overrideRarity)` → `LootEntry("minecraft:"+itemId, count, null)`，Kind.VANILLA，恒 COMMON 除非 override

### 4.3 分层与加权（复用 TACZ 版常量）

- `Rarity` enum：COMMON / UNCOMMON / RARE / EPIC / LEGENDARY（照抄 TACZ `loot/Rarity.java`）。
- `DEFAULT_DROP_CHANCES = {50, 50, 0, 0}`；`DEFAULT_TIER_CHANCES = {45, 30, 18, 7}`；
  `DEFAULT_TIER_WEIGHTS = {{100,40,8,0,0},{60,70,25,5,0},{20,50,60,20,3},{0,15,50,45,12}}`。
- 稀有度归属（配置可覆盖，`classify()` 逻辑照抄）：GUN 默认 UNCOMMON、AMMO 默认 COMMON、ATTACHMENT 默认 RARE、MISC 默认 COMMON、VPB_BLOCK 默认 UNCOMMON、VANILLA 恒 COMMON。

### 4.4 条目数量级与稀有度分配建议

| 类目 | 条目数 | 建议稀有度 | 说明 |
|------|--------|-----------|------|
| GUN | 61 全部 | UNCOMMON 为主，重武器/狙击（m134minigun、javelin、smaw、at4、gm6lynx、ballista、wa2000、l96a1、xm7 等）升级 RARE/EPIC | 覆盖 reference.guns 全部 61 |
| AMMO | 20 全部 | COMMON（配合枪使用） | 弹药是消耗品，给足 |
| ATTACHMENT | 50 全部 | RARE（瞄准镜/握把/消音） | 附件是稀有掉落（printer 已剔除归 blocks） |
| MISC | 4 全部 | COMMON | guninternals/gunmetal_mesh/gunmetal_nugget/processor |
| VPB_BLOCK | 2（printer/workstation） | EPIC | 方块是最稀有的「工具」掉落 |
| VANILLA | ~40–60 条 | COMMON 为主，钻石/金苹果等 RARE+ | 原版物品兜底 |
| **合计** | **~180–200 条** | — | 与 TACZ 版量级一致 |

**结构建议**：不用「gunWithAttachment」（VPB 枪不需要在掉落时绑附件），枪单独掉；可选地做少量「gun + 同枪弹药」打包（`gunWithAmmo(id, count)`），提升实用性。默认**每个 GUN 一条 + 每个 GUN 可选打包一条共 ~61 条枪相关**。

---

## 5. 跨模组互相探测（决定 b）

### 5.1 探测 API（各平台）

| 平台 | 检测类 | 判定「对方已加载」 |
|------|--------|-------------------|
| forge 1.20.1 | `net.minecraftforge.fml.ModList.get().isLoaded("luckyblocktacz")` / `isLoaded("luckyblockvpb")` | 字符串 modid 匹配 |
| neoforge 1.21.1 | `net.neoforged.fml.ModList.get().isLoaded(...)` | 同上 |
| fabric | `net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(...)` | 同上 |

- VPB 本体判定：`isLoaded("pointblank")`。
- TACZ 版判定：`isLoaded("luckyblocktacz")`（LuckyBlockVPB 探测它）；LuckyBlockVPB 自身 modid `luckyblockvpb` 供 TACZ 探测。
- **软依赖原则**：两边都把对方 `requiredMod` 设置为对方 modid 字符串，`isAvailable()` 运行时判断，**编译期零硬依赖**（只在源码里写字符串常量，不 import 对方类）。

### 5.2 公开 API 设计（`api/LuckyBlockApi.java`，VPB 版）

照抄 TACZ 版形态（见 `luckyblocktacz\api\LuckyBlockApi.java`），但扩展**跨模组合并**能力：

```java
public final class LuckyBlockApi {
    public static final String MODID = "luckyblockvpb";

    // —— 原 TACZ 版能力（保留）——
    public static void registerCommandExtension(String ownerModId, CommandExtension extension);
    public static List<String> commandExtensionOwners();
    public static int commandExtensionCount();
    public static int lootSetCount();
    public static Map<Rarity, Integer> lootRarityDistribution();
    public static void reloadLoot();
    public static void giveRandomDrops(ServerPlayer player, int sets);
    public static void applyExtensions(LiteralArgumentBuilder<CommandSourceStack> root, CommandBuildContext buildContext);

    // —— VPB 新增：跨模组合并掉落表 ——
    /** 注册一个外部掉落表合并源（对方模组在自己的 init 阶段调用）。 */
    public static void registerLootContribution(String ownerModId, LootContribution contribution);
    @FunctionalInterface
    public interface LootContribution {
        /** 返回对方模组希望并入本模组掉落池的 LootSet 列表（不持有引用，拷贝返回）。 */
        List<?> contributeLootSets();
    }

    // —— VPB 新增：共用进度与大奖计数 ——
    /** 探测对方模组是否已加载（modid 字符串，无硬依赖）。 */
    public static boolean isSiblingLoaded();
    /** 双方共用的「大奖」统计读写（存入各自独立 progress 键，读取时 union）。 */
    public static int sharedJackpotCount();       // = 本模组 + (isSiblingLoaded() ? 对方 count : 0)
    public static void incrementSharedJackpot();
    public static void resetSharedJackpot();
}
```

### 5.3 「合并掉落表」实现（不产生硬依赖）

1. **双方各自维护自己的 LOOT_TABLE**，互不 import 对方类。
2. 探测到对方加载时，调用对方暴露的 `LuckyBlockApi.contributeLootSets()` 桥，**把对方掉落集并入本模组 Snapshot**。但**关键风险：调用对方 API 就产生了硬依赖**。规避方案见 5.4。
3. **共用进度与大奖计数**：各自把计数存进独立的持久化字段（如 `luckyblocktacz` 的 `luckyblocktacz:jackpot` / `luckyblockvpb` 的 `luckyblockvpb:jackpot`），读取时 **union（相加）**，不互相写对方字段，仅当双方都装时按需相加。这样无需共享存储，只共享「读取逻辑」。

### 5.4 **类加载死锁与循环依赖规避（关键，必须写进代码注释）**

> **核心原则：任何一方都不得在编译期依赖对方类；探测与合并全部走「反射 + 字符串」桥。**

**死锁场景**：LuckyBlockVPB 初始化时 `Class.forName("net.mcreator.luckyblocktacz.api.LuckyBlockApi")` 触发加载 TACZ 类，若 TACZ 的类初始化又回头 `Class.forName("net.mcreator.luckyblockvpb.api.LuckyBlockApi")` 触发加载 VPB 类，而 VPB 类的 `<clinit>` 还没完成 → **初始化死锁**（Java 类初始化锁）。

**规避方案（三条硬规则）**：
1. **单向延迟触发**：双方都在 `LuckyBlockMod` 的**模组构造完成之后、且只在对方已确证加载时**，才在**独立的、非静态初始化块**里做探测（例如 `@EventBusSubscriber` 的 `ServerStopping`/`onServerStarting` 事件处理器，或 `FMLCommonSetupEvent`/`CommonLifecycleEvents.READY`）。**绝不在 `<clinit>` 或 `DeferredRegister` 静态块里触发对方**。
2. **反射调用限定在方法内部局部变量**，且调用结束后**丢弃所有反射句柄**（不缓存 `Class`/`Method` 静态引用），确保不持有对方类引用导致 GC/模块边界问题。调用统一包一层 `try { } catch (Throwable ignored) {}`。
3. **合并方向单一写、多向读**：两方各自把「我的掉落集」暴露为一个**纯数据快照（List<String> id + count + rarity 的不可变 DTO）**；探测方只读这个 DTO，**不反向调用**。这样双方都只「单向依赖对方的读接口」，不存在 A→B 同时 B→A 的同步调用环。若双方都试图拉对方，则**以 modid 字典序小的那方为主导方**（`luckyblocktacz < luckyblockvpb`），主导方合并、非主导方只贡献不拉取，彻底消除环。

**可选的更强隔离（推荐）**：用 **反射 + 一个双方约定好的纯字符串协议**（例如对方在 `data/` 下放 `luckyblocktacz/loot/contribution.json`），探测方直接读 JSON 文件而非调类方法。这是**零类加载**方案，天然无死锁。PLAN 推荐**优先 JSON 协议、类反射作为后备**。→ 标记 **UNVERIFIED，需 C 阶段与 TACZ 版作者/负责人确认对方是否也实现 JSON 协议；若只有类反射桥，则严格按 1–3 条规避**。

---

## 6. 三平台各自的坑 (Platform Pitfalls)

### 6.1 Forge 1.20.1（legacyforge / ModDevGradle `2.0.121`，Java 17）
- 配置：`ForgeConfigSpec.Builder` 生成 `ForgeConfigSpec`，用 `ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, spec)`。
- 事件订阅：`@Mod.EventBusSubscriber(modid = LuckyblockvpbMod.MODID)`（普通类）或 `@Mod("luckyblockvpb")` + `@Mod.EventBusSubscriber` 内部类。
- 注册：`DeferredRegister.Items` + `RegistryObject<Item>`；物品走 `ForgeRegistries.ITEMS`（掉落时 `ForgeRegistries.ITEMS.getValue(ResourceLocation)`）。
- 数据组件：**无** `DataComponents`（1.20.1 用 NBT `setTag`/`CompoundTag`）。
- 平台检测：`net.minecraftforge.fml.ModList`。
- Mod 元数据：`META-INF/mods.toml`（Forge 1.20.1 仍是 mods.toml）。
- **坑**：legacyforge 插件版本 `2.0.121` 必须锁死（TACZ 版实证可用）；forge 版本用 `1.20.1-47.4.13`（TACZ 版实证，与游戏实例 `1.20.1-Forge_47.4.23` 兼容）。

### 6.2 NeoForge 1.21.1（ModDevGradle `2.0.144`，Java 21）
- 配置：`ModConfigSpec.Builder`（**非** ForgeConfigSpec）。
- 事件订阅：`@EventBusSubscriber(modid = ...)`（`net.neoforged.bus.api.SubscribeEvent`）。
- 注册：`DeferredRegister` 返回 `DeferredHolder<Item,Item>`（1.21.1 无 `RegistryObject`）；物品查 `BuiltInRegistries.ITEM.get(ResourceLocation)`。
- 数据组件：**必须用** `DataComponents.CUSTOM_DATA` + `CustomData.of(tag)` 写 NBT；改堆叠上限用 `DataComponents.MAX_STACK_SIZE`（见 TACZ neoforge 版 LuckyBlockLoot.java:930/967/972）。
- 平台检测：`net.neoforged.fml.ModList`。
- Mod 元数据：**`META-INF/neoforge.mods.toml`**（非 mods.toml）。`processResources` 用 `expand project.properties` 时小心 Groovy 模板引擎会把 `${...}` 当占位符。
- **坑**：release.yml 需 `publishing` 块（NeoForge 版曾因缺而 JitPack 失败——见 §7.3）。

### 6.3 Fabric（loom，Java 17/21/25）
- **无全局事件总线**：用 `ServerLifecycleEvents`、`ServerTickEvents` 等 `net.fabricmc.fabric.api.event` 的静态字段 `Event<T>`。
- `fabric.mod.json`（非 mods.toml）：`entrypoints` 含 `main`（`ClientModInitializer`/`ModInitializer`）。
- 平台检测：`net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(...)`。
- **fabric-api 精确坐标**：
  - **1.20.1**：`net.fabricmc.fabric-api:fabric-api:0.92.9+1.20.1`（lead 实测 maven.fabricmc.net `maven-metadata.xml`，2026-12-26）
  - **1.21.11**：`net.fabricmc.fabric-api:fabric-api:0.141.7+1.21.11`（lead 实测 maven.fabricmc.net，2026-12-26；**0.141.6 是错值**）
- **fabric-loom**：1.20.1 线用 ~1.11.x；1.21.11 用 1.11+（见 [FabricMC/fabric-loom releases](https://github.com/FabricMC/fabric-loom/releases)）。确切版本 B 阶段按 Maven 元数据锁定。
- **fabric-loader**：1.20.1 / 1.21.1 均可用稳定 `net.fabricmc:fabric-loader:0.20.1`（[meta.fabricmc.net](https://meta.fabricmc.net/v2/versions/loader) 实证首条）。
- **坑**：fabric 无 DeferredRegister；直接 `Registry.register(Registries.ITEM, ...)`。VPB fabric 需要依赖 fabric-api（fabric-api 模块化管理，按需 `fabric-api` 全量即可）。

---

## 7. 发布配置 (Release)

### 7.1 仓库与分支
- 独立 GitHub 仓库：`SYSTEM-RAM-OP/LuckyBlockVPB`（建议），三个分支 `forge`（1.20.1）、`fabric`、`neoforge`。
- 每个分支有各自的 `build.gradle`、`gradle.properties`、`.github/workflows/release.yml`。

### 7.2 release.yml（参考 TACZ forge + neoforge 版，109–111 行范式）
- `on: push: tags: ['v*','[0-9]*']` + `workflow_dispatch`。
- `actions/setup-java@v4` temurin，JDK 按平台（forge 1.20.1 → 17；neoforge/fabric 1.21.1 → 21；26.x → 25）。
- `./gradlew build --no-daemon --console=plain`，列出 `build/libs/*.jar`。
- tag 前缀策略：forge 分支打 `v*`；neoforge 打 `neoforge-*`；fabric 打 `fabric-*`，分别从 tag 剥出版本。
- `softprops/action-gh-release@v2`（body_path `.github/release_body.md`）。
- **JitPack**：轮询 `https://jitpack.io/com/github/${repo}/${version}/build.log` 最多 60 次×10s（或 neoforge 版 90×10s），grep `BUILD SUCCESSFUL`/`FAILED`。**NeoForge 版曾因缺 `publishing` 块失败**——每个 build.gradle 必须含 `publishing` 块（§参考 TACZ neoforge build.gradle 的 `publishing { publications { mavenJava(MavenPublication){ from components.java; artifactId = mod_id } } }`，forge 版另加 GitHubPackages repository 见 §参考 TACZ forge build.gradle 181–200）。
- `Kir-Antipov/mc-publish@v3.3.2`：
  - `loaders: forge|neoforge|fabric`、`game-versions: 1.20.1|1.21.1`、`java: 17|21|25`
  - **依赖语法**（官方 README 确认 `id@version(type){platform:alias}`）：VPB `og4KPYmA@2.2.0(required){modrinth:pointblank}`，CurseForge 依赖 `961053(required)`（CurseForge 的 `id` 语法即 `curseforge-id(required)`）。**fabric 1.20.1 另加 Geckolib `8BmcQJ2H(required)`**。
  - `modrinth-id: <VPB 项目新 id>`、`curseforge-id: <VPB 项目新 id>`（用户决定 c：独立项目页，id 需发布时获取）。
- **注意**：mc-publish 依赖项里 forge/neoforge/fabric 的加载器别名不同，分支各自写对。

### 7.3 发布注意
- **NeoForge 版缺 `publishing` 块的坑**：build.gradle 必须 `apply plugin: 'maven-publish'` + `publishing` 块，否则 JitPack 构建失败。
- **JitPack 坐标**：`com.github.SYSTEM-RAM-OP:LuckyBlockVPB:<tag>`；`publishToMavenLocal` 语义对应 JitPack 的 `publish` 任务（mdk 默认）。

---

## 8. 验证门禁 (Verification Gate)

B/C/D 阶段用以下**精确字符串**判定成功（`./gradlew validateLootIds` 输出）：

```
validateLootIds: OK (guns=61, ammo=20, attachments=50, misc=4, blocks=2)
```

> 注：attachments=50 是因为原始提取脚本把方块 `printer` 误归进 attachments，已由 lead 实证纠正（见 §3.1）。TACZ 版的 `consumables=` 措辞在 VPB 版统一用 `ammo=`。

D 阶段附加验收：
- `./gradlew build` 退出码 0，jar 存在于 `build/libs/`。
- 游戏加载无 `NoClassDefFoundError`/`LinkageError`（跨模组探测）。
- 掉落 `pointblank:ak47` 的 ItemStack 直接进玩家背包即可开火（无 NBT 修复逻辑）。

---

## 9. 风险清单 (Risk Register)

| # | 风险 | 等级 | 缓解 |
|---|------|------|------|
| 1 | **Forge 1.21.1 不可 scaffold**（不在钉选线） | 高 | 用 NeoForge 1.21.1 替代「先做」；Forge 1.21.1 后续手改插件（UNVERIFIED） |
| 2 | **跨模组类加载死锁/循环依赖** | 高 | §5.4 三条硬规则：延迟触发、反射不缓存、单向合并（字典序主导方）；优先 JSON 协议 |
| 3 | **VPB `printer` 歧义**（attachment 与 block 同名） | 中 | C 阶段用 VPB jar 实证 `pointblank:printer` 是方块还是附件，reference 里二选一 |
| 4 | **fabric 1.20.1 VPB=1.11.1 需 Geckolib** | 中 | 违反「零依赖」约束；默认后置/可选，显式声明 Geckolib |
| 5 | fabric-api 1.21.11 精确坐标 `0.141.6+1.21.11` UNVERIFIED | 中 | B/D 阶段到 Modrinth/maven.fabricmc.net 复核 |
| 6 | NeoForge 版缺 `publishing` 块 → JitPack 失败 | 中 | 每个 build.gradle 强制含 publishing 块（§7.3） |
| 7 | VPB 依赖清单为空是 2.2.0 特有；未来升级可能引入 Geckolib | 低 | 版本锁 2.2.0，升级前重新核实依赖 |
| 8 | 环境（Java 版本 / 网络 / 镜像） | 低 | 现代线 foojay 自动；构建走项目 gradlew + mc_gradle；网络问题用 mc_network 诊断 |

---

## 10. 文件归属表 (File Ownership)

所有路径相对于各平台项目根（forge 主根 = `D:\MCreatorWorkspaces\luckyblockvpb`；neoforge/fabric 为对应子目录）。

| 文件 | 归属 | 说明 |
|------|------|------|
| `build.gradle` | **B** | 生成 + 覆盖为 ModDevGradle/legacyforge/loom 构建；含 validateLootIds、publishing |
| `gradle.properties` | **B** | 平台版本、mod_id/name/version、依赖区间 |
| `settings.gradle`（若模板有） | **B** | |
| `tools/reference-ids.json` | **B** | 从 Temp 复制 |
| `tools/generate_vpb_reference_ids.py` | **B** | 从 Temp 复制 |
| `src/main/resources/mods.toml` / `neoforge.mods.toml` / `fabric.mod.json` | **B** | 元数据骨架 |
| `src/main/resources/plugin.yml`（无，本模组非 bukkit） | — | |
| `src/main/java/net/mcreator/luckyblockvpb/LuckyBlockLoot.java` | **C** | 核心掉落逻辑 + LOOT_TABLE + validateLootIds 目标 |
| `src/main/java/.../api/LuckyBlockApi.java` | **C** | 公开 API + 跨模组桥（§5.2） |
| `src/main/java/.../loot/Rarity.java` | **C** | enum |
| `src/main/java/.../jackpot/JackpotTracker.java` | **C** | 大奖计数 + 共用 |
| `src/main/java/.../config/LuckyBlockConfig.java` | **C** | 配置（ForgeConfigSpec/ModConfigSpec） |
| `src/main/java/.../advancement/LuckyAdvancements.java` | **C** | 进度 |
| `src/main/java/.../command/LuckyBlockCommand.java` | **C** | 命令 + applyExtensions |
| `src/main/java/.../LuckyblockvpbMod.java` | **C** | @Mod 主类 + 探测注册 |
| `src/main/java/.../init/*.java` | **C** | DeferredRegister 物品/方块/标签 |
| `src/main/java/.../block/*.java` + `block/entity/*.java` + `client/*.java` | **C** | 幸运方块本体、实体、渲染 |
| `src/main/java/.../procedures/*.java` | **C** | 破坏/掉落流程 |
| `src/main/java/.../LuckyBlockConfigEvents.java` | **C** | 配置事件 |
| `.github/workflows/release.yml` | **C** | 三分支发布 |
| `README.md` | **C** | 中英双语，§11 |
| `.github/release_body.md` | **C** | |
| **全项目 review** | **D** | mc_gradle build + validateLootIds + 运行时探测验证 |
| `PLAN.md` | **A（本阶段）** | 已完成 |

---

## 11. 文档要求 (README)

中英双语，必须包含：
- 模组名 **Lucky Block VPB**。
- **明确声明：「LuckyBlockTACZ 与 LuckyBlockVPB 兼容版，二者选其一即可」**；若同时安装，会自动合并掉落表并共用进度/大奖计数（选择 b）。
- 各自依赖：
  - VPB 版：仅需 Vic's Point Blank 2.2.0（无 Geckolib）；fabric 1.20.1 例外需 Geckolib。
  - TACZ 版：需 Timeless and Classics Zero。
- 支持的 (平台, MC 版本, VPB 版本) 矩阵、Java 要求、安装/使用说明、配置项、命令。

---

## 12. D 阶段构建验证步骤 (Build Verification for D)

在 Forge 1.20.1 主项目：
1. `./gradlew validateLootIds`（经 mc_gradle，task=validateLootIds，timeoutMs=600000 默认）→ 核对 §8 门禁字符串。
2. `./gradlew build` → 退出码 0，jar 在 `build/libs/`。
3. `./gradlew runServer` 或 `runClient` 冒烟（可选）。
4. 若网络问题 → `mc_network diagnose` + `mc_gradle mirrors=true`。

---

## 附录 A：参考来源

- [Forge 1.21.1 downloads（52.1.22 Latest/Recommended）](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.21.1.html)
- [fabric-loader meta（0.20.1 stable）](https://meta.fabricmc.net/v2/versions/loader)
- [FabricMC/fabric-loom releases](https://github.com/FabricMC/fabric-loom/releases)
- [Fabric API 0.92.11+1.20.1 (Modrinth)](https://modrinth.com/mod/fabric-api/version/0.92.11+1.20.1) 及 [maven.fabricmc.net 索引](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api-deprecated/0.92.11%2B1.20.1/)
- [mc-publish 依赖语法 README](https://github.com/Kira-NT/mc-publish)
- 参考骨架源码：`luckyblocktacz\build.gradle`(204 行)、`luckyblocktacz\src\main\java\net\mcreator\luckyblocktacz\LuckyBlockLoot.java`(960 行)、`...\api\LuckyBlockApi.java`(90 行)、`luckyblocktacz-neoforge\...\LuckyBlockLoot.java`(998 行)、两份 `release.yml`(111/109 行)
- VPB 实证：`vpb-reference-ids.json`（guns=61/ammo=20/attachments=50/misc=4/blocks=2，printer 已剔除到 blocks）、`vpb-forge\com\vicmatskiv\pointblank\{item,registry}` 解出类清单

## 附录 B：UNVERIFIED 清单（交给 B/C/D 或 host 复核）
- Forge 1.21.1 手改插件路径（§2.2 方案 2）可行性。
- VPB `pointblank:printer` 是方块还是附件。
- fabric-api `0.141.6+1.21.11` 精确坐标。
- 跨模组「JSON 协议」对方是否实现（§5.4）。
- mc-publish 依赖项里 VPB 的新项目 id（发布时获取）。
