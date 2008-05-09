package com.feedsky.indexserver.index;

import java.io.IOException;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.Term;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.indexserver.exception.IndexManagerException;
import com.feedsky.indexserver.utils.DateUtil;

public class IndexManager {
	private static Logger logger = Logger.getLogger(IndexManager.class);
	private String indexDirPath;
	private Directory indexDir;
	private IndexWriter indexWriter;
	private Analyzer cnAnalyzer;
	
	private int mergeFactor = 100;//磁盘里达到多少後会自动合并
	private int maxMergeDocs = 2147483647;//内存中达到多少会向磁盘写入
	private int maxFieldLength = 2000;//索引的最大文章长度
	private int maxBufferedDocs = 10000;//这个参数不能要，要不然不会自动合并了
	private int indexCount = 0;
	private int optimizeCount = 10000;
	
    
	public IndexManager(String indexDirPath,Properties indexWriterProperties,Analyzer cnAnalyzer) throws IndexManagerException {
		super();
		this.indexDirPath = indexDirPath;
		setIndexWriter(indexWriterProperties);
		this.cnAnalyzer= cnAnalyzer;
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
				Integer optimizeCount = Integer.valueOf(indexWriterProperties.getProperty("optimizeCount"));
				
				if(mergeFactor != null && mergeFactor !=0 ) this.mergeFactor = mergeFactor;
				if(maxMergeDocs != null && maxMergeDocs!=0) this.maxMergeDocs = maxMergeDocs;
				if(maxFieldLength != null && maxFieldLength!=0) this.maxFieldLength = maxFieldLength;
				if(maxBufferedDocs != null && maxBufferedDocs!=0) this.maxBufferedDocs = maxBufferedDocs;
				if(optimizeCount != null && optimizeCount!=0) this.optimizeCount = optimizeCount;
			}
		} catch (NumberFormatException e) {
			logger.info("Error! can't set indexWriter Property! " + e );
		}
	}
	
	public void initIndexManager() throws IndexManagerException{
		try {
			boolean create = false;
			indexDir = FSDirectory.getDirectory(indexDirPath);
			if (IndexReader.isLocked(indexDir)) IndexReader.unlock(indexDir); //解锁
			if(!IndexReader.indexExists(indexDir)) create = true; 	//判断是索引目录 是否存在
			//如果是第一次，则生成segment文件
			indexWriter =  new IndexWriter(indexDir,cnAnalyzer,create);
			indexWriter.setMergeFactor(mergeFactor);
			indexWriter.setMaxMergeDocs(maxMergeDocs);
			indexWriter.setMaxFieldLength(maxFieldLength);
			
			//indexWriter.setMaxBufferedDocs(maxBufferedDocs);
		} catch (Exception e) {
			throw new IndexManagerException("init IndexManger Error Path:" + indexDirPath +" "+e);
		}
	}
	
	public void addDocument(Document doc) throws IndexManagerException{
		synchronized (this) {
			if(indexWriter == null) {
				initIndexManager();
				System.out.println(" ================================ init indexWriter success!");
				logger.info(" ================================ init indexWriter success!");
			}
			
			try {
				long s = System.currentTimeMillis();
				indexWriter.addDocument(doc);
				indexWriter.flush();
				++indexCount;
				long e = System.currentTimeMillis();
				logger.info("insert time:"+(e-s)+"ms count:"+indexCount);
			} catch (IOException e) {
				throw new IndexManagerException("Error! insert doc to IndexWriter Path:" + indexDirPath+" "+ e);
			}
			
			if(indexCount%optimizeCount==0) optimize();
		}
	}
	
	//删除指定Term 的Document
	public synchronized void delete(Term term) throws IndexManagerException{
		try {
			indexWriter.deleteDocuments(term);
			indexWriter.flush();
		} catch (IOException e) {
			throw new IndexManagerException("Error! delect doc Error:"+ e);
		}
	}
	
	public void addDirectory(Directory dir) throws IndexManagerException{
		synchronized (this) {
			if(indexWriter == null) {
				initIndexManager();
				System.out.println(" ================================ init indexWriter success!");
				logger.info(" ================================ init indexWriter success!");
			}
			
			try {
				long s = System.currentTimeMillis();
				indexWriter.addIndexesNoOptimize(new Directory[]{dir});
				++indexCount;
				long e = System.currentTimeMillis();
				logger.info("insert time:"+(e-s)+"ms indexCount:"+indexCount);
			} catch (IOException e) {
				throw new IndexManagerException("Error! insert doc to IndexWriter Error:"+ e);
			}
			
			if(indexCount%optimizeCount==0) optimize();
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
			throw new IndexManagerException("Error! optimize Path"+indexDirPath+" "+e);
		}
		
	}
	
	public long getIndexDocMax() throws IndexManagerException{
		if(indexWriter == null) initIndexManager();
		long max = 0;
		try {
			IndexReader reader = IndexReader.open(indexDir);
			max = reader.maxDoc();
		} catch (IOException e) {
			throw new IndexManagerException("Error! reader index Max Doc form Path:" + indexDirPath +" "+e);
		}
		return max;
	}
	
	public void close() throws IndexManagerException{
		try {
			indexWriter.close();
		} catch (IOException e) {
			throw new IndexManagerException("Error! Can't close IndexWriter form Path:" + indexDirPath +" "+e);
		}
	}
}
