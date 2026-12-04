# 文章自动分类（朴素贝叶斯）

中文文章分类：分词、关键词词典、朴素贝叶斯训练与在线分类。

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
mvn -o -pl modules/classify -am package
```

## 依赖

* **仓库内模块**：`modules/domain`、`modules/lucene-fork`
* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `commons-logging:1.0`
  * `crawler:1.0`
  * `jdbm:1.0`
  * `je:3.2.13`
  * `jms:1.1`
  * `junit:1.0`
  * `log4j:1.2.13`
  * `proxool:0.8.3`
  * `seg:1.0`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.classify.train.index.TrainIndex` | 训练语料建索引 |
| `com.feedsky.classify.train.naivebayes.GeneratorDirectory` | 用训练索引生成分类目录 |
| `com.feedsky.classify.work.naivebayes.Classifyer` | 在线分类（`new Classifyer("clazz.db")`） |
| `com.feedsky.classify.work.naivebayes.Test` | 分类准确度评测 |
| `com.feedsky.classify.command.LearnerByType` | 按分类反查特征词（正向学习） |
| `com.feedsky.classify.command.LearnerByKeyword` | 按关键词扩充样本（逆向学习） |
| `com.feedsky.classify.command.BaseIndexAndGeneratorDict` | 一次完成建索引 + 生成字典 |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/classify_config.properties` | 分类器参数（词典/索引/分类目录路径） |
| `conf/baseIndexAndGeneratorDict_config.properties` | 建索引与生成字典 |
| `conf/learningByKeyword_config.properties` | 关键词学习参数 |
| `conf/log4j.properties` | 日志 |

## 备注

- 运行前需设置 `clazz.path`、`code.path`、`IDF.path`、`dic.dir` 等系统属性，对应数据在仓库 `data/dict`、`data/classify`。
- 训练语料（SogouC 语料、分类训练集，共约 230 MB）与训练中间结果（`clazz.txt`、`clazzfile*.txt`）未纳入仓库，需要自行准备。
- `com.feedsky.girlandboy` 是男女识别子模块（源码在此，数据在 `legacy/girlandboy`）。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
