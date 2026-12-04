# 公共领域模型

各子系统共用的可序列化领域对象：IndexFeed、IndexItem、KeywordFrequency。

> 从 luceneindex 中抽出，用于打断 classify 与 luceneindex 的历史循环依赖。

## 目录

```
README.md
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/domain -am package
```

## 依赖

_仅依赖 JDK。_

## 备注

- 从 `luceneindex` 中抽出的 4 个可序列化领域类，被 `classify`、`luceneindex`、`indexserver` 共同使用。
- 抽出它是为了打断 `classify` 与 `luceneindex` 之间的历史循环依赖，依赖图因此变为 `domain → lucene-fork → classify → luceneindex → indexserver`。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
