# 批量建索引工具

从 BDB / MySQL 批量读取文章并灌入索引。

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
mvn -o -pl modules/batchindex -am package
```

## 依赖

* **仓库内模块**：`modules/domain`
* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `commons-lang:2.1`
  * `crawler:1.0`
  * `ice:1.0`
  * `ice-bdb:1.0`
  * `log4j:1.2.13`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.command.BatchIndex` | 批量建索引 |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/` | 数据源、索引目录、MCC 队列配置 |

## 备注

- 从 BDB / MySQL 批量读取文章与 Feed，组装 `IndexItem` / `IndexFeed` 后投递到 MCC。
- 依赖 `crawler-1.0.jar`、`ice-bdb-1.0.jar` 等源码已丢失的 Feedsky 二进制（`libs/MANIFEST.tsv` 中标记为 `feedsky-prebuilt`）。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
