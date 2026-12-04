# data —— 共享词典与分类码表

这些文件被 `classify`、`luceneindex`、`indexserver`、`checkserver` 共同使用，迁移前
在 4–5 个工程目录下各存一份（完全相同的副本），现在合并为一份，共约 12 MB。

```
data/
├── dict/
│   ├── coreDict.txt         # 核心词表（词 + 词性 + 词频）        6.8 MB
│   ├── BigramDict.txt       # 二元词表（消歧用）                  3.0 MB
│   ├── IDFDict.txt          # 自建 IDF 统计（分类/关键词权重）    2.1 MB
│   ├── nr.txt / ns.txt / nz.txt / tr.txt   # 人名/地名/专名/译名
│   ├── nr.ctx.txt 等        # 对应的上下文规则
│   └── hanziPinyin.txt      # 汉字拼音表
└── classify/
    └── code.txt             # 分类编码表（C0000xx → 中文分类名）
```

## 注意

* **编码为 GBK/GB18030**，不是 UTF-8。用编辑器打开请选择 GB18030；程序里按字节读取、
  以 `GBK` 解码（历史代码即如此）。
* 这些是**运行期数据**，程序通过 `System.getProperty("dic.dir")`、`IDF.path`、
  `clazz.path` 等参数定位。迁移后路径统一到仓库的 `data/`，部署时请把
  `conf/*.properties` 中的路径指到 `data/dict` 与 `data/classify`。
* `data/` 下 **不要** 放 Lucene 索引、BDB/JDBM 数据文件——它们在 `.gitignore` 中已被排除。
* 词表来源：2006–2007 年公开中文分词词典 + Feedsky 自建统计。若包含第三方词典内容，
  请以原词典许可证为准（见 `NOTICE`）。
