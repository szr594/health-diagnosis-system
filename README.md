# 大健康智能预问诊系统

[![CI](https://github.com/szr594/health-diagnosis-system/actions/workflows/ci.yml/badge.svg)](https://github.com/szr594/health-diagnosis-system/actions/workflows/ci.yml)

一个用于练习完整软件交付链路的个人全栈项目：用户输入症状后，系统结合医疗知识库检索与大语言模型生成结构化的预问诊建议，并提供用户、医生、预约、病历和知识库管理能力。

> **项目性质与边界**
>
> - 本项目由作者独立设计、开发和维护，属于个人工程实践，不是企业商用项目，也不代表企业实习经历。
> - 当前没有接入真实医疗机构、真实患者数据或生产流量；仓库中的数据均为虚构演示数据。
> - 输出仅用于技术演示和健康信息参考，不构成诊断或治疗建议，也不是医疗器械。

## 作者职责

作者在项目中承担产品梳理、系统设计、前后端开发、AI 服务集成、数据库设计、容器化和测试维护工作，具体包括：

- 设计 React、Spring Boot、FastAPI 三层服务架构和 REST API；
- 实现 JWT 鉴权、角色权限、预约挂号、电子病历和问诊记录；
- 实现基于 ChromaDB 与中文嵌入模型的知识检索，并调用 OpenAI 兼容的大模型接口；
- 编写 Docker Compose、Nginx 反向代理、自动化测试和 GitHub Actions；
- 处理跨域、接口限流、审计日志、资源归属校验与敏感配置外置。

## 当前状态

| 能力 | 状态 | 说明 |
| --- | --- | --- |
| React 用户界面 | 已实现 | 登录、注册、个人资料、预问诊、历史记录、知识库 |
| Spring Boot API | 已实现 | 用户、医生、科室、预约、病历、问诊和知识库接口 |
| FastAPI AI 服务 | 已实现 | RAG 检索、结构化输出、流式输出与失败兜底 |
| 容器化部署 | 已实现 | Nginx、前端、后端、AI、MySQL、Redis、ChromaDB |
| 自动化测试与 CI | 持续完善 | 覆盖关键权限、模型解析、前端组件和页面冒烟流程 |
| 公开线上演示 | 待启用 | 已提供 GitHub Pages 只读前端演示工作流；完整服务仍需云资源和独立的大模型密钥 |
| 真实业务试点 | 尚未进行 | 只允许使用模拟或充分脱敏的数据 |

## 系统架构

```text
Browser
  │
  ▼
Nginx / React ── /api ──▶ Spring Boot
                              │
                    ┌─────────┼─────────┐
                    ▼         ▼         ▼
                  MySQL     Redis    FastAPI
                                         │
                                  ┌──────┴──────┐
                                  ▼             ▼
                               ChromaDB    LLM endpoint
```

核心调用链：JWT 鉴权 → 参数与权限校验 → Redis 缓存 → Python AI 服务 → 知识检索 → 结构化生成 → 保存问诊记录。

## 系统截图

以下截图来自本仓库前端的实际运行页面；工作台与问诊页使用明确标注的虚构演示用户，不包含真实医疗数据。

| 登录 | 只读演示工作台 |
| --- | --- |
| ![登录页面](docs/images/login.png) | ![只读演示工作台](docs/images/dashboard-demo.png) |

![AI 预问诊页面](docs/images/consultation-demo.png)

- [页面操作演示视频（WebM）](docs/demo.webm)
- 合并到 `main` 并在仓库设置中启用 GitHub Pages 后，只读前端演示将发布到 `https://szr594.github.io/health-diagnosis-system/`。该演示只展示虚构数据，不连接真实后端。

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 前端 | React 19、TypeScript、Vite、Tailwind CSS、Axios |
| Java 后端 | Java 17、Spring Boot 3、Spring Security、MyBatis-Plus |
| AI 服务 | Python 3.11、FastAPI、LangChain、ChromaDB、Sentence Transformers |
| 数据与缓存 | MySQL 8、Redis 7 |
| 部署 | Docker Compose、Nginx |
| 测试 | JUnit 5、Mockito、pytest、Vitest、Playwright |

## 快速启动

### 前置条件

- Docker Engine 24+ 与 Docker Compose v2；
- 至少 8 GB 可用内存；
- 一个 OpenAI 兼容的大模型 API Key（默认示例使用 DeepSeek 接口）。

### 1. 配置环境变量

```bash
cp .env.example .env
```

编辑 `.env`，为数据库、JWT 和大模型配置独立密钥。不要把 `.env` 提交到 Git。可以用 `openssl rand -base64 32` 生成随机密钥。

### 2. 启动服务

```bash
docker compose up -d --build
docker compose ps
```

浏览器访问 `http://localhost:8080`。首次启动 AI 服务会下载嵌入模型，健康状态稳定前可能需要数分钟。

### 3. 停止服务

```bash
docker compose down
```

如需同时删除本地演示数据卷，明确确认数据不再需要后再运行 `docker compose down -v`。

## 本地开发

```bash
# 前端
cd frontend
npm ci
npm run dev

# Java 后端（需要 MySQL/Redis 或使用测试 profile）
cd backend
mvn spring-boot:run

# Python AI 服务
cd ai-service
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8001
```

## 测试

```bash
cd backend && mvn test
cd ai-service && pytest
cd frontend && npm ci && npm test -- --run && npm run build
cd frontend && npx playwright install chromium && npm run test:e2e
```

每次提交和 Pull Request 也会通过 GitHub Actions 执行构建、测试和基础依赖检查。

## 文档

- [API 与权限说明](docs/API.md)
- [部署与上线检查表](docs/DEPLOYMENT.md)
- [安全策略](SECURITY.md)
- [贡献与分支规范](CONTRIBUTING.md)
- [试点记录模板](docs/PILOT_TEMPLATE.md)

## 已知限制

- AI 输出可能不准确，必须保留免责声明和人工就医引导；
- 尚未完成医疗行业法规、等保、隐私影响和模型安全认证；
- 本地限流只适合单实例部署，多实例生产环境应在网关或 Redis 中统一限流；
- 当前没有公开 SLA、真实用户规模、线上可用率或商业交付数据；
- 提交历史较短，后续功能会通过 Issue、功能分支和 Pull Request 持续迭代。

## License

当前仓库未声明开源许可证。在许可证补充前，代码默认保留所有权利；如需复用，请先联系作者。
