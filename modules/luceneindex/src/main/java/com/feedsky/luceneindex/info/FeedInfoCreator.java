package com.feedsky.luceneindex.info;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import FeedCenter.Feed;
import FeedCenter.FeedCenterError;
import FeedCenter.FeedManagerPrx;

import com.feedsky.appice.SrcFeed;
import com.feedsky.appice.SrcFeedDatabaseManagerPrx;
import com.feedsky.appice.SrcItem;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.dict.DictException;
import com.feedsky.dict.Word;
import com.feedsky.domain.FeedHead;
import com.feedsky.rss.RssReader;
import com.feedsky.search.bean.FeedInfo;
import com.feedsky.util.EncodeDetectUtil;
import com.sun.syndication.feed.synd.SyndFeed;

public class FeedInfoCreator {
	private static Logger logger = Logger.getLogger(FeedInfoCreator.class);
	private SrcFeedDatabaseManagerPrx iceClient; //ice BDB
	private FeedManagerPrx iceFeedManager; //feed 中心
	private ItemInfoCreator itemInfoCreator;
	
	private SrcItem[] items;
	
	private ArrayList<ArrayList<Word>> wordLists = new ArrayList<ArrayList<Word>>();
	
	public FeedInfoCreator() {
		super();
	}

	public void setItemInfoCreator(ItemInfoCreator itemInfoCreator) {
		this.itemInfoCreator = itemInfoCreator;
	}
	
	public void setItems(SrcItem[] items) {
		this.items = items;
	}

	public ItemInfoCreator getItemInfoCreator() {
		return itemInfoCreator;
	}
	
	public FeedInfoCreator(SrcFeedDatabaseManagerPrx iceClient, FeedManagerPrx iceFeedManager, ItemInfoCreator itemInfoCreator) {
		super();
		this.iceClient = iceClient;
		this.iceFeedManager = iceFeedManager;
		this.itemInfoCreator = itemInfoCreator;
	}

	//获得 feedItem 并限制 item 的数目
	public SrcItem[] getSrcItem(long feedSrcId,int num) throws Exception{
		SrcItem[] items  = iceClient.loadSrcFeedItem(feedSrcId);
/*		List<SrcItem> itemList = new ArrayList<SrcItem>();
		for (int i = 0; i < items.length; i++) {
			itemList.add(items[i]);
			if(i>num) break;
		}
		SrcItem[] list = itemList.toArray();*/
		return items;

	}
	
	public FeedHead getSrcFeedHead(long feedSrcId){
		FeedHead head = null;
		SrcFeed srcFeed = null;
		try {
			srcFeed = iceClient.loadSrcFeed(feedSrcId);
			String feed = srcFeed.feedContent;
			
			byte[] bytes =feed.getBytes();
			String encode = EncodeDetectUtil.encodeName[EncodeDetectUtil.getInstance().detectEncoding(bytes)];
			SyndFeed src = RssReader.parserFeed(bytes, encode);
			if(src==null || "".equalsIgnoreCase(feed))System.out.println(feed);
			src.setFeedType(RssReader.FEED_TYPE_RSS_2_0); 	// 转换成rss2.0格式输出
			
			head = new FeedHead();
			head.setTitle(src.getTitle());
			head.setLink(src.getLink());
			head.setDescription(src.getDescription());
		} catch (Exception e) {
			logger.info("Get Feed Head Error! " +"srcId:"+feedSrcId+" rawUrl:"+srcFeed.rawUrl );
		}
		return head;
	}
	
	//-----------------------------------------------------------------//
	//从 Feed 信息中提取数据 包装成 feedInfo 
	//-----------------------------------------------------------------//
	
	public FeedInfo getFeedInfo(SrcItem[] items,String srcId) throws FeedCenterError{
		FeedInfo feedInfo = new FeedInfo();
		try {
		HashMap keywords = getFeedKeyWords(items);
		List wordList  = getListByMap(keywords);
		feedInfo.setFeedKeyWords(wordList);
		feedInfo.setFeedClazz(getFeedClazzByKeywords(keywords));
		feedInfo.setPageRank(1);
		feedInfo.setAuthors(getAuthors(items));
		float rank = itemInfoCreator.getItemRank(wordList);
		feedInfo.setFeedRank(rank);
		if(items!=null && !(items.length==0))feedInfo.setAverageRank(rank/items.length);
		if(items!=null) feedInfo.setItemNum(items.length);
		
		
			FeedConfigTxt configTxt = new FeedConfigTxt(iceFeedManager,srcId);
			feedInfo.setFeedTitle(configTxt.getFeedTitle());
			feedInfo.setBurnerUrl(configTxt.getFeedBurnerUrl());
			feedInfo.setPageRank(itemInfoCreator.getPageRank(configTxt.getFeedSrcUrl()));
		} catch (Exception e) {
			logger.info("get Feed ConfigTxt Error! srcId:" + srcId + e);
		}
		return feedInfo;
	}
	
	public HashSet getAuthors(SrcItem[] items){
		HashSet authors = new HashSet();
		for (int i = 0; i < items.length; i++) {
			SrcItem item = items[i];
			String author = itemInfoCreator.getAuthor(item);
			authors.add(author);
		}
		return authors;
	}

	//	-----------------------------------------------------------------//
	// 从 Feed 中心得到关于 feed 的信息 如标题,源地址,合烧后地址;
	//-----------------------------------------------------------------//
	
	static class FeedConfigTxt {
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
		
	}
	
	
	//-------------------------------- end ---------------------------------//
	
	public List getFeedClazzByKeywords(HashMap keywords)throws DictException{
		ArrayList wordList = getListByMap(keywords);
		ArrayList<ClazzResult> clazzList = itemInfoCreator.getClassifyer().getClazzValueList(wordList);
		return clazzList;
	}
	
	public ArrayList getListByMap(HashMap keywords){
		ArrayList list = new ArrayList();
		Set set = keywords.keySet();
		Iterator it = set.iterator();
		while(it.hasNext()){
			Object key = (Object)it.next();
			Object object = keywords.get(key);
			list.add(object);
		}
		return list;
	}
	
	
	/**
	 * 返回 Feed 关键字
	 * @param items
	 * @return
	 */
	public HashMap getFeedKeyWords(SrcItem[] items){
		HashMap<String,Word> feedKeywordMap = new HashMap<String,Word>();
		for (int i = 0; i < items.length; i++) {
			ArrayList<Word> wordList = ItemInfoCreator.getItemKeywords(items[i]);
			wordLists.add(wordList);
			for (int j = 0; j < wordList.size(); j++) {
				Word word = wordList.get(j);
				if(feedKeywordMap.get(word.keyword)==null){
					feedKeywordMap.put(word.keyword, word); //第一次存放
				}else{
					Word word1 = feedKeywordMap.get(word.keyword);
					word1.freq +=word.freq;  //去除然后加上
					feedKeywordMap.put(word1.keyword, word1);
				}
			}
		}
		return feedKeywordMap;
	}
	
	/**
	 * 分类信息聚合 ? 是否需要求平均值
	 */
	public HashMap getFeedClazz(SrcItem[] items)throws DictException{
		HashMap<String,ClazzResult> feedClazzMap = new HashMap<String,ClazzResult>();
		for (int i = 0; i < items.length; i++) {
			ArrayList<ClazzResult> clazzList = itemInfoCreator.getClazzList(items[i]);
			for (int j = 0; j < clazzList.size(); j++) {
				ClazzResult result = clazzList.get(j);
				if(feedClazzMap.get(result.clazz)==null){
					feedClazzMap.put(result.clazz, result); //第一次存放
				}else{
					ClazzResult clazz = feedClazzMap.get(result.clazz);
					clazz.score +=result.score;  //去除然后加上
					feedClazzMap.put(clazz.clazz, clazz);
				}
			}
		}
		return feedClazzMap;
	}
	
	/**
	 * 获得 Feed 文章质量 积分 将所有文章的积分 求和
	 * @param items
	 * @return
	 */
	public static float getFeedRank(SrcItem[] items){
		float feedRank = 0;
		for (int i = 0; i < items.length; i++) {
			float itemRank = ItemInfoCreator.getItemRank(items[i]);
			feedRank +=itemRank;
		}
		return feedRank;
	}
	
	
	
	/**
	 * 获得 feed 文章质量 的算术平均值
	 * @param items
	 * @return
	 */
	public float getAverageRank(SrcItem[] items){
		float feedRank = getFeedRank(items);
		float averRank = 0f;
		if(items!=null && items.length!=0) averRank = feedRank/items.length;
		return averRank;
	}
	
	/**
	 * PageRank
	 * @param feedId
	 * @return
	 */
	public int getPagerank(Integer feedId){
		return 0;
	}
	
	/**
	 * 根据URl 得到PageRank
	 * @param url
	 * @return
	 */
	public  static int calculatePageRank(String url) {
        int rank = 0;
        BufferedReader in = null;
        try {
            in = new BufferedReader(new InputStreamReader(new URL("http://localhost/pr/index.php?url="+url).openConnection().getInputStream()));
            in.readLine();
            String rankline = in.readLine();
            if(rankline!=null &&!"".equals(rankline))rank = Integer.parseInt(rankline);
        } catch(Exception e) {
            return rank;
        }finally{
        	try {
				if(in!=null){
					in.close();
				}
			} catch (IOException e) {
			}
        }
        return rank;
    }



	
	/**
	 *  文章更新 频率 每月 多少篇 计算
	 */
	//TODO 需要完善 时间 频率计算
	
	//功能:
	// blog 专业程度 平均文章质量 总体文章质量
	// feed pagerank
	// feed 分类 (将所有文章分类 然后求) 只算100篇文章 按照时间顺序排列
	// feed 关键字 将所有文章的关键字 合并 并按照 数量显示
	// 文章更新 频率 每月 多少篇 计算
	//提取100 篇按照时间顺序排列的文章
}
