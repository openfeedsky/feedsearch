# 消重服务（JDBM 版）

基于 JDBM 的 key/value 消重服务，对外提供 ICE 接口。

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
mvn -o -pl modules/checkserver/jdbm -am package
```

## 依赖

* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `concurrent:1.3.4`
  * `ice:1.0`
  * `jdbm:1.0`
  * `log4j:1.2.13`
  * `lucene-core:2.1.0`
  * `seg:1.0`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.check.command.CheckService` | 启动 ICE 消重服务（JDBM 版） |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/generator_check_service_config.properties` | ICE 服务与存储参数 |
| `conf/generator_check_config.properties` | JDBM / 线程池参数 |
| `conf/ice_config.client / ice_config.server` | ICE 端点 |
| `conf/log4j.properties` | 日志 |

接口定义（`.ice`）在 `idl/`，生成的存根在 `src/main/java/**/appice/`。

## 备注

- `idl/` 下 4 个 `.ice` 文件（`IndexCheck`、`NewsCheck`、`Link`、`srcstore`）。
- 原工程 `build.xml` 的名字与内容都误抄成 `batchindex`，迁移时已删除。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
