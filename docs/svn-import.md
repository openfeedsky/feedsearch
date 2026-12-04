# SVN 记录与提交时间的还原

> 这份说明记录：仓库里的提交时间是怎么从 SVN 工作副本元数据还原出来的，以及哪些文件没有记录。

## 1. 能拿到什么

trunk 里的 `.svn` 是 SVN 1.4 格式（`format 8`）的**浅工作副本**，共 101 个，全部位于迁移前的 `bin/` 与 `classes/` 目录里。
每个 `.svn/entries` 只保存**目录级**信息：

| 字段 | 示例 |
|---|---|
| URL | `https://192.168.40.3/svn/search/trunk/nlp_system/classify/src` |
| revision | `688` / `752` / `754` / `758` / `787` |
| last-changed 时间 | `2008-03-26T11:48:22.362145Z` |
| last-changed 作者 | `tongxiaojun`（101 个目录全部相同） |

它**没有**逐文件 entry、没有 `svn log`、没有 revprops，也没有逐行 blame —— 这些只存在于 SVN 服务器上。

## 2. 还原出的时间线

| SVN 路径 | revision | 日期 | 目录数 | 迁移到 |
|---|---|---|---:|---|
| `nlp_system/classify/` | r688 | 2008-03-26 | 29 | modules/classify |
| `nlp_system/girlandboy/` | r688 | 2008-03-26 | 8 | modules/classify（com/feedsky/girlandboy） |
| `index_system/indexserver/` | r752 | 2008-05-09 | 1 | modules/indexserver |
| `index_system/batchindex/` | r754 | 2008-05-09 | 1 | modules/batchindex |
| `base_system/checkserver4jdbm/` | r758 | 2008-05-09 | 1 | modules/checkserver/jdbm |
| `index_system/luceneindex/` | r787 | 2008-05-15 | 61 | modules/lucene-fork + modules/luceneindex + modules/domain |

服务器地址 `192.168.40.3` 已不可达，`svn` 客户端也未安装，因此无法再从服务器拉取 `svn log` / `svn blame`。

## 3. 提交是怎么分布的

| 提交 | 日期 | 内容 |
|---|---|---|
| 导入分类系统源码 | 2008-03-26（r688） | `modules/classify`（含 girlandboy） |
| 导入索引服务源码 | 2008-05-09（r752） | `modules/indexserver` 的 `com/feedsky/**` |
| 导入批量建索引源码 | 2008-05-09（r754） | `modules/batchindex` |
| 导入消重服务 JDBM 版 | 2008-05-09（r758） | `modules/checkserver/jdbm` |
| 导入 Lucene 分支与索引客户端 | 2008-05-15（r787） | `modules/lucene-fork`、`modules/luceneindex`、`modules/domain` |
| 归档其余原始代码与资料 | 2008-05-16（占位） | 无目录级记录的源码、conf、idl、data、docs、legacy、libs |
| 现代化改造 | 2026-12-04 | pom、README、文档、依赖治理、CI |

## 4. 局限

* 时间粒度是**目录级 last-changed**，不是逐文件提交时间；同一目录内后改的文件无法区分。
* 553 个 Java 文件（以及大量配置/数据文件）没有对应的 `.svn` 记录，统一放进了 `2008-05-16` 的归档提交。
* 提交人统一为 `tongxiaojun` —— 这是 101 个目录 entry 里记录的唯一作者；项目实际有 mahaibo 等多位作者，源码注释中可见。
* 若要逐行还原，需要当年的 SVN 仓库（`svn log --xml -v` 或 `svn blame --xml`），或 `svnadmin dump` 的转储。

