# 蚁睿课排系统 (ant-class-sort)

基于 **Spring Boot + Vue 3 + Ant Colony Algorithm** 的智能排课系统。采用蚁群算法自动为高校课程生成合理的时间表，支持班级、教师、教室、学院等维度的排课管理。

---

## 功能特性

- **智能排课**：蚁群算法（Ant Colony Optimization）驱动，自动规避时间冲突、教室容量不足等约束
- **多角色管理**：管理员 / 辅导员 / 教师 / 学生（微信小程序）
- **课程管理**：课程库维护、班级管理、教室管理
- **排课可视化**：课表网格视图，直观展示每周排课结果
- **数据导出**：排课结果支持 Excel 导出
- **微信小程序**：学生端课表查询（需配置微信登录）

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 2.7, MyBatis-Plus, MySQL, Redis |
| 前端 | Vue 3, TypeScript, Element Plus, Vite |
| 小程序 | 微信小程序原生 |
| 算法 | 蚁群算法 (Ant Colony Optimization) |
| 安全 | JWT (jjwt) |

---

## 项目结构

```
ant-class-sort/
├── ant-common/          # 公共模块（实体、工具类、异常、配置属性类）
├── ant-pojo/            # 数据传输对象 DTO / VO / Entity
├── ant-server/          # 主服务模块
│   └── src/main/
│       ├── java/com/ant/
│       │   ├── antalgorithm/    # 蚁群排课算法核心
│       │   ├── config/          # Web 配置（CORS、拦截器等）
│       │   ├── controller/      # REST 接口
│       │   ├── interceptor/     # JWT 拦截器
│       │   ├── mapper/          # MyBatis Mapper 接口
│       │   ├── service/         # 业务逻辑
│       │   └── utils/          # 工具类
│       └── resources/
│           ├── application.yml        # 主配置（引用 profile）
│           ├── application-dev.yml    # 开发环境配置
│           ├── mapper/*.xml           # MyBatis XML 映射
│           └── db/czjtu.sql          # 数据库建表脚本
├── static/
│   ├── ant-class-sort-front/  # Vue 前端
│   └── 小程序/                 # 微信小程序端
├── docs/                      # 项目文档
└── ALGORITHM_IMPLEMENTATION.md  # 算法实现详解
```

---

## 环境要求

- **JDK** 8+
- **Maven** 3.6+
- **Node.js** 16+ / **pnpm** (前端构建)
- **MySQL** 5.7+
- **Redis** 6+

---

## 快速开始

### 1. 导入数据库

创建数据库并执行建表脚本：

```sql
CREATE DATABASE ant-class-sort DEFAULT CHARACTER SET utf8mb4;
USE ant-class-sort;
SOURCE db/new\ czjtu.sql;
```

### 2. 配置环境变量

本项目所有敏感配置均通过**环境变量**注入，不在配置文件中硬编码。启动前请设置以下环境变量：

```bash
# 数据库
export MYSQL_PASSWORD=your_mysql_password

# JWT 密钥（请使用复杂随机字符串）
export JWT_ADMIN_SECRET_KEY=your_admin_jwt_secret_key
export JWT_USER_SECRET_KEY=your_user_jwt_secret_key

# 阿里云 OSS（可选，文件上传功能需要）
export ALIYUN_ACCESS_KEY_ID=your_aliyun_access_key_id
export ALIYUN_ACCESS_KEY_SECRET=your_aliyun_access_key_secret
export ALIYUN_OSS_ENDPOINT=oss-cn-hangzhou.aliyuncs.com
export ALIYUN_OSS_BUCKET=your_bucket_name

# 微信小程序（可选，微信登录需要）
export WECHAT_APPID=your_wechat_appid
export WECHAT_SECRET=your_wechat_secret
```

> **Windows (PowerShell)** 设置环境变量：
> ```powershell
> $env:MYSQL_PASSWORD="your_mysql_password"
> ```

### 3. 启动后端

```bash
cd ant-server
mvn clean package -DskipTests
java -jar target/ant-server-1.0-SNAPSHOT.jar
```

服务默认运行在 `http://localhost:8080`。

### 4. 启动前端

```bash
cd static/ant-class-sort-front
pnpm install
pnpm dev
```

前端默认运行在 `http://localhost:5173`。

### 5. 登录

- **管理员账号**：username = `admin`，password = `123456`

---

## 微信小程序

如需使用微信小程序端，请在微信公众平台获取 AppID，并在 `project.config.json` 中替换：

```json
"appid": "${YOUR_WECHAT_APPID}"
```

---

## 算法说明

本系统的核心创新在于将**蚁群算法（ACO）**应用于高校排课场景。算法以课程任务为"蚂蚁"，以时间-教室组合为"路径"，通过信息素挥发与更新机制搜索最优课表方案。

详见 [ALGORITHM_IMPLEMENTATION.md](ALGORITHM_IMPLEMENTATION.md)。

---

## 项目文档

| 文档 | 说明 |
|------|------|
| `docs/需求规格说明书.md` | 系统需求与功能规格 |
| `docs/设计文档.md` | 系统架构与数据库设计 |
| `docs/用户手册.md` | 详细使用说明 |
| `docs/测试报告.md` | 功能测试与缺陷记录 |
| `ALGORITHM_IMPLEMENTATION.md` | 蚁群算法实现详解 |
| `ant-algorithm-documentation.html` | 算法可视化文档 |

---

## 许可证

本项目仅供学习与研究使用。
