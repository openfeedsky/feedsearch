# 分类 Web 应用

Servlet + JFreeChart 的分类结果展示站点。

## 目录

```
README.md
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/classifyweb -am package
```

## 依赖

* **仓库内模块**：`modules/classify`
* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `jcommon:0.9.6`
  * `jfreechart:0.9.21`
  * `servlet-api:1.0`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.web.classify.Classify` | Servlet（/classify） |
| `com.feedsky.web.searchmanager.CurveServlet` | 曲线图 Servlet |

## 配置

| 文件 | 说明 |
|------|------|
| `src/main/resources/conf/classify.properties` | 分类器与数据路径 |
| `src/main/webapp/WEB-INF/web.xml` | Servlet 映射 |

## 备注

- 打包为 WAR：`mvn -o -pl modules/classifyweb -am package` → `target/classifyweb.war`。
- 依赖 `modules/classify` 与 JFreeChart 0.9.21（图表）；运行需要 Servlet 容器（Tomcat 5/6 时代）。
- `WEB-INF/data` 下的分类码表与词表已合并到仓库 `data/`，部署时按 `classify.properties` 指的路径放置。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
