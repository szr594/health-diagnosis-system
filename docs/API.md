# API 与权限说明

所有响应统一为 `{ "code": 200, "message": "success", "data": {} }`。除登录、注册和公开健康检查外，请求需携带 `Authorization: Bearer <JWT>`。

角色包括 `PATIENT`、`DOCTOR` 和 `ADMIN`。服务端会同时检查角色和资源归属，不能只依赖前端隐藏按钮。

## 用户

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/user/register` | 公开、限流 | 注册患者账号 |
| POST | `/api/user/login` | 公开、限流 | 登录并取得 JWT |
| GET | `/api/user/info` | 登录用户 | 当前用户资料 |
| POST | `/api/user/update` | 登录用户 | 更新当前用户资料 |

## AI 预问诊

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/medical/ai/pre-diagnosis` | 登录用户、限流 | 创建或继续预问诊 |
| GET | `/api/medical/consultation/list` | 当前用户 | 当前用户问诊列表 |
| GET | `/api/medical/consultation/detail/{id}` | 资源所有者 | 问诊详情 |
| DELETE | `/api/medical/consultation/{id}` | 资源所有者 | 删除问诊记录 |
| GET | `/api/medical/session/{sessionKey}/history` | 会话所有者 | 多轮会话历史 |
| GET | `/api/medical/hot` | ADMIN | 热门问题聚合（可能包含敏感症状描述） |

## 预约与病历

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/appointment/book` | PATIENT | 创建预约 |
| GET | `/api/appointment/list` | 登录用户 | 仅返回角色有权查看的数据 |
| GET | `/api/appointment/detail/{id}` | 参与者或 ADMIN | 预约详情 |
| POST | `/api/appointment/confirm/{id}` | 对应 DOCTOR | 确认预约 |
| POST | `/api/appointment/complete/{id}` | 对应 DOCTOR | 完成预约 |
| POST | `/api/appointment/cancel/{id}` | 参与者 | 取消预约 |
| POST | `/api/medical-record/create` | DOCTOR | 创建病历 |
| GET | `/api/medical-record/list` | 登录用户 | 患者只看本人，医生只看本人创建 |
| GET | `/api/medical-record/detail/{id}` | 相关患者、医生或 ADMIN | 病历详情 |

科室和医生查询对登录用户开放；新增、修改和删除仅限 `ADMIN`。知识文档查询对登录用户开放，写操作仅限 `ADMIN`。

## 错误状态

| HTTP 状态 | 含义 |
| --- | --- |
| 400 | 参数或业务状态错误 |
| 401 | 未登录或令牌失效 |
| 403 | 角色或资源权限不足 |
| 404 | 资源不存在，或为避免泄露而隐藏无权访问的资源 |
| 409 | 唯一键或并发状态冲突 |
| 429 | 请求过于频繁 |
| 500 | 未处理的服务端错误 |

不要在日志、Issue 或演示数据中提交真实患者身份信息、联系方式、病史或 API Key。
