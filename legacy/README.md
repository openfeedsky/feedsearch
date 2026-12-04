# legacy —— 只有二进制、没有源码的子系统

2006–2008 年的 SVN trunk 里，爬虫、检索前端、链接分析等子系统在本仓库对应的版本中
**只有编译好的 jar 与部署配置，没有源码**。为了不丢失上下文，这里保留它们的配置、
调度脚本与说明，源码缺失的部分明确标注。

```
legacy/
├── mcc/                       # 消息中心服务端二进制 index_mcc（无源码）
├── spider/                    # 爬虫集群（无源码）
│   ├── crawler/               #   RSS 抓取节点：conf（feedsky/csdn 两套）、bin 启动脚本
│   ├── crawlernew/            #   抓取节点的新版本配置
│   ├── iceBurner/             #   ICE 服务端配置（config/*.server）
│   └── iceSrc/                #   ICE 客户端配置（config/*.client）
├── girlandboy/                # 男女识别（源码在 modules/classify，这里只有数据与说明）
└── deploy-scripts/            # 当年各服务的启动脚本（路径与类名已失效，仅作参考）
```

## 这些子系统缺什么

| 子系统 | 现状 | 影响 |
|--------|------|------|
| `spider` | 仅有 `crawler-1.0.jar`、`icesrc-1.0.jar`、`srcstore-1.0.jar`、`nameserver.jar`、`iceburner-1.0.jar`（已按 md5 去重收进 `libs/`，标记为 `feedsky-prebuilt`） | 无法修改抓取策略，只能按配置运行历史 jar；`libs/MANIFEST.tsv` 记录了它们的原始路径 |
| `mcc` 服务端 | 只有 32 位 Linux ELF 可执行文件 `index_mcc`（205 KB，md5 `9822a6ca...`），没有源码 | 客户端在 `modules/mcc`，服务端只能按二进制运行，需 32 位兼容库，见 [`mcc/README.md`](mcc/README.md) |
| `search_system` | 无 jar、无源码；`modules/indexserver/examples` 里保留了 `SearchServerDemo`/`SearchClientDemo` 示例 | 检索前端需要按设计文档重写 |
| `link_system`（pagerank/peoplerank） | 无源码，仅有设计文档与 slice 定义（见 `docs/architecture.md`） | — |
| `store_system` / `monitor_system` / `ad_system` | 无源码 | — |

## 部署脚本说明

`deploy-scripts/` 下的 shell 脚本是从其他项目复制后改的（例如 `indexserver` 的脚本里
`mainClass` 仍写着 `com.moviebox.baofeng...`），**不能直接使用**。保留它们只为说明当年
的启动方式（`JAVA_OPTS`、classpath、日志目录、`nohup` 用法）。真正启动时请用：

```bash
java -cp "modules/<module>/target/*.jar:modules/<module>/conf:libs/*" \
     <模块 README 中列出的启动类>
```

## 爬虫配置

`spider/*/conf` 是当年线上配置，含：

* `feedsky_*` / `csdn_*` / `other_*` 三套抓取策略（站点列表、并发、超时、UA）；
* `*_quartz_job.xml`：Quartz 调度（抓取、发现、数据搬运）；
* `je_*.properties`：Berkeley DB 环境（source / cache / burner）；
* `ice.client.config`：ICE 客户端端点配置。

这些文件里有内网 IP 与目录（`/home/search/...`），需按环境改写。
