# 消息中心客户端（MCC）

基于 JMS 的消息中心客户端：连接工厂、发送、接收、监听器。

## 目录

```
README.md
conf/
index_mcc
pom.xml
src/
```

## 构建

```bash
cd <仓库根目录>
mvn -o -pl modules/mcc -am package
```

## 依赖

* **第三方 jar**（`legacy.libs`，见 [libs/MANIFEST.tsv](../../libs/MANIFEST.tsv)）：
  * `crawler:1.0`
  * `jms:1.1`
  * `log4j:1.2.13`
  * `mcc:1.0`

## 入口

| 类 | 说明 |
|----|------|
| `com.feedsky.jms.mcc.MCCJMSSender` | 发送消息 |
| `com.feedsky.jms.mcc.SampleListener` | 订阅示例 |
| `com.feedsky.jms.mcc.MCCJMSConnectionFactory` | JMS 连接工厂 |

## 配置

| 文件 | 说明 |
|------|------|
| `conf/ivrgw.ini` | 消息中心网关地址 |

## 备注

- 消息中心 MCC 的客户端实现，依赖 OpenJMS 0.7.7 与 `org.mom4j`（`libs/mcc-1.0.jar`）。
- `indexserver`/`luceneindex` 中也有一份同名接口，构建时使用 `crawler-1.0.jar` 里的二进制版本，因此本模块编译不依赖其他模块。
- 服务端二进制 `index_mcc`（205158 字节，md5 `9822a6cafb30e8fddfb390334323a0a7`）就在本模块根目录：它是消息中心网关，**没有源码**，32 位 Linux ELF（`/lib/ld-linux.so.2`），Git 中保留了可执行位。
- 运行 `index_mcc` 需要 32 位兼容库（`dpkg --add-architecture i386` + `apt-get install libc6:i386`），读取同目录或 `MCC_HOME` 下的 `ivrgw.ini`（即 `conf/ivrgw.ini`）。它监听内网端口，请只在隔离环境中运行。

---

返回 [仓库首页](../../README.md) ｜ 架构说明见 [docs/architecture.md](../../docs/architecture.md)。
