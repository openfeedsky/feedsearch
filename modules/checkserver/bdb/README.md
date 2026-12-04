# 消重服务（Berkeley DB 版）

基于 Berkeley DB 的 key/value 消重服务，对外提供 ICE 接口。

> 与 checkserver-jdbm 是同一服务的两种存储实现，二选一部署。

## 目录

```
README.md
conf/
idl/
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/checkserver/bdb -am package
```

## 依赖

* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `ice:1.0`
  * `je:3.2.13`
  * `log4j:1.2.13`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.checkserver.CheckService` | 启动 ICE 消重服务（Berkeley DB 版） |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/generator_check_service_config.properties` | BDB 环境与 ICE 端点 |
| `conf/ice_config.*.client / ice_config.server` | ICE 端点 |
| `conf/log4j.properties` | 日志 |

接口定义（`.ice`）在 `idl/`，生成的存根在 `src/main/java/**/appice/`。

## 备注

- `idl/IndexCheck.ice` 是接口定义；`com.feedsky.check.appice` 是生成的存根。
- 与 `checkserver-jdbm` 接口一致、存储实现不同，二选一部署；两者在 `modules/checkserver` 聚合模块下。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
