# 压力测试指南

当前项目已包含两套压测脚本：
- load-test/k6/hello-controller.js
- load-test/jmeter/hello-controller.jmx

## 1) 安装工具（Windows）

使用 winget 安装 k6：

```powershell
winget install -e --id GrafanaLabs.k6 --source winget --accept-package-agreements --accept-source-agreements
```

如果你使用 scoop/choco，也可以正常安装。

## 2) 启动应用

在一个终端中启动 Spring Boot 应用：

```powershell
mvn spring-boot:run
```

默认地址为 http://localhost:8080。

## 3) 运行 k6 压测

在另一个终端执行：

```powershell
k6 run load-test/k6/hello-controller.js
```

指定自定义目标地址：

```powershell
k6 run -e BASE_URL=http://localhost:8080 load-test/k6/hello-controller.js
```

如果 PowerShell 提示 `k6` 无法识别，请按以下顺序处理：

```powershell
# 1) 直接用绝对路径执行（立即可用）
& "C:\Program Files\k6\k6.exe" version

# 2) 关闭并重新打开一个新的终端窗口（让 PATH 生效）

# 3) 若仍失败，手动补当前会话 PATH 再试
$env:Path += ";C:\Program Files\k6"
k6 version
```

## 4) 常用压测命令

快速压测：

```powershell
k6 run -e BASE_URL=http://localhost:8080 load-test/k6/hello-controller.js
```

导出 JSON 结果用于后续分析：

```powershell
k6 run --out json=load-test/k6/result.json -e BASE_URL=http://localhost:8080 load-test/k6/hello-controller.js
```

自定义并发与时长（脚本支持环境变量）：

```powershell
k6 run -e BASE_URL=http://localhost:8080 -e PEAK_VUS=500 -e START_VUS=50 -e WARMUP_DURATION=1m -e SUSTAIN_DURATION=2m -e COOLDOWN_DURATION=1m load-test/k6/hello-controller.js
```

关于 20000 VU：

- 可以配置，但不建议在本机一次性直冲 20000。
- 建议按 500 -> 2000 -> 5000 -> 10000 -> 20000 分阶段升压。
- 每个阶段观察错误率和 p95/p99，再决定是否进入下一阶段。

20000 VU 示例（仅建议在高规格压测机或分布式压测环境执行）：

```powershell
k6 run -e BASE_URL=http://localhost:8080 -e PEAK_VUS=20000 -e START_VUS=500 -e WARMUP_DURATION=5m -e SUSTAIN_DURATION=10m -e COOLDOWN_DURATION=3m load-test/k6/hello-controller.js
```

## 5) 重点观察指标

- http_req_failed：请求失败率，建议保持很低
- http_req_duration p(95)：95 分位耗时，关注是否低于阈值
- p(99) 延迟：关注升压和峰值阶段是否出现明显抖动
- 应用日志：关注异常、数据库连接池饱和等问题

## 6) 可选补充工具

- Apache JMeter：图形化能力强，报表丰富
- Gatling：代码化场景，适合接入 CI
- Locust：Python 生态，脚本灵活

建议本地快速验证使用 k6，CI 或专项测试可补充 JMeter/Gatling。

## 7) 使用 JMeter（优先 GUI）

安装 JMeter 后启动 GUI：

```powershell
jmeter
```

在 JMeter 界面中：

- 打开测试计划：load-test/jmeter/hello-controller.jmx
- 确认应用已运行在 localhost:8080
- 点击 Start 启动，并观察：
  - View Results Tree
  - Summary Report

脚本默认参数：

- 线程数：50
- 升压时间：30 秒
- 每线程循环次数：30
- 请求节奏：200ms
- 接口混合：/、/calc、/lucky、/orm/sql/mybatis-plus（随机）

## 8) 使用 JMeter CLI 模式

生成 jtl 结果文件：

```powershell
jmeter -n -t load-test/jmeter/hello-controller.jmx -l load-test/jmeter/result.jtl
```

生成 HTML 报告：

```powershell
jmeter -g load-test/jmeter/result.jtl -o load-test/jmeter/report
```

## 9) GitHub Actions 中的 k6 门禁

工作流文件：

- .github/workflows/k6-load-gate.yml

触发条件：

- Pull Request（当 demo/** 发生变更）
- Push 到 main（当 demo/** 发生变更）
- 手动触发（workflow_dispatch）

门禁机制：

- CI 启动 Spring Boot 应用（localhost:8080）
- CI 以 CI 模式运行 k6，脚本为 load-test/k6/hello-controller.js
- 任何阈值不达标时，k6 返回非 0，任务失败

CI 默认门禁阈值：

- ERROR_RATE = 0.01
- CHECK_RATE = 0.99
- P95_MS = 500
- P99_MS = 1000

可通过修改以下文件中的环境变量进行调优：

- .github/workflows/k6-load-gate.yml

CI 上传产物：

- demo/load-test/k6/summary.json
- demo/app.log
