package com.feedsky.indexserver.index;

import java.io.IOException;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.RAMDirectory;

import com.feedsky.indexserver.exception.IndexManagerException;
import com.feedsky.indexserver.utils.DateUtil;
import com.feedsky.jms.Sender;

public class RamIndexManager {
	private static Logger logger = Logger.getLogger(RamIndexManager.class);
	private RAMDirectory indexDir;
	private IndexWriter indexWriter;
	private Analyzer cnAnalyzer;
	private Sender sender;
	
	private int mergeFactor = 100;//磁盘里达到多少後会自动合并
	private int maxMergeDocs = 2147483647;//内存中达到多少会向磁盘写入
	private int maxFieldLength = 2000;//索引的最大文章长度
	private int maxBufferedDocs = 10000;//这个参数不能要，要不然不会自动合并了
	private int indexCount = 0;
	private int sendindexNum = 1000; //单位byte
	
    
	public RamIndexManager(Properties indexWriterProperties,Analyzer cnAnalyzer,Sender sender) throws IndexManagerException {
		super();
		setIndexWriter(indexWriterProperties);
		this.cnAnalyzer= cnAnalyzer;
		this.sender =sender;
		initIndexManager();
	}
	
	public void setCnAnalyzer(Analyzer cnAnalyzer) {
		this.cnAnalyzer = cnAnalyzer;
	}

	public void setIndexWriter(Properties indexWriterProperties){
		try {
			if(indexWriterProperties!= null){
				Integer mergeFactor = Integer.valueOf(indexWriterProperties.getProperty("mergeFactor"));
				Integer maxMergeDocs = Integer.valueOf(indexWriterProperties.getProperty("maxMergeDocs"));
				Integer maxFieldLength = Integer.valueOf(indexWriterProperties.getProperty("maxFieldLength"));
				Integer maxBufferedDocs = Integer.valueOf(indexWriterProperties.getProperty("maxBufferedDocs"));
				Integer sendindexNum = Integer.valueOf(indexWriterProperties.getProperty("sendindexNum"));
				
				if(mergeFactor != null && mergeFactor !=0 ) this.mergeFactor = mergeFactor;
				if(maxMergeDocs != null && maxMergeDocs!=0) this.maxMergeDocs = maxMergeDocs;
				if(maxFieldLength != null && maxFieldLength!=0) this.maxFieldLength = maxFieldLength;
				if(maxBufferedDocs != null && maxBufferedDocs!=0) this.maxBufferedDocs = maxBufferedDocs;
				if(sendindexNum != null && sendindexNum!=0) this.sendindexNum = sendindexNum;
			}
		} catch (NumberFormatException e) {
			logger.info("Error! can't set RAMindexWriter Property! " + e );
		}
	}
	
	public void initIndexManager() throws IndexManagerException{
		try {
			boolean create = false;
			indexDir = new RAMDirectory();
			//if (IndexReader.isLocked(indexDir)) IndexReader.unlock(indexDir); //解锁
			if(!IndexReader.indexExists(indexDir)) create = true; 	//判断是索引目录 是否存在
			//如果是第一次，则生成segment文件
			indexWriter =  new IndexWriter(indexDir,cnAnalyzer,create);
			indexWriter.setMergeFactor(mergeFactor);
			indexWriter.setMaxMergeDocs(maxMergeDocs);
			indexWriter.setMaxFieldLength(maxFieldLength);
			
			//indexWriter.setMaxBufferedDocs(maxBufferedDocs);
		} catch (Exception e) {
			throw new IndexManagerException("init RAMindexWriter Error Error:"+e);
		}
	}
	
	public void addDocument(Document doc) throws IndexManagerException{
		synchronized (this) {
			if(indexWriter == null) {
				initIndexManager();
				System.out.println(" ================================ init RAMindexWriter success!");
				logger.info(" ================================ init RAMindexWriter success!");
			}
			
			try {
				long s = System.currentTimeMillis();
				indexWriter.addDocument(doc);
				indexWriter.flush();
				indexCount++;
				long e = System.currentTimeMillis();
				logger.info("insert time:"+(e-s)+"ms count:"+indexCount);
			} catch (IOException e) {
				throw new IndexManagerException("Error! insert doc to RAMindexWriter Error:"+ e);
			}

			if(indexCount>=sendindexNum){
				try {
					indexWriter.close();
					sender.send(indexDir);
				} catch (Exception e) {
					logger.info("cant't send RamDirectory to mcc! error:" + e);
					System.exit(1);
				}
				initIndexManager();
				indexCount = 0;
			}
		}
	}
	
	public void optimize() throws IndexManagerException{
		if(indexWriter == null) initIndexManager();
		try {
			indexWriter.optimize();
			indexCount = 0;
			logger.info("optimize success! time:"+(DateUtil.getTodayHour()));
			System.out.println("+++++++++++++ optimize success! time:"+(DateUtil.getTodayHour()));
		} catch (IOException e) {
			throw new IndexManagerException("Error! optimize Error:"+e);
		}
		
	}
	
	public long getIndexDocMax() throws IndexManagerException{
		if(indexWriter == null) initIndexManager();
		long max = 0;
		try {
			IndexReader reader = IndexReader.open(indexDir);
			max = reader.maxDoc();
		} catch (IOException e) {
			throw new IndexManagerException("Error! reader index Max Doc form Error:"+e);
		}
		return max;
	}
	
	public void close() throws IndexManagerException{
		try {
			indexWriter.close();
		} catch (IOException e) {
			throw new IndexManagerException("Error! Can't close RAMindexWriter form Error:"+e);
		}
	}
}
