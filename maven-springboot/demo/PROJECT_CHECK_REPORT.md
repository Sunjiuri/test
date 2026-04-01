# 项目检查文档

## 1. 检查范围
- 项目路径: maven-springboot/demo
- 检查日期: 2026-04-01
- 检查内容:
  - 构建配置与依赖
  - 主功能代码与接口
  - 测试代码与执行结果
  - 可维护性与风险点

## 2. 项目概览
- 技术栈:
  - Spring Boot 1.2.7.RELEASE
  - Java 8
  - H2 内存数据库
  - Spring JDBC
  - MyBatis / MyBatis-Plus / MyBatis-Flex (用于 SQL 构造演示)
- 启动入口:
  - com.example.App
- 核心配置:
  - com.example.AppConfig (DataSource 与 log4jdbc 包装)
- 控制器:
  - com.example.HelloController

## 3. 已实现接口
- GET /
  - 返回: Hello World!
- GET /calc?left={int}&right={int}
  - 通过 SQL 计算 left + right
- GET /lucky?name={string}
  - 返回伪随机幸运结果 (对相同 name 为确定性结果)
- GET /orm/sql/mybatis
  - 返回 MyBatis SQL 构造结果
- GET /orm/sql/mybatis-plus
  - 返回 MyBatis-Plus SQL 构造结果
- GET /orm/sql/mybatis-flex
  - 返回 MyBatis-Flex SQL 构造结果

## 4. 测试检查结果
执行命令:
- mvn test -q

执行结果:
- 总计 12 项测试
- 失败 0
- 错误 0
- 跳过 0

分项结果:
- com.example.AppConfigTest: 2/2 通过
- com.example.HelloControllerTest: 3/3 通过
- com.example.HelloControllerUnitTest: 7/7 通过

结论:
- 当前代码在本地测试维度下可正常构建并通过全部测试。

## 5. 发现的问题与风险

### 5.1 技术栈版本较旧 (中高风险)
- Spring Boot 版本为 1.2.7.RELEASE，已严重落后于当前主流版本。
- 风险:
  - 安全漏洞修复可能不完整
  - 与新版本 JDK、依赖库兼容性较差
  - 社区支持与文档更新不足

### 5.2 动态 SQL 拼接存在注入风险 (高风险)
- 在 HelloController 的部分方法中，直接将请求参数拼接到 SQL 字符串中。
- 典型场景:
  - mybatisSql: name LIKE '%keyword%'
  - mybatisFlexSql: like("%" + keyword + "%")
- 风险:
  - 如果后续 SQL 被直接执行，可能引入 SQL 注入。

### 5.3 测试覆盖面仍有缺口 (中风险)
- 目前测试覆盖了主要 happy path，但以下场景不足:
  - 输入边界与非法参数 (超大数、空串、特殊字符)
  - 并发请求与性能退化
  - ORM SQL 输出中对特殊字符转义行为

### 5.4 Maven 配置存在潜在不稳定项 (中风险)
- spring-boot-maven-plugin 中引用了 ${spring-loaded.version}，但 pom 中未显式声明该属性。
- 风险:
  - 在执行特定生命周期/插件目标时，可能出现构建不稳定或依赖解析问题。

## 6. 改进建议 (按优先级)
1. 先做安全兜底:
   - 对所有外部输入进行白名单或参数化处理。
   - 避免直接字符串拼接 SQL 条件。
2. 增补关键测试:
   - 新增异常输入、边界值、特殊字符用例。
   - 为 ORM SQL 生成逻辑增加稳定性断言。
3. 清理构建配置:
   - 明确 spring-loaded.version 或移除不必要的 plugin 依赖。
4. 规划升级路线:
   - 分阶段升级到较新的 Spring Boot LTS 版本。
   - 升级前先锁定依赖树并建立回归测试基线。

## 7. 总体结论
- 项目当前运行和测试状态良好，具备演示与基础开发能力。
- 主要风险集中在: 版本老旧与潜在 SQL 注入。
- 建议优先处理安全与构建稳定性，再推进框架升级与测试完善。
