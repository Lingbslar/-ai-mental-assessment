# AI 心理评估系统 — 全流程执行文档

> **项目名称**：基于深度学习的⼤学⽣⼼理健康 AI 评估系统
> **课程**：Web 应用开发综合实践 (202012401S)
> **专业**：计算机科学与技术 · 计算机与人工智能学院
> **学期**：2025-2026(2) | 学分：2 | 学时：64

---

## 目录

- [一、项目确认](#一项目确认)
- [二、技术架构](#二技术架构)
- [三、完整页面清单（24 页）](#三完整页面清单24-页)
- [四、数据库设计](#四数据库设计)
- [五、后端 API 设计](#五后端-api-设计)
- [六、AI 引擎设计](#六ai-引擎设计)
- [七、完整开发执行计划（9 阶段 47 步）](#七完整开发执行计划9-阶段-47-步)
- [八、课程交付物对应关系](#八课程交付物对应关系)
- [九、项目文件结构](#九项目文件结构)
- [十、执行进度追踪表](#十执行进度追踪表)

---

## 一、项目确认

### 选题

**基于深度学习的⼤学⽣⼼理健康 AI 评估系统**

### 选题理由

1. 教育部明确要求高校每学期开展心理健康普查，场景真实，非凭空捏造
2. SCL-90 / SDS / SAS 等量表题目和计分规则公开透明，可完整落地
3. DeepSeek + 小米 MiMo 双引擎大模型 API，文本分析+多模态全覆盖
4. 用户闭环完整：注册 → 测评 → AI分析 → 报告 → 历史趋势 → 预警

### 核心闭环

```
注册登录 → 心理量表测评(SCL-90/SDS/SAS) → 即时结果+雷达图
    ↓
心情日记(文字/语音/绘画/自拍) → AI情感分析 → 情感标签+建议
    ↓
AI 心理伴侣对话 → AI 冥想引导 → AI 音乐推荐
    ↓
综合评估报告(量表+日记+历史趋势) → 预警标记(管理员)
    ↓
复测对比 → 心理健康趋势追踪
```

---

## 二、技术架构

```
┌─────────────────────────────────────────────────────────┐
│                  前端 Vue3 + Element Plus                 │
│  Vite 构建 | 路由 Vue Router | 状态 Pinia | 图表 ECharts  │
│                     Axios HTTP Client                     │
└──────────────────────┬──────────────────────────────────┘
                       │ REST API (JSON + JWT Token)
┌──────────────────────▼──────────────────────────────────┐
│                 后端 Spring Boot 3                        │
│  Controller → Service → Mapper(MyBatis-Plus) → MySQL     │
│  用户服务 │ 量表服务 │ 测评服务 │ 日记服务 │ 报告服务      │
│  JWT 认证 │ 角色鉴权 │ 预警规则 │ 数据统计                │
└──────────┬───────────────────────────────┬──────────────┘
           │                               │
           │ 本地文件存储                    │ HTTP RestTemplate
           │ (头像)                          │
           │                               │
┌──────────▼───────────┐  ┌────────────────▼──────────────────────────┐
│      MySQL 8.0       │  │          大模型 API（双引擎）              │
│  user / scale /      │  │  ┌─────────────────┬────────────────────┐ │
│  question / diary /  │  │  │  DeepSeek (文本) │  MiMo (多模态)      │ │
│  chat / meditation / │  │  │  deepseek-chat   │  mimo-v2-omni       │ │
│  music / alert       │  │  │  ·情感分析       │  ·绘画图像分析      │ │
└──────────────────────┘  │  │  ·心理伴侣对话   │  ·表情自拍分析      │ │
                          │  │  ·量表AI解读     │                    │ │
                          │  │  ·冥想引导生成   │                    │ │
                          │  │  ·音乐推荐       │                    │ │
                          │  └─────────────────┴────────────────────┘ │
                          └──────────────────────────────────────────┘
```

### 端口分配

| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL | 3306 | 数据库 |
| Spring Boot | 8080 | 主 API + 直调大模型 |
| Vue3 开发服务器 | 5173 | 前端热更新 |

---

## 三、完整页面清单（31 页）

### 3.1 学生端（21 页）

#### P1 · 登录页 `/login`
- Logo + 系统标题 "AI 心理评估系统"
- 用户名 + 密码输入框
- 登录按钮 + "没有账号？去注册" 链接
- 登录失败：红字提示 "用户名或密码错误"
- 登录成功：跳转首页，全局存储 JWT Token

#### P2 · 注册页 `/register`
- 用户名、密码、确认密码、学号、姓名
- 学院下拉选择（计算机/数理/生环/教育/商学/法学/文学...）
- 年级下拉（大一/大二/大三/大四/研一/研二/研三）
- 性别单选框
- 注册按钮 → 成功后跳转登录页

#### P3 · 首页 `/home`
- 左侧导航栏（Logo + 菜单）
- 欢迎卡片："你好，xxx" + 当前日期 + 天气式心情图标
- 快捷入口卡片组：去测评 / 写日记 / 看报告
- 最近一次测评摘要（量表名 + 时间 + 总评分）
- 最近一条日记摘要（前 50 字 + 情感标签）
- 心理健康小贴士（静态/随机）

#### P4 · 个人中心 `/profile`
- 头像（支持上传裁剪）
- 基本信息展示：用户名、学号、姓名、学院、年级、邮箱、手机
- 编辑按钮 → P5
- 修改密码按钮 → P6

#### P5 · 编辑资料 `/profile/edit`
- 表单：昵称、邮箱、手机号、头像上传
- 保存 / 取消按钮

#### P6 · 修改密码 `/profile/password`
- 旧密码、新密码、确认新密码
- 保存按钮

#### P7 · 量表列表 `/scale/list`
- 量表卡片列表（每个卡片：标题 + 简介 + 题目数 + 预计耗时）
  - SCL-90 症状自评量表（90题，~15min）
  - SDS 抑郁自评量表（20题，~5min）
  - SAS 焦虑自评量表（20题，~5min）
- 每个卡片有 "开始测评" 按钮
- 已完成的量表显示最近一次得分和日期

#### P8 · 量表答题 `/scale/answer/:scaleId`
- 顶部：量表标题 + 进度条（已答/总题）
- 题目卡片（每次显示 1 题，翻页切换）
- 选项按钮（1-5 级 Likert 量表，大按钮点击）
- "上一题" / "下一题" 按钮
- 最后一题显示 "提交" 按钮
- 未全部作答提示 "还有 x 题未答"
- 提交确认弹窗

#### P9 · 量表结果 `/scale/result/:recordId`
- 总分 + 等级（正常/轻度/中度/重度）彩色标签
- 各维度得分（ECharts 雷达图）
  - SCL-90：躯体化、强迫、人际敏感、抑郁、焦虑、敌对、恐怖、偏执、精神病性、其他
  - SDS：精神情感、躯体障碍、精神运动、抑郁心理
  - SAS：焦虑情绪、植物神经、运动紧张、焦虑思维
- 各维度分数表格 + 等级标注
- "查看历史趋势" 按钮 → P10
- "返回量表列表" 按钮

#### P10 · 量表历史 `/scale/history/:scaleId`
- 选择量表类型（SCL-90 / SDS / SAS）
- ECharts 折线图：历次总分趋势
- ECharts 折线图：各维度得分趋势（可切换维度）
- 历次测评列表（日期 + 总分 + 等级标签）
- 点击某条记录 → 跳转到 P9 查看详情

#### P11 · 心情日记列表 `/diary`
- 日记卡片流（时间线样式）
- 每条卡片：日期 + 前 80 字预览 + 情感标签（积极/中性/消极）+ 😊😐😞 表情
- 情感筛选标签栏：全部 / 😊积极 / 😐中性 / 😞消极
- 右上角 "写日记" 按钮 → P12
- 点击卡片 → P13

#### P12 · 写日记 `/diary/write`
- 日期（默认今天）
- 标题输入框
- 正文富文本编辑区（至少 100 字，字数计数）
- "AI 分析" 开关（默认开启）
- 提交按钮 → 调用 AI 引擎 → 跳转到 P13 查看结果

#### P13 · 日记详情 `/diary/:id`
- 标题 + 日期 + 正文
- AI 情感分析结果卡片：
  - 情感分类标签（积极/中性/消极）+ 置信度百分比
  - 情感极性分数（-1 到 +1 的进度条）
  - 关键词提取（标签云展示）
  - 一段 AI 生成的共情回应/建议文本
- "返回日记列表" 按钮

#### P14 · 综合评估报告 `/report`
- 报告标题 "心理健康综合评估报告"
- 生成日期
- 第一部分：基本信息（姓名、学院、测评次数）
- 第二部分：最近一次量表结果摘要（多量表并列）
- 第三部分：历史趋势分析（总分折线图 + 维度对比）
- 第四部分：情感分析总结（日记情感分布饼图 + 词云）
- 第五部分：综合建议（基于规则模板 + AI 生成）
- "导出 PDF" 按钮

### 3.2 管理员端（10 页）

#### P15 · 管理员登录 `/admin/login`
- 独立登录页（管理员入口）
- 登录后进入管理后台

#### P16 · 管理后台首页 `/admin/dashboard`
- 数据概览卡片：总用户数 / 今日测评数 / 预警人数 / 活跃用户
- ECharts 图表：近 30 天测评趋势折线图
- ECharts 图表：量表分布饼图（SCL-90 / SDS / SAS）
- ECharts 图表：情感分布柱状图（积极/中性/消极）
- 最近预警列表

#### P17 · 用户管理 `/admin/users`
- 搜索栏（用户名/学号/姓名 + 学院筛选 + 年级筛选）
- 用户表格：头像、用户名、学号、姓名、学院、年级、测评次数、最近测评时间、状态
- 操作：查看详情 / 启用 / 禁用
- 分页

#### P18 · 学生详情 `/admin/users/:userId`
- 基本信息展示
- 该学生所有测评记录列表
- 该学生所有日记列表
- 该学生历史趋势图（同 P10 但管理员视角）
- "标记风险" / "解除风险" 按钮

#### P19 · 量表管理 `/admin/scales`
- 量表列表表格：名称、题目数、维度数、状态（启用/停用）
- 操作：编辑量表信息 / 管理题目 / 启用停用
- "新建量表" 按钮

#### P20 · 题目管理 `/admin/scales/:scaleId/questions`
- 题目列表表格（分页）：序号、题目内容、所属维度、选项
- 操作：编辑 / 删除
- "添加题目" 按钮
- "导入题目" 按钮（Excel 批量导入）

#### P21 · 预警中心 `/admin/alerts`
- 筛选栏：风险等级（全部/低/中/高）+ 学院 + 日期范围
- 预警列表表格：学生姓名、学号、学院、量表/日记来源、风险等级（彩色标签）、触发时间
- 点击查看详情
- 每条记录可标记 "已处理" / "已忽略"

#### P22 · 预警详情 `/admin/alerts/:alertId`
- 触发预警的原始数据（量表分数 / 日记内容）
- 学生基本信息 + 历史测评记录
- 处理备注输入框
- "已处理" / "已忽略" 按钮

#### P23 · 报告模板 `/admin/reports/template`
- 报告模板编辑器（富文本 + 变量占位符）
  - 变量列表：{{姓名}} {{量表分数}} {{维度得分}} {{情感标签}} {{建议}}
- 预览功能

#### P24 · 系统设置 `/admin/settings`
- 预警阈值配置：
  - SCL-90 总分预警线（默认 160）
  - SDS 总分预警线（默认 53）
  - SAS 总分预警线（默认 50）
  - 情感消极连续天数预警（默认 3 天）
- 保存按钮

---

### 页面总数统计

| 端 | 页面数 | 页号 |
|----|--------|------|
| 学生端 | 14 个 | P1-P14 |
| 管理员端 | 10 个 | P15-P24 |
| **合计** | **24 页** | |

---

## 四、数据库设计

### 4.1 数据表清单（8 张表）

#### 表1：user（用户表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| username | VARCHAR(50) UNIQUE | 用户名 |
| password | VARCHAR(255) | BCrypt 加密 |
| student_no | VARCHAR(20) | 学号 |
| real_name | VARCHAR(20) | 真实姓名 |
| gender | TINYINT | 0女 1男 |
| college | VARCHAR(50) | 学院 |
| grade | VARCHAR(20) | 年级 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机 |
| avatar | VARCHAR(255) | 头像路径 |
| role | TINYINT | 0学生 1管理员 |
| status | TINYINT | 0禁用 1正常 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 表2：scale（量表表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| name | VARCHAR(100) | 量表名称 |
| description | TEXT | 量表简介 |
| instruction | TEXT | 指导语 |
| question_count | INT | 题目数 |
| dimension_count | INT | 维度数 |
| estimated_time | INT | 预计耗时(分钟) |
| status | TINYINT | 0停用 1启用 |
| create_time | DATETIME | 创建时间 |

#### 表3：dimension（维度表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| scale_id | BIGINT FK | 所属量表 |
| name | VARCHAR(50) | 维度名称 |
| sort_order | INT | 排序 |

#### 表4：question（题目表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| scale_id | BIGINT FK | 所属量表 |
| dimension_id | BIGINT FK | 所属维度 |
| content | VARCHAR(500) | 题目内容 |
| sort_order | INT | 题号 |
| options | VARCHAR(500) | 选项JSON |

#### 表5：scale_record（测评记录表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| user_id | BIGINT FK | 用户 |
| scale_id | BIGINT FK | 量表 |
| total_score | DECIMAL(6,2) | 总分 |
| level | TINYINT | 0正常 1轻度 2中度 3重度 |
| dimension_scores | JSON | 各维度得分 |
| answers | JSON | 原始答案 |
| create_time | DATETIME | 测评时间 |

#### 表6：diary（日记表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| user_id | BIGINT FK | 用户 |
| title | VARCHAR(200) | 标题 |
| content | TEXT | 正文 |
| sentiment | VARCHAR(10) | positive/neutral/negative |
| sentiment_score | DECIMAL(4,3) | 情感分数(-1~1) |
| keywords | VARCHAR(500) | AI提取关键词JSON |
| suggestion | TEXT | AI生成建议 |
| create_time | DATETIME | 写作时间 |

#### 表7：alert（预警表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| user_id | BIGINT FK | 用户 |
| source_type | VARCHAR(20) | scale/diary |
| source_id | BIGINT | 来源记录ID |
| risk_level | TINYINT | 1低 2中 3高 |
| reason | VARCHAR(500) | 触发原因 |
| status | TINYINT | 0待处理 1已处理 2已忽略 |
| handler_id | BIGINT | 处理人 |
| handle_note | VARCHAR(500) | 处理备注 |
| create_time | DATETIME | 触发时间 |

#### 表8：system_config（系统配置表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| config_key | VARCHAR(50) UNIQUE | 配置键 |
| config_value | VARCHAR(500) | 配置值 |
| description | VARCHAR(200) | 说明 |

---

## 五、后端 API 设计

### 5.1 用户模块 `/api/user`

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/user/register | 注册 | 无 |
| POST | /api/user/login | 登录，返回 JWT | 无 |
| GET | /api/user/info | 获取当前用户信息 | JWT |
| PUT | /api/user/info | 更新个人资料 | JWT |
| PUT | /api/user/password | 修改密码 | JWT |
| POST | /api/user/avatar | 上传头像 | JWT |

### 5.2 量表模块 `/api/scale`

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | /api/scale/list | 量表列表 | JWT(学生) |
| GET | /api/scale/{id} | 量表详情(含题目) | JWT(学生) |
| POST | /api/scale/record | 提交测评答案 | JWT(学生) |
| GET | /api/scale/record/{id} | 测评结果详情 | JWT(学生) |
| GET | /api/scale/record/history/{scaleId} | 某量表历史记录 | JWT(学生) |
| GET | /api/scale/record/recent | 最近测评摘要 | JWT(学生) |

### 5.3 日记模块 `/api/diary`

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/diary | 创建日记(含AI分析) | JWT(学生) |
| GET | /api/diary/list | 日记列表(支持情感筛选) | JWT(学生) |
| GET | /api/diary/{id} | 日记详情 | JWT(学生) |
| DELETE | /api/diary/{id} | 删除日记 | JWT(学生) |

### 5.4 报告模块 `/api/report`

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | /api/report/overview | 综合评估数据 | JWT(学生) |
| GET | /api/report/export | 导出报告PDF | JWT(学生) |

### 5.5 管理员模块 `/api/admin`

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/admin/login | 管理员登录 | 无 |
| GET | /api/admin/dashboard | 数据大屏 | JWT(管理员) |
| GET | /api/admin/users | 用户列表(分页+搜索) | JWT(管理员) |
| GET | /api/admin/users/{id} | 用户详情 | JWT(管理员) |
| PUT | /api/admin/users/{id}/status | 启用/禁用 | JWT(管理员) |
| GET | /api/admin/scales | 量表管理列表 | JWT(管理员) |
| PUT | /api/admin/scales/{id} | 编辑量表信息 | JWT(管理员) |
| GET | /api/admin/scales/{id}/questions | 题目列表 | JWT(管理员) |
| POST | /api/admin/scales/{id}/questions | 添加题目 | JWT(管理员) |
| PUT | /api/admin/questions/{id} | 编辑题目 | JWT(管理员) |
| DELETE | /api/admin/questions/{id} | 删除题目 | JWT(管理员) |
| GET | /api/admin/alerts | 预警列表 | JWT(管理员) |
| GET | /api/admin/alerts/{id} | 预警详情 | JWT(管理员) |
| PUT | /api/admin/alerts/{id} | 处理预警 | JWT(管理员) |
| GET | /api/admin/settings | 获取配置 | JWT(管理员) |
| PUT | /api/admin/settings | 更新配置 | JWT(管理员) |

**API 总数：32 个接口**

---

## 六、AI 引擎设计

### 6.1 双引擎架构

| 引擎 | 模型 | 协议 | 用途 |
|------|------|------|------|
| **DeepSeek** | `deepseek-chat` | OpenAI 兼容 | 文本：情感分析、AI对话、量表解读、冥想引导、音乐推荐、综合建议 |
| **小米 MiMo** | `mimo-v2-omni` | Anthropic Messages | 多模态：绘画图像分析、表情自拍分析 |

### 6.2 AI 功能清单（7 项已全部实现）

| # | 功能 | 引擎 | 触发页面 | 对应 API |
|---|------|------|----------|----------|
| 1 | 文本情感分析 | DeepSeek | P12 写日记 | `AiService.analyzeSentiment()` |
| 2 | AI 量表解读 | DeepSeek | P29 AI解读 | `AiService.interpretScale()` |
| 3 | AI 心理伴侣 | DeepSeek | P28 对话 | `AiService.chat()` |
| 4 | AI 冥想引导 | DeepSeek | P30 冥想 | `AiService.generateMeditation()` |
| 5 | AI 音乐推荐 | DeepSeek | P31 音乐 | `AiService.recommendMusic()` |
| 6 | 绘画图像分析 | MiMo | P25 绘画 | `AiService.analyzeDrawing()` |
| 7 | 表情自拍分析 | MiMo | P27 自拍 | `AiService.analyzeExpression()` |

### 6.3 调用流程（文本类）

```
前端 → Spring Boot Controller → AiService.callDeepSeekText()
    → RestTemplate POST https://api.deepseek.com/v1/chat/completions
    → Authorization: Bearer sk-xxx
    → 返回 JSON → Spring Boot 解析 → 返回前端
```

### 6.4 调用流程（多模态）

```
前端 → Canvas/摄像头采集 base64 → Spring Boot Controller
    → AiService.callMiMoVision()
    → RestTemplate POST https://api.xiaomimimo.com/anthropic/v1/messages
    → x-api-key + anthropic-version headers
    → Content: [image base64, text prompt]
    → 返回 JSON → Spring Boot 解析 → 返回前端
```

### 6.5 AiService 核心架构

```java
@Service
public class AiService {
    // 文本AI → DeepSeek (OpenAI协议)
    analyzeSentiment()     → callDeepSeek()
    interpretScale()       → callDeepSeek()
    chat()                 → callDeepSeekChat()
    generateMeditation()   → callDeepSeek()
    recommendMusic()       → callDeepSeek()
    generateReportAdvice() → callDeepSeekText()

    // 多模态AI → MiMo (Anthropic协议)
    analyzeDrawing()       → callMiMoVision()
    analyzeExpression()    → callMiMoVision()
}
```

---

## 七、完整开发执行计划（9 阶段 47 步）

每个步骤标明对应的课程交付物和文档章节。

---

### 阶段 0：项目初始化与环境搭建（步骤 0.1~0.6） ✅ 已完成

- [x] **0.1** 创建项目根目录结构
  - `backend/` Spring Boot 项目
  - `frontend/` Vue3 项目
  - `database/` SQL 文件
  - 对应交付物：**6-项目源代码**

- [x] **0.2** 初始化 Spring Boot 项目
  - Spring Boot 3.2.5 + MyBatis-Plus 3.5.6 + MySQL + JWT (jjwt 0.12.5) + Lombok 1.18.38
  - 配置 application.yml（端口 8080，MySQL密码 123456，DeepSeek + MiMo 双API）
  - 启动验证：`http://localhost:8080` ✅

- [x] **0.3** 初始化 Vue3 前端项目
  - Vite 8 + Vue 3 + Element Plus + Vue Router + Pinia + ECharts + Axios
  - Vite 代理 `/api` → `http://localhost:8080`
  - 启动验证：`http://localhost:5173` ✅

- [x] **0.4** ~~Python Flask~~ → 改为 Spring Boot 直调大模型 API
  - `AiService.java` 直接通过 RestTemplate 调用 DeepSeek + MiMo
  - 无需启动额外服务 ✅

- [x] **0.5** 创建 MySQL 数据库 `mental_health` + 执行建表 SQL（11 张表）

- [x] **0.6** 准备种子数据
  - SCL-90 量表（90 题 + 10 维度 + 计分规则）
  - SDS 量表（20 题 + 4 维度 + 计分规则）
  - SAS 量表（20 题 + 4 维度 + 计分规则）
  - 管理员账号（admin/admin123）
  - 测试学生账号（test/123456）

> **阶段 0 产出**：两个可运行的项目 + 数据库(11张表) + 140题种子数据

---

### 阶段 1：用户系统（步骤 1.1~1.7） ✅ 已完成

> 对应课程报告章节：**3.1 系统目标用户** / **3.2 用例图**
> 对应页面：**P1 P2 P3 P4 P5 P6**

- [x] **1.1** 后端-用户注册接口 `POST /api/user/register`
- [x] **1.2** 后端-用户登录接口 `POST /api/user/login` → JWT Token
- [x] **1.3** 后端-JWT 拦截器 `LoginInterceptor` + ThreadLocal
- [x] **1.4** 后端-用户信息接口 `GET/PUT /api/user/info` + `PUT /api/user/password`
- [x] **1.5** 前端-登录页 **P1** + 注册页 **P2**（Element Plus 表单）
- [x] **1.6** 前端-首页布局 **P3**（侧栏菜单 + 欢迎卡片 + 快捷入口）
- [x] **1.7** 前端-个人中心 **P4** + 编辑资料 **P5** + 修改密码 **P6**

> **阶段 1 产出**：6 个 API + 6 个页面，前后端完整打通

---

### 阶段 2：量表测评（步骤 2.1~2.6） ✅ 已完成

> 对应课程报告章节：**3.3 功能模块** / **5.1 主要模块算法** / **5.2 数据库设计**
> 对应页面：**P7 P8 P9 P10 P29**

- [x] **2.1** 后端-量表列表 + 量表详情（130题全部可用）
- [x] **2.2** 后端-提交测评（按维度汇总计分 + 等级判定）
- [x] **2.3** 后端-测评结果 + 历史记录
- [x] **2.4** 前端-量表列表页 **P7**（3个量表卡片）
- [x] **2.5** 前端-答题页 **P8**（单题切换 + 进度条 + 5级选项）
- [x] **2.6** 前端-结果页 **P9**（雷达图 + 维度表） + 历史趋势 **P10**（折线图）
- [x] **2.7** 前端-AI 智能解读 **P29**（DeepSeek API 生成）

> **阶段 2 产出**：7 个 API + 5 个页面，完整量表测评+AI解读链路

---

### 阶段 3：AI 全功能（步骤 3.1~3.8） ✅ 已完成

> 对应课程报告章节：**2.1 技术栈说明（AI 部分）** / **4.2 系统核心模块**
> 对应页面：**P11 P12 P13 P25 P26 P27 P28 P30 P31 P14**

- [x] **3.1** AiService 双引擎架构
  - DeepSeek `deepseek-chat`（OpenAI 协议）→ 文本类 AI
  - MiMo `mimo-v2-omni`（Anthropic 协议）→ 多模态 AI
  - Spring Boot RestTemplate 直调，无中间层

- [x] **3.2** 文本日记 AI 分析 `POST /api/diary`
  - DeepSeek 情感分析 → sentiment + score + emotion_type + keywords + suggestion
  - 支持 text/voice/drawing/selfie 四种类型

- [x] **3.3** 日记 CRUD `POST /api/diary` + `GET /api/diary/list` + `GET /api/diary/{id}`

- [x] **3.4** AI 心理伴侣对话 `POST /api/chat` → DeepSeek Chat（System Prompt 心理师角色）

- [x] **3.5** AI 冥想引导 `POST /api/meditate` → DeepSeek 生成（主题+脚本+呼吸模式）

- [x] **3.6** AI 音乐推荐 `POST /api/music` → DeepSeek 生成（歌单+推荐理由+音乐治疗知识）

- [x] **3.7** 前端页面
  - 日记列表 **P11** + 写日记 **P12** + 日记详情 **P13**（时间线+情感筛选）
  - 语音日记 **P26**（Web Speech API + AI 分析）
  - 绘画心情 **P25**（Canvas + MiMo 多模态分析）
  - 表情打卡 **P27**（摄像头 + MiMo 表情分析）
  - AI 心理伴侣 **P28**（对话气泡 + 流式）
  - AI 冥想 **P30**（主题+呼吸动画+引导词）
  - AI 音乐 **P31**（表格展示+网易云外链）

- [x] **3.8** 综合报告 `GET /api/report/overview`
  - 量表汇总 + 历史趋势 + 日记情感统计 + AI 建议

> **阶段 3 产出**：8 个 API + 10 个页面，7 种 AI 能力全部可用

---

### 阶段 4：综合报告（步骤 4.1~4.2）

> 对应课程报告章节：**6 系统实现（报告部分）**
> 对应页面：**P14**

- [ ] **4.1** 后端-报告数据聚合 `GET /api/report/overview`
  - 聚合：最近量表结果 + 历史趋势 + 日记情感统计 + 词云数据
  - 调用 AI 引擎 `POST /ai/report/advice` 生成综合建议

- [ ] **4.2** 前端-综合报告页 **P14**
  - 基本信息区 + 量表摘要区
  - ECharts 趋势折线图 + 情感分布饼图 + 关键词词云
  - AI 综合建议卡片
  - "导出 PDF" 按钮（调用后端接口）

> **阶段 4 产出**：综合报告页面 + PDF 导出

---

### 阶段 5：管理员后台（步骤 5.1~5.6）

> 对应课程报告章节：**3.1 系统目标用户（管理员角色）**
> 对应页面：**P15 P16 P17 P18 P19 P20 P21 P22 P23 P24**

- [ ] **5.1** 后端-管理员登录 + 所有 `/api/admin/*` 接口
  - 数据看板统计（用户数、测评数、预警数、活跃度）
  - 用户管理（分页、搜索、筛选、状态切换）
  - 量表管理（CRUD + 题目管理 + 启用停用）
  - 预警管理（列表、详情、处理）

- [ ] **5.2** 前端-管理员登录 **P15** + 数据看板 **P16**
  - ECharts 大屏（测评趋势 + 量表分布 + 情感分布 + 预警列表）

- [ ] **5.3** 前端-用户管理 **P17** + 学生详情 **P18**
  - 表格 + 分页 + 搜索 + 筛选
  - 学生详情：测评记录 + 日记 + 趋势图 + 风险标记

- [ ] **5.4** 前端-量表管理 **P19** + 题目管理 **P20**
  - CRUD 表单 + 批量导入（Excel）

- [ ] **5.5** 前端-预警中心 **P21** + 预警详情 **P22**
  - 表格 + 筛选 + 处理操作

- [ ] **5.6** 前端-报告模板 **P23** + 系统设置 **P24**

> **阶段 5 产出**：完整管理员后台

---

### 阶段 6：联调与优化（步骤 6.1~6.4）

- [ ] **6.1** 全接口联调
  - 前端 axios 统一封装（baseURL + 拦截器 + 错误处理）
  - 逐页面走通完整流程

- [ ] **6.2** 前端细节优化
  - 全局 Loading + 空状态 + 错误提示
  - 响应式布局（至少 1366px+ 完美呈现）
  - 表单校验规则完善

- [ ] **6.3** 后端细节优化
  - 统一响应格式 `{ code, message, data }`
  - 全局异常处理
  - 日志记录

- [ ] **6.4** 数据完整性检查
  - 所有量表题目正确 + 计分规则验证
  - AI 情感分析准确度抽检

> **阶段 6 产出**：完整的可运行系统

---

### 阶段 7：文档撰写（按课程交付物顺序）

> 对应所有 5 份 Word 文档

- [ ] **7.1** 选题方向说明（基于项目确认内容）
  - 选题理由 / 技术可行性 / 预期成果

- [ ] **7.2** 文献综述（≥10 篇）
  - 主题一：大学生心理健康评估方法
  - 主题二：AI/NLP 在心理评估中的应用
  - 主题三：中文文本情感分析技术
  - 按文献综述要求.doc 格式排版

- [ ] **7.3** 外文翻译
  - 选一篇英文论文（心理健康 + AI 方向）
  - 中文译文 + 英文原文
  - 按外文翻译格式要求.docx 格式排版

- [ ] **7.4** 课程实践报告（附件一模板）
  - 1 绪论 → 2 相关技术 → 3 需求分析 → 4 概要设计 → 5 详细设计 → 6 系统实现 → 7 测试分析 → 8 结论展望
  - 引用文献综述中的参考文献
  - 系统截图（全部 24 个页面插图）
  - 数据库 ER 图 + 表结构

- [ ] **7.5** 原创性代码清单
  - 自写 Java 后端核心代码
  - 自写 Vue 前端核心组件
  - 自写 Python AI 引擎代码
  - 按原创性代码清单模板.doc 格式

> **阶段 7 产出**：5 份 Word 文档

---

### 阶段 8：答辩准备

- [ ] **8.1** 答辩 PPT
  - 封面 → 选题背景 → 技术架构 → 核心功能 → 系统演示（截图/录屏）→ 创新点（AI+心理）→ 总结展望
  - 约 15 页

- [ ] **8.2** 准备演示流程
  - 学生端：注册→登录→SCL-90测评→查看结果→写日记(AI分析)→查看报告
  - 管理员端：登录→数据看板→预警中心
  - 提前录屏备份

- [ ] **8.3** 准备常见问题应答
  - "AI 分析准确度如何？"
  - "量表计分规则依据是什么？"
  - "预警机制怎么防止误报？"

> **阶段 8 产出**：答辩 PPT + 演示准备

---

### 阶段 9：最终提交

- [ ] **9.1** 打包项目源代码 `source-code.rar`
- [ ] **9.2** 上传至 FTP `10.132.219.5:7853` → `2025-2026(2)Web应用开发综合实践课程作业`
- [ ] **9.3** 检查 5 份文档 + PPT 完整性
- [ ] **9.4** 提交确认

> **阶段 9 产出**：全部材料提交完成

---

## 八、课程交付物对应关系

| 交付物 | 对应阶段 | 核心内容来源 |
|--------|----------|-------------|
| 1-选题方向说明 | 阶段 7.1 | 项目确认 |
| 2-文献综述 | 阶段 7.2 | 心理健康评估 + AI情感分析文献 |
| 3-外文翻译 | 阶段 7.3 | 英文论文（AI+心理方向） |
| 4-课程实践报告 | 阶段 7.4 | 阶段1-6 的全部开发工作 |
| 5-原创性代码清单 | 阶段 7.5 | 后端/前端/AI引擎核心代码 |
| 6-项目源代码 | 阶段 9.1 | 全部项目文件 |
| 7-Web应用系统 | 阶段 6 | 可运行系统 |
| 8-答辩PPT | 阶段 8.1 | 系统截图 + 演示 |
| 9-FTP上传 | 阶段 9.2 | 源代码压缩包 |

---

## 九、项目文件结构

```
web_comprehensive/
├── PROJECT_PLAN.md                  ← 本文件（全流程执行文档）
├── 01-选题方向说明.doc
├── 02-文献综述.doc
├── 03-外文翻译.doc
├── 04-课程实践报告.doc
├── 05-原创性代码清单.doc
├── 06-答辩PPT.ppt
├── source-code.rar                  ← 最终打包
│
├── backend/                         ← Spring Boot 3
│   ├── pom.xml
│   └── src/main/java/com/mental/
│       ├── MentalApplication.java
│       ├── config/        (JWT, CORS, MyBatis)
│       ├── controller/    (User, Scale, Diary, Report, Admin)
│       ├── service/       (业务逻辑)
│       ├── mapper/        (MyBatis 接口)
│       ├── entity/        (实体类)
│       ├── dto/           (请求/响应对象)
│       └── common/        (统一响应, 异常处理)
│
├── frontend/                        ← Vue3 + Element Plus
│   ├── package.json
│   └── src/
│       ├── App.vue
│       ├── router/index.js
│       ├── stores/          (Pinia)
│       ├── views/           (31个页面组件)
│       ├── components/      (公共组件)
│       ├── api/             (axios封装)
│       └── utils/           (工具函数)
│
├── database/
│   ├── schema.sql           (11张表)
│   └── seed.sql             (3量表140题+2用户)
│
├── 需求文档/                         ← 原始课程文件
│   ├── Web应用开发综合实践教学及期末考核要求.doc
│   ├── 附件一：报告模版.doc
│   ├── 文献综述要求.doc
│   ├── 外文翻译格式要求.docx
│   └── 《Web应用开发综合实践》原创性代码清单模板.doc
│
└── wzuthesis/                       ← LaTeX 模板（参考）
```

---

## 十、执行进度追踪表

### 10.1 总体进度

| 阶段 | 名称 | 步骤数 | 状态 | 开始日期 | 完成日期 |
|------|------|--------|------|----------|----------|
| 0 | 环境搭建 | 6 | ✅ 完成 | 5/22 | 5/22 |
| 1 | 用户系统 | 7 | ✅ 完成 | 5/22 | 5/22 |
| 2 | 量表测评 | 7 | ✅ 完成 | 5/22 | 5/22 |
| 3 | AI 全功能 | 8 | ✅ 完成 | 5/22 | 5/22 |
| 4 | 综合报告 | 1 | ✅ 完成 | 5/22 | 5/22 |
| 5 | 管理员后台 | 6 | ⬜ 待开始 | | |
| 6 | 联调优化 | 4 | ⬜ 待开始 | | |
| 7 | 文档撰写 | 5 | ⬜ 待开始 | | |
| 8 | 答辩准备 | 3 | ⬜ 待开始 | | |
| 9 | 最终提交 | 4 | ⬜ 待开始 | | |

### 10.2 页面完成追踪

| 页号 | 页面名称 | 所属阶段 | 状态 |
|------|----------|----------|------|
| P1 | 登录页 | 阶段1 | ✅ |
| P2 | 注册页 | 阶段1 | ✅ |
| P3 | 首页 | 阶段1 | ✅ |
| P4 | 个人中心 | 阶段1 | ✅ |
| P5 | 编辑资料 | 阶段1 | ✅ |
| P6 | 修改密码 | 阶段1 | ✅ |
| P7 | 量表列表 | 阶段2 | ✅ |
| P8 | 量表答题 | 阶段2 | ✅ |
| P9 | 量表结果 | 阶段2 | ✅ |
| P10 | 量表历史 | 阶段2 | ✅ |
| P11 | 日记列表 | 阶段3 | ✅ |
| P12 | 写日记 | 阶段3 | ✅ |
| P13 | 日记详情 | 阶段3 | ✅ |
| P14 | 综合报告 | 阶段3 | ✅ |
| P15 | 管理员登录 | 阶段5 | ⬜ |
| P16 | 数据看板 | 阶段5 | ⬜ |
| P17 | 用户管理 | 阶段5 | ⬜ |
| P18 | 学生详情 | 阶段5 | ⬜ |
| P19 | 量表管理 | 阶段5 | ⬜ |
| P20 | 题目管理 | 阶段5 | ⬜ |
| P21 | 预警中心 | 阶段5 | ⬜ |
| P22 | 预警详情 | 阶段5 | ⬜ |
| P23 | 报告模板 | 阶段5 | ⬜ |
| P24 | 系统设置 | 阶段5 | ⬜ |
| P25 | 绘画心情 | 阶段3 | ✅ |
| P26 | 语音日记 | 阶段3 | ✅ |
| P27 | 表情打卡 | 阶段3 | ✅ |
| P28 | AI 心理伴侣 | 阶段3 | ✅ |
| P29 | AI 测评解读 | 阶段3 | ✅ |
| P30 | AI 冥想引导 | 阶段3 | ✅ |
| P31 | AI 音乐推荐 | 阶段3 | ✅ |

### 10.3 API 完成追踪

| 模块 | 接口数 | 状态 |
|------|--------|------|
| 用户模块 | 6 | ✅ |
| 量表模块 | 7 | ✅ |
| 日记模块 | 3 | ✅ |
| AI 对话 | 1 | ✅ |
| 冥想 | 1 | ✅ |
| 音乐 | 1 | ✅ |
| 报告模块 | 1 | ✅ |
| 管理员模块 | 14 | ⬜ |
| **合计已完成** | **20** | |
| **合计** | **34** | |

---

> **文件位置**：`D:\Desktop\word_project\my_homework\web_comprehensive\PROJECT_PLAN.md`
> **最后更新**：2026-05-22 17:00
