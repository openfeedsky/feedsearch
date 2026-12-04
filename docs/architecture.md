# 架构说明

> 本文整理自 2007 年的《Search 产品设计说明》（`docs/design/search-product-design.doc`）
> 与仓库中的源码，已去除内网地址与个人目录，保留技术内容。

## 1. 定位

一套面向中文博客（Feed/Blog）的垂直搜索引擎，2006–2008 年运行。核心能力：

* 抓取 RSS/Atom 与博客页面，抽取正文；
* 内容级消重（Hash）；
* 中文分词、关键词、自动分类、博主性别识别；
* Lucene 索引的写入、合并、优化与多机检索；
* 链接关系存储与 PageRank/PeopleRank 计算；
* 基于消息中心（MCC）的异步流水线。

规模目标（当年设计值）：链接数据 1 亿条、索引文章量千万级、检索 P99 在百毫秒级。

## 2. 总体数据流

```
spider ──JMS──▶ MCC(index_item / index_feed)
                   │
     ┌─────────────┼──────────────┐
     ▼             ▼              ▼
 checkserver   htmlfilter    classify
 (ICE, 消重)   (正文/广告)   (分类/性别/关键词)
     └─────────────┼──────────────┘
                   ▼
          indexserver.createDocument   ← 对象池
                   │  MCC(index_doc)
                   ▼
          RamIndexManager（内存索引）
                   │  达到文档数/大小阈值，MCC(index_dir)
                   ▼
          IndexManager.merge（合并进 FSDirectory）
                   │
                   ▼
          searchserver（RMI 检索、分页、飘红）
```

三个关键队列：`index_item`（单篇文章）、`index_feed`（博客维度）、`index_doc` / `index_dir`
（文档对象 → 目录块）。队列全部由 MCC 承载，天然支持多机消费与削峰。

## 3. 索引存储系统

### 3.1 文章索引（indexServer）

| 服务 | 说明 |
|------|------|
| Document 生成 | 监听 `lucene_index` 队列，读 `ItemIndex`；线程池 `createDocument` 生成 `Document` |
| RamDirectory 生成 | 从对象池取 `RamIndexManager`，文档数/索引大小到阈值后把 RamDirectory 发到 `index_dir` |
| 合并 | 从对象池取 `IndexManager`（各自持有 FSDirectory），`addDirectory` 合并，定期 `optimize` |

Document 字段生成步骤（原文）：

1. 提取关键字：分词 → 过滤虚词 → 取实词 → 计算 DF/IDF → 排序；
2. 分类处理：分类准确度 < 50% 时不做分类；
3. 男女识别；
4. 提取核心关键字；
5. 封装 `Document`。

启动：`com.feedsky.indexserver.IndexServer`
配置：`conf/generator_index_item_service_config.properties`

已知问题（原文保留）：

* `index_doc`、`index_dir` 两个队列的处理速度需要调节；
* RamDirectory 的文章数与索引大小需要调参；
* 索引优化（optimize）速度太慢；
* 优化思路：让 `Document` 直接携带 Token 信息，避免「生成 Document 时分一次词、建索引时又分一次词」。

### 3.2 博客索引（RssInfoServer + feedindex）

在 feed 维度上合成一篇「博客文档」：

* 提取 Feed 核心关键词、Feed Link 与文字；
* 按 feed 内文章的分类投票得到 Feed 分类；
* 提取 Blog 页面的友情链接；
* 基于 URL 规则识别 flickr / douban / FeedBurner / 抓虾 / twitter / del.icio.us 账号；
* 提取 PageRank 等站点等级；
* 抓取并提取 Feed 评论。

索引流程：`IndexFeed`（MCC）→ 用 ICE 从 `SrcFeedDatabaseManager` 取 `FeedHead`、从
`FeedManager` 取 `FeedSrc` → 读文章列表统计关键词/分类/性别 → 从 `RssInfoServer` 取
RssType、ADType → 组装 Feed Document → 写索引。

启动：`com.feedsky.indexserver.IndexServer`
配置：`conf/generator_index_feed_service_config.properties`

批量重建：`batchindex`（`com.feedsky.command.BatchIndex`）从 luceneindex 与 Feed 中心库
批量取数，生成 `IndexFeed` 更新消息。

### 3.3 检索（SearchServer）

启动流程：初始化分词 → 初始化 Item/Blogger/Link 三个 SearchService → 初始化三个同步线程
（定时重读索引）→ 启动压力自检（读 IDF 库，每 5 秒发一次搜索）→ 等待请求。

检索流程：接收请求 → 调用对应 SearchService → RMI 取 `Hits` → 按页取 `Document` 列表 →
分词后做关键词飘红 → 封装 `Page` 对象返回。

启动：`com.feedsky.indexserver.SearchServer`（本仓库保留了 `indexserver/examples` 下的示例客户端）
配置：`conf/generator_search_service_config.properties`、`conf/cluster.xml`

## 4. 索引过滤系统

### 4.1 消重（CheckServer）

以内容 Hash 为 key 的 KV 判重服务，对外暴露 ICE 接口：

```
CheckServer 初始化 KV 库 → 启动 ICE 服务 → 监听 Checker 请求
客户端传入字符串(Hash) → DataManager 查询
  存在   → true
  不存在 → false，并写入
```

仓库里有两份实现，接口一致，按存储引擎选择：

| 模块 | 存储 | 启动类 |
|------|------|--------|
| `modules/checkserver/bdb` | Berkeley DB JE | `com.feedsky.checkserver.CheckService` |
| `modules/checkserver/jdbm` | JDBM | `com.feedsky.check.command.CheckService` |

配置：`conf/generator_check_service_config.properties`

### 4.2 过滤标记（ItemFilter）

从 MCC 的 `indexItem` 队列取文章 Id，通过 `RssInfoServer` 的 `RssInfoManager` ICE 接口拿到
feed 类型（news / null / blog / bsp / bbs），按规则打标，供后续索引与检索过滤。

## 5. 网页仓库（RssStore）

`rss item` 的存储与查询：MySQL + JDBC DAO（`com.feedsky.jdbc.dao`、`com.feedsky.rssinfo.store`），
向上提供 Feed 元数据补全能力。对应源码位于 `modules/indexserver` 的 `com.feedsky.rssinfo.store`
与 `com.feedsky.jdbc` 包。

## 6. 网络关系计算

### 6.1 链接存储（linkIndex）

需求：支撑 1 亿+ 链接、给出外链数量、单页 PageRank 查询。存储结构：

```sql
links ( dstMd5, srcMd5, title )   -- 目标页、来源页、锚文本
pages ( uriMd5, uri, rssId, rank )
```

对外 ICE 接口（原文 slice 摘要）：

```slice
module com { module feedsky { module LinkSystem { module appice {
  struct links { string dstMd5; string srcMd5; string title; };
  struct pages { string uriMd5; string uri; long rssId; float rank; };
  interface LinkManager {
    int   getLinkNum(string url);              // 外链数
    linksSeq getLinks(string url);             // 反向链接明细
    float getpagerank(string url);              // pagerank
    int   getRssLinkNum(long rssId);           // 某博客全部文章的外链数
  };
}}}}
```

### 6.2 PageRank / PeopleRank

先实现简化版，目标是与 Google PageRank 数值呈线性对应；验证方式是用程序抽取 1 万个
Google PR 值做比对。PeopleRank 用于博客之间的影响力计算。

> 本仓库没有 link_system 的源码，仅保留设计。

## 7. 自然语言处理

| 能力 | 实现要点 |
|------|----------|
| 中文分词 | 「猎兔」词典分词：`coreDict`、`BigramDict`、`hanziPinyin`、`nr/ns/nz/tr` 人名词典；Lucene 分支中的 `analysis.cw`、`chinesesegmenter` 是分词 Analyzer |
| 新词发现 | `newWordFinder`（原 trunk/segment，未包含在本次源码中） |
| IDF / 词库 | `data/dict/IDFDict.txt`、`data/classify/code.txt`，按 TF×IDF 计算关键词权重 |
| 自动分类 | 朴素贝叶斯：训练 → 生成分类目录 → 在线识别；接口类见 `modules/classify` |
| 特征识别 | 男女 / 年龄 / 职业：采集带标签的博客地址训练分类器，输出识别字典（`com.feedsky.girlandboy`） |
| 情感识别 | 以「网络表情」作为弱标注训练情感分类（SVM / 贝叶斯 / 最大熵），见设计文档 |
| 自动标签 | TF-IDF 关键词 + 分类思想，参考 del.icio.us 标签 |
| 自动聚类 | 简并算法（未实现），见设计文档 |

分类系统的训练与识别入口：

```java
com.feedsky.classify.train.index.TrainIndex          // 训练语料建索引
com.feedsky.classify.train.naivebayes.GeneratorDirectory  // 生成分类目录
com.feedsky.classify.work.naivebayes.Classifyer      // 在线分类
com.feedsky.classify.work.naivebayes.Test            // 准确度评测
```

## 8. 监控与爬虫

* 监控平台：RSS 发现爬虫存活检测、文章增长频率、索引文件大小/数量、Feed 增长与更新记录、
  链接增长（源码未包含）。
* 爬虫：`rssCrawler`（RSS 抓取）、`feedFinder`（sina/sohu/qq 的 feed 发现）、`CommentCrawler`
  （评论抓取）、`TopicsFinder`（主题信息源发现）。源码未包含，部署配置与启动脚本保留在
  `legacy/spider/`。

## 9. 运行时中间件

| 组件 | 版本 | 用途 |
|------|------|------|
| JDK | 1.5 | 编译目标（class 版本 49） |
| ZeroC ICE | 3.1.1 | 服务间 RPC（`appice` 包为 slice 生成代码） |
| MCC | 自研 + OpenJMS 0.7.7 | JMS 消息中心 |
| Lucene | 2.0 fork（含中文 Analyzer） | 索引与检索 |
| Berkeley DB JE | 3.2.13 / 3.2.23 / 3.2.44 | 消重、元数据存储 |
| JDBM | 1.0 | 消重的另一种实现 |
| MySQL | 5.0 | Feed/文章元数据 |
| Spring | 2.0 | 配置与 DAO 装配 |
| Quartz | 1.5.2 / 1.6.0 | 定时任务（爬虫调度） |

## 10. 代码导航

| 原目录（SVN trunk） | 现位置 |
|--------------------|--------|
| `base_system/checkserver4bdb` | `modules/checkserver/bdb` |
| `base_system/checkserver4jdbm` | `modules/checkserver/jdbm` |
| `base_system/htmlfilter` | `modules/htmlfilter` |
| `base_system/mcc` | `modules/mcc` |
| `index_system/indexserver`（含 `rssInfoStore`） | `modules/indexserver` |
| `index_system/luceneindex` | `modules/luceneindex` + `modules/lucene-fork` + `modules/domain` |
| `index_system/batchindex` | `modules/batchindex` |
| `nlp_system/classify` | `modules/classify` |
| `nlp_system/classifyweb` | `modules/classifyweb` |
| `nlp_system/girlandboy` | 源码在 `modules/classify/com/feedsky/girlandboy`，数据与说明在 `legacy/girlandboy` |
| `spider/*` | 仅配置与脚本：`legacy/spider` |
| `Search 产品设计说明.doc` | `docs/design/search-product-design.doc` |
