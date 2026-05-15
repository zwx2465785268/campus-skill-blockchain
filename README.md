# 基于区块链的校园技能认证与兼职可信平台

本项目是一个基于 **Vue 3 + Spring Boot + MySQL + Hyperledger Fabric** 的校园技能认证与兼职可信平台。系统面向学生、教师、校级审核员、企业和管理员，围绕“技能认证、兼职评价、信用评分、链上存证”构建完整业务闭环。

## 项目目标

传统校园技能认证和兼职履历存在信息分散、审核链路不透明、记录容易被篡改、企业难以判断学生真实能力等问题。本系统通过联盟链保存关键业务记录，使学生技能、审核过程、兼职评价和信用分具备可追溯、可验证、不可篡改的特点。

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vue Router、Vuex、Element Plus、ECharts、Axios |
| 后端 | Spring Boot 3、Spring Security、JWT、MyBatis-Plus、Fabric Gateway Java |
| 数据库 | MySQL |
| 区块链 | Hyperledger Fabric 2.x、Go Chaincode |
| 部署 | Ubuntu、Docker Compose、Fabric peer/orderer/ca |

## 系统架构

```text
Vue 3 前端
  |
  | HTTP / JWT
  v
Spring Boot 后端
  |
  | MyBatis-Plus
  v
MySQL 数据库
  |
  | Fabric Gateway SDK
  v
Hyperledger Fabric 网络
  |
  v
Go 链码 campus-skill
```

## 核心角色

- 学生：注册登录、提交技能认证、查看审核状态、查看兼职记录和信用分。
- 教师：审核学生提交的技能认证。
- 校级审核员：对教师通过的技能进行二次审核。
- 企业：发布兼职记录、查看学生信用、完成兼职评价。
- 管理员：用户管理、教师分配、数据统计和平台审计。

## 核心功能

### 1. 用户认证与权限控制

后端使用 JWT 进行登录认证，Spring Security 根据角色控制接口访问权限。前端根据登录角色跳转到对应工作台。

### 2. 技能认证上链

学生提交技能信息后，系统将技能记录保存到 MySQL，并调用 Fabric 链码 `CreateSkill` 完成链上存证。教师审核和校级审核分别调用链码 `VerifySkill`，记录审核状态和交易 ID。

### 3. 兼职评价与信用分

企业为学生创建兼职记录，学生完成后由企业评分和评价。系统根据评价分更新学生信用分，并调用链码 `EvaluateUser` 将评价和信用变化写入链上状态。

### 4. 链上实时日志

链码源码中已加入业务日志，前端触发上链操作后，可以在 Ubuntu 中通过 Docker 查看链码容器日志，例如：

```bash
docker logs -f $(docker ps --format "{{.Names}}" | grep campus-skill | head -n 1)
```

日志示例：

```text
[CHAINCODE] CreateSkill request skillId=... userId=... skillName=...
[CHAINCODE] VerifySkill success skillId=... status=已审核 txId=...
[CHAINCODE] EvaluateUser success jobId=... userId=... newCredit=...
```

## 项目结构

```text
experience/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/       # 控制器、服务、实体、配置
│   └── src/main/resources/  # application.yml、SQL、Fabric 连接配置
├── frontend/                # Vue 3 前端
│   ├── src/api/             # Axios 接口封装
│   ├── src/router/          # 前端路由和角色限制
│   ├── src/store/           # Vuex 登录状态
│   └── src/views/           # 登录、学生、教师、企业、管理员页面
├── chaincode/               # Go 语言 Fabric 链码
│   └── skillContract.go
├── deploy/                  # Fabric 网络部署脚本和配置
│   ├── docker-compose.yaml
│   ├── fabric-network.sh
│   └── register-wallet.sh
├── README.md
├── 使用说明文档.md
└── 项目讲解文档.md
```

## 快速启动

### 1. 启动 Ubuntu Fabric 网络

```bash
cd ~/campus/deploy
docker compose up -d
```

如果已经把 Fabric 环境变量写入 `~/.bashrc`，可以直接验证链码：

```bash
peer chaincode query -o localhost:7050 -C mychannel -n campus-skill -c '{"function":"QueryUserCredit","Args":["test"]}'
```

### 2. 启动后端

在 Windows 项目目录：

```bash
cd C:\Users\24657\Desktop\experience\backend
mvn spring-boot:run
```

后端默认端口：

```text
http://localhost:8080
```

### 3. 启动前端

```bash
cd C:\Users\24657\Desktop\experience\frontend
npm install
npm run dev
```

前端默认端口：

```text
http://localhost:3000
```

## 默认配置

后端配置文件：

```text
backend/src/main/resources/application.yml
```

默认数据库：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_skill
    username: root
    password: 123456
```

默认 Fabric 配置：

```yaml
fabric:
  enabled: true
  channel-name: mychannel
  chaincode-name: campus-skill
```

## 常用账号

项目初始化和运行过程中可使用以下角色账号，密码通常为：

```text
123456
```

| 角色 | 用户名 |
| --- | --- |
| 管理员 | admin |
| 教师 | teacher1 |
| 学生 | student1 |
| 企业 | company1 |
| 校级审核员 | reviewer1 |

如果数据库中缺少测试账号，可以通过管理员后台新增，或执行初始化 SQL。

## 关键链码函数

| 函数 | 作用 |
| --- | --- |
| CreateSkill | 学生提交技能认证并上链 |
| VerifySkill | 教师或校级审核员审核技能 |
| AddJobRecord | 企业添加兼职记录 |
| EvaluateUser | 企业评价学生并更新信用分 |
| QueryUserCredit | 查询学生链上信用分 |
| GetSkillHistory | 查询技能记录历史 |

## 常用验证命令

查询当前链码定义：

```bash
peer lifecycle chaincode querycommitted -C mychannel -n campus-skill
```

查询 peer 已安装链码包：

```bash
peer lifecycle chaincode queryinstalled
```

查询信用分：

```bash
peer chaincode query -o localhost:7050 -C mychannel -n campus-skill -c '{"function":"QueryUserCredit","Args":["test"]}'
```

查看链码日志：

```bash
docker logs -f $(docker ps --format "{{.Names}}" | grep campus-skill | head -n 1)
```

查看 peer 日志：

```bash
docker logs -f peer0.org1.example.com
```

