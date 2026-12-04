#!/usr/bin/env bash
#
# 重新生成内嵌 Maven 文件仓库 libs/repo。
#
# 这些 2006-2008 年的第三方 jar（je、Ice、Lucene、hibernate、weka……）绝大多数
# 已经不在 Maven Central 上，因此仓库采用「本地文件仓库」的方式提供依赖：
#   libs/*.jar           原始 jar，按内容去重，不入库（见 .gitignore）
#   libs/MANIFEST.tsv    每个 jar 的 groupId/artifactId/version 与来源路径
#   libs/repo/           由本脚本生成的 Maven 仓库布局（同样不入库）
#
# 拿到 libs 之后，执行一次本脚本即可离线构建：
#   mvn -o clean package
#
set -euo pipefail
cd "$(dirname "$0")/.."

manifest="libs/MANIFEST.tsv"
[ -f "$manifest" ] || { echo "缺少 $manifest，请先取得 libs 归档" >&2; exit 1; }

rm -rf libs/repo
mkdir -p libs/repo

tail -n +2 "$manifest" | while IFS=$'\t' read -r group artifact version file md5 size source origin; do
  [ -n "$artifact" ] || continue
  dest="libs/repo/${group//.//}/$artifact/$version"
  mkdir -p "$dest"
  cp "libs/$file" "$dest/$artifact-$version.jar"
  cat > "$dest/$artifact-$version.pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>$group</groupId>
  <artifactId>$artifact</artifactId>
  <version>$version</version>
  <packaging>jar</packaging>
  <description>Vendored legacy dependency ($source).</description>
</project>
POM
done

count=$(find libs/repo -name '*.jar' | wc -l | tr -d ' ')
echo "libs/repo 已生成，共 $count 个依赖。"
echo "现在可以直接运行： mvn -o clean package"
