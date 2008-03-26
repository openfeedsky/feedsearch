package com.feedsky.classify.train.index;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.classify.util.FileUtil;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class TrainIndex {
	private static Logger logger = Logger.getLogger(TrainIndex.class);
	private IndexWriter writer;
	private Analyzer analyzer = new WhitespaceAnalyzer();
	private Directory directory;
	private String encoding = "UTF-8";
	private String clazzCode;
	
	
	public TrainIndex(){
		
	}
	
	
	public static void main(String[] args) {
		TrainIndex index = new TrainIndex();
//		index.optimize("c:\\train\\index\\");
		index.generatorIndex("C:\\clazz1\\train", "D:\\projectsvn\\trunk\\SentimentAnalysis\\index2","D:\\projectsvn\\trunk\\classify\\dict");
//		File trainDir= new File("D:\\projectsvn\\trunk\\classify\\sogou\\SogouC\\ClassFile");
//		Directory dir = null;
//
//		try {
//			dir = FSDirectory.getDirectory(args[0]);
//			dir.clearLock("write.lock");
//			IndexWriter writer = null;
//			Analyzer analyzer1 = new WhitespaceAnalyzer();
//			
//			if (IndexReader.indexExists(dir)) {
//				writer = new IndexWriter(dir, analyzer1, false);
//			} else {
//				writer = new IndexWriter(dir, analyzer1, true);
//			}
//			
//			TrainIndex index = new TrainIndex("D:\\projectsvn\\trunk\\classify\\sogou\\SogouC\\ClassFile");
//			index.writer = writer;
//			index.visitAllFilesAndIndex(trainDir, dir);
//			
//			writer.optimize();
//			writer.close();
//
//		} catch (IOException e1) {
//			e1.printStackTrace();
//		}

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
	 * @param srcFile 索引源目录的File对象
	 * @param indexDir 索引目录
	 */
	public void generatorIndex(File srcFile,String indexDir,String dicitionaryPath){
		init(srcFile,indexDir,dicitionaryPath);
		visitAllFilesAndIndex(srcFile);
	}
	
	/**
	 * 
	 * @param srcDir 索引源目录
	 * @param indexDir 索引目录
	 */
	public void generatorIndex(String srcDir,String indexDir,String dicitionaryPath){
		File srcFile = new File(srcDir);
		init(srcFile,indexDir,dicitionaryPath);
		visitAllFilesAndIndex(srcFile);
		close();
	}
	/**
	 * 新增加分类调用(不去sogou语料库搜索)
	 * @param srcDir
	 * @param indexDir
	 * @param dicitionaryPath
	 * @param clazzName 分类编号
	 */
	public void generatorIndex(String srcDir,String indexDir,String dicitionaryPath,String clazzNameCode){
		this.clazzCode = clazzNameCode;
		File srcFile = new File(srcDir);
		init(srcFile,indexDir,dicitionaryPath);
		visitAllFilesAndIndex(srcFile);
		close();
	}
	
	/**
	 * 新增加分类调用(去sogou语料库搜索)
	 * @param srcDir
	 * @param indexDir
	 * @param dicitionaryPath
	 * @param clazzName 分类编号
	 */
	public void generatorIndexBySearch(String  srcDir,String indexDir,String dicitionaryPath,String clazzNameCode,List contentList){
		this.clazzCode = clazzNameCode;
		File srcFile = new File(srcDir);
		init(srcFile,indexDir,dicitionaryPath);
		//索引原始文件
		visitAllFilesAndIndex(srcFile);
		//索引根据原始文件搜索到的doc
		for (Iterator iter = contentList.iterator(); iter.hasNext();) {
			String content = (String) iter.next();
			addToIndex(content);
		}
		close();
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

	
	
	public void visitAllFilesAndIndex(File srcFile) {
		if (srcFile.isDirectory()) {
			String[] children = srcFile.list();
			for (int i = 0; i < children.length; i++) {
				System.out.println("i:"+i);
				visitAllFilesAndIndex(new File(srcFile, children[i]));
			}
		} else {
			addToIndex(srcFile);

		}
	}

	private void addToIndex(File file) {
		
		String dirName = file.getParentFile().getName();
		StringBuffer sb = new StringBuffer();
		try {
			String content = FileUtil.LoadContentByInputStream(new FileInputStream(file),encoding);
			
			if ( content != null ) {
				ArrayList tokens = Tagger.getFormatSegResult(content);
				
				for (int i = 0; i < tokens.size(); i++) {
					CnToken token = (CnToken)tokens.get(i);
					String text = token.termText;
					String type = token.type;
					
					sb.append(text+" ");
					/*String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
					boolean is = text.matches(regex);
					if(is==true && (type.matches("n.")||type.matches("a.")||type.matches("v."))){
						sb.append(text+" ");
					}*/
				}
				
			}

			Document doc = itemDoc(sb.toString(),dirName,file.getName());
			
			writer.addDocument(doc);
			System.out.println(dirName+":"+file.getName()+" success");
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	private void addToIndex(String  content) {
		
		StringBuffer sb = new StringBuffer();
		try {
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
			System.out.println(sb.toString());
			Document doc = itemDoc(sb.toString(),"","searcher");
			
			writer.addDocument(doc);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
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

	
}
