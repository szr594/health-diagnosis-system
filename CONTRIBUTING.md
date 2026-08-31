# 贡献指南

## 工作流

1. 先创建 Issue，写清问题、验收标准和风险；
2. 从 `main` 创建短生命周期分支：`feat/*`、`fix/*`、`test/*`、`docs/*`；
3. 每个提交只表达一个逻辑变化，使用清晰的动词式提交说明；
4. Pull Request 关联 Issue，附测试结果、截图和回滚方式；
5. CI 通过并完成代码审查后再合并，禁止直接向 `main` 推送大批量代码。

## 完成定义

- 代码已格式化并通过 lint；
- 新增行为有自动化测试；
- API、环境变量和部署方式已更新文档；
- 不包含密钥、真实个人信息或未授权医疗数据；
- 用户可见改动附真实截图，不使用生成图冒充产品截图。

## 提交示例

```text
feat(frontend): add consultation history filter
fix(backend): enforce appointment ownership on detail endpoint
test(ai): cover malformed model output fallback
docs: document production environment variables
```
