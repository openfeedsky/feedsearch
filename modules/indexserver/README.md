# 索引服务（indexServer）

消费 MCC 消息，生成 Document、合并 RamDirectory、维护磁盘索引；内含 rssInfoStore 持久化层。

## 目录

```
README.md
conf/
doc/
examples/
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/indexserver -am package
```

## 依赖

* **仓库内模块**：`modules/classify`、`modules/lucene-fork`
* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `commons-lang:2.1`
  * `concurrent:1.3.4`
  * `crawler:1.0`
  * `gnujaxp:1.0`
  * `ice:1.0`
  * `ice-bdb:1.0`
  * `jakarta-regexp:1.4`
  * `jdom:1.0`
  * `jms:1.1`
  * `log4j:1.2.13`
  * `mcc:1.0`
  * `proxool:0.8.3`
  * `seg:1.0`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.indexserver.IndexServer` | 索引服务：消费 MCC 消息、维护磁盘索引 |
| `com.feedsky.indexserver.SearchServer` | 检索服务（RMI + 分页 + 高亮） |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/generator_index_item_service_config.properties` | 文章索引服务 |
| `conf/generator_index_feed_service_config.properties` | 博客索引服务 |
| `conf/generator_search_service_config.properties` | 检索服务 |
| `conf/generator_index_service_config.properties` | 公共索引参数 |
| `conf/cluster.xml` | 检索集群节点 |
| `conf/ice_config.client / server.policy / harvester.policy` | ICE 与 JVM 策略 |
| `conf/log4j.properties` | 日志 |

## 备注

- `examples/` 下是当年的检索客户端示例（不参与编译），可配合 README 里的架构图阅读。
- `com.feedsky.rssinfo.*` 是 ICE 生成的 RssInfoServer 存根；`com.feedsky.jdbc`、`com.feedsky.rssinfo.store` 是 rssInfoStore 的 JDBC 持久化层（原为独立子目录，因与索引服务双向引用而合并进本模块）。
- `com.feedsky.check.appice`、`FeedCenter` 中的 `*Prx`、`*Disp` 也是 ICE 生成代码。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
