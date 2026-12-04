# Lucene 2.x 中文分支（vendored）

项目内定制的 Lucene 2.x 与 htmlparser 源码：中文分词 Analyzer、中文 htmlparser。

> 第三方代码，非 Feedsky 原创；见 NOTICE。上游为 Apache Lucene 2.x（Apache-2.0）。

## 目录

```
README.md
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/lucene-fork -am package
```

## 依赖

* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `gnujaxp:1.0`
  * `je:3.2.13`
  * `log4j:1.2.13`

## 备注

- **第三方代码**：Apache Lucene 2.x 的一个修改分支（新增中文分词 Analyzer `org.apache.lucene.analysis.cw`、`chinesesegmenter`），以及随附的 htmlparser 1.x 源码。版权与许可证见根目录 [NOTICE](../../NOTICE)。
- 中文词表（`simplexu8.txt`、`tradlexu8.txt`、`bothlexu8.txt`、姓氏/数字词表）在 `src/main/resources/` 下，按包路径放置，供 `getClass().getResourceAsStream(...)` 读取。
- `*.jj` 是 JavaCC 文法，保留了当年生成 `CStandardTokenizer` 的输入；源码中的 `*TokenManager.java`、`ParseException.java` 等是生成产物（已入库）。
- 其他模块不应直接修改本模块，中文分词的改动用 `cw` 包下的 Analyzer。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
