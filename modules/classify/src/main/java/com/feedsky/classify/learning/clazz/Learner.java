package com.feedsky.classify.learning.clazz;

import java.io.File;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.feedsky.classify.train.index.TrainIndex;
import com.feedsky.classify.train.naivebayes.GeneratorDirectory;
import com.feedsky.classify.util.FileUtil;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class Learner {
	
	private String codeFile;//对照表文件
	private String dictDir;//猎兔分词文件
	private String indexDir ;//原索引目录
	private String newClazzFile;//生成的新的二维表文件
	private String srcDir;//新分类的基础文件目录
	private String codeNum;//新分类的编号
	private String codeChinese ;//新分类的中文名称
	private Map clazzMap = new HashMap();
	private Map clazzReverseMap = new HashMap();
	private String encoding = "UTF-8";//对照表文件编码
	
	public static void main(String[] args){
		Learner learner = new Learner();
		String codeFile = "D:\\projectsvn\\trunk\\classify\\sogou\\code.txt";
		String indexDir = "D:\\projectsvn\\trunk\\classify\\index";//
		String dictDir = "D:\\projectsvn\\trunk\\classify\\dict";
		String newClazzFile = "D:\\projectsvn\\trunk\\classify\\newclazz.txt";
		String srcDir = "D:\\projectsvn\\trunk\\classify\\newSrc";//
		String codeNum = "12345";
		String codeChinese = "娱乐";
		learner.init(codeFile, dictDir, indexDir, newClazzFile, srcDir, codeNum, codeChinese);
		System.out.println(learner.learning());
	}
	
	/**
	 * 初始化
	 * @param codeFile
	 * @param dictDir
	 * @param indexDir
	 * @param newClazzFile
	 * @param srcDir
	 * @param codeNum
	 * @param codeChinse
	 */
	public void init(String codeFile,String dictDir,String indexDir,String newClazzFile, String srcDir,String codeNum,String codeChinese){
		this.codeFile = codeFile;
		this.dictDir = dictDir;
		this.indexDir = indexDir;
		this.newClazzFile = newClazzFile;
		this.srcDir = srcDir;
		this.codeNum = codeNum;
		this.codeChinese = codeChinese;
		
		initCodeFile();
	}
	
	/**
	 * 学习
	 *
	 */
	public boolean learning(){
		//先索引
		TrainIndex index = new TrainIndex();
		index.generatorIndex(srcDir, indexDir,dictDir,codeNum);
		//向code文件里添加新添加的分类和编码
		if( clazzMap.get(codeNum) == null && clazzReverseMap.get(codeChinese) == null){
			boolean isAppend = true;
			File f = new File(codeFile);
			if(!f.exists()){
				isAppend = false;
			}
			String lineSeparator = System.getProperty("line.separator");
			FileUtil.writeFileByLine(lineSeparator+codeNum + "," + codeChinese, codeFile, encoding, isAppend);
		}else{
			return false;
		}
		
		//生成二维表文件
		GeneratorDirectory mm = new GeneratorDirectory();
		mm.generatorClazzFile(indexDir, newClazzFile, codeFile);
		
		return true;
	}
	
	
	
	/**
	 * 初始化code文件
	 *
	 */
	public void initCodeFile(){
		
		List lines = FileUtil.LoadLines(codeFile);
		for (Iterator iter = lines.iterator(); iter.hasNext();) {
			String line = (String) iter.next();
			if((!line.equals("")) && (line.indexOf(",") != -1)){
				 String str[] = line.trim().split(",");
				
				 if(str.length > 1){
					 String code = str[0].trim();
					 String value = str[1].trim();
					 clazzMap.put(code, value);
					 clazzReverseMap.put(value, code);
				 }
			 }
			
		}
	}

	public Map getClazzMap() {
		return clazzMap;
	}

	public void setClazzMap(Map clazzMap) {
		this.clazzMap = clazzMap;
	}

	public Map getClazzReverseMap() {
		return clazzReverseMap;
	}

	public void setClazzReverseMap(Map clazzReverseMap) {
		this.clazzReverseMap = clazzReverseMap;
	}

	public String getCodeChinese() {
		return codeChinese;
	}

	public void setCodeChinese(String codeChinese) {
		this.codeChinese = codeChinese;
	}

	public String getCodeFile() {
		return codeFile;
	}

	public void setCodeFile(String codeFile) {
		this.codeFile = codeFile;
	}

	public String getCodeNum() {
		return codeNum;
	}

	public void setCodeNum(String codeNum) {
		this.codeNum = codeNum;
	}

	public String getDictDir() {
		return dictDir;
	}

	public void setDictDir(String dictDir) {
		this.dictDir = dictDir;
	}

	public String getEncoding() {
		return encoding;
	}

	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}

	public String getIndexDir() {
		return indexDir;
	}

	public void setIndexDir(String indexDir) {
		this.indexDir = indexDir;
	}

	public String getNewClazzFile() {
		return newClazzFile;
	}

	public void setNewClazzFile(String newClazzFile) {
		this.newClazzFile = newClazzFile;
	}

	public String getSrcDir() {
		return srcDir;
	}

	public void setSrcDir(String srcDir) {
		this.srcDir = srcDir;
	}
	
	
//	public static void main(String[] args) {
//		String content = "";
////		Classifyer cer = new Classifyer();
//		Classifyer cer = new Classifyer("D:\\projectsvn\\trunk\\classify\\doc\\clazz.txt","D:\\projectsvn\\trunk\\classify\\sogou\\code.txt","D:\\projectsvn\\trunk\\classify\\dict");
//		ClazzResults results = cer.clazzLearningFeed(content);
//		ArrayList keywordList = results.keywordLit;
//		ArrayList<ClazzResult> clazzList = results.clazzList;
//	}
//	
//	public void learning(){
//		//读取分类资源信息，查询内容，关键字，所属分类
//		IndexReader SourceReader = getLearningSource();
//		//记录查询结果，和评分 以及结果 TermFreqVector 
//		ArrayList resultList = getResultList(SourceReader);
//		//将结果保存到Lucene 索引中。
//		//IndexReader save
//		//分析出结果关键字，并分析结果于源之间的关系
//		//将得到的结果作为原始数据 再次 Searcher
//	}
//	
//
//	
//	private ArrayList getResultList(IndexReader reader) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	private IndexReader getLearningSource() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//	
	

}
