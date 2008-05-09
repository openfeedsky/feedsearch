package com.feedsky.indexserver.process;

import java.util.Properties;

import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.indexserver.creator.FeedInfoSearcher;
import com.feedsky.indexserver.pool.BaseThreadPool;
import com.feedsky.indexserver.pool.IndexManagerPool;
import com.feedsky.indexserver.pool.RamIndexManagerPool;
import com.feedsky.jms.Sender;
import com.feedsky.rssinfo.appice.RssInfoManagerPrx;

public class ToolBox {
	private IndexManagerPool indexManagerPool;
	private Sender linkSender;
	private Sender documentSender;
	private CheckManagerPrx checkClient;
	private Classifyer classifyer;
	private Classifyer bgclazz;
	private BaseThreadPool threadPool;
	private FeedInfoSearcher feedInfoCreator;
	private Properties pro;
	private RamIndexManagerPool ramIndexManagerPool;
	private RssInfoManagerPrx rssInfoManager;
	
	
	public ToolBox() {
		super();
	}

	public RssInfoManagerPrx getRssInfoManager() {
		return rssInfoManager;
	}
	
	public void setRssInfoManager(RssInfoManagerPrx rssInfoManager) {
		this.rssInfoManager = rssInfoManager;
	}
	
	public Sender getDocumentSender() {
		return documentSender;
	}


	public void setDocumentSender(Sender documentSender) {
		this.documentSender = documentSender;
	}


	public Sender getLinkSender() {
		return linkSender;
	}


	public void setLinkSender(Sender linkSender) {
		this.linkSender = linkSender;
	}


	public Classifyer getBgclazz() {
		return bgclazz;
	}

	public void setBgclazz(Classifyer bgclazz) {
		this.bgclazz = bgclazz;
	}

	public Classifyer getClassifyer() {
		return classifyer;
	}

	public void setClassifyer(Classifyer classifyer) {
		this.classifyer = classifyer;
	}

	public CheckManagerPrx getCheckClient() {
		return checkClient;
	}

	public void setCheckClient(CheckManagerPrx checkClient) {
		this.checkClient = checkClient;
	}

	public IndexManagerPool getIndexManagerPool() {
		return indexManagerPool;
	}

	public void setIndexManagerPool(IndexManagerPool indexManagerPool) {
		this.indexManagerPool = indexManagerPool;
	}

	public BaseThreadPool getThreadPool() {
		return threadPool;
	}

	public void setThreadPool(BaseThreadPool threadPool) {
		this.threadPool = threadPool;
	}

	public FeedInfoSearcher getFeedInfoCreator() {
		return feedInfoCreator;
	}

	public void setFeedInfoCreator(FeedInfoSearcher feedInfoCreator) {
		this.feedInfoCreator = feedInfoCreator;
	}

	public Properties getPro() {
		return pro;
	}

	public void setPro(Properties pro) {
		this.pro = pro;
	}


	public RamIndexManagerPool getRamIndexManagerPool() {
		return ramIndexManagerPool;
	}

	public void setRamIndexManagerPool(RamIndexManagerPool ramIndexManagerPool) {
		this.ramIndexManagerPool = ramIndexManagerPool;
	}
	
}
