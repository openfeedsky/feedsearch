package com.feedsky.searchserver;

import java.rmi.Naming;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.KeywordAnalyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.queryParser.QueryParser;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;

import com.feedsky.classify.util.FileUtil;

public class SearcherSync implements Runnable {
	private static Logger logger = Logger.getLogger(SearcherSync.class);
	private String serverUrl;
	private String indexDir;
	private boolean isRunning = true;
	private long INTERVAL_BETWEEN_CHECK = 200000;
	private SearchService service;
	private IndexSearcher  searcher;
	List keywords;

	public SearcherSync(String serverUrl, String indexDir,List keywords) {
		this.serverUrl = serverUrl;
		this.indexDir = indexDir;
		this.keywords = keywords;
	}

	public void run() {
		System.out.println("Starting SearchService object binding service..");
		while (isRunning) {
			try {
				register();
				logger.info("register Service Success!");
			} catch (Exception ex) {
				logger.info("Exception when register Service Obj: "+ ex.getMessage());
				ex.printStackTrace();
			}
			
		try {
			Thread.sleep(INTERVAL_BETWEEN_CHECK);
			System.gc();
		} catch (Exception e) {
			logger.info("Exception when register Service sleep: "+ e.getMessage());
		}
	}
		
	}

	private void register() throws Exception {
		searcher = new IndexSearcher(indexDir);
		service = new SearchService(searcher);
		Naming.rebind(serverUrl, service);
		logger.info("RMI Server bind " + serverUrl + " success maxDoc:" +service.maxDoc());
		
		//索引缓存预热
		Autowarming();
	}
	
	//	索引缓存预热
	private void Autowarming() throws Exception {
		
		QueryParser parser = new QueryParser("keyword", new KeywordAnalyzer());
		System.out.println("Autowarming ....");
		int count = 0;
		for (int i = 0; keywords!=null && i < keywords.size(); i++) {
			try {
				String keyword= (String)keywords.get(i);
				if(keyword!=null)keyword = keyword.split(",")[0];
				Query query = parser.parse(keyword);
				Hits hits = searcher.search(query);
				System.out.println(keyword +" hits:"+hits.length());
				count++;
			} catch (RuntimeException e) {}
			if(count>50)break;
		}
	}

	public void setINTERVAL_BETWEEN_CHECK(long interval_between_check) {
		INTERVAL_BETWEEN_CHECK = interval_between_check;
	}

	public void setRunning(boolean isRunning) {
		this.isRunning = isRunning;
	}

}
