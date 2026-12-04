# mcc —— 消息中心服务端二进制

```
mcc/
├── index_mcc     # 消息中心（MCC）服务端可执行文件
└── README.md
```

## index_mcc

| 项 | 值 |
|----|-----|
| 文件 | `index_mcc` |
| 大小 | 205158 字节 |
| md5 | `9822a6cafb30e8fddfb390334323a0a7` |
| 格式 | `ELF 32-bit LSB executable, Intel 80386, dynamically linked, interpreter /lib/ld-linux.so.2, for GNU/Linux 2.2.5, not stripped` |
| 类型 | 消息中心（MCC）服务端，基于 OpenJMS 的自研网关 |
| 源码 | **缺失**（trunk 中没有对应源码，只有这个可执行文件） |

### 运行环境

这是一个 **32 位 Linux** 可执行文件，在现代 64 位系统上需要 32 位兼容库：

```bash
# Debian/Ubuntu
sudo dpkg --add-architecture i386
sudo apt-get install libc6:i386

# 检查
file index_mcc        # 应显示 ELF 32-bit LSB executable
ldd index_mcc         # 需要 /lib/ld-linux.so.2
```

### 配置

服务端读取同目录（或 `MCC_HOME`）下的 `ivrgw.ini`，即
[`modules/mcc/conf/ivrgw.ini`](../../modules/mcc/conf/ivrgw.ini)：

```ini
# 网关监听地址、JMS Provider 地址、队列/主题映射
```

### 启动

```bash
cd legacy/mcc
cp ../../modules/mcc/conf/ivrgw.ini .
./index_mcc
```

### 说明

* 该二进制是 2007 年线上部署的产物，未随 trunk 提供源码，因此按「vendored 二进制」保留，
  与 `libs/MANIFEST.tsv` 中 `source=feedsky-prebuilt` 的 jar 性质相同。
* 客户端代码在 [`modules/mcc`](../../modules/mcc)，接口为 JMS + `org.mom4j`。
* 建议在隔离的旧版 32 位环境中运行；它监听的是内网端口，不要暴露到公网。
