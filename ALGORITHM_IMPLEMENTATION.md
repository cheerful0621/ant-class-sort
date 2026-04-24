# 蚁群算法智能排课模块 - 项目记录

## 一、创建的文件清单

### 1. 核心算法包 (`ant-server/src/main/java/com/ant/antalgorithm/`)

```
antalgorithm/
├── model/                          # 数据模型层
│   ├── CourseTask.java            # 课程任务实体
│   ├── TimeSlot.java              # 时间槽实体
│   ├── ClassroomInfo.java         # 教室信息实体
│   └── ScheduleResult.java        # 排课结果实体
│
├── core/                           # 核心算法层
│   ├── Ant.java                   # 蚂蚁类（解的构建者）
│   ├── PheromoneMatrix.java       # 信息素矩阵（经验积累）
│   └── AntColonyConfig.java       # 算法配置参数
│
├── constraint/                      # 约束处理层
│   └── ScheduleConstraintChecker.java  # 约束检查器
│
├── scheduler/                       # 调度层（主算法）
│   └── AntColonyScheduler.java    # 蚁群算法调度器
│
├── service/                        # 服务层
│   ├── AutoScheduleService.java   # 排课服务接口
│   └── AutoScheduleServiceImpl.java  # 排课服务实现
│
└── controller/                      # 接口层
    └── ScheduleController.java    # REST API控制器
```

### 2. 文档文件

- `ant-algorithm-documentation.html` - 完整的HTML技术文档（可直接用浏览器打开）
- `ALGORITHM_IMPLEMENTATION.md` - 本文档（实现记录）

---

## 二、模块说明

### 2.1 为什么选择蚁群算法？

排课问题是典型的 **NP难问题**，具有以下特点：
- 约束条件多（班级、教师、教室、时间多重约束）
- 解空间巨大（课程数×时间槽数×教室数的组合）
- 传统算法难以在合理时间内找到高质量解

**蚁群算法的优势：**
1. 全局搜索能力强，不易陷入局部最优
2. 利用信息素实现"经验积累"
3. 自适应性强，能不断优化解的质量
4. 对离散组合优化问题特别友好

### 2.2 算法核心思想

```
蚂蚁觅食行为 → 信息素机制
     ↓
信息素浓度高的路径 → 更容易被选择
     ↓
好解获得更多奖励 → 形成正反馈
     ↓
最终收敛到最优解
```

---

## 三、API接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/schedule/auto` | POST | 单个班级自动排课 |
| `/api/schedule/batch` | POST | 批量排课（按学院） |
| `/api/schedule/result/{id}` | GET | 获取排课结果 |
| `/api/schedule/adjust` | PUT | 手动调整排课 |
| `/api/schedule/test` | GET | 算法测试 |

---

## 四、答辩准备

### 4.1 核心概念对照表

| 蚁群算法概念 | 排课系统中的对应 |
|-------------|----------------|
| 蚁群 | 多组候选排课方案 |
| 路径 | 课程的时间-教室安排 |
| 城市 | 需要安排的课程 |
| 信息素 | 历史安排的"经验值" |
| 启发式信息 | 容量利用率、时间偏好评分 |
| 适应度 | 成功安排课程数 |

### 4.2 必背公式

```
选择概率：P = (τ^α × η^β) / Σ(τ^α × η^β)

信息素挥发：τ_new = τ_old × (1 - ρ)

信息素增强：τ_new = τ_old + Δτ
          其中 Δτ = Q / L
```

### 4.3 关键参数

| 参数 | 含义 | 建议值 |
|------|------|--------|
| antCount | 蚂蚁数量 | 20-30 |
| maxIterations | 迭代次数 | 100-200 |
| alpha (α) | 信息素权重 | 1.0-2.0 |
| beta (β) | 启发式权重 | 2.0-5.0 |
| evaporationRate | 挥发系数 | 0.2-0.5 |

---

## 五、运行说明

### 5.1 编译运行

```bash
cd ant-class-sort
mvn clean install
# 启动项目后访问 API 接口
```

### 5.2 查看文档

直接用浏览器打开 `ant-algorithm-documentation.html` 文件即可查看完整的技术文档。

---

## 六、后续集成建议

1. **数据层集成**：将 `AutoScheduleServiceImpl` 中的模拟数据替换为从数据库查询真实数据
2. **Mapper层**：创建对应的Mapper接口，从数据库获取课程、教师、教室信息
3. **事务处理**：在Service层添加事务管理
4. **异常处理**：完善异常捕获和提示
5. **前端对接**：根据API接口对接前端页面

---

**创建时间**：2026年3月27日  
**适用项目**：蚁睿课排智能排课系统毕业设计
