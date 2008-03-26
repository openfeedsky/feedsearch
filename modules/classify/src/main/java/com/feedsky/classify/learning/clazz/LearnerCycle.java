package com.feedsky.classify.learning.clazz;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.Term;
import org.apache.lucene.index.TermFreqVector;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Searcher;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;

import com.feedsky.classify.train.index.TrainIndex;
import com.feedsky.classify.train.naivebayes.GeneratorDirectory;
import com.feedsky.classify.util.FileUtil;
import com.feedsky.classify.work.naivebayes.KeyWordMap;
import com.feedsky.dict.Word;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class LearnerCycle {
	
	private String codeFile;//对照表文件
	private String dictDir;//猎兔分词文件
	private String indexDir ;//原索引目录
	private String newClazzFile;//生成的新的二维表文件
	private String srcDir;//新分类的基础文件目录
	private String codeNum;//新分类的编号
	private String codeChinese ;//新分类的中文名称
	private Map clazzMap = new HashMap();
	private Map clazzReverseMap = new HashMap();
	private String codeEncoding = "UTF-8";//对照表文件编码
	private String baseSrcEncoding = "GBK";//分类基本文件编码
	private String sogouDir ;//sogou语料库索引目录
	private Searcher searcher;
	private List keyWordList = new ArrayList();//基本文件关键词列表
	private List mainKeyWordList = new ArrayList();//基本文件里主要的关键词
	private List contentList = new ArrayList();//搜索到文件的内容列表
	private IndexReader reader;
	private int termInQueryNum = 10;
	private int keywordToSearcherNum = 100;
	private int needHitsLength = 1000;
	private Analyzer analyzer = new WhitespaceAnalyzer();
	private KeyWordMap keywordMap = new KeyWordMap();
	
	public static void main(String[] args){
		LearnerCycle learner = new LearnerCycle();
		String codeFile = "D:\\projectsvn\\trunk\\classify\\sogou\\code.txt";
		String indexDir = "D:\\projectsvn\\trunk\\classify\\index";//
		String dictDir = "D:\\projectsvn\\trunk\\classify\\dict";
		String newClazzFile = "D:\\projectsvn\\trunk\\classify\\newclazz.txt";
		String srcDir = "D:\\projectsvn\\trunk\\classify\\newSrc";//
		String sogouDir = "D:\\projectsvn\\trunk\\classify\\sogouindex";
		String codeNum = "12345";
		String codeChinese = "娱乐";
		learner.init(codeFile, dictDir, indexDir, newClazzFile, srcDir, codeNum, codeChinese,sogouDir);
		System.out.println(learner.learning(0));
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
	public void init(String codeFile,String dictDir,String indexDir,String newClazzFile, String srcDir,String codeNum,String codeChinese,String sogouDir){
		this.codeFile = codeFile;
		this.dictDir = dictDir;
		this.indexDir = indexDir;
		this.newClazzFile = newClazzFile;
		this.srcDir = srcDir;
		this.codeNum = codeNum;
		this.codeChinese = codeChinese;
		this.sogouDir = sogouDir;
		
		initCodeFile();
		
		initDict();
		
		initSearcher();
	}
	/**
	 * 初始化列兔词典文件
	 *
	 */
	public void initDict(){
		System.setProperty("dic.dir",dictDir );//初始化猎兔词典目录
	}
	
	public void initSearcher(){
		try{
			reader = IndexReader.open(sogouDir);
	        searcher = new IndexSearcher(reader);
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public boolean run(){
		
//		先索引
		TrainIndex index = new TrainIndex();
		index.generatorIndexBySearch(srcDir, indexDir,dictDir,codeNum,contentList);
		//向code文件里添加新添加的分类和编码
		if( clazzMap.get(codeNum) == null && clazzReverseMap.get(codeChinese) == null){
			boolean isAppend = true;
			File f = new File(codeFile);
			if(!f.exists()){
				isAppend = false;
			}
			String lineSeparator = System.getProperty("line.separator");
			FileUtil.writeFileByLine(lineSeparator+codeNum + "," + codeChinese, codeFile, codeEncoding, isAppend);
		}else{
			return false;
		}
		
		//生成二维表文件
		GeneratorDirectory mm = new GeneratorDirectory();
		mm.generatorClazzFile(indexDir, newClazzFile, codeFile);
		return true;
	}
	
	
	public boolean learning(int i){
		File file = new File(srcDir); 
		//遍历基本文件，并提取关键词
	    visitAllFiles(file);
	    //提取主要的关键词
	    generatorMainKeywordList();
	    //根据主要的关键词去search
	    search();
//	    Hits hits = search();
//		List contentList = processHits(hits);
//		
		return run();
		
	}
	/**
	 * 根据Hits获得content的List列表
	 * @param hits
	 * @return
	 */
	public void processHits(Hits hits){
		try{
			int num = (hits.length()>needHitsLength)?needHitsLength:hits.length();
			for(int i=0;i<num;i++){
//				Document doc = hits.doc(i);
				int docId = hits.id(i);
				TermFreqVector vector = reader.getTermFreqVector(docId, "itemContent");
				StringBuffer strBuffer = new StringBuffer();
				for (int j = 0; j < vector.size(); j++) {
					int freq = vector.getTermFrequencies()[j];
					String text = vector.getTerms()[j];
					strBuffer.append(text);
//					System.out.println("text:"+text+" "+"freq:"+freq);
				}
//				String content = doc.get("itemContent");//获得不到itemContent,以为其没有Store
				String content = strBuffer.toString();
				if(content != null && !("".equals(content))){
					contentList.add(content);
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	/**
	 * 去sogou语料库里搜索相似文章
	 * @param srcFile
	 * @return
	 */
	public void visitAllFiles(File srcFile) {
		if (srcFile.isDirectory()) {
			String[] children = srcFile.list();
			for (int i = 0; i < children.length; i++) {
				visitAllFiles(new File(srcFile, children[i]));
			}
		} else {
			generatorKeywordMap(srcFile);
		}
		
	}
	
	/**
	 * 搜索
	 * @param list
	 * @return
	 */
	public void search(){
		try{
			BooleanQuery query =new BooleanQuery();
//			int j = 0;
//			int run = 0;
//			int size = mainKeyWordList.size();
			for (Iterator iter = mainKeyWordList.iterator(); iter.hasNext();) {
				String element = (String) iter.next();
				
				TermQuery keywordQuery = new TermQuery(new Term("itemContent",element));
				query.add(keywordQuery,Occur.SHOULD);
//				j ++ ;
//				
//				if((j % termInQueryNum == 0) || (j == size)){
//					Hits hits = searcher.search(query);
//					processHits(hits);
//					run ++;
//					System.out.println("run:" + run);
//					
//					query =new BooleanQuery();
//				}
			}

			//new update begin
			Hits hits = searcher.search(query);
//			for(int i=0;i<hits.length();i++){
//				System.out.println(hits.score(i));
//			}
			processHits(hits);
			//new update end
			
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	

	/**
	 * 提取关键字
	 * @param file
	 * @param keyWordList
	 */
	public void generatorKeywordMap(File file){
		try{
			String content = FileUtil.LoadContentByInputStream(new FileInputStream(file),baseSrcEncoding);
			if ( content != null && !("".equals(content))) {
				getWordMap(content);
			}
			

		}catch(Exception e){
			e.printStackTrace();
		}
		
	}
	
	public void generatorMainKeywordList(){
		ArrayList keywordList = keywordMap.getWordList();
		
		Comparator<Word> comp = new KeywordComparator();
		Collections.sort(keywordList,comp); 
		
		for(int i=0;i<keywordToSearcherNum;i++){
			String keyword = ((Word)(keywordList.get(i))).keyword;
			mainKeyWordList.add(keyword);
		}
		System.out.println("OK");
	}
	
	/**
	 * 提取关键词及频率放到一个Map对象里
	 * @param content
	 */
	public void getWordMap(String content){
		ArrayList tokens = Tagger.getFormatSegResult(content);
//		KeyWordMap wordMap = new KeyWordMap();
		for (int i = 0; i < tokens.size(); i++) {
			CnToken token = (CnToken)tokens.get(i);
			String text = token.termText;
			String type = token.type;
			String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
			boolean is = text.matches(regex);
			if(is==true && (type.matches("n.")||type.matches("a.")||type.matches("v."))){
				keywordMap.addWord(token);
			}
		}
//		return wordMap;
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
	
	

}
class KeywordComparator implements Comparator {

	public int compare(Object o1, Object o2) {
		Word t1 = (Word) o1;
		Word t2 = (Word) o2;
		if (t1.getFreq() < t2.getFreq())
			return 1;
		else
			return 0;
	}
}
