package com.feedsky.classify.train.naivebayes;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.Term;
import org.apache.lucene.index.TermEnum;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.classify.util.FileUtil;
import com.feedsky.dict.KeywordClazz;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class GeneratorDirectory {
	
	private  String indexDir = "D:\\projectsvn\\trunk\\classify\\index1";//索引目录
	private  String clazzFile = "D:\\projectsvn\\trunk\\classify\\resultFile.txt";
	private String codeFile = "";
	private  IndexSearcher searcher ;
	private  IndexReader reader;
	private String encoding = "GB2312";
	private Logger logger = Logger.getLogger(GeneratorDirectory.class);
	private HashMap clazzMap = new HashMap();
	private String[] clazzArray ;//{"C000007","C000008","C000010","C000013","C000014","C000016","C000020","C000022","C000023","C000024"};
	private BufferedWriter stdOut;
	private FileOutputStream fout = null;
	private OutputStreamWriter oout = null;

	
	public static void main(String[] args) {
//		GeneratorDirectory mm = new GeneratorDirectory();
//		mm.init();
//		mm.process();
		
		GeneratorDirectory mm = new GeneratorDirectory();
		mm.generatorClazzFile("D:/projectsvn/trunk/SentimentAnalysis/index2", "D:/projectsvn/trunk/SentimentAnalysis/data/clazzfile.txt", "D:/projectsvn/trunk/SentimentAnalysis/data/code.txt");
	}
	
	public void generatorClazzFile(String indexDir,String clazzFile,String codeFile){
		this.indexDir = indexDir;
		this.clazzFile = clazzFile;
		this.codeFile = codeFile;
		init();
		process();
	}
	
	
	public void init(){
		try{
			Directory directory = FSDirectory.getDirectory(indexDir);
			reader = IndexReader.open(directory);
		    searcher = new IndexSearcher(reader);
		   		   
		    List lines = FileUtil.LoadLinesByEncoding(codeFile,encoding);
		    
		    int size = 0;
		    for (Iterator iter = lines.iterator(); iter.hasNext();) {
				String line = (String) iter.next();
				if((!line.equals("")) && (line.indexOf(",") != -1)){
					size ++;
				}
				
			}
		    clazzArray = new String[size];
		    int j = 0;
		    for (Iterator iter = lines.iterator(); iter.hasNext();) {
				 String  line = ( String ) iter.next();
				 if((!line.equals("")) && (line.indexOf(",") != -1)){
					 String str[] = line.trim().split(",");
					
					 if(str.length > 1){
						 String code = str[0].trim();
						 String value = str[1].trim();
						 clazzMap.put(code, value);
						 
						 clazzArray[j] = code; 
					 }
					 
					j++;
				 }
			}
		    
		    
//		    Iterator it = clazzMap.keySet().iterator();
//		    while (it.hasNext()) {
//		    	String key = (String)it.next();
//		    	String value = (String)clazzMap.get(key);
//		    	System.out.println(key+":"+value);
//		    }
		    
		    
//		    clazzMap.put("C000007", "汽车");
//		    clazzMap.put("C000008", "财经");
//		    clazzMap.put("C000010", "IT");	
//		    clazzMap.put("C000013", "健康");
//		    clazzMap.put("C000014", "体育");
//		    clazzMap.put("C000016", "旅游");
//		    clazzMap.put("C000020", "教育");
//		    clazzMap.put("C000022", "招聘");
//		    clazzMap.put("C000023", "文化");
//		    clazzMap.put("C000024", "军事");
   
		}catch(Exception e){
			e.printStackTrace();
		}
		System.out.println("init success");
	}
	
	public void process(){
	    Boolean isAppend = true;
	    File file = new File(clazzFile);
	    if(!file.isFile()){
	    	file.delete();
	    	isAppend = false;
	    }
		getwriter(clazzFile , encoding , isAppend);
		
		try{
			//提取所有关键词的Term集合
		    TermEnum terms = reader.terms();
		    while (terms.next()) {
		    	//提取其中一个Term
				Term term = terms.term();
				String keyWord = term.text();
				//判断该关键词的所属域
				if(term.field().equals("itemContent")){
				    BooleanQuery booleanQuery = new BooleanQuery();
				    Query keywordQuery = new TermQuery(new Term("itemContent",keyWord));
				    booleanQuery.add(keywordQuery,Occur.MUST);
				    //到索引文件里做全部搜索
				    Hits hits = searcher.search(keywordQuery);
				    
				    KeywordClazz list = new KeywordClazz(keyWord);
				    for (int i = 0; i < hits.length(); i++) {
						Document doc = (Document)hits.doc(i);
						float score = hits.score(i);
						//doc.get("clazzName");获得分类编号
						ClazzResult result = new ClazzResult(score,doc.get("clazzName"));
						list.addResult(result);
					}
				    HashMap map = list.resultMap;
				    
				    //提取二维矩阵表
				    StringBuffer resultStr = new StringBuffer();
				   
				    for(int i=0;i<clazzArray.length;i++){
				    	//按照classArray里的顺序排列，也就是按照code文件的顺序
				    	String clazz = clazzArray[i];
				    	if(map.get(clazz) == null){
				    		resultStr.append(0 + "  ");
				    	}else{
//				    		Float score = (Float)map.get(clazz);
//				    		resultStr.append(score.floatValue() + "  ");
				    		resultStr.append(list.getValue(clazz) + "  ");
				    	}
				    }
				    

				    
				    String content = keyWord + "  " + resultStr.toString();
				    writeFileByLine(content);
				    System.out.println("process " + keyWord + " success");
				    //提取该关键词在所有分类里的分值
//				    Iterator it = map.keySet().iterator();
//				    while (it.hasNext()) {
//				        // Get key,分类编号
//				        String key = (String)it.next();
//				        Float score = (Float)map.get(key);
//				       
//				        //该关键词所在的分类以及分值
//				        String outline = keyWord + " clazz:" + (String)clazzMap.get(key) + "  score:" + score.floatValue();
//				        System.out.println(outline);
//				        logger.info(outline);
//				        
//				    }
				    
				    
	//			    matrix = new Matrix(hits.length(),2);
				}
				
				 //FileUtil.writeFileByLine(out.toString(), "D:\\projectsvn\\trunk\\classify\\out.txt", "gbk", true);
				
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		closeFile();
	}

	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}
	
	public boolean getwriter(String targetFile, String encode ,boolean append){
		FileOutputStream fout = null;
		OutputStreamWriter oout = null;
		File file = null;
		try {
			file = new File(targetFile);
			//建立目录
			file.getParentFile().mkdirs();
			fout = new FileOutputStream(file, append);
			oout = new OutputStreamWriter(fout, encode);
			stdOut = new BufferedWriter(oout);
			
		} catch (IOException e) {
			logger.error(e);
			return false;
		} 
		return true;
	}
	
	public void closeFile(){
		try {
			if (stdOut != null) {
				stdOut.close();
				stdOut = null;
			}

			if (oout != null) {
				oout.close();
				oout = null;
			}

			if (fout != null) {
				fout.close();
				fout = null;
			}
		} catch (IOException e2) {
			e2.printStackTrace();
		}
	}
	
	/**
	 * 一行一行的写
	 * @param fileContent 文件内容
	 * @param targetFile 文件描述符
	 * @param encode 编码类型
	 * @param append 是否追加 
	 */
	public  boolean writeFileByLine(String fileContent) {
		try {
			stdOut.write(fileContent + "\r\n");
		} catch (IOException e) {
			logger.info(e);
			e.printStackTrace();
		}	
		return true;
	}

	
}


