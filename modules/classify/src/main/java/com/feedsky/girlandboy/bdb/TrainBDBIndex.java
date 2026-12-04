package com.feedsky.girlandboy.bdb;

import java.io.IOException;
import java.util.ArrayList;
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

import com.feedsky.girlandboy.bdb.BDBManager.DataEntry;
import com.feedsky.girlandboy.bdb.BDBManager.DbCursor;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;
import com.sleepycat.je.Database;
import com.sleepycat.je.DatabaseException;


/**
 * @author tongxiaojun
 */
public class TrainBDBIndex {
	private static Logger logger = Logger.getLogger(TrainBDBIndex.class);
	private IndexWriter writer;
	private Analyzer analyzer = new WhitespaceAnalyzer();
	private Directory directory;
	private String encoding = "GBK";
	private String clazzCode;
	
	private BDBManager manager;
	private long count;
	
	
	public TrainBDBIndex(){
		
	}
	
	
	public static void main(String[] args) {
		TrainBDBIndex index = new TrainBDBIndex();
		index.init("D:/projectsvn/trunk/girlandboy/data/bdb3", "D:/projectsvn/trunk/girlandboy/data/index5","D:\\projectsvn\\trunk\\classify\\dict",75000-60263);
		try {
			index.doIndex();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 初始化
	 * @param srcFile
	 */
	public void init(String BDBFile,String indexDir,String dicitionaryPath,long count){
		try{
			if(System.getProperty("dic.dir") == null){
				System.setProperty("dic.dir",dicitionaryPath );//初始化猎兔词典目录
			}
			this.count =count;
			manager = new BDBManager();
			manager.init(BDBFile);
			
			directory = FSDirectory.getDirectory(indexDir);
			analyzer = new WhitespaceAnalyzer();
			if(IndexReader.isLocked(directory)) directory.clearLock("write.lock");
			if (IndexReader.indexExists(directory)) {
				writer = new IndexWriter(directory, analyzer, false);
			} else {
				writer = new IndexWriter(directory, analyzer, true);
			}
			logger.info("init success!");
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
		}
	}
	
	private void doIndex() throws DatabaseException {
		/*List dbList = manager.getMyDbEnvironment().getDatabaseNames();
		for (int i = 0; i < dbList.size(); i++) {
			String dbName = (String)dbList.get(i);
			logger.info("start index "+dbName+" ...");
			generatorIndexFromBDB(dbName);
			
			logger.info("index "+dbName+" success!");
		}*/
		generatorIndexFromBDB(manager.girlDBName);
		close();
		logger.info("index all!");
	}

	
	public void generatorIndexFromBDB(String dbName){
		this.clazzCode = dbName;
		Database database = null;
		
		try {
			DbCursor cursor = manager.getCursor(dbName, "gbk");
			DataEntry entry = null;
			String clazzName = "";
			if(manager.girlDBName.equals(dbName)) clazzName = "girl";
			if(manager.boyDBName.equals(dbName)) clazzName ="boy";
			
			int indexCount = 0;
			while((entry=cursor.next())!=null){
					String key = entry.getKey();
					String value= entry.getValue();
					if(addToIndex(key,value,clazzName)) indexCount++;
					System.out.println(indexCount);
					
					if(indexCount == count) break;
					
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
		
	private boolean addToIndex(String fileName,String content,String clazzName) {
		boolean success = false;
		StringBuffer sb = new StringBuffer();
		try {
			int txtCount = 0;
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
						txtCount++;
					}
				}	
			}
			
			if(txtCount>10) {
				Document doc = itemDoc(sb.toString(),clazzName,fileName);
				writer.addDocument(doc);
				success = true;
			}
			
			return success;
		} catch (Exception e) {
			e.printStackTrace();
			return success;
		}
		
	}
	
	
	
	public  Document itemDoc(String content,String clazzName,String fileName) {
		Document doc = new Document();
		doc.add(new Field("fileName",fileName, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("clazzName",clazzName, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("itemContent", content,Field.Store.NO, Field.Index.TOKENIZED, Field.TermVector.YES));
		return doc;
	}
	
	public void initIndex(String indexDir){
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
	
	
	public void optimize(String indexDir){
		try{
			initIndex(indexDir);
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

	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}

	
}

