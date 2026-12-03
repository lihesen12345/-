# card21

一个用 Java 写的命令行 **21 点（Blackjack）** 小游戏。纯控制台交互，无第三方依赖，整个项目 11 个源文件、约 300 行代码。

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

### 方式二：命令行

```bash
cd card21
javac -d out src/*.java
java -cp out Game
```

Windows 下如果中文显示为乱码，先切码页或指定编码：

```bash
chcp 65001
java -Dstdout.encoding=UTF-8 -cp out Game
```

---

## 游戏规则

- 一副 52 张牌（4 种花色 × 13 个点数），**每局开始时重建牌堆并重新洗牌**
- 玩家和庄家各发 2 张牌
- 点数计算：`A` = 11，`J / Q / K` = 10，其余按牌面数字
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

```
===== 21 点游戏 =====
规则：点数尽量接近 21 但不爆；庄家 17 点停牌。

--- 新的一局 ---
你的牌:7 4 (11点）
庄家明牌：10 10
你的牌：7 4 (11点
[h 要牌 / s 停牌] >
庄家牌：10 10 (20点)
==> 你输了

战绩：赢 0  输 1  平 0
再来一局？(y/n)
游戏结束，谢谢游玩！
```

> 注意「庄家明牌」目前会显示两张牌，正常 21 点应只亮一张，见文末「已知问题」。

---

## 项目结构

```
card21/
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
| `Card` | 单张牌，提供牌面点数 | `getValue()` |
| `Hand` | 一手牌，累加点数并处理 A 的软硬 | `getPoints()` `isBust()` `format()` |
| `Player` | 抽象玩家，组合 `Hand` + `PlayerStrategy` | `addCard()` `wantHit()` |
| `HumanPlayer` | 读 `h`/`s` 决定是否要牌 | `wantHit()` |
| `Dealer` | 点数 < 17 继续要牌 | 由构造器传入 lambda |
| `PlayerStrategy` | 策略接口，把「是否要牌」从玩家中解耦 | `wantHit(int)` |
| `Card_source` | 牌堆抽象，便于替换成别的发牌源 | `shuffle()` `deal()` `remaining()` |
| `GameOutput` | 输出抽象，便于换成 GUI 或测试替身 | `line()` `result()` |

### 对象协作

```
Game
 ├── Card_source (DECK)      每局 new 一个，shuffle 后 deal
 ├── Player (HumanPlayer) ── Hand ── Card...
 │        └── PlayerStrategy (HumanStrategy)  读命令行
 ├── Player (Dealer) ─────── Hand ── Card...
 │        └── PlayerStrategy (lambda: p < 17)
 └── GameOutput (ConsoleOutput)
```

一局的调用顺序：

```
start() → round()
  ├─ new DECK + shuffle
  ├─ 各发 2 张
  ├─ playerTurn()   循环到停牌或爆牌
  ├─ dealerTurn()   玩家没爆才执行
  └─ result()       结算并累加战绩
```

---

## 用到的 Java 特性

- **接口与实现分离**：`Card_source` / `GameOutput` 都是接口，`Game` 只依赖抽象
- **模板方法 + 策略模式的雏形**：`Player` 固定「怎么用手牌」的逻辑，把「是否要牌」交给 `PlayerStrategy`
- **lambda 表达式**：`Dealer` 直接用 `points -> points < 17` 传入策略，省掉一个实现类
- **switch 表达式**（Java 14+）：`Card#getValue` 里 `return switch (rank) {...}` 直接返回值
- **集合**：`ArrayList` 存牌，`Collections.shuffle` 洗牌，`StringBuilder` 拼牌面
- **异常**：牌堆为空时 `deal()` 抛 `IllegalStateException`
- **软硬牌处理**：`Hand#getPoints` 先把 A 当 11 累加，超过 21 时逐个减 10 降为 1

---

## 已知问题

以下问题在 JDK 21 下实测复现，按影响排序：

| # | 问题 | 现象 | 根因 |
|---|---|---|---|
| 1 | **A 的点数永远不会降到 1** | `A + 10 + 5` 算出 26 点、判为爆牌，正确结果应为 16 点 | `Card#isAce` 声明后从未赋值，恒为 `false`，`Hand` 里的降点逻辑进不去 |
| 2 | **用管道或重定向输入时第二局必崩** | 第一局结束后在 `再来一局？` 处抛 `NoSuchElementException: No line found`；手动逐行输入时通常侥幸不触发 | `Game` 与 `HumanStrategy` 各建了一个 `Scanner(System.in)`，一方把输入缓冲读走，另一方读到 EOF |
| 3 | 庄家明牌露了底 | 「庄家明牌」显示两张牌 | `formatHand()` 返回整手牌，未区分明牌 |
| 4 | 牌面只显示点数 | 显示 `7 4` 而非 `H7 S4` | `Hand#format()` 调的是 `getValue()` 而不是 `toString()` |
| 5 | `Dealer#wantHit` 判断反了 | 返回 `points >= 17`，语义与「是否继续要牌」相反 | 该方法实际未被调用（`Player#wantHit()` 走的是策略），属于失效代码 |
| 6 | `HumanPlayer#wantHit(int)` 是死代码 | 与内部类 `HumanStrategy` 逻辑重复 | `Player#wantHit()` 不调用该重写方法 |
| 7 | 提示文案少半个括号 | 输出 `你的牌：7 4 (11点` | `Game` 第 59 行字符串缺 `）` |

另外，`Card` 的字段命名与含义相反（`cardName` 存花色、`suitName` 存点数），`isValid()` 方法语义模糊且无人调用，建议一并整理。

---

## 可扩展方向

- 修复上表 1、2 两项：把 `isAce` 改成在构造器里初始化，全局复用同一个 `Scanner`
- 支持 **分牌（split）** 与 **加倍（double down）**
- 庄家第一张牌暗置，结算时再翻开
- 增加筹码与下注，替换当前的纯胜负统计
- 为 `GameOutput` 增加 Swing / JavaFX 实现，验证接口抽象的收益
- 给 `Hand#getPoints` 补单元测试，重点覆盖 A 的软硬切换与多张 A 的场景

---

## 清理建议

项目根目录下有一个名为 `-` 的目录，是同一份工程（含 `src/`、`out/`、`.git/`）的重复副本，应为误操作产物，可整体删除以免混淆：

```bash
rm -rf ./- 
```
