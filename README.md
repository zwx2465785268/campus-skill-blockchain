# 基于区块链的校园技能认证与兼职可信平台

[![Vue 3](https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vuedotjs)](https://vuejs.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Hyperledger Fabric](https://img.shields.io/badge/Fabric-2.5-0033A0?logo=hyperledger)](https://hyperledger-fabric.readthedocs.io/)
[![JDK](https://img.shields.io/badge/JDK-17-ED8B00?logo=openjdk)](https://openjdk.org/)
[![Go](https://img.shields.io/badge/Go-1.21-00ADD8?logo=go)](https://go.dev/)

基于 **Hyperledger Fabric** 区块链的校园技能认证与兼职可信平台，实现学生技能、兼职记录链上存证，确保数据**不可篡改、可追溯、可验证**。

## 项目简介

本平台面向高校学生，解决传统校园技能认证和兼职管理中数据造假、信息孤岛、信任缺失等问题：

- **学生** 提交技能认证，积累链上信用，查看兼职评价与信用分趋势
- **教师/学校** 审核技能证书，查询学生完整履历
- **企业** 发布兼职、查看学生链上信用、完成兼职评价上链
- **管理员** 全平台数据审计与用户管理

所有关键数据（技能、兼职、信用分）通过 **Fabric 智能合约** 上链存证，杜绝篡改。

## 技术架构

```
┌─────────────────────────────────────────────────┐
│                   Vue 3 前端                      │
│           Element Plus + ECharts                 │
└──────────────────────┬──────────────────────────┘
                       │ HTTP / JWT
┌──────────────────────▼──────────────────────────┐
│              Spring Boot 3 后端                   │
│       MyBatis-Plus + Spring Security            │
│              Fabric Gateway SDK                  │
└──────────────────────┬──────────────────────────┘
                       │ gRPC
┌──────────────────────▼──────────────────────────┐
│          Hyperledger Fabric 区块链网络            │
│            Chaincode (Go 语言)                    │
│         Peer + Orderer + CA 节点                 │
└─────────────────────────────────────────────────┘
```

| 层级 | 技术栈 |
|------|--------|
| 前端 | Vue 3 + Vuex + Vue Router + Element Plus + ECharts + Axios |
| 后端 | Spring Boot 3.2 + Spring Security + JWT + MyBatis-Plus + Fabric Gateway SDK |
| 链码 | Go 1.21 + fabric-contract-api-go |
| 数据库 | MySQL 8.0 |
| 区块链 | Hyperledger Fabric 2.5+ (Docker Compose 部署) |

## 功能模块

### 学生端
- 注册 / 登录
- 提交技能认证（名称、描述、证书链接）
- 查看技能状态与链上追溯记录
- 查看兼职记录与企业评价
- 信用分展示（仪表盘 + 明细 + 雷达图 + 趋势图）

### 教师端
- 审核学生提交的技能认证
- 查询学生信用与链上技能记录

### 企业端
- 发布兼职岗位
- 查看学生信用分
- 完成兼职后评价学生并上链

### 管理员端
- 用户管理（所有角色）
- 平台数据统计面板
- 全局数据审计

## 快速开始

> **Windows 用户**：可在 Mock 模式下运行前后端（不依赖 Fabric/Docker）。  
> **完整部署**：需要在 Linux (Ubuntu) 上使用 Docker 启动 Fabric 网络。

### 环境要求

| 组件 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.0+ |
| Go | 1.21+（链码编译） |
| Docker + Docker Compose | Fabric 网络部署 |

### 1. 克隆项目

```bash
git clone https://github.com/zwx2465785268/campus-skill-blockchain.git
cd campus-skill-blockchain
```

### 2. 初始化数据库

创建 MySQL 数据库并执行初始化脚本：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS campus_skill DEFAULT CHARSET utf8mb4;"
mysql -u root -p campus_skill < backend/src/main/resources/sql/init.sql
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`，Mock 模式下无需 Fabric 网络即可运行。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 `http://localhost:3000`，自动代理 `/api` 到后端。

### 5. 部署 Fabric 网络（可选，完整模式）

在 Ubuntu 虚拟机中：

```bash
cd deploy
./fabric-network.sh start       # 启动 Fabric 网络
./register-wallet.sh            # 注册钱包用户
cd ../chaincode
go mod vendor
# 按项目文档部署链码到 Fabric 网络
```

## 项目结构

```
campus-skill-blockchain/
├── frontend/                     # Vue 3 前端
│   ├── src/
│   │   ├── api/index.js          # API 接口封装
│   │   ├── router/index.js       # 路由配置
│   │   ├── store/index.js        # Vuex 状态管理
│   │   ├── utils/request.js      # Axios 封装
│   │   └── views/                # 页面组件
│   │       ├── StudentHome.vue   # 学生主页（信用分+图表）
│   │       ├── SkillSubmit.vue   # 技能提交
│   │       ├── CompanyDashboard.vue
│   │       ├── TeacherDashboard.vue
│   │       ├── AdminDashboard.vue
│   │       ├── Login.vue
│   │       └── Register.vue
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
├── backend/                      # Spring Boot 后端
│   ├── src/main/java/com/campus/skill/
│   │   ├── controller/           # 接口控制器
│   │   │   ├── UserController.java
│   │   │   ├── SkillController.java
│   │   │   ├── JobController.java
│   │   │   ├── CreditController.java
│   │   │   └── AdminController.java
│   │   ├── service/              # 业务服务层
│   │   │   ├── impl/
│   │   │   │   ├── MockFabricService.java    # Mock 模式实现
│   │   │   │   └── FabricGatewayClient.java  # 真实 Fabric 调用
│   │   ├── config/               # 配置（Security、JWT、Fabric）
│   │   ├── entity/               # 数据库实体
│   │   ├── dto/                  # 请求/响应对象
│   │   └── util/                 # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml       # 应用配置
│   │   ├── fabric/connection-profile.json
│   │   └── sql/init.sql          # 数据库初始化脚本
│   └── pom.xml
│
├── chaincode/                    # Fabric 链码 (Go)
│   ├── skillContract.go          # 智能合约
│   ├── go.mod
│   └── go.sum
│
├── deploy/                       # Fabric 网络部署
│   ├── docker-compose.yaml       # 容器编排
│   ├── configtx.yaml             # 通道/组织配置
│   ├── crypto-config.yaml        # 加密材料配置
│   ├── fabric-network.sh         # 网络启动脚本
│   ├── register-wallet.sh        # 钱包注册脚本
│   ├── config/                   # 节点配置文件
│   ├── organizations/            # 组织证书材料
│   └── wallet/                   # Fabric 钱包
│
├── campus_skill_blockchain_doc.md # 需求文档
├── 使用说明文档.md                # 使用说明
├── 项目讲解文档.md                # 项目讲解
└── README.md
```

## 链码核心函数

| 函数 | 描述 |
|------|------|
| `CreateSkill(userID, skillInfo)` | 创建学生技能记录（上链） |
| `VerifySkill(skillID, teacherID)` | 教师审核技能（上链） |
| `AddJobRecord(userID, jobInfo)` | 新增兼职记录（上链） |
| `EvaluateUser(userID, score)` | 企业评价学生（上链） |
| `QueryUserCredit(userID)` | 查询学生信用分 |
| `QuerySkillHistory(skillID)` | 查询技能历史追溯 |

## API 接口

| 接口 | 方法 | 描述 | 角色 |
|------|------|------|------|
| `/api/user/login` | POST | 用户登录 | 所有 |
| `/api/user/register` | POST | 用户注册 | 所有 |
| `/api/skill/submit` | POST | 提交技能认证 | 学生 |
| `/api/skill/verify` | POST | 审核技能 | 教师 |
| `/api/job/add` | POST | 发布兼职 | 企业 |
| `/api/job/evaluate` | POST | 评价学生 | 企业 |
| `/api/credit/query` | GET | 查询信用分 | 学生/企业 |
| `/api/credit/detail` | GET | 信用分明细 | 学生 |
| `/api/admin/stats` | GET | 数据统计 | 管理员 |

## 运行模式

在 `application.yml` 中配置：

```yaml
fabric:
  mock: true   # true = Mock 模式（不连真实区块链）
               # false = 真实 Fabric 模式
```

- **Mock 模式**：无需 Docker/Fabric 网络，直接启动前后端即可体验完整功能
- **真实模式**：需要在 Ubuntu 虚拟机中启动 Fabric 网络，后端通过 Gateway SDK 调用链码

## 相关文档

- [开发需求文档](campus_skill_blockchain_doc.md)
- [使用说明文档](使用说明文档.md)
- [项目讲解文档](项目讲解文档.md)
