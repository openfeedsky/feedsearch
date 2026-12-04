# Feedsky 搜索平台（2006–2008 历史存档）

[![build](https://github.com/openfeedsky/feedsky-search/actions/workflows/build.yml/badge.svg)](https://github.com/openfeedsky/feedsky-search/actions/workflows/build.yml)
[![license](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)

一套 **Feed / Blog 垂直搜索引擎** 的工程集合。

2006–2008 年用 Java 5 编写、Subversion 管理，运行在 FreeBSD/Linux 上，通过
[ZeroC ICE](https://zeroc.com/) 做服务间调用、[MCC](modules/mcc)（基于 JMS 的消息中心）
做异步解耦、Lucene 2.x 做索引与检索。本仓库是这批工程的整理版：

* 从 SVN trunk 的 **1.7 GB** 目录中清理出 **约 80 MB** 仓库（源码、文档、词典 + 去重后的依赖 jar）；
* 所有工程统一为 **Maven 多模块** 布局，`mvn package` 可完整构建；
* 删除 `.svn` 元数据、编译产物、日志、索引数据与训练语料；320 个重复 jar 去重为 **95 个**
  并一并入库，clone 后无需再找依赖；
* 补充 README / 架构文档 / 迁移说明 / 许可证。

> **这是一份历史存档。** 代码保留 2007 年前后的写法（Java 5、log4j 1.2、Spring 2.0、
> Lucene 2.x、Eclipse/ICE 3.1），不建议直接用于新项目；欢迎作为检索系统演进史与
> 中文分词/分类实践来阅读。

---

## 0. 获取

```bash
git clone https://github.com/openfeedsky/feedsky-search.git
cd feedsky-search
./scripts/prepare-libs.sh && mvn clean package
```

## 1. 架构总览

```
                 ┌──────────────┐
   RSS / Blog ──▶│  spider 集群  │  抓取（本仓库无源码，见 legacy/spider）
                 └──────┬───────┘
                        │ 原始条目（JMS）
                 ┌──────▼───────┐
                 │  MCC 消息中心 │  modules/mcc
                 └──────┬───────┘
        ┌───────────────┼────────────────┐
        │               │                │
 ┌──────▼──────┐ ┌──────▼───────┐ ┌──────▼────────┐
 │ checkserver │ │  htmlfilter  │ │   classify    │  消重 / 正文提取 / 分类
 │  消重服务    │ │  正文+广告   │ │  朴素贝叶斯    │
 └──────┬──────┘ └──────┬───────┘ └──────┬────────┘
        └───────────────┼────────────────┘
                 ┌──────▼────────┐
                 │  indexserver  │  生成 Document、RAMDirectory 合并
                 │ luceneindex   │  索引写入 / 合并 / 检索（RMI）
                 └──────┬────────┘
                 ┌──────▼────────┐
                 │  search 前端  │  SearchServer（本仓库仅存示例与客户端）
                 └───────────────┘
```

数据流（摘自 2007 年设计文档 [docs/architecture.md](docs/architecture.md)）：

1. 爬虫把抓到的 Feed/文章以 JMS 消息投递到 MCC；
2. `indexserver` 监听消息 → 调 `checkserver`（ICE）做内容 Hash 消重；
3. 用 `htmlfilter` 抽取正文与标题，用 `classify` 做文章分类、男女识别、关键词；
4. 组装成 Lucene `Document` → 写入内存索引（RamDirectory）→ 达到阈值投回 MCC；
5. 合并服务把 RamDirectory 合并进磁盘索引，并定期 optimize；
6. 检索端通过 RMI/Lucene 查询索引，返回分页结果并做关键词高亮。

## 2. 仓库结构

```
.
├── pom.xml                  # Maven 聚合工程
├── modules/                 # 全部可构建模块（见下表）
├── data/                    # 共享词典（中文分词 / IDF）
├── docs/                    # 架构、设计、迁移与构建文档
├── legacy/                  # 无源码子系统的配置/脚本 + 原始 .svn 元数据（日志证据）
├── libs/                    # 第三方 jar（不入库）+ MANIFEST + 文件仓库
└── scripts/prepare-libs.sh  # 根据 MANIFEST 生成 libs/repo
```

## 3. 模块一览

| 模块 | 职责 | 主要入口 |
|------|------|----------|
| [modules/domain](modules/domain) | 公共领域模型（IndexFeed / IndexItem / KeywordFrequency） | — |
| [modules/lucene-fork](modules/lucene-fork) | **vendored** Lucene 2.x 中文分支 + htmlparser | — |
| [modules/classify](modules/classify) | 中文文章自动分类：分词、词典、朴素贝叶斯训练与识别 | `com.feedsky.classify.train.index.TrainIndex`、`...train.naivebayes.GeneratorDirectory`、`...work.naivebayes.Classifyer` |
| [modules/luceneindex](modules/luceneindex) | 索引写入/合并/检索的服务端实现，含 ICE、RMI 接口 | 由 indexserver 调用（无 main） |
| [modules/indexserver](modules/indexserver) | 索引服务：消费 MCC 消息、维护磁盘索引、rssInfoStore | `com.feedsky.indexserver.IndexServer`、`...SearchServer` |
| [modules/batchindex](modules/batchindex) | 批量重建索引 | `com.feedsky.command.BatchIndex` |
| [modules/checkserver](modules/checkserver) | 消重服务，两种存储实现 | BDB: `com.feedsky.checkserver.CheckService`；JDBM: `com.feedsky.check.command.CheckService` |
| [modules/htmlfilter](modules/htmlfilter) | 正文提取与广告过滤（KCE） | `com.porva.html.keycontent.KceServer` |
| [modules/mcc](modules/mcc) | 消息中心 JMS 客户端 | `com.feedsky.jms.mcc.MCCJMSSender` / `SampleListener` |
| [modules/classifyweb](modules/classifyweb) | 分类结果 Web 展示（Servlet + JFreeChart） | `com.feedsky.web.classify.Classify` |

每个模块目录下都有独立 README，说明配置、启动类与已知问题。

## 4. 快速开始

### 4.1 环境

| 项 | 版本 |
|----|------|
| JDK | 8 或 11（源码按 Java 8 编译；原代码基于 Java 5） |
| Maven | 3.6+ |

### 4.2 构建

2006–2008 年的第三方 jar（`je`、`Ice`、`lucene`、`hibernate 3.2`、`spring 2.0`、`weka`、
`jfreechart`、`openjms` ……）绝大多数已不在 Maven Central。原工程的 320 个 jar 按内容去重为
**95 个**，已随仓库提交在 `libs/`（约 45 MB），每个的来源与 md5 记录在 `libs/MANIFEST.tsv`。

```bash
./scripts/prepare-libs.sh     # 生成 Maven 文件仓库 libs/repo（几秒钟）
mvn clean package             # 首次需要联网下载 Maven 插件
mvn -o clean package          # 插件已缓存后可离线构建
```

构建产物在 `modules/*/target/`，`classifyweb` 产出 `classifyweb.war`。

> `libs/repo` 只是 `libs/*.jar` 的 Maven 仓库视图，一条脚本即可重建，因此不重复入库。
> 不想用脚本也可以把 jar 装进本地仓库后去掉根 pom 里的 `legacy-libs` 仓库配置。

### 4.3 依赖坐标约定

所有历史 jar 统一发布在 `legacy.libs` 组下，坐标由文件名解析：

```xml
<dependency>
  <groupId>legacy.libs</groupId>
  <artifactId>je</artifactId>
  <version>3.2.13</version>
</dependency>
```

来源路径、md5 与「是否 Feedsky 自建二进制」都记录在 `libs/MANIFEST.tsv`。

## 5. 运行方式（历史环境）

这些服务当年按「部署目录 + conf + shell 启动脚本」的方式运行，本仓库保留了配置和脚本
（`modules/*/conf`、`modules/*/bin`），Maven 只负责构建：

```bash
# 例：索引服务
java -cp "modules/indexserver/target/indexserver-1.0.0.jar:modules/indexserver/conf:libs/*" \
     -Djava.security.policy=modules/indexserver/conf/server.policy \
     com.feedsky.indexserver.IndexServer
```

配置文件说明见各模块 README。注意配置中的路径是 2007 年的绝对路径
（`/data/...`、`D:\projectsvn\...`），需要按实际部署修改。

## 6. 清理与迁移

| 项目 | 迁移前 | 迁移后 |
|------|--------|--------|
| 目录体积 | 1.71 GB | 约 80 MB（含 45 MB 依赖 jar） |
| `.svn` 元数据 | 101 个目录 | 0 |
| Java 源文件 | 777（含重复/编译产物） | 747（含 vendored Lucene） |
| jar | 320 个（158 MB） | 95 个唯一（45 MB，已入库） |
| 编译产物 / 日志 / 索引数据 | 大量 | 0 |
| 构建方式 | Eclipse 工程 + 4 个零散 Ant 脚本 | Maven 多模块 |

细节见 [docs/migration-notes.md](docs/migration-notes.md)、[docs/build-notes.md](docs/build-notes.md)。

## 7. 已知问题

* `spider`（爬虫）、`search_system`（检索前端）、`link_system`（链接分析/pagerank）、
  `store_system`、`monitor_system`、`ad_system` 在拿到的 trunk 里 **没有源码**，只有
  部署用的 jar/配置；其中爬虫的配置与脚本保留在 [legacy/spider](legacy/spider)。
* MCC 消息中心**服务端**只有一个 32 位 Linux 可执行文件 `index_mcc`（无源码），
  放在 [modules/mcc/index_mcc](modules/mcc/index_mcc)，与客户端源码同目录；
  运行方式见 [modules/mcc/README.md](modules/mcc/README.md)。
* `com.feedsky.topicDT.db.Result` 等个别类在整棵源码树中都找不到（属于另一个已丢失的工程），
  相关代码已在原文件中被注释，不影响编译。
* 原始代码按 Java 5 编译（class 版本 49）。为在 JDK 8/11 下构建做了两处最小修复，
  见 [docs/build-notes.md](docs/build-notes.md)。
* 运行期强依赖 ICE 3.1.1、Berkeley DB JE 3.2、MySQL 5.0、OpenJMS 0.7.7 与固定的
  文件路径，无法开箱即跑，需要还原当年的中间件环境。

## 8. 文档

* [docs/architecture.md](docs/architecture.md) — 架构、数据流、索引/消重/分类/NLP 设计
* [docs/design/search-product-design.doc](docs/design/search-product-design.doc) — 2007 年原始产品设计说明（Word）
* [docs/design/classification/](docs/design/classification/) — 分类系统设计、论文、流程
* [docs/migration-notes.md](docs/migration-notes.md) — SVN → Git 的目录映射与清理明细
* [docs/build-notes.md](docs/build-notes.md) — 构建说明、兼容性修改、依赖清单
* [docs/original-readme.md](docs/original-readme.md) — 原始 `readme.txt`
* [legacy/svn/](legacy/svn/) — 101 个原始 SVN 工作副本与 `entries.tsv`（提交时间/作者证据）

## 9. 许可证与第三方声明

* 本仓库中 Feedsky 原创代码以 [Apache License 2.0](LICENSE) 发布。
* 第三方组件（Lucene 2.x 分支、htmlparser、ICE、Berkeley DB、JFreeChart 等）遵循各自许可证，
  详见 [NOTICE](NOTICE)。
* `libs/` 中的 jar 是 2006–2008 年的第三方二进制，仅为还原历史构建而随仓库保留，
  各自版权与许可证归原作者，详见 [NOTICE](NOTICE) 与 `libs/MANIFEST.tsv`。
* **注意**：其中 ZeroC ICE 3.1 为 GPLv2/商业双许可、Berkeley DB JE 3.2 为 Sleepycat 许可、
  `weka.jar` 为 GPL、`jfreechart` 为 LGPL。它们与 Feedsky 代码是「聚合」关系而非衍生作品，
  但若你要再分发或商用，请自行确认合规，必要时移除对应 jar。

## 10. 免责声明

本项目为历史代码存档，按「现状」提供，不保证可运行、安全或适用于任何用途。
代码中可能包含当年的内网地址、示例数据与第三方版权声明，仅供学习研究。
