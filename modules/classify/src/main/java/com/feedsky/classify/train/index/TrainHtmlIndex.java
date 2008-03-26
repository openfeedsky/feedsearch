package com.feedsky.classify.train.index;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.htmlparser.Node;
import org.htmlparser.NodeFilter;
import org.htmlparser.Parser;
import org.htmlparser.util.NodeList;

import com.feedsky.classify.util.FileUtil;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;

/**
 * 索引 Html 训练文件 
 * @author tongxiaojun
 *
 */
public class TrainHtmlIndex {
	private static Logger logger = Logger.getLogger(TrainHtmlIndex.class);
	private IndexWriter writer;
	private Analyzer analyzer = new WhitespaceAnalyzer();
	private Directory directory;
	private String encoding = "GBK";
	private String clazzCode = "C000000"; //需要制定分类
	private int count = 0;
	private int indexNum = 0;
	private String html="htm"; //html 扩展名称
	private String writeToTxtDir = "D:\\projectsvn\\trunk\\classify\\sogou\\SogouC\\ClassFile";
	public static  int number = 0;
	
	public static void main(String[] args) {
		
		TrainHtmlIndex index = new TrainHtmlIndex();
		index.setClazzCode("C000027");
		index.setEncoding("GBK");
		index.setHtml("html");
		index.setIndexNum(8000);
		index.generatorHtmlIndex("C:\\src\\music.cn.yahoo.com", "D:\\projectsvn\\trunk\\classify\\trainsource\\C000015","D:\\projectsvn\\trunk\\classify\\dict");
		
	}
	
	/**
	 * 初始化
	 * @param srcFile
	 */
	public void init(File srcFile,String indexDir,String dicitionaryPath){
		try{
			if(System.getProperty("dic.dir") == null){
				System.setProperty("dic.dir",dicitionaryPath );//初始化猎兔词典目录
			}
			
			directory = FSDirectory.getDirectory(indexDir);
			analyzer = new WhitespaceAnalyzer();
			directory.clearLock("write.lock");
			if (IndexReader.indexExists(directory)) {
				writer = new IndexWriter(directory, analyzer, false);
			} else {
				writer = new IndexWriter(directory, analyzer, true);
			}
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
		}
	}
	
	public void init(String indexDir){
		try {
			directory = FSDirectory.getDirectory(indexDir);
			analyzer = new WhitespaceAnalyzer();
			
			if (IndexReader.indexExists(directory)) {
				writer = new IndexWriter(directory, analyzer, false);
			} else {
				writer = new IndexWriter(directory, analyzer, true);
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
		
	/**
	 * 
	 * @param srcDir 索引源目录
	 * @param indexDir 索引目录
	 */
	public void generatorHtmlIndex(String srcDir,String indexDir,String dicitionaryPath){
		File srcFile = new File(srcDir);
		init(srcFile,indexDir,dicitionaryPath);
		visitAllFilesAndIndex(srcFile);
		close();
	}
	
	//遍历目录并索引
	public void visitAllFilesAndIndex(File srcFile) {
		if (srcFile.isDirectory()) {
			String[] children = srcFile.list();
			for (int i = 0; i < children.length; i++) {
				visitAllFilesAndIndex(new File(srcFile, children[i]));
			}
		} else {
			String[] names = srcFile.getName().split("\\."); 
			if(names.length == 2 ) {
				try {
					writeToTxt(srcFile,names[0]);
//					addToIndex(srcFile);
					count++;
					System.out.println("count: "+count);
				} catch (Exception e) {
					e.printStackTrace();
					logger.info(e);
				}
			}
		}
	}

	
	public void optimize(String indexDir){
		try{
			init(indexDir);
			close();
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
		}
	}
	
	/**
	 * 关闭writer并优化
	 *
	 */
	public void close(){
		try{
			if(writer != null){
				writer.optimize();
				writer.close();
			}
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
		}
	}
	
	public void writeToTxt(File file,String fileName){
		String dirName = file.getParentFile().getName();
		StringBuffer sb = new StringBuffer();
		try {
			String content = FileUtil.LoadContentByInputStream(new FileInputStream(file),encoding);
			content = Html2Text(content); //提取内容
			if ( content != null ) {
				ArrayList tokens = Tagger.getFormatSegResult(content);
				
				for (int i = 0; i < tokens.size(); i++) {
					CnToken token = (CnToken)tokens.get(i);
					String text = token.termText;
					String type = token.type;
					
					String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
					boolean is = text.matches(regex);
					if(is==true && (type.matches("n.")||type.matches("a.")||type.matches("v."))){
						sb.append(text+" ");
					}
				}
				
			}
			
			FileUtil.writeFile(sb.toString(), writeToTxtDir + File.separator + clazzCode + File.separator + fileName + (number++) + ".txt", encoding, false);
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	/**
	 * 索引Html 文件
	 * @param file
	 */
	private void addToIndex(File file) {
		
		String dirName = file.getParentFile().getName();
		StringBuffer sb = new StringBuffer();
		try {
			String content = FileUtil.LoadContentByInputStream(new FileInputStream(file),encoding);
			content = Html2Text(content); //提取内容
			if ( content != null ) {
				ArrayList tokens = Tagger.getFormatSegResult(content);
				
				for (int i = 0; i < tokens.size(); i++) {
					CnToken token = (CnToken)tokens.get(i);
					String text = token.termText;
					String type = token.type;
					
					String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
					boolean is = text.matches(regex);
					if(is==true && (type.matches("n.")||type.matches("a.")||type.matches("v."))){
						sb.append(text+" ");
					}
				}
				
			}

			Document doc = itemDoc(sb.toString(),clazzCode,file.getName());
			
			writer.addDocument(doc);
			System.out.println(dirName+":"+file.getName()+" success");
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	//	提取文字部分，去掉Html标签
	public static String Html2Text(String inputHtml) throws Exception {
	        StringBuffer text = new StringBuffer();
	        if(inputHtml==null|"".equals(inputHtml)){ //处理 html 为空的情况
	        	return "";
	        }
	        Parser parser = Parser.createParser(inputHtml,null);
	        
	        // 找到所有的节点
	        NodeList nodes = parser.extractAllNodesThatMatch(new NodeFilter() {
	            public boolean accept(Node node) {
	                return true;
	            }
	        });
	        
	        //遍历所有的节点
	        if(nodes!=null){
		        for (int i = 0; i < nodes.size(); i++) {
		        	Node node = nodes.elementAt(i);
		        	String nodeText=node.toPlainTextString();
		        	String regex = "[^\u4E00-\u9fa5]+";
			        String replaceText = nodeText.replaceAll(regex, ","); //提取出中文 没有考虑英文的情况 因为有代码混入
			        text.append(replaceText);
				}
	        }
	        
	        return text.toString();
	    }
	
	public  Document itemDoc(String content,String clazzName,String fileName) {
		Document doc = new Document();
		doc.add(new Field("fileName",fileName, Field.Store.YES,Field.Index.UN_TOKENIZED));
		if(!("".equals(clazzCode)) && (clazzCode != null)){
			clazzName = clazzCode;
		}
		doc.add(new Field("clazzName",clazzName, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("itemContent", content,Field.Store.NO, Field.Index.TOKENIZED, Field.TermVector.YES));
		return doc;
	}

	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}

	public void setClazzCode(String clazzCode) {
		this.clazzCode = clazzCode;
	}

	public void setHtml(String html) {
		this.html = html;
	}

	public void setIndexNum(int indexNum) {
		this.indexNum = indexNum;
	}
	
	
	
	
	
	

	
}
