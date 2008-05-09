package com.feedsky.indexserver.creator;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.Searcher;
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.TermQuery;

import FeedCenter.FeedCenterError;
import FeedCenter.FeedManagerPrx;

import com.feedsky.appice.SrcFeed;
import com.feedsky.appice.SrcFeedDatabaseManagerPrx;
import com.feedsky.indexserver.bean.FeedHead;
import com.feedsky.indexserver.bean.FeedInfo;
import com.feedsky.indexserver.exception.InfoCreatorError;
import com.feedsky.indexserver.utils.EncodeDetectUtil;
import com.feedsky.indexserver.utils.LuceneUtil;
import com.feedsky.indexserver.utils.RssReader;
import com.sun.syndication.feed.synd.SyndFeed;

public class FeedInfoSearcher {
	private static Logger logger = Logger.getLogger(FeedInfoSearcher.class);
	private Searcher searcher; //索引库
	private SrcFeedDatabaseManagerPrx iceClient; //bdb 数据库
	private FeedManagerPrx iceFeedManager; //feed 中心
	
	//基本信息: title,blogUrl,简介,关系子
	//获得 docNum 个文档
	//分析出 作者,关键字,分类,男女,
	
	public FeedInfoSearcher(Searcher searcher, SrcFeedDatabaseManagerPrx iceClient, FeedManagerPrx iceFeedManager) {
		super();
		this.searcher = searcher;
		this.iceClient = iceClient;
		this.iceFeedManager = iceFeedManager;
	}

	public FeedInfo getFeedInfo(long srcId,int docNum){
		FeedInfo feedInfo = new FeedInfo();
		//得到头信息
		try {
			FeedConfigTxt configTxt = new FeedConfigTxt(iceFeedManager,""+srcId);
			feedInfo.setFeedTitle(configTxt.getFeedTitle());
			feedInfo.setBurnerUrl(configTxt.getFeedBurnerUrl());
			feedInfo.setFeedskyName(configTxt.getFeedskyName());
			feedInfo.setSrcUrl(configTxt.getFeedSrcUrl());
			logger.info(new StringBuilder("get FeedConfigTxt success! srcId:").append(srcId));
		} catch (FeedCenterError e) {
			logger.info(new StringBuilder("get FeedConfigTxt error! srcId:").append(srcId).append("error:").append(e));
			e.printStackTrace(System.out);
		}
		//得到 描述 blog 网站地址
		try {
			FeedHead feedHead = getSrcFeedHead(srcId);
			if(feedHead!=null){
				feedInfo.setDescription(LuceneUtil.html2Text(feedHead.getDescription()));
			}else{
				feedInfo.setDescription("");
			}
			if(feedHead!=null){
				feedInfo.setSiteLink(feedHead.getLink());
			}else{
				feedInfo.setSiteLink("");
			}
		} catch (InfoCreatorError e) {
			e.printStackTrace(System.out);
		}
		
		//************************************************************//
		Hits hits = null;
		try {
			hits = getHits(srcId);
			//分析出 作者,关键字,分类,男女,
		} catch (Exception e) {
			System.exit(0);
			e.printStackTrace(System.out);
		}
		
		try {
			if(hits!=null)getInfoByHits(feedInfo,hits,docNum);
		} catch (InfoCreatorError e) {
			e.printStackTrace(System.out);
		}
		
		return feedInfo;
	}
	
	//	分析出 作者,关键字,分类,男女,
	private void getInfoByHits(FeedInfo feedInfo,Hits hits,int docNum) throws InfoCreatorError  {
		 try {
			HashMap feedKeyWords = new HashMap();
			HashMap feedClazz= new HashMap();
			HashSet authors= new HashSet();
			HashMap genders= new HashMap();
			
			//记录时间 判断是否为bbs news
			HashMap itemDays = new HashMap(); //存放时间
			
			float feedRank = 0f;
			float averageRank =0f;
			int mediasize = 0;
			int imagesize = 0;
			int count = 0;
			
			for (int i = 0; i < hits.length(); i++) {
				Document doc = (Document)hits.doc(i);
				String[] keywords = doc.getValues("keyword");
				if(keywords!=null){
					for (int j = 0; j < keywords.length; j++) {
						Integer freq = (Integer)feedKeyWords.get(keywords[j]);
						if(freq == null) {
							feedKeyWords.put(keywords[j], 1);
						}else{
							freq++;
							feedKeyWords.put(keywords[j], freq);
						}
					}
				}
				
				String author = doc.get("itemAuthor");
				if(author!=null) authors.add(author);
				
				try {
					String itemRank = doc.get("itemRank");
					if(itemRank!=null){
						float rank = Float.valueOf(itemRank);
						feedRank +=rank;
					}
				} catch (RuntimeException e) {}
				
				String clazz1= doc.get("clazz1");
				String clazz2= doc.get("clazz2");
				String clazz3= doc.get("clazz3");
				
				if(clazz1!=null){
						Integer freq1 = (Integer)feedClazz.get(clazz1);
						Integer freq2 = (Integer)feedClazz.get(clazz2);
						Integer freq3 = (Integer)feedClazz.get(clazz3);
						if(freq1 == null) {
							feedClazz.put(clazz1, 1);
						}else{
							freq1++;
							feedClazz.put(clazz1, freq1);
						}
						
						if(freq2 == null) {
							feedClazz.put(clazz2, 1);
						}else{
							freq2++;
							feedClazz.put(clazz2, freq2);
						}
						
						if(freq3 == null) {
							feedClazz.put(clazz3, 1);
						}else{
							freq3++;
							feedClazz.put(clazz3, freq3);
						}
				}
				
				String gender = doc.get("gender");
				if(gender!=null){
					Integer freq = (Integer)genders.get(gender);
					if(freq == null) {
						genders.put(gender, 1);
					}else{
						freq++;
						genders.put(gender, freq);
					}
			}
				String media_size = doc.get("mediaSize");
				if(media_size!=null)
				{
					Integer ms = Integer.valueOf(media_size);
					mediasize += ms;
				}
					
				
				String image_size = doc.get("imageSize");
				if(image_size!=null)
				{
					Integer is = Integer.valueOf(media_size);
					if(is==null)imagesize += is;
				}
				
				String itemDay = doc.get("itemDay");
				if(itemDay!=null){
					Integer freq = (Integer)itemDays.get(itemDay);
					if(freq == null) {
						itemDays.put(itemDay, 1);
					}else{
						freq++;
						itemDays.put(itemDay, freq);
					}
			}
				
				count++;

				if(count>docNum) break;
			}
			
			//判断 这个博客是否为 bbs news
			if(hits!=null)feedInfo.setRssType(judgeRssType(itemDays,hits.length()));
			
			if(count!=0) averageRank = feedRank/(count*10000);
			feedInfo.setAverageRank(averageRank);
			feedInfo.setFeedRank(feedRank/10000);
			
			feedInfo.setAuthors(authors);
			feedInfo.setFeedClazz(feedClazz);
			feedInfo.setFeedKeyWords(feedKeyWords);
			feedInfo.setGenders(genders);
			feedInfo.setImagesize(imagesize);
			feedInfo.setMediasize(mediasize);
			
			if(hits!=null )feedInfo.setItemNum(hits.length());
		} catch (Exception e) {
			throw new InfoCreatorError("Get Feed Form hits Error! " +"rawUrl:"+feedInfo.getSiteLink());
		}
	}
	
	/**
	 * 如果 平均每天写文章大于一定数值 判断为 news
	 */
	private String judgeRssType(HashMap itemDays,int hitsLength){
		if(hitsLength>1000) return "news";
		//计算方法: 统计时间 如果平均每天写 10篇文章的 判断为 bbs news
		if(hitsLength!=0){
			Iterator it  = itemDays.keySet().iterator();
			Integer count = 1;
			while(it.hasNext()){
				String key = (String)it.next();
				Integer value = (Integer) itemDays.get(key);
				count += value;
			}
			int freq = count/itemDays.size();
			if(freq>10)return "news";
			return null;
		}
		return null;
	}

	//搜索 FeedId 返回 Hiss 集合
	public Hits getHits(long srcId) throws IOException{
		TermQuery query = new TermQuery(new Term("feedId",""+srcId));
		Sort sort = new Sort();
		sort.setSort("itemPubdate", true);
		Hits hits = searcher.search(query, sort);
		return hits;
	}
	
	//从BDB 中得到 Feed 解析出 头信息
	public FeedHead getSrcFeedHead(long srcId) throws InfoCreatorError{
		FeedHead head = null;
		SrcFeed srcFeed = null;
		try {
			srcFeed = iceClient.loadSrcFeed(srcId);
			String feed = srcFeed.feedContent;
			if(feed==null||(feed!=null&&feed.length()==0)) return null;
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
			String error =new StringBuilder("Get Feed Head Error! " +"srcId:").append(srcId).append("rawUrl:").append(srcFeed.rawUrl).append(e).toString(); 
			logger.info(error);
			throw new InfoCreatorError(error);
		}
		return head;
	}
	
}
