# Epic ParCool: Momentum 4.0.0 更新日志（3.8.0 → 2026-09-01）

### 自定义 FastRun 动画系统

- **FastRun 动画系统独立化**：FastRun 不再只是 WOM Natural Sprinter 的附属功能，EPM 现在可以独立接管 EpicParCool 的 FastRun 动画表现和相关跨步视觉效果。
- **无 WOM 武器 FastRun**：即使没有安装 Weapons of Miracles，也可以根据当前 Epic Fight 武器的 RUN 动画自动生成对应的 FastRun 动画。
- **数据包动画规则**：支持按 Epic Fight 武器类型、具体物品和 weapon style 匹配 FastRun 动画，并支持按优先级尝试多个候选动画。
- **内置武器模板**：加入 Epic Fight、WOM、EpicFight Extra 和 EpicFight Nightfall 的常用武器类型与 style 配置，覆盖太刀、镰刀、大太刀、长柄武器等多种动作。

### Forge 兼容性

- **修复 Forge 事件优先级兼容性**：将客户端调试事件处理器从不兼容的 `EventPriority.MONITOR` 调整为 Forge 1.20.1 支持的 `EventPriority.LOWEST`，避免在 Forge 47.4.10 等环境中因缺少 `MONITOR` 枚举导致模组加载崩溃。该调整不改变 ParCool、Epic Fight 或其他核心功能，仅改变相关调试日志和调试 HUD 快捷键的执行时机。

### Natural Sprinter Step / ParCool Dodge 共键仲裁

- **新增三种 R 键冲突模式**：当 Natural Sprinter Step 和 ParCool Dodge 绑定到同一个按键时，可以选择短按 Dodge / 长按松开 Step、短按 Step / 长按 Dodge、单击 Step / 双击 Dodge 三种模式。默认模式为短按 Dodge、长按松开 Step。
- **非 FastRun 状态下也能真正触发 Step**：已学习 Natural Sprinter 且满足 Step 条件时，共键 Step 会先通过 ParCool 原生 FastRun 链路进入 FAST_RUN motion，再消费 Step 并播放 Step 动画，避免只播放动画或被 FastRun 首帧覆盖。
- **修复 Dodge 与 Step 同时触发的动画覆盖**：Dodge 和 Step 同键同时触发时，系统会先做仲裁；需要延后的 Step 会等待 Dodge / Roll 动画结束后再进入 FastRun Step 流程。
- **兼容 ParCool Dodge 关闭状态**：如果 ParCool 设置里关闭了 Dodge，Step / Dodge 共键模式不会再吞掉短按输入，按键会退化为 Natural Sprinter Step，并保留非 FastRun 状态下原生进入 FastRun 后播放 Step 的能力。
- **双击 Dodge 模式对齐 ParCool 手感**：双击窗口默认 2 tick，参考 ParCool 方向键双击 Dodge 的判定窗口。该模式下单击 Step 会有一个 double tap 窗口大小的轻微延迟。
- **配置加入 ParCool Alt+P 界面**：冲突模式、长按阈值、双击窗口和首击最大时长已经加入 Epic ParCool: Momentum 的 ParCool 设置页。

### Demolition Leap 毁坏跳跃集成

- **Shift+Space 触发毁坏跳跃**：学习 Epic Fight Demolition Leap 后，按住 Shift+Space 可通过 Epic Fight 原生蓄力 / 释放链路启动毁坏跳跃，并压制 ParCool CatLeap 和 ChargeJump 的同输入冲突。
- **空中二段跳**：毁坏跳跃发射到空中后，可以再接一次 Epic Fight Phantom Ascent，实现 Demolition Leap + Phantom Ascent 的组合。
- **ChargeJump 蓄力动画替换**：学习 Demolition Leap 前，ParCool ChargeJump 蓄力会使用 Epic Fight Demolition Leap 的蓄力动画。
- **学习 Demolition Leap 后单独 Shift 不再触发 ChargeJump**：Shift+Space 仍然触发 Demolition Leap，单独按 Shift 不再出现 ChargeJump 蓄力残留。
- **新增三个独立配置项**：`demolitionLeapShiftSpaceReplacement`、`demolitionLeapAirDoubleJump`、`demolitionLeapChargeJumpAnimation`。

### CatLeap 猫跳修复

- **修复猫跳入水后动画不结束**：学习 Natural Sprinter 后，使用 WOM sprintJump 替换 ParCool CatLeap 动画时，进入水中会正确清理动画状态。

### Vault 连续翻越修复

- **修复近距离连续 Vault 漏触发**：从 FastRun 进入 Vault 后，兼容层会在 ParCool Vault action 执行到 6 tick 时提前释放当前 Vault，避免动作残留窗口挡住第二个障碍。
- **不再由兼容层扫描第二个障碍**：连续 Vault 修复不再每 tick 调用 `getVaultableStep` / `getWallHeight` 判断前方方块，而是只结束当前 Vault；是否能再次 Vault 完全交给 ParCool 原生条件，避免误判导致蹬空气。
- **新增独立配置项**：`fastRunVaultChainFix` 默认开启，可在配置或 ParCool Alt+P 设置页中关闭；关闭后恢复 ParCool 原生 Vault action 时序。
- **调整 Vault 检测空间**：Vault 可翻越空间检测调整为 1.5，配合 ParCool 原生扫描改善连续障碍和三格空间下的触发稳定性。

### 高速移动动画播放曲线

- **扩展 Epic Fight 玩家移动动画的高速播放区间**：普通行走和原版疾跑速度范围继续使用 Epic Fight 原有 `MovementAnimation` 播放逻辑；超过原版疾跑速度后，动画播放倍率会继续随玩家实际水平移动速度提高，不再在普通疾跑时提前触顶。
- **原版疾跑 160% 速度时达到新上限**：默认以原版平地疾跑速度作为 100% 基准，在 160% 速度时达到 `1.856x` 最大播放倍率。默认曲线约为：100% = `1.16x`、120% = `1.392x`、140% = `1.624x`、160% = `1.856x`。
- **使用实际水平位移并平滑变化**：播放速度根据玩家每 tick 的 X/Z 实际位移计算，并使用平滑采样减少加速、减速和网络位置波动造成的动画跳速；跳跃产生的 Y 轴速度不会错误加快跑步动画。
- **普通跑步与 FastRun 共用曲线**：Epic Fight 武器 RUN、WOM `BIPED_SPRINT` / `BIPED_SPRINT_BAREHAND`，以及复用武器 RUN 的自动 FastRun，只要实际动画类型为 `MovementAnimation`，都会使用同一条高速动态曲线。
- **保持非移动动画兼容**：LinkAnimation、普通 `StaticAnimation`、攻击、Step、跳跃和滑铲动画不受该曲线直接影响；动画自身的 `PLAY_SPEED_MODIFIER` 仍会在基础播放倍率之后正常应用。
- **新增两个可调配置项**：`movementAnimationSpeedCapMultiplier` 默认 `1.6`，控制达到动画上限所需的相对疾跑速度；`movementAnimationMaxPlaySpeed` 默认 `1.856`，控制玩家 `MovementAnimation` 的最大播放倍率。两个选项均已加入 ParCool Alt+P 设置页。

### FastRun 耐力耗尽处理

- **Epic Fight 耐力来源的长按模式**：FastRun 因耐力耗尽退出后，只要玩家仍持续按住 FastRun 输入，就不会因为恢复 1 点耐力而立即反复进入 FastRun；耐力恢复到最大值的 50% 后才允许自动恢复。
- **切换模式的重新触发边沿**：切换模式在耐力耗尽退出后保持普通奔跑，必须松开并重新按下 FastRun 键才会再次启动，不会把持续按住误判为新的手动触发。
- **自动模式**：在持续普通奔跑且 FastRun 输入条件仍满足时，耐力恢复到 50% 后允许自动重新进入 FastRun；手动重新触发仍然可用。
- **跨模组状态隔离**：清理 Epic Fight、ParCool、WOM Spider Techniques 和 EPM 之间残留的 FastRun 速度与状态，避免耐力耗尽后重复触发或状态互相覆盖。

### 技术与性能

- 新增 `NaturalSprinterDodgeStepArbiter` 管理 Step / Dodge 共键状态机。
- `FastRunMixin` 支持 pending Step request 通过 ParCool 原生 ActionProcessor 启动 / 维持 FastRun。
- Step 启动 FastRun 的顺序调整为 request -> FAST_RUN motion -> consumeStep -> queue animation，避免 Step 被 FastRun base motion 覆盖。
- `VaultChainMixin` 只负责在 FastRun Vault 的 6 tick 释放当前 ParCool Vault action，不再做每 tick 方块扫描。
- 合并 Step FastRun 启动状态和 Dodge 延期状态，减少每 tick 的 `WeakHashMap` 查询次数。
- Step / Dodge 共键判断增加轻量缓存；没有按键输入且没有 pending 状态时不再查询 Natural Sprinter 能力和动画。
- 移除 Step / Dodge 调试阶段留下的空 log 调用，避免无意义字符串构造。
- 新增 `AnimationQuery` 统一封装 Epic Fight 当前动画读取，减少重复 try/catch 代码。
- 新增 Demolition Leap 相关处理器和 mixin：`DemolitionLeapCatJumpHandler`、`DemolitionLeapAirJumpHandler`、`ChargeJumpMixin`、`DemolitionLeapSkillMixin`、`JumpChargingAnimatorMixin`、`PhantomAscentSkillMixin`。

### 斯安威斯坦


- 新增斯安威斯坦技能，使用独立的跑酷技能槽和额外热键触发，默认持续时间为 10 秒。
- 新增范围实体局部 Tick 时钟：使用者保持正常速度，范围内其他实体按配置倍率降低实体 Tick 频率，默认约为 5 TPS。
- 同步客户端局部 partialTick，平滑处理实体位置、旋转以及 Epic Fight 动画的减速显示。
- 新增 Epic Fight 风格白色残影，支持残影数量、持续时间、生成间隔、最小移动距离、透明度和颜色渐变配置。
- 新增仅本地玩家可见的绿色滤镜、边缘模糊、启动边缘畸变、色差分离和白色闪光效果，并加入 Alt+P 配置项及中英文悬停说明。
- 新增斯安威斯坦启动音效 sandevistan_start，在本地玩家成功开启技能时播放。
- 移除发动攻击时自动结束斯安威斯坦的限制；玩家现在可以在技能持续期间正常进行普攻、连续攻击和攻击型技能。
- 新增可选的斯安威斯坦性能诊断日志，用于区分残影渲染、后处理 Shader 和绿色滤镜造成的卡顿。

### 斯安威斯坦型号与机制扩展


- 将原有斯安威斯坦重制为**迪纳拉斯安威斯坦4型**，并新增**千替“实境扭曲”斯安威斯坦5型**、**军用科技“游隼”斯安威斯坦**、**军用科技“远地点”斯安威斯坦**和**泽塔科技斯安威斯坦**；五种型号均拥有独立技能书、图标入口、持续时间、冷却、时间倍率和战斗属性。
- 新增型号配置档案系统，将时间减速、影响范围、伤害倍率、伤害减免、冷却、击杀奖励和充能规则从通用客户端设置中分离，后续可继续扩展新的斯安威斯坦型号。
- 新增**反应调幅**机制：激活时读取 Epic Fight 最大耐力，每点最大耐力增加 0.1 秒可用持续时间，不消耗耐力，并在技能书界面显示当前最大耐力及实际增加的持续时间。
- 更新军用科技型号的**部分充能激活**：游隼和远地点可以使用当前已有的部分充能启动，最低需要 0.5 秒可用充能；激活期间暂停恢复，结束后立即从剩余充能继续恢复，恢复途中可以再次启动，主动结束不会获得额外冷却返还。
- 新增按 `V` 再次触发以提前结束斯安威斯坦；支持返还的型号会按照剩余持续时间比例的 60% 折算冷却返还，军用科技游隼和远地点不使用该返还机制。
- 新增型号专属战斗效果：千替5型提供普通伤害减免以及火焰、凋零伤害的强化减免；泽塔科技根据地面/空中状态动态切换时间倍率，空中攻击获得额外伤害并减少原版摔落伤害。
- 新增击杀奖励：游隼击杀后恢复持续时间和最大生命值百分比；远地点与泽塔科技击杀后恢复持续时间和最大耐力百分比。持续时间恢复不会超过该次激活由基础时间与反应调幅共同确定的上限。

### 原地动作残影


- 新增原地动作残影：斯安威斯坦激活期间，即使玩家没有产生水平位移，只要正在播放 Epic Fight 攻击或动作状态，也会捕获当前模型姿势并生成残影；普通站立待机不会生成残影。
- 原地动作残影的数值配置已加入 ParCool Alt+P 设置界面，并补充完整的中英文名称与悬停说明；十六进制颜色继续通过 Forge 配置文件修改。

### 斯安威斯坦 HUD、环境时缓与兼容修复


- 新增独立的斯安威斯坦能量 HUD，并移除原有动作栏持续时间、冷却时间以及启动/结束提示。状态条使用绿色与红色格子显示可用时间和已消耗时间；激活时格子从右向左由绿色变为红色，普通型号冷却时从左向右恢复为绿色，游隼与远地点的部分充能也会按照实际恢复的可用秒数更新格子。
- 将斯安威斯坦状态条注册为 Epic Fight HUD 设置中的独立可调整组件，不再跟随 Epic Fight 原有技能或武器技能 HUD。状态条默认水平居中，支持 Epic Fight 原生的水平/垂直锚点与 X/Y 拖动设置，并会根据窗口和 GUI 尺寸自动缩放。
- 新增状态条战斗可见性规则：造成或受到伤害、锁定有效敌人时进入战斗显示状态，最后一次战斗活动结束 5 秒后退出；能量未满时即使脱战也会持续显示，能量充满且脱战后等待 1 秒再开始渐隐，并在随后 1 秒内完全隐藏。
- 修复手动按 `V` 提前结束斯安威斯坦后，客户端状态条仍按照旧的激活结束时间继续减少、且恢复状态需要再次启动技能后才会刷新的问题。服务端结束同步现在会立即清除本地激活状态并切换到正确的剩余能量或冷却恢复显示。

### 近期系统与兼容更新


- 新增 EPM 独立创造模式物品栏，集中展示本模组注册的斯安威斯坦技能书、图标物品及后续新增内容，避免散落在 Epic Fight 原有标签页中。
- 重制 EpicParCool 趴下动画系统，加入 `crawl_enter`、`crawl_idle`、`crawl_move_l`、`crawl_move_r` 和 `crawl_exit` 五段自定义动画。每次进入趴下时首次随机选择左右领爬，后续进入时左右轮换；单次趴下期间只循环选中的一侧，停止移动进入 Idle，退出时播放 Exit。
- 新增 AsyncParticles GPU 粒子路径兼容。支持的 GPU 顶点布局会在写入粒子缓冲时应用斯安威斯坦局部插值，从而同时保留 AsyncParticles 的 GPU 加速与粒子平滑；布局不匹配时会安全停用该路径，不导致游戏崩溃。

### FastRun 镜头速度特效与配置界面整理


- 新增本地 FastRun 镜头速度特效。FastRun 持续移动时会平滑增加额外真实 FOV，并叠加从屏幕中心向外扩张的径向拉伸和轻量边缘运动模糊；额外 FOV 在持续移动达到完整强度时使用配置基础值的 140%，退出 FastRun 或减速后按配置时间淡出，瞄准状态不会强制修改 FOV。
  - 新增程序化白色径向速度线，不依赖视频或序列帧纹理。速度线使用三层不同密度、长度和移动速度的射线组合，并提供透明度、密度、基准速度、线段长度、中心圆形留空范围和外圈淡出位置等配置。
- 新增随移动速度动态增强的 FastRun 视觉反馈。系统根据玩家当前移动速度属性和 ParCool FastRun 速度修正计算相对普通 FastRun 的有效速度；高速状态会增强边缘模糊、让模糊区域向屏幕中央扩张并提高速度线移动速度。起步跨步、击退和下落产生的瞬时位移不会错误触发最高强度，动态增强也不会额外增加 Shader 采样数。
- FastRun 模糊、拉伸和速度线复用现有斯安威斯坦全屏 PostChain。两种效果同时存在时仍只执行一次共享后处理，并使用双方需要的较高模糊采样数，避免重复进行全屏纹理处理。
- 修复带有速度 Buff 时刚进入 FastRun，速度线会先异常高速闪动、随后恢复正常的问题。速度线不再使用“绝对世界时间 × 当前动态速度”计算位置，改为在客户端按实际速度累计连续移动相位并使用 partialTick 插值，因此动态倍率淡入、运行中增加或移除速度效果时不会重新跳转历史相位；同时移除了原有世界时间周期归零造成的潜在跳变。
- 重构 Alt+P 配置界面，加入可复用的折叠详细设置。FastRun 镜头速度特效、斯安威斯坦残影、绿色滤镜、边缘模糊和启动畸变现在分别拥有独立展开按钮；总开关始终保留在一级菜单并可单独操作，启动色差分离和启动白色闪光及其强度也继续显示在一级菜单。折叠后会重新计算可见行和滚动范围，所有展开/收起提示及新增参数说明均提供中英文本地化。


