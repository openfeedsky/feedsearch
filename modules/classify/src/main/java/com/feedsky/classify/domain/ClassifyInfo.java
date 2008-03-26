package com.feedsky.classify.domain;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class ClassifyInfo {

	public String codeFile;//对照表文件
	public String dictDir;//猎兔分词文件
	public String newClazzFile;//生成的新的二维表文件
	
	public String srcDir;//新分类的基础文件目录
	public String codeNum;//新分类的编号
	public String codeChinese ;//新分类的中文名称
	public String indexDir ;//原索引目录
	
	public String sogouDir;//sogou语料库索引目录
	
	public String firstClassFile;//第一次索引的原始数据目录，有一定格式限制
	
	public String resultIndexDir;//完善二维表时，根据sogou语料库的索引文件，重新生成的一个索引目录
}
