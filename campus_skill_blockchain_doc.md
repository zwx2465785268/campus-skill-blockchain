# 基于区块链的校园技能认证与兼职可信平台 - 开发需求文档

## 1. 项目概述
- **项目名称**：基于区块链的校园技能认证与兼职可信平台
- **项目类型**：Web应用 + 区块链后端
- **技术栈**：
  - 前端：Vue 3 + Vuex + Vue Router + Element Plus
  - 后端：Spring Boot 3 + Spring Security + Fabric Java SDK
  - 区块链：Hyperledger Fabric v2.5+
- **目标**：记录学生技能、项目经历和兼职记录，实现防造假、可验证、可流转信用。支持学生、学校/老师、企业和平台管理员角色。

## 2. 系统架构设计
- **前端 (Vue 3)**：用户交互界面，包括注册登录、技能认证申请、兼职申请、信用查询。
- **后端 (Spring Boot)**：处理业务逻辑，包括用户管理、技能审核、兼职订单处理、调用Fabric SDK上链。
- **区块链 (Fabric)**：存储关键业务数据（技能证书、项目经历、兼职记录、信用评分），确保数据不可篡改。
- **架构图**：
```
Vue Frontend
   |
Spring Boot Backend
   |
Fabric Blockchain Network
```

## 3. 数据库设计
### 3.1 用户表 (User)
| 字段 | 类型 | 描述 |
|------|------|------|
| user_id | varchar | 用户唯一ID |
| username | varchar | 登录用户名 |
| password | varchar | 密码（加密存储） |
| role | enum | 用户角色（学生/老师/企业/管理员） |

### 3.2 技能表 (Skill)
| 字段 | 类型 | 描述 |
|------|------|------|
| skill_id | varchar | 技能唯一ID |
| user_id | varchar | 学生ID |
| skill_name | varchar | 技能名称 |
| status | enum | 审核状态（待审核/已审核/拒绝） |
| submission_date | datetime | 提交时间 |

### 3.3 兼职记录表 (JobRecord)
| 字段 | 类型 | 描述 |
|------|------|------|
| job_id | varchar | 兼职记录ID |
| user_id | varchar | 学生ID |
| company | varchar | 企业名称 |
| job_info | text | 工作描述 |
| evaluation_score | int | 企业评分 |
| completion_date | datetime | 完成时间 |

### 3.4 信用评分表 (Credit)
| 字段 | 类型 | 描述 |
|------|------|------|
| user_id | varchar | 学生ID |
| credit_score | int | 学生信用分 |
| last_update | datetime | 更新日期 |

## 4. 核心功能模块
1. **学生模块**：
   - 注册登录
   - 提交技能认证
   - 查看技能状态
   - 查看兼职记录与信用分
2. **教师模块**：
   - 审核技能
   - 查询学生信用与技能记录
3. **企业模块**：
   - 发布兼职
   - 查看学生信用
   - 完成评价并上链
4. **管理员模块**：
   - 用户管理
   - 数据审计

## 5. 链码设计
### 核心函数
- `CreateSkill(userID, skillInfo)`：创建学生技能记录
- `VerifySkill(skillID, teacherID)`：审核技能
- `AddJobRecord(userID, jobInfo)`：新增兼职记录
- `EvaluateUser(userID, score)`：企业评价学生
- `QueryUserCredit(userID)`：查询学生信用分

### 数据存储结构
- Skill、JobRecord、Credit数据上链存储
- 保证不可篡改与可追溯性

## 6. 前端页面设计
1. 登录/注册页面
2. 学生主页（技能 + 信用分）
3. 技能提交与查询页面
4. 企业查看学生信用页面
5. 兼职申请与管理页面
6. 管理员管理页面

## 7. API接口设计
| 接口 | 请求方式 | 描述 |
|-----|----------|-----|
| /api/user/login | POST | 用户登录 |
| /api/user/register | POST | 用户注册 |
| /api/skill/submit | POST | 学生提交技能 |
| /api/skill/verify | POST | 教师审核技能 |
| /api/job/add | POST | 企业新增兼职记录 |
| /api/job/evaluate | POST | 企业评价学生 |
| /api/credit/query | GET | 查询学生信用 |

## 8. 安全与权限设计
- **用户认证**：JWT + Spring Security
- **权限控制**：角色权限（学生/教师/企业/管理员）
- **链码调用安全**：仅允许认证后用户通过后端 SDK 调用链码

## 9. 加分扩展功能
- DID身份系统（可选）
- 学生简历二维码，扫码查看链上信息
- 信用评分可视化（Vue 图表）
- 数据统计报表

## 10. 部署方案
- 虚拟机 Ubuntu + Docker 启动 Fabric 网络
- Spring Boot 后端部署在 Windows 或虚拟机中，连接 Fabric SDK
- Vue 前端部署在本地或服务器，通过 HTTP 调用后端 API

