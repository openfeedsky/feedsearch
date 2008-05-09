package com.feedsky.indexserver.creator;

import java.util.Map;

import org.apache.commons.lang.StringUtils;

import FeedCenter.Feed;
import FeedCenter.FeedCenterError;
import FeedCenter.FeedManagerPrx;

//	-----------------------------------------------------------------//
// 从 Feed 中心得到关于 feed 的信息 如标题,源地址,合烧后地址;
//-----------------------------------------------------------------//

public  class FeedConfigTxt {
	private Feed[] feeds;
	private FeedManagerPrx iceFeedManager;
	
	public FeedConfigTxt(FeedManagerPrx iceFeedManager,String srcId) {
		this.iceFeedManager = iceFeedManager;
		try {
			this.feeds = getFeedBySrcId(srcId);
		} catch (FeedCenterError e) {}
	}

	public Feed[] getFeedBySrcId(String srcId) throws FeedCenterError{
		feeds = iceFeedManager.findFeedsBySource("srcId", srcId);
		return feeds;
	}
	
	public String getFeedTitle() throws FeedCenterError{
		if(feeds==null||(feeds!=null && feeds.length==0))return "";
		Map feedProps =  feeds[0].props;
		String configText =(String)feedProps.get("configText");
		String title = StringUtils.substringBetween(configText, "<title >","</title>");
		return title;
	}
	
	public String getFeedSrcUrl() throws FeedCenterError{
		if(feeds==null || (feeds!=null && feeds.length==0))return "";
		Map feedProps =  feeds[0].props;
		String configText =(String)feedProps.get("configText");
		String srcUrl=StringUtils.substringBetween(configText, "<srclink >", "</srclink>");
		return srcUrl;
	}
	
	public String getFeedBurnerUrl() throws FeedCenterError{
		if(feeds==null||(feeds!=null && feeds.length==0))return "";
		Map feedProps =  feeds[0].props;
		String configText =(String)feedProps.get("configText");
		String burnerUrl=StringUtils.substringBetween(configText, "<guid >", "</guid>");
		return burnerUrl;
	}

	public String getFeedskyName() {
		if(feeds==null || (feeds!=null && feeds.length==0))return "";
		Map feedProps =  feeds[0].props;
		return (String)feedProps.get("feedName");
	}
	
	public long getFeedId(){
		if(feeds==null || (feeds!=null && feeds.length==0))return 0;
		Map feedProps =  feeds[0].props;
		return (Long)feedProps.get("feedId");
	}
	
}