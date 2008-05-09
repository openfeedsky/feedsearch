package com.feedsky.search.client;

import java.io.IOException;

import org.apache.log4j.Logger;
import org.apache.lucene.search.MultiSearcher;
import org.apache.lucene.search.RemoteSearchable;

public class SearchClient {
	private static Logger logger = Logger.getLogger(SearchClient.class);
	private String filePath;
	private MultiSearcher multi;
	
	public SearchClient(String filePath) {
		this.filePath = filePath;
		initSearcher(filePath);
	}

	private void initSearcher(String filePath) {
		try {
			RemoteLuceneConnector rlc = new RemoteLuceneConnector();
			rlc.setFILE_PATH(filePath);
			RemoteSearchable[] rs = rlc.getRemoteSearchers();
			multi = new MultiSearcher(rs);
		} catch (IOException e) {
			logger.info("init searcher Error!");
			System.exit(1);
		}
	}

	public MultiSearcher getMulti() {
		if(multi==null)initSearcher(filePath);
		return multi;
	}
	
}
