package com.feedsky.classify.learning.keyword;

import java.io.File;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.KeywordAnalyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.classify.learning.clazz.HitDoc;

/**
 * 保存分类后的文章 结果
 * @author tongxiaojun
 */

public class ResultIndex {
	private static Logger logger = Logger.getLogger(ResultIndex.class);
	private IndexSearcher searcher;
	private IndexWriter writer;
	private IndexReader reader;
	
	//初始化类
	public ResultIndex(String dirName) {
		File indexDir=new File(dirName);
		Directory dir=null;
		try {
			dir =FSDirectory.getDirectory(indexDir);
			dir.clearLock("writer.lock");
			if(!IndexReader.indexExists(dir)){
				writer = new IndexWriter(dir,new KeywordAnalyzer(),true);
			}	
				reader = IndexReader.open(dir);
				searcher = new IndexSearcher(dir);	
		} catch (Exception e) {
			logger.info(e);
			e.printStackTrace();
		}
	}
	
	/**
	 * 往索引里面添加 新的结果。具备消重功能。
	 * @param content
	 */
	public void addResult(HitDoc resultDoc){
		
	}
	
}

