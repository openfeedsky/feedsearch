# 从 SVN trunk 到 Git 仓库：迁移说明

这次整理的目标不是重写代码，而是把 2006–2008 年 SVN 里的工程「原样」搬进一个
现代仓库：**可读、可 diff、可构建**，同时把与源码无关的东西全部留在历史里。

## 1. 迁移前状态

| 项 | 数量 / 体积 |
|----|-------------|
| 目录总大小 | 1.71 GB |
| `.svn` 元数据目录 | 101 个，620 个 `.svn-base` 文件（15 MB） |
| Java 源文件 | 777 |
| 编译产物 `.class` | 922（2.8 MB） |
| jar | 320 个（158 MB），按内容去重后 107 个 |
| Lucene 索引数据 | `.cfs` 386 MB、`.jdb` 300 MB |
| 训练语料 | `.rar` 274 MB（SogouC 语料、分类训练集） |
| 文本数据 | 274 MB（`clazz.txt`、`clazzfile*.txt` 等训练中间结果） |
| 日志 / 崩溃转储 | `log.log`、`hs_err_pid*.log` 等 |
| 构建方式 | Eclipse `.project/.classpath` + 4 个互相复制的 Ant `build.xml` |

## 2. 清理规则

**丢弃（不入库）**

* `.svn/` 全部；
* `*.class`、`classes/`、`bin/`（编译输出）、`target/`；
* 各工程根目录下的自建 jar（`classify-1.0.jar`、`indexserver-1.0.jar`、`batchindex-1.0.jar`、
  `check-1.0.jar`、`luceneindex-1.0.jar`、`checkserver4bdb_fat.jar`、`checkserver4bdb.zip`）；
* 带日期的备份（`crawler-1.0.jar-20070528`、`feedsky_quartz_job.xml-20070810` 等）；
* 压缩包（`*.rar`、`*.zip`、`*.tar.gz`：SogouC 语料、训练集、`spider.tar.gz`、`src.rar`）；
* Lucene 索引与 BDB/JDBM 数据（`*.cfs`、`*.jdb`、`*.db`、`*.lg`、`index/`、`result/`、`data/`）；
* 日志、`hs_err_pid*.log`、`*.log.log`；
* 训练中间数据（`classify/doc/clazz.txt`、`result/clazzfile*.txt`）；
* IDE 配置（`.project`、`.classpath`、`.settings/`）——由 Maven 取代；
* macOS/Linux 的 `index_mcc` ELF 可执行文件。

**保留（入库）**

* 全部 Java 源码、`.jj` 文法、`.ice` IDL、`.properties` 配置、`.sh` 启动脚本；
* 中文分词与 IDF 词典（`data/dict`，14 个文件，12 MB，GBK 编码，原样保留）；
* 文档：产品设计 doc、分类论文 PDF、docx/vsd、原始 readme；
* 无源码子系统的部署配置（`legacy/`）。

## 3. 目录映射

| 迁移前 | 迁移后 | 处理 |
|--------|--------|------|
| `base_system/checkserver4bdb/{src,test,slice,conf}` | `modules/checkserver/bdb/` | `slice` → `idl/` |
| `base_system/checkserver4jdbm/{src,test,ice,conf,sh}` | `modules/checkserver/jdbm/` | `ice` → `idl/`，`sh` → `bin/` |
| `base_system/htmlfilter/src/java`、`src/test` | `modules/htmlfilter/src/main/java`、`src/test/java` | 拆成标准 Maven 源码目录 |
| `base_system/mcc/mcc-client/mcc/*.java` | `modules/mcc/src/main/java/com/feedsky/jms/mcc/` | 按 package 归位 |
| `index_system/indexserver/src` | `modules/indexserver/src/main/java` | — |
| `index_system/indexserver/rssInfoStore/com` | `modules/indexserver/src/main/java/com` | 合并（原为其子目录，双向引用） |
| `index_system/indexserver/src/Demo` | `modules/indexserver/examples/` | 示例不参与编译 |
| `index_system/luceneindex/src/com,FeedCenter` | `modules/luceneindex/src/main/java` | — |
| `index_system/luceneindex/src/org/apache/lucene`、`org/htmlparser`、`html/` | `modules/lucene-fork/src/main/java` | vendored 第三方代码独立成模块 |
| `index_system/luceneindex/src/**/*.txt`（中文词表） | `modules/lucene-fork/src/main/resources/` | 修正 Maven 资源位置 |
| `index_system/luceneindex/src/com/feedsky/luceneindex/domain` | `modules/domain/src/main/java` | 抽出公共模型，打断循环依赖 |
| `index_system/batchindex/src` | `modules/batchindex/src/main/java` | — |
| `nlp_system/classify/{src,test,conf}` | `modules/classify/{src/main/java,src/test/java,conf}` | — |
| `nlp_system/classify/dict`、`feedskyDict` | `data/dict/` | 与 checkserver/luceneindex/classifyweb 的 5 份重复词典合并为一份 |
| `nlp_system/classify/doc` | `docs/design/classification/` | 论文、docx、vsd、流程说明 |
| `nlp_system/classifyweb/src/com`、`src/conf`、`webapp` | `modules/classifyweb/src/main/java`、`src/main/resources/conf`、`src/main/webapp` | 标准 WAR 布局 |
| `nlp_system/girlandboy` | `modules/classify`（源码）+ `legacy/girlandboy`（数据/说明） | 其源码原本就在 classify 中 |
| `spider/*/{conf,confbak,config,bin}` | `legacy/spider/<name>/` | 仅保留配置与脚本 |
| `Search 产品设计说明.doc`、`readme.txt` | `docs/design/`、`docs/original-readme.md` | readme 由 GBK 转 UTF-8 |

## 4. 源码层面的调整

为了让「SVN 时代按工程各自引用二进制 jar」的结构变成 Maven 的源码依赖，做了少量结构性调整：

1. **抽出 `modules/domain`**：`classify` 引用 `com.feedsky.luceneindex.domain`，而
   `luceneindex` 又引用 `classify` —— 原工程靠二进制 jar 绕开这个环，迁移后把 4 个领域类
   抽成独立模块，得到无环依赖图：
   `domain → lucene-fork → classify → luceneindex → indexserver`。
2. **拆出 `modules/lucene-fork`**：`luceneindex` 里混着 248 个 Lucene 源码文件和 150 个
   htmlparser 文件，它们不是本项目代码，单独成模块并在 NOTICE 中声明版权。
3. **测试类归位**：历史工程把 18 个 `*Test.java` / `test` 包下的类放在 `src/main/java`，
   统一移到 `src/test/java`（package 不变），这样 junit 可以是 test scope。
4. **兼容性修复 2 处**（详见 [build-notes.md](build-notes.md)）。
5. **作者标注补齐**（2026-12-04）：`classify` 模块原有 31 个文件带 `@author`，其余 32 个
   （含 test）没有署名，按仓库所有者要求补上 `@author tongxiaojun`；改动只涉及注释，
   编译结果不变。提交信息见 `chore(classify): 为 32 个未署名文件补充 @author tongxiaojun`。

## 5. 编码与换行

* Java 源码：597 个纯 ASCII + 176 个 UTF-8，统一按 UTF-8 读取（`project.build.sourceEncoding=UTF-8`）；
* `data/dict/*.txt`、大部分 `*.properties`：GBK/GB18030。**未做转码**（改了会改变
  `java.util.Properties` 的读取结果），在 `.gitattributes` 中标记为 `-text`，Git 不做换行/编码转换；
* 配置与脚本原为 CRLF，`.gitattributes` 统一为 LF（`.bat` 除外）。

## 6. 验证

```bash
./scripts/prepare-libs.sh
mvn -o clean package
# BUILD SUCCESS —— 11 个模块，含 luceneindex.war / classifyweb.war
```

迁移前 `mvn` 从未存在过；迁移后所有模块可一次构建通过，产物与历史部署时的 jar 结构一致。
