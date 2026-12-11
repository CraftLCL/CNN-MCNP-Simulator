# CNN-MCNP Simulation Software

**English** | [简体中文](README_zh.md)

Official Java simulation platform, XML model configurations, and execution logs for the paper:

> **A Convolution Computation Strategy Based on Multiset Cell-like Neural P Systems**  
> Chaoliang Li, Ping Guo, Xiaotong Liu, Hongsen Zhang, and Xinyi Tang  
> *Parallel Processing Letters* (Manuscript No. PPL-D-26-00121)

---

## Overview

This repository provides a synchronous, exhaustive-execution Java simulator for **Multiset Cell-like Neural P Systems (MCNP)** together with the complete instantiated **CNN-MCNP** architecture for full 2D integer convolution (zero-padded cross-correlation) of a 4 × 4 input feature map $`I`$ with a 3 × 3 diagonal edge-detection kernel $`F`$, producing a 6 × 6 output feature map $`O`$.

### Verified Test-Case Statistics (4 × 4 Input, 3 × 3 Kernel, Full Convolution)

| Metric | Value | Notes |
| :--- | :---: | :--- |
| **Top-level Neurons** ($`N_{\mathrm{total}}`$) | **74** | $`8 \times 8 = 64`$ padding/storage/readiness + 9 computational ($`\sigma_{\mathrm{aux}8}`$) + 1 output ($`\sigma_{\mathrm{Output}}`$) |
| **Individual Membrane Regions** | **83** | 74 skin membranes + 9 inner membranes (`aux1_1`–`aux9_1`) inside two-layer $`\sigma_{\mathrm{aux}8}`$ |
| **Evolution Rules** | **927** | Loaded from modular XML rule definitions under `src/main/resources/cnn/rule/` |
| **Object-Type-Restricted Synapses** | **141** | Directed synaptic channels $`\mathrm{syn} = \mathrm{syn}_{\mathrm{data}} \cup \mathrm{syn}_{\mathrm{comp}} \cup \mathrm{syn}_{\mathrm{ctrl}} \cup \mathrm{syn}_H \cup \mathrm{syn}_V`$ |
| **Total Halting Steps** | **844** | Steps 1–843 perform loading, parallel computation, outputs, and cyclic shifts; step 844 executes cleanup rule $`r_{11}`$ in $`\sigma_{\mathrm{Output}}`$ |
| **Parallel Multiplication Speedup** | **3.03×** | 442 parallel steps vs. 1,338 serial steps across all 36 windows (324 multiplications); 1.83× over the 810-step nonzero-only serial baseline |

---

## Repository Structure

```text
CNN-MCNP-Simulator/
├── README.md                                     # English documentation (default)
├── README_zh.md                                  # Chinese documentation (简体中文)
├── pom.xml                                       # Maven project configuration (Java 21)
├── src/
│   └── main/
│       ├── java/org/gawainli/csnp/
│       │   ├── config/                           # JAXB XML configuration entities
│       │   ├── convert/                          # XML-to-Env loader and converter
│       │   ├── entity/                           # Core MCNP runtime (Env, Membrane, Rule, Transmission, CSNPSystemTest)
│       │   ├── util/                             # ExcelReporter & JsonReporter
│       │   └── web/                              # WebMain & DashboardServer (interactive web dashboard)
│       └── resources/
│           ├── cnn/
│           │   ├── config_env.xml                # Master CNN-MCNP model (74 neurons / 83 regions, 141 synapses)
│           │   ├── membrane/                     # Instantiated neuron XML definitions (input, padding, computing)
│           │   └── rule/                         # Modular XML evolution rule sets
│           ├── web/                              # Interactive dashboard (Overview, Configuration, Simulation, Results)
│           └── xsd/xsnp.xsd                      # XML Schema for model validation
├── output_20260318_175602.txt                    # Complete 844-step rule-firing trace used in the paper
└── simulation_results_20260318_175613.xlsx       # Complete 844-step multiset state & output table used in the paper
```

### Mapping Between Simulator XML Identifiers and Paper Notation

| Simulator XML Identifier | Paper Notation | Functional Role |
| :--- | :--- | :--- |
| `blue_input1` | $`\sigma_{\mathrm{Input}}`$ | Input neuron at padding coordinate $`(K, L) = (3, 3)`$ |
| `purple_input1`–`3` | $`\sigma_{\mathrm{aux}1}^{(1,1)}`$–$`\sigma_{\mathrm{aux}1}^{(1,3)}`$ | First-row input feature-map storage neurons |
| `orange_input1`–`12` | $`\sigma_{\mathrm{aux}2}^{(2,1)}`$–$`\sigma_{\mathrm{aux}2}^{(4,4)}`$ | Remaining input feature-map storage neurons |
| `red_padding1`–`3` | $`\sigma_{\mathrm{aux}3}^{(1,1)}`$–$`\sigma_{\mathrm{aux}3}^{(3,1)}`$ | Column-1 computational readiness & HACM neurons |
| `yellow_padding1`–`5` | $`\sigma_{\mathrm{aux}4}^{(x_4,y_4)}`$ | Remaining window computational readiness neurons |
| `green_padding1`–`12` | $`\sigma_{\mathrm{aux}5}^{(x_5,y_5)}`$ | Top/Right padding neurons (horizontal + vertical shift) |
| `white_padding1`–`20` | $`\sigma_{\mathrm{aux}6}^{(x_6,y_6)}`$ | Left/Right/Bottom padding neurons (vertical shift) |
| `blue_padding1`–`8` | $`\sigma_{\mathrm{aux}7}^{(8,y_7)}`$ | Bottom-row vertical-shift trigger neurons (VACM) |
| `aux1`–`aux9` (inner: `aux1_1`–`aux9_1`) | $`\sigma_{\mathrm{aux}8}^{(1,1)}`$–$`\sigma_{\mathrm{aux}8}^{(3,3)}`$ | Two-layer parallel computational neurons |
| `aux_result` | $`\sigma_{\mathrm{Output}}`$ | Output aggregation and global control neuron |

---

## Requirements & Quick Start

### Prerequisites

- **JDK 21+** (configured in `pom.xml`)
- **Apache Maven 3.8+**

### 1. Clone and Compile

```bash
git clone https://github.com/CraftLCL/CNN-MCNP-Simulator.git
cd CNN-MCNP-Simulator
mvn clean compile
```

### 2. Run with Interactive Web Visualization Dashboard

```bash
mvn exec:java -Dexec.mainClass="org.gawainli.csnp.web.WebMain"
```

Optionally pass a custom HTTP port as an argument (default `8080`):

```bash
mvn exec:java -Dexec.mainClass="org.gawainli.csnp.web.WebMain" -Dexec.args="8090"
```

After the 844-step simulation finishes, open **`http://localhost:8080`** in your browser to explore:
- **Overview**: Architecture summary (`74 NEURONS (83 membrane regions)`, `927 RULES`, `141 SYNAPSES`, `844 TOTAL STEPS`) and system topology;
- **Configuration**: Full initial multisets, evolution rules, and synaptic channels for every membrane;
- **Simulation**: Interactive step-by-step timeline slider (Steps 1–844);
- **Results**: Per-step multiset state table and environmental output export.

Running the simulator automatically writes timestamped verification files in the working directory:
- `output_<timestamp>.txt` — complete step-by-step rule-application log;
- `simulation_results_<timestamp>.xlsx` — complete per-step multiset states and environmental outputs.

### 3. Run Headless CLI Simulation (Optional)

To execute the CNN-MCNP simulation directly without starting the web server:

```bash
mvn exec:java -Dexec.mainClass="org.gawainli.csnp.entity.CSNPSystemTest"
```

---

## Reproducing Paper Results Directly from Archived Logs

For readers who wish to inspect the exact numbers reported in Section 5 (Tables 1 and 2, Figures 10–12) without installing Java/Maven, the complete verification artifacts from the paper experiment are included directly in this repository:

- **`output_20260318_175602.txt`**: Full 844-step rule-firing trace (steps 1–844, confirming step-844 halting cleanup rule $`r_{11}`$ in `aux_result`, phase-level step intervals, and module activity counts).
- **`simulation_results_20260318_175613.xlsx`**: Full per-step multiset states across membranes and the 58 non-empty environmental output rows (36 convolution window outputs $`O[0,0]`$–$`O[5,5]`$ under Eq. (2)'s 0-based indexing, denoted $`(1,1)`$–$`(6,6)`$ in 1-based neuron coordinates in Tables 1–2, plus 22 trailing $`g^1`$ synchronization delimiters emitted by rule $`r_9`$ once all $`K=3`$ HACM shift markers $`e^3`$ arrive—at step 32 after the first output at step 19, and at the immediately next clock step for all subsequent 21 nonzero outputs).

---

## Citation

If you use this simulator or XML model definitions in your research, please cite the accompanying paper:

```bibtex
@article{Li2026CNNMCNP,
  title   = {A Convolution Computation Strategy Based on Multiset Cell-like Neural P Systems},
  author  = {Li, Chaoliang and Guo, Ping and Liu, Xiaotong and Zhang, Hongsen and Tang, Xinyi},
  journal = {Parallel Processing Letters},
  year    = {2026},
  note    = {Manuscript No. PPL-D-26-00121}
}
```

## License

Released for academic research and reproducibility.
