# 部署与上线检查表

此配置提供可复现的容器化部署基线，不代表已经满足医疗行业生产合规要求。

## 部署前

- [ ] 从 `.env.example` 创建 `.env`，替换全部占位值；
- [ ] JWT 密钥使用至少 32 字节的随机值；
- [ ] MySQL root、应用用户和 Redis 密码互不复用；
- [ ] `CORS_ALLOWED_ORIGINS` 只包含实际 HTTPS 域名；
- [ ] 大模型 Key 使用独立项目和限额，禁止写入镜像或仓库；
- [ ] 使用模拟或完成合法授权与脱敏的数据；
- [ ] 配置 HTTPS、域名、防火墙、备份和恢复演练；
- [ ] 确认数据库与 Redis 不直接暴露到公网；
- [ ] 为日志设置访问控制、保留周期和脱敏规则；
- [ ] 完成依赖漏洞、镜像和密钥扫描。

## 验证

```bash
docker compose config
docker compose up -d --build
docker compose ps
curl --fail http://localhost:8080/healthz
curl --fail http://localhost:8080/api/health
```

至少验证登录限流、越权访问、AI 超时降级、数据库重启、备份恢复和无 Key 时的错误信息。

## 线上演示建议

1. 使用独立的演示云主机和子域名；
2. 通过 Caddy、Traefik 或云负载均衡器签发 HTTPS；
3. 只放虚构数据，并在页面显著展示“技术演示、非医疗建议”；
4. 给大模型账户设置低额度与告警；
5. 不公开管理员账号；需要评审时临时创建并及时撤销；
6. README 只记录真实 URL、部署日期、版本和当前状态。

公开地址尚未部署前，不要在 README 填写虚假链接或可用率数据。

如只需要展示静态界面，可在前端构建时设置 `VITE_DEMO_MODE=true`。该模式只创建本地虚构用户并显示明显提示，不代表后端、AI 或数据链路已经上线。
