# 构建说明

## 1. 工具链

| 项 | 建议版本 | 说明 |
|----|----------|------|
| JDK | 8 或 11 | 源码按 `source/target 8` 编译；原工程为 Java 5（class 49），语法完全兼容 |
| Maven | 3.6+ | 使用了 `${maven.multiModuleProjectDirectory}` 定位 `libs/repo` |
| 操作系统 | macOS / Linux | 启动脚本为 bash；Windows 需自行转换 |

之所以不直接用 `release 5/6`：JDK 11 已移除对 5/6 的支持，而源码中并未使用 7/8 的新语法，
`8` 是最稳妥的目标。

## 2. 构建

```bash
# 1) 准备依赖（首次）
#    把 libs-bundle.tar.gz 解压到 libs/，然后：
./scripts/prepare-libs.sh

# 2) 构建
mvn clean package                          # 全部模块（首次需联网取 Maven 插件）
mvn -o clean package                       # 插件已缓存后离线构建
mvn -o -pl modules/indexserver -am package # 只构建某个模块及其依赖
```

产物：

```
modules/*/target/*.jar
modules/classifyweb/target/classifyweb.war
```

## 3. 依赖是怎么来的

原工程每个目录下都有一个 `lib/`，320 个 jar 大量重复（同一个 `je-3.2.13.jar` 出现 4 次）。
迁移脚本做了三件事：

1. 按 **md5 去重**，得到 95 个唯一 jar；
2. 用文件名解析出 `artifactId` / `version`，统一发布到 `legacy.libs` 组；
3. 生成 `libs/MANIFEST.tsv` 记录坐标、md5、来源路径与「是否 Feedsky 自建二进制」。

`pom.xml` 中的依赖是这样被自动推导出来的：扫描每个模块 `src/**/*.java` 的 `import`
→ 在 jar 的 class 索引里查 → 命中则加入依赖；命中其他模块源码则加模块依赖。
解析规则与例外写在 `docs/build-notes.md` 下一节。

`prepare-libs.sh` 把这些 jar 铺成 Maven 文件仓库：

```
libs/repo/legacy/libs/<artifact>/<version>/<artifact>-<version>.jar|.pom
```

根 pom 通过 `file://${maven.multiModuleProjectDirectory}/libs/repo` 引用，构建不需要联网，
也不会往 `~/.m2` 里塞东西。若想安装到本地仓库，也可以：

```bash
for j in libs/*.jar; do ...; done   # 或直接用 prepare-libs.sh 的产物
mvn install:install-file -Dfile=libs/je-3.2.13.jar \
    -DgroupId=legacy.libs -DartifactId=je -Dversion=3.2.13 -Dpackaging=jar
```

## 4. 依赖解析中的人工干预

历史代码有几处「用全限定名引用、没有 import」，纯 import 扫描抓不到，已在生成脚本中显式声明：

| 模块 | 补充依赖 | 原因 |
|------|----------|------|
| `luceneindex` | `ice`、`servlet-api`、`jdom` | ICE 存根直接写 `Ice.ObjectPrx`；`EncodingFilter` 实现 `javax.servlet.Filter`；`JDOMSource` |
| `indexserver` | `ice`、`jdom` | 同上（`appice`、`FeedCenter` 包） |
| `batchindex` | `ice` | ICE 存根 |
| `classifyweb` | `jcommon` | JFreeChart 的 `org.jfree.ui.Drawable` 在 jcommon 中 |

另外，`lucene-core-2.1.0/2.2.0.jar` 与 `htmlparser.jar` 被 `modules/lucene-fork` 的源码取代：
`classify` / `luceneindex` / `indexserver` 一律使用仓库内的 Lucene 分支，避免同一份
`org.apache.lucene` 类出现两个版本。

## 5. 为通过编译所做的代码改动（2 处）

原代码里有两处「源码与 2008 年打出的 jar 不一致」的问题，导致今天无法直接编译。改动最小、
语义与同仓库其他调用保持一致：

### 5.1 `IndexTaskThread` 缺少字段声明

`modules/luceneindex/.../work/IndexTaskThread.java` 的构造器给 `feedInfoCreator` 赋值，
但类里没有这个字段（原文件丢了声明）：

```java
private Classifyer classifyer;
/** 构造器里赋值，原文件漏掉了字段声明（历史遗留 bug）。 */
private FeedInfoCreator feedInfoCreator;
```

### 5.2 `GeneratorIndex` 调用了不存在的无参构造器

`com.feedsky.classify.work.naivebayes.Classifyer` 只有
`Classifyer(String dictName)` 和 `Classifyer(String clazz, String code, String dictName)`。
`GeneratorIndex` 却调用 `new Classifyer()`。按 `IndexServer` 中的同样用法改为：

```java
classifyer = new Classifyer("clazz.db");
```

（两者都先 `System.setProperty("clazz.path"/"code.path"/"IDF.path", ...)` 再构造，
`dictName` 指的是 BDB 字典名。）

两处改动均由迁移脚本自动施加，并记录在此；如果你要对照原始 SVN 代码，搜索这两个文件即可。

## 6. 测试代码

18 个 `*Test.java` / `test` 包下的类从 `src/main/java` 移到了 `src/test/java`，
junit 使用 `test` scope。这些是 2007 年的手工验证类（多数带 `main`），依赖本地数据与
中间件，`mvn test` 不会真正跑断言：

```bash
mvn -o test          # 仅编译测试源码
```

## 7. 已知未解析项

| 项 | 说明 |
|----|------|
| `com.feedsky.topicDT.db.Result` | 全仓库（含所有 jar）都没有这个类，属于已丢失的 `topicDT` 工程；引用它的 `ResultJdbcDAO` 整个文件本来就是注释块，不影响编译 |
| `bin/` 下 shell 脚本 | 使用 2007 年的绝对路径（`/data/...`），仅作部署参考 |
| `conf/*.properties` | 含内网 IP、数据库账号占位、旧目录，需要按环境改写 |
| 运行期依赖 | ICE 3.1.1、JE 3.2、MySQL 5.0、OpenJMS 0.7.7，Maven 只保证编译 |

## 8. 常见问题

**Q: `Could not find artifact legacy.libs:xxx`**
A: 没有执行 `./scripts/prepare-libs.sh`，或 `libs/*.jar` 缺失。

**Q: 编译报 `package Ice does not exist`**
A: 同上，`ice-1.0.jar` 缺失；确认 `libs/MANIFEST.tsv` 中有 `artifact=ice` 的行。

**Q: 想加一个新的老 jar**
A: 放进 `libs/`，在 `MANIFEST.tsv` 里加一行（`group=legacy.libs`），重新执行
`./scripts/prepare-libs.sh`，再在模块 pom 里声明同名坐标。

**Q: 中文注释乱码**
A: Java 源码是 UTF-8；`data/dict` 与 `conf` 里的中文是 GBK，这是历史文件的原始编码，
用 GB18030 打开即可。
