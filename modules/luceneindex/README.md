# Lucene 索引与检索服务

文章/博客索引写入、合并、检索；含 ICE 接口与 RMI 检索客户端。

## 目录

```
README.md
conf/
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/luceneindex -am package
```

## 依赖

* **仓库内模块**：`modules/classify`、`modules/domain`、`modules/lucene-fork`
* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `commons-beanutils:1.0`
  * `commons-httpclient:3.0.1`
  * `commons-lang:2.1`
  * `commons-logging:1.0`
  * `crawler:1.0`
  * `ice:1.0`
  * `ice-bdb:1.0`
  * `identifyblog:1.0`
  * `jdom:1.0`
  * `jms:1.1`
  * `log4j:1.2.13`
  * `seg:1.0`
  * `servlet-api:1.0`

## 配置

| 文件 | 说明 |
|------|------|
| `conf/generator_index_config.properties` | 索引目录、合并阈值、字段配置 |
| `conf/ice.client.config` | ICE 客户端端点 |
| `conf/log4j.properties` | 日志 |
| `conf/java.policy / server.policy` | 当年运行 JVM 的安全策略 |

## 备注

- 没有 `main` 方法：这是被 `indexserver` 与检索端使用的**库**，索引写入/合并/检索的服务端逻辑都在这里。
- 依赖 `modules/lucene-fork`（定制 Lucene）与 `modules/classify`（分类、关键词）。
- `FeedCenter/` 是 ICE slice 生成的存根，用到 `Ice.ObjectPrx` 等全限定名。
- RMI 检索入口在 `com.feedsky.search.rmi` 与 `com.feedsky.search.ensearch`。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
