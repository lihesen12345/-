# card21

一个用 Java 写的命令行 **21 点（Blackjack）** 小游戏。纯控制台交互，无第三方依赖，整个项目 11 个源文件、约 340 行代码。

适合作为 Java 面向对象练习：把「牌 → 手牌 → 玩家 → 牌堆 → 游戏流程」拆成独立类，用接口隔离**输出**和**出牌策略**，主流程只负责串联。

---

## 环境要求

| 项目 | 要求 |
|---|---|
| JDK | **14 及以上**（`Card#getValue` 用了 switch 表达式），项目在 **JDK 21** 下开发与测试 |
| 构建工具 | 无，纯 `javac` |
| IDE | IntelliJ IDEA（附 `.iml` 与 `.idea` 配置） |

---

## 快速开始

### 方式一：IntelliJ IDEA

1. `File → Open`，选择本项目根目录（含 `card21.iml` 的那一层）
2. 确认 SDK 为 JDK 14+，运行 `Game` 类的 `main` 方法
3. 若控制台中文乱码，在 `Run → Edit Configurations` 的 VM options 里加 `-Dstdout.encoding=UTF-8`、`-Dstdin.encoding=UTF-8`

### 方式二：命令行

```bash
cd ./-          # 目录名是 -，命令行里必须加 ./ 前缀
javac -encoding UTF-8 -d out src/*.java
java -Dstdout.encoding=UTF-8 -cp out Game
```

`-encoding UTF-8` 不能省：源码里有中文字符串，Windows 默认 GBK 编译会把这些字面量写坏。

---

## 游戏规则

- 一副 52 张牌（4 种花色 × 13 个点数），**每局开始时重建牌堆并重新洗牌**
- 玩家和庄家各发 2 张牌，庄家只亮第一张作「明牌」，另一张到结算时才翻开
- 点数计算：`A` = 11，`J / Q / K` = 10，其余按牌面数字
- **A 的软硬切换**：先按 11 累加，若总点数超过 21，每张 A 依次降 10（即变成 1），直到不爆或 A 用完
- 玩家可反复要牌，直到主动停牌或**爆牌**（点数 > 21）
- 玩家爆牌后，庄家不再补牌，直接结算
- 庄家点数 **小于 17 必须继续要牌**，达到 17 及以上停牌
- 结算优先级：玩家爆牌 → 输；庄家爆牌 → 赢；否则比点数，大者赢，相同为平局
- 战绩（赢 / 输 / 平）在本次运行内累计

### 操作说明

| 输入 | 含义 |
|---|---|
| `h` | 要牌（hit） |
| `s` | 停牌（stand） |
| `y` | 再来一局 |
| `n` | 结束游戏 |

输入不区分大小写，其他字符会提示重新输入。

---

## 运行示例

### 连玩两局

```
===== 21 点游戏 =====
规则：点数尽量接近 21 但不爆；庄家 17 点停牌。 

--- 新的一局 ---
你的牌：D10 HK（20点）
庄家明牌：H10
[h 要牌 / s 停牌] > 
庄家牌：H10 CJ(20点)
==> 平局

战绩：赢 0  输 0  平 1
再来一局？(y/n)

--- 新的一局 ---
你的牌：HA D3（14点）
庄家明牌：H3
[h 要牌 / s 停牌] > 
庄家牌：H3 C5 S7 HK(25点)
==> 庄家爆牌，这局你赢了

战绩：赢 1  输 0  平 1
再来一局？(y/n)
游戏结束，谢谢游玩！
```

第一局 20 : 20 平手；第二局庄家从 8 点要到 25 点爆牌，玩家 14 点赢下。

### 要牌到爆

```
--- 新的一局 ---
你的牌：S3 C5（8点）
庄家明牌：D4
[h 要牌 / s 停牌] > 
你抽到D10，当前S3 C5 D10
[h 要牌 / s 停牌] > 
你抽到S4，当前S3 C5 D10 S4
爆牌了！
==> 你爆牌了，这局你输了
```

---

## 项目结构

```
-/
├── src/                     源码
│   ├── Game.java            游戏主流程、回合控制、战绩统计
│   ├── Card.java            单张牌（花色 + 点数）
│   ├── Hand.java            手牌集合，负责点数计算与爆牌判断
│   ├── Player.java          玩家抽象基类（持有手牌与出牌策略）
│   ├── HumanPlayer.java     人类玩家，命令行交互
│   ├── Dealer.java          庄家，固定 17 点停牌规则
│   ├── PlayerStrategy.java  出牌策略接口
│   ├── Card_source.java     牌堆接口（洗牌 / 发牌 / 剩余）
│   ├── DECK.java            52 张牌的具体牌堆实现
│   ├── GameOutput.java      输出接口
│   └── ConsoleOutput.java   控制台输出实现
├── out/                     编译产物（已 gitignore）
├── .idea/                   IDEA 工程配置
└── card21.iml               IDEA 模块定义
```

### 各类职责

| 类 / 接口 | 职责 | 关键方法 |
|---|---|---|
| `Game` | 串起整局流程，持有比分 | `start()` `round()` `playerTurn()` `dealerTurn()` `result()` |
| `DECK` | 生成 52 张牌、洗牌、发牌 | `shuffle()` `deal()` `remaining()` |
| `Card` | 单张牌，提供牌面点数 | `getValue()` `toString()` |
| `Hand` | 一手牌，累加点数并处理 A 的软硬 | `getPoints()` `isBust()` `getCard()` `format()` |
| `Player` | 抽象玩家，组合 `Hand` + `PlayerStrategy` | `addCard()` `firstCard()` `wantHit()` |
| `HumanPlayer` | 读 `h`/`s` 决定是否要牌 | `wantHit()` |
| `Dealer` | 点数 < 17 继续要牌 | 构造器 lambda + `wantHit(int)` |
| `PlayerStrategy` | 策略接口，把「是否要牌」从玩家中解耦 | `wantHit(int)` |
| `Card_source` | 牌堆抽象，便于替换成别的发牌源 | `shuffle()` `deal()` `remaining()` |
| `GameOutput` | 输出抽象，便于换成 GUI 或测试替身 | `line()` `result()` |

### 对象协作

```
Game
 ├── Card_source (DECK)      每局 new 一个，shuffle 后 deal
 ├── Player (HumanPlayer) ── Hand ── Card...
 │        └── PlayerStrategy (HumanStrategy)  读命令行，Scanner 由 Game 传入
 ├── Player (Dealer) ─────── Hand ── Card...
 │        └── PlayerStrategy (lambda: p < 17)
 └── GameOutput (ConsoleOutput)
```

一局的调用顺序：

```
start() → round()
  ├─ new DECK + shuffle
  ├─ 各发 2 张
  ├─ 打印「你的牌」与「庄家明牌」（只亮第一张）
  ├─ playerTurn()   循环到停牌、21 点或爆牌
  ├─ dealerTurn()   玩家没爆才执行
  └─ result()       结算并累加战绩
```

全局只有一个 `Scanner(System.in)`：`Game` 创建，`round()` 时传给 `HumanPlayer`，再传给 `HumanStrategy`。多个 `Scanner` 抢同一个 `System.in` 会导致重定向输入时读到 EOF。

---

## 用到的 Java 特性

- **接口与实现分离**：`Card_source` / `GameOutput` 都是接口，`Game` 只依赖抽象
- **模板方法 + 策略模式的雏形**：`Player` 固定「怎么用手牌」的逻辑，把「是否要牌」交给 `PlayerStrategy`
- **lambda 表达式**：`Dealer` 直接用 `points -> points < 17` 传入策略，省掉一个实现类
- **switch 表达式**（Java 14+）：`Card#getValue` 里 `return switch (suitName) {...}` 直接返回值
- **集合**：`ArrayList` 存牌，`Collections.shuffle` 洗牌，`StringBuilder` 拼牌面
- **异常**：牌堆为空时 `deal()` 抛 `IllegalStateException`
- **软硬牌处理**：`Hand#getPoints` 先把 A 当 11 累加，超过 21 时逐个减 10 降为 1

---

## 已修复的问题

以下问题在早期版本中实测复现（JDK 21），现已修复，记录在此备查：

| # | 问题 | 原现象 | 修复方式 |
|---|---|---|---|
| 1 | A 的点数不会降为 1 | `A + 10 + 5` 算成 26 点并判爆牌 | `Card` 构造器里初始化 `isAce = "A".equals(suitName)` |
| 2 | 管道 / 重定向输入时第二局崩溃 | `NoSuchElementException: No line found`，抛在 `Game.start()` | `Game` 的 `Scanner` 传入 `HumanPlayer` → `HumanStrategy`，全局共用一个 |
| 3 | 庄家明牌露底 | 「庄家明牌」显示两张牌 | 新增 `Hand#getCard` 与 `Player#firstCard`，只打印第一张 |
| 4 | 牌面只有点数 | 显示 `7 4` 而非 `H7 S4` | `Hand#format()` 改拼 `Card` 对象，走 `toString()` |
| 5 | `Dealer#wantHit` 语义相反 | 返回 `points >= 17`，与「是否要牌」相反 | 改为 `points < 17`，与构造器 lambda 一致 |
| 6 | 提示文案缺右括号 | 输出 `你的牌：7 4 (11点` | 补全并统一为全角括号 |
| 7 | 同一局重复打印「你的牌」 | 开局打印两次 | 删除 `playerTurn()` 里那行 |

修复后实测：`A + 10 + 5 = 16`、`A + A + 9 = 21`、连玩多局无异常、庄家明牌只一张。

---

## 遗留事项

不影响运行，属于可读性与健壮性范畴：

- `HumanPlayer#wantHit(int)` 与内部类 `HumanStrategy` 是两份相同逻辑，实际只走策略那条路径，可合并为一个静态辅助方法
- `Card` 的字段命名与含义相反：`cardName` 存花色、`suitName` 存点数
- `Card#isValid()` 语义模糊（实际判断是不是 A）且无人调用
- `DECK#deal()` 在牌堆为空时抛 `IllegalStateException`，`Game` 未捕获；一局用不到 52 张，属理论风险
- 交互提示用的是 `System.out.println`，回车后提示独占一行；改 `print` 可让输入紧跟 `> `
- 「你抽到 X，当前 Y」未显示当前点数，可补 `（N点）`

---

## 可扩展方向

- 支持 **分牌（split）** 与 **加倍（double down）**
- 庄家第一张牌暗置，结算时再翻开（当前是亮第一张、藏第二张）
- 增加筹码与下注，替换当前的纯胜负统计
- 为 `GameOutput` 增加 Swing / JavaFX 实现，验证接口抽象的收益
- 给 `Hand#getPoints` 补单元测试，重点覆盖 A 的软硬切换与多张 A 的场景
- 在 `playerTurn()` / `dealerTurn()` 抽牌前加空堆判断，把 `IllegalStateException` 变成友好提示
