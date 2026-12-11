# CNN-MCNP 仿真软件平台

[English](README.md) | **简体中文**

本仓库为以下论文的官方 Java 仿真软件平台、XML 模型配置文件与完整运行日志：

> **A Convolution Computation Strategy Based on Multiset Cell-like Neural P Systems**  
> （基于多重集类细胞神经 P 系统的卷积计算实现策略）  
> 李超靓、郭平、刘晓彤、张宏森、唐新益  
> *Parallel Processing Letters*（稿号：PPL-D-26-00121）

---

## 项目简介

本仓库实现了一套面向 **多重集类细胞神经 P 系统**（Multiset Cell-like Neural P Systems, MCNP）的全局同步、穷尽执行 Java 仿真平台，并提供完整的 **CNN-MCNP** 实例化模型配置。默认算例对应论文第 5 节的二维全卷积（零填充互相关）实验：输入 4 × 4 整数特征图 $`I`$ 与 3 × 3 对角边缘检测卷积核 $`F`$，输出 6 × 6 特征图 $`O`$。

### 默认算例核验指标（4 × 4 输入、3 × 3 卷积核、全卷积）

| 指标项 | 数值 | 说明 |
| :--- | :---: | :--- |
| **顶层神经元数**（ $`N_{\mathrm{total}}`$ ） | **74** | $`8 \times 8 = 64`$ 个填充/存储/就绪神经元 + 9 个计算神经元（ $`\sigma_{\mathrm{aux}8}`$ ）+ 1 个输出神经元（ $`\sigma_{\mathrm{Output}}`$ ） |
| **独立膜区域总数** | **83** | 74 个外层/表层膜 + 9 个双层计算神经元 $`\sigma_{\mathrm{aux}8}`$ 内部膜（`aux1_1`–`aux9_1`） |
| **进化规则总数** | **927** | 由 `src/main/resources/cnn/rule/` 下的模块化 XML 规则文件加载 |
| **对象类型受限突触数** | **141** | 有向突触集合 $`\mathrm{syn} = \mathrm{syn}_{\mathrm{data}} \cup \mathrm{syn}_{\mathrm{comp}} \cup \mathrm{syn}_{\mathrm{ctrl}} \cup \mathrm{syn}_H \cup \mathrm{syn}_V`$ |
| **总停机时间步数** | **844** | 第 1–843 步完成数据加载、并行乘法、输出与循环移位；第 844 步执行 $`\sigma_{\mathrm{Output}}`$ 停机清理规则 $`r_{11}`$ |
| **并行乘法加速比** | **3.03×** | 全部 36 个窗口（324 次逐元素乘法）并行耗时 442 步，对比串行基线 1,338 步（对比仅非零串行基线 810 步为 1.83×） |

---

## 仓库目录结构

```text
CNN-MCNP-Simulator/
├── README.md                                     # 英文说明文档（默认首页）
├── README_zh.md                                  # 简体中文说明文档
├── pom.xml                                       # Maven 构建配置（Java 21）
├── src/
│   └── main/
│       ├── java/org/gawainli/csnp/
│       │   ├── config/                           # JAXB XML 配置实体类
│       │   ├── convert/                          # XML 到仿真环境 Env 的加载与转换器
│       │   ├── entity/                           # MCNP 核心运行引擎（Env、Membrane、Rule、Transmission、CSNPSystemTest）
│       │   ├── util/                             # Excel 与 JSON 报告导出工具
│       │   └── web/                              # WebMain 与 DashboardServer（交互式可视化看板）
│       └── resources/
│           ├── cnn/
│           │   ├── config_env.xml                # CNN-MCNP 主模型配置（74 神经元 / 83 膜区域、141 条突触）
│           │   ├── membrane/                     # 各类神经元 XML 实例定义（输入、填充、计算）
│           │   └── rule/                         # 可复用模块化 XML 进化规则集
│           ├── web/                              # Web 可视化前端（Overview、Configuration、Simulation、Results）
│           └── xsd/xsnp.xsd                      # XML Schema 模型校验文件
├── output_20260318_175602.txt                    # 论文实验对应的完整 844 步规则触发日志
└── simulation_results_20260318_175613.xlsx       # 论文实验对应的完整 844 步多重集状态与输出表
```

### 仿真器 XML 标识与论文符号对照表

| 仿真器 XML 标识符 | 论文符号 | 功能角色 |
| :--- | :--- | :--- |
| `blue_input1` | $`\sigma_{\mathrm{Input}}`$ | 位于填充坐标 $`(K, L) = (3, 3)`$ 的输入神经元 |
| `purple_input1`–`3` | $`\sigma_{\mathrm{aux}1}^{(1,1)}`$–$`\sigma_{\mathrm{aux}1}^{(1,3)}`$ | 首行输入特征图存储神经元 |
| `orange_input1`–`12` | $`\sigma_{\mathrm{aux}2}^{(2,1)}`$–$`\sigma_{\mathrm{aux}2}^{(4,4)}`$ | 其余输入特征图存储神经元 |
| `red_padding1`–`3` | $`\sigma_{\mathrm{aux}3}^{(1,1)}`$–$`\sigma_{\mathrm{aux}3}^{(3,1)}`$ | 第 1 列计算就绪与水平完成消息（HACM）神经元 |
| `yellow_padding1`–`5` | $`\sigma_{\mathrm{aux}4}^{(x_4,y_4)}`$ | 窗口内其余计算就绪神经元 |
| `green_padding1`–`12` | $`\sigma_{\mathrm{aux}5}^{(x_5,y_5)}`$ | 顶部/右侧填充神经元（支持水平与垂直移位） |
| `white_padding1`–`20` | $`\sigma_{\mathrm{aux}6}^{(x_6,y_6)}`$ | 左侧/右侧/底部填充神经元（支持垂直移位） |
| `blue_padding1`–`8` | $`\sigma_{\mathrm{aux}7}^{(8,y_7)}`$ | 末行垂直移位触发神经元（VACM） |
| `aux1`–`aux9`（内膜：`aux1_1`–`aux9_1`） | $`\sigma_{\mathrm{aux}8}^{(1,1)}`$–$`\sigma_{\mathrm{aux}8}^{(3,3)}`$ | 双层结构并行计算神经元 |
| `aux_result` | $`\sigma_{\mathrm{Output}}`$ | 输出聚合与全局流程控制神经元 |

---

## 环境依赖与快速启动

### 环境要求

- **JDK 21+**（与 `pom.xml` 编译版本一致）
- **Apache Maven 3.8+**

### 1. 克隆并编译

```bash
git clone https://github.com/CraftLCL/CNN-MCNP-Simulator.git
cd CNN-MCNP-Simulator
mvn clean compile
```

### 2. 运行仿真并启动交互式 Web 可视化看板

```bash
mvn exec:java -Dexec.mainClass="org.gawainli.csnp.web.WebMain"
```

如需自定义端口（默认 `8080`），可通过参数指定：

```bash
mvn exec:java -Dexec.mainClass="org.gawainli.csnp.web.WebMain" -Dexec.args="8090"
```

完成 844 步仿真后，在浏览器访问 **`http://localhost:8080`** 即可查看：
- **Overview（系统概览）**：展示体系结构统计（`74 NEURONS (83 membrane regions)`、`927 RULES`、`141 SYNAPSES`、`844 TOTAL STEPS`）与拓扑视图；
- **Configuration（模型配置）**：查看全部膜的初始多重集、进化规则和突触通道；
- **Simulation（仿真过程）**：支持第 1–844 步交互式时间轴单步回放；
- **Results（结果输出）**：逐时间步多重集演化记录与环境输出导出。

运行结束后，工作目录中会自动生成带时间戳的复现文件：
- `output_<timestamp>.txt` —— 完整逐时钟步规则触发日志；
- `simulation_results_<timestamp>.xlsx` —— 完整逐时钟步膜内多重集状态与环境输出表。

### 3. 命令行无界面运行（可选）

如果无需启动 Web 看板，可直接运行主测试入口：

```bash
mvn exec:java -Dexec.mainClass="org.gawainli.csnp.entity.CSNPSystemTest"
```

---

## 无需运行 Java 直接核验论文实验数据

若希望在不安装 Java/Maven 环境的情况下直接核对论文第 5 节（表 1、表 2 及图 10–12）的全部数据，可直接查看仓库根目录随附的原始实验产物：

- **`output_20260318_175602.txt`**：完整 844 步规则执行日志（可直接验证第 844 步 `aux_result` 执行清理规则 $`r_{11}`$ 后停机、各阶段步数分布与模块活跃步数统计）。
- **`simulation_results_20260318_175613.xlsx`**：完整逐时间步多重集演化表及 58 条非空环境输出记录（包含 36 个卷积输出位置——对应式(2) 0 起始索引下的 $`O[0,0]`$–$`O[5,5]`$ 及表 1–2 中 1 起始神经元坐标下的 $`(1,1)`$–$`(6,6)`$——以及 22 次非零输出后当全部 $`K=3`$ 个 HACM 移位标记 $`e^3`$ 到齐时由规则 $`r_9`$ 产生的尾随同步分隔符 $`g^1`$ ：首窗口第 19 步输出后于第 32 步触发，其余 21 次非零输出均在紧邻下一时钟步触发）。

---

## 引用格式

若本研究的仿真平台或 XML 模型配置对您的研究有所帮助，欢迎引用配套论文：

```bibtex
@article{Li2026CNNMCNP,
  title   = {A Convolution Computation Strategy Based on Multiset Cell-like Neural P Systems},
  author  = {Li, Chaoliang and Guo, Ping and Liu, Xiaotong and Zhang, Hongsen and Tang, Xinyi},
  journal = {Parallel Processing Letters},
  year    = {2026},
  note    = {Manuscript No. PPL-D-26-00121}
}
```

## 许可说明

本仓库代码与模型配置面向学术研究与实验复现开放。
