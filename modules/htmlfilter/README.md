# 网页正文提取与广告过滤（KCE）

从 HTML 中提取正文、标题与关键内容，过滤广告与导航噪音。

## 目录

```
LICENSE-kce.txt
README-kce.txt
README.md
conf/
doc/
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/htmlfilter -am package
```

## 依赖

* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `commons-lang:2.1`
  * `commons-logging:1.0`
  * `gnujaxp:1.0`
  * `junit:1.0`
  * `kce:1.0`

## 入口

| 类 | 说明 |
|----|------|
| `com.porva.html.keycontent.KceServer` | 正文抽取/关键内容服务 |
| `com.porva.html.keycontent.Kce` | KCE 算法入口 |
| `com.porva.html.keycontent.NewsXMLCleaner` | 新闻类页面清洗 |
| `com.porva.html.FragmentExtractor` | 正文片段抽取 |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/keycontent.properties` | 广告/导航规则、正文阈值 |
| `conf/jtidy.conf` | jtidy 解析配置 |
| `conf/log4j.properties` | 日志 |

## 备注

- 依赖第三方 `kce.jar`（`libs/kce-1.0.jar`）与 jtidy；另有 `doc/README.html` 说明。
- 包名为 `com.porva.*`（第三方 KCE 组件）与 `com.feedsky.html.*` 混用，保持原样。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
