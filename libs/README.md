# libs —— 第三方依赖（jar 不入库）

2006–2008 年的这套系统依赖 320 个 jar，按内容去重后剩 **95 个唯一 jar（约 45 MB）**。
它们绝大多数已经不在 Maven Central 上（`je`、`Ice`、`openjms`、`weka`、`mom4j`、
`cojen`、`proxool` ……），而且体积较大，因此：

* **只提交清单** `libs/MANIFEST.tsv`；
* **不提交** `libs/*.jar` 与生成的 `libs/repo/`（见根目录 `.gitignore`）。

## 目录

```
libs/
├── MANIFEST.tsv    # 提交：依赖坐标 + md5 + 来源
├── README.md       # 提交：本文件
├── *.jar           # 不入库：去重后的依赖
└── repo/           # 不入库：scripts/prepare-libs.sh 生成的 Maven 文件仓库
```

## MANIFEST.tsv 字段

| 字段 | 说明 |
|------|------|
| `group` | 固定为 `legacy.libs` |
| `artifact` | 由文件名解析出的 artifactId（如 `je`、`commons-lang`） |
| `version` | 由文件名解析出的版本；同类 jar 内容不同时追加 `.1`、`.2` 区分 |
| `file` | 去重后的文件名，如 `je-3.2.13.jar` |
| `md5` | 内容 md5，用于核对 |
| `size` | 字节数 |
| `source` | `third-party` 或 `feedsky-prebuilt`（源码已丢失的 Feedsky 自建 jar） |
| `origin` | 迁移前在 SVN trunk 中的原始路径（可能多个） |

`feedsky-prebuilt` 的 jar 是 **源码缺失** 的内部组件（`crawler`、`icesrc`、`srcstore`、
`nameserver`、`ice-bdb`、`iceburner`、`mcc`、`identifyblog`），构建时按普通依赖使用。

## 如何恢复 / 分发

1. 从 GitHub Release 下载 `libs-bundle.tar.gz`，解压到 `libs/`；
2. 执行：

   ```bash
   ./scripts/prepare-libs.sh    # 生成 libs/repo（Maven 文件仓库布局）
   mvn -o clean package
   ```

根 `pom.xml` 通过 `file://${maven.multiModuleProjectDirectory}/libs/repo` 解析这些依赖，
不会污染 `~/.m2`。

## 打包成 Release 附件

```bash
cd libs && tar czf ../libs-bundle.tar.gz *.jar && cd ..
```

建议随 GitHub Release 一起上传，README 中已给出下载说明。
