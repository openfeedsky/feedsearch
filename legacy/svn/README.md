# legacy/svn —— 原始 SVN 工作副本元数据（日志证据）

这里按**迁移前的原始路径**保存了 trunk 里全部 101 个 `.svn` 目录，作为「提交时间与作者」
的原始证据留存。它们是 SVN 1.4（`format 8`）的浅工作副本：

```
legacy/svn/
├── entries.tsv                       # 解析汇总：工作副本路径 / URL / revision / 时间 / 作者
├── README.md
└── <原 trunk 路径>/.svn/
    ├── entries                       # 目录级：URL、revision、last-changed 时间与作者
    ├── format                        # 内容为 "8"，即 SVN 1.4
    ├── all-wcprops                   # svn:wc:ra_dav:version-url 等属性
    └── text-base/*.svn-base          # 该目录下部分文件的原始副本（pristine copy）
```

规模：**101 个 `.svn`、823 个文件**；其中 `text-base/` 615 个（约 15 MB）。

关于体积：552 个 pristine 副本的内容与仓库里的现行文件相同，但它们是**原始 CRLF 字节**，
而仓库中的源码/资源在入库时已统一为 LF（`.gitattributes` 对 `legacy/**` 关闭了换行转换），
所以 Git 无法把两者合并成同一个 blob —— 这个归档会让仓库增加约 15 MB（压缩后更小），
换来的是「原始字节级副本」。

## 能读出什么

* **每个目录的最后一次提交**：revision（688 / 752 / 754 / 758 / 787）、时间
  （2008-03-26 ~ 2008-05-15）、作者（101 个目录均为 `tongxiaojun`）；
* **部分文件的旧版本**：`text-base/*.svn-base` 是 pristine 副本，68 个与当前源码不同，
  例如 `IndexTaskThread.java`、`girlandboy/util/Util.java`，可直接与 `modules/` 下的
  现行版本 diff，看当年改了什么；
* 每份副本对应的 SVN URL 与版本号（见 `all-wcprops`）。

## 读不出来什么

* **没有 `svn log`**：没有提交历史、提交说明、每次改动的文件列表；
* **没有逐文件条目**：`entries` 只记录目录本身，文件级作者/版本不存在于工作副本；
* **没有 `svn blame`**：无法做逐行归属；
* 这些 `.svn` 全部位于当年的 `bin/`、`classes/` 目录下，而 URL 指向 `.../src` —— 说明它们是
  把 `src` 导出/复制到 `bin` 时带出来的，不能当作可用的工作副本。

> 所以：**提交时间是目录级近似**，这也是
> [docs/svn-import.md](../../docs/svn-import.md) 里 553 个无记录文件被归入
> `2008-05-16` 占位提交的原因。

## 使用注意

* 不要在这些目录里执行 `svn` 命令：`entries` 里的 `https://192.168.40.3/...` 是 2008 年的
  内网地址，服务器早已不可达，路径也与本仓库布局不一致；
* 想解析 `entries.tsv` 之外的细节，直接读各目录下的 `entries`（纯文本，字段顺序为
  name / kind / revision / url / repos / schedule / … / last-changed 时间 / revision / author）；
* 若要还原逐文件历史，需要在当年的 SVN 服务器上执行 `svn log --xml -v` 或 `svn blame --xml`，
  或使用 `svnadmin dump` 的转储。
