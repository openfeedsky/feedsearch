package com.feedsky.bdb;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;

import com.feedsky.IceClientFactory;
import com.feedsky.appice.SrcFeed;
import com.feedsky.domain.Feed;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.domain.IndexFeed;
import com.feedsky.luceneindex.domain.IndexItem;
import com.feedsky.parser.ParserFactory;
import com.feedsky.util.DateUtil;
import com.feedsky.util.EncodeDetectUtil;
import com.feedsky.util.EncryptUtil;
import com.sun.syndication.feed.rss.Category;
import com.sun.syndication.feed.synd.SyndFeed;
import com.sun.syndication.io.SyndFeedOutput;

public class MutiThreadTask  implements Runnable{
	
//	 Logger
	private static Logger logger = Logger.getLogger(MutiThreadTask.class);
	private List feeds = new ArrayList();
	private String iceProxy;
	private static final String ENCODE_UTF8 = "UTF-8";
	private Sender sender ;
	private String taskType;
	
	public MutiThreadTask(List feeds,String iceProxy,Sender sender,String taskType){
		this.feeds = feeds;
		this.iceProxy = iceProxy;
		this.sender = sender;
		this.taskType = taskType;
	}
	
	public MutiThreadTask(List feeds,String iceProxy,Sender sender){
		this.feeds = feeds;
		this.iceProxy = iceProxy;
		this.sender = sender;
		
	}
	
	
	public void run() {
		
		for (Iterator iter = feeds.iterator(); iter.hasNext();) {
			Feed feed = (Feed) iter.next();
			
			if("feedIndex".equals(taskType)){
				process(feed);
				continue;
			}
			
			try{
				SrcFeed srcFeed = IceClientFactory.getInstance().getSrcFeedDatabaseManagerPrx(iceProxy).loadSrcFeedByFeedUrl(feed.getRawUrl());
				if(srcFeed != null){
					String idLinkString = srcFeed.feedEncode;
					String numGroup[] = idLinkString.split("\\|\\|");
					
					Hashtable hashTable = new Hashtable();
					for(int i=0;i<numGroup.length;i++){
						String oneGroup = numGroup[i];
						String str[] = oneGroup.split("\\|");
						if(str.length>1){
							for(int j=0;j<str.length;j++){
								hashTable.put(str[1].replaceAll(" ", "").replaceAll("\n", ""), str[0]);
							}
						}
					}
					
					if("feedHomePage".equals(taskType)){
						process(srcFeed);
					}else{
						process(srcFeed,hashTable);
					}
					
					hashTable = null;
				}
			}catch(Exception e){
				e.printStackTrace();
				logger.info(e);
			}
		}
		
		
	}
	
	public void process(Feed feed){
		IndexFeed indexFeed = new IndexFeed();
		indexFeed.setFeedId(feed.getId());
		sender.send(indexFeed);
		logger.info(" send feed link:" + indexFeed.feedId + " success...");
	}
	
	public void process(SrcFeed srcFeed){
		IndexFeed feed = new IndexFeed();
		if(srcFeed==null) return; 
		String feedEncode = EncodeDetectUtil.encodeName[EncodeDetectUtil.getInstance().detectEncoding(srcFeed.feedContent.getBytes())];
		SyndFeed src = ParserFactory.parserFeed(srcFeed.feedContent.getBytes(),feedEncode,srcFeed.rawUrl);
		if(src==null) return; 
		
		feed.setFeedId(srcFeed.id);
		feed.setFeedLink(src.getLink());
		
		sender.send(feed);
		logger.info(" send feed link:" + src.getLink() + " success...");
	}
	
	public void process(SrcFeed srcFeed,Hashtable hashTable){
		List items = null;
//		自动检测Feed字符编码
		String feedEncode = EncodeDetectUtil.encodeName[EncodeDetectUtil.getInstance().detectEncoding(srcFeed.feedContent.getBytes())];
	
		SyndFeed src = ParserFactory.parserFeed(srcFeed.feedContent.getBytes(),feedEncode,srcFeed.rawUrl);
	
		if (src != null){ //成功解释
			SyndFeedOutput output = new SyndFeedOutput();
			//转换成rss2.0格式输出
			src.setFeedType(ParserFactory.FEED_TYPE_RSS_2_0);
			try{
				items = output.getRssItems(src);
			}catch(Exception e){
				logger.info(e);
				logger.info("parser error...");
			}
			com.sun.syndication.feed.rss.Item rssItem;
			StringBuffer updateItemIdsBuf = new StringBuffer();
			if (items != null){
				for (int i=0 , n = items.size(); i < n; i++) {
					rssItem = (com.sun.syndication.feed.rss.Item)items.get(i);
					
					boolean isLastUpdate = false;

					if(i != (n-1)){
						updateItemIdsBuf.append(hashTable.get(rssItem.getLink()) + "|");
					}else{
						isLastUpdate = true;
						updateItemIdsBuf.append( hashTable.get(rssItem.getLink()) );
					}
//					System.out.println("***************************");
					String itemIdStr = (String)hashTable.get(rssItem.getLink());
//					System.out.println("***************************");
					/**发送Index开始*/
					if(sender != null && itemIdStr != null){
						sendIndexItemMessage(srcFeed,rssItem,isLastUpdate,updateItemIdsBuf.toString(),itemIdStr);
					}
					/**发送Index结速*/
				}
			}
		}
	}
	
	public void sendIndexItemMessage(SrcFeed srcFeed,com.sun.syndication.feed.rss.Item rssItem,boolean isLastUpdate,String updateItemIds,String itemIdStr){
    	IndexItem indexItem = new IndexItem();
		try{
			Long itemId = Long.valueOf(itemIdStr);
			
			indexItem.feedId = srcFeed.id;
			indexItem.feedRawUrl = srcFeed.rawUrl;
			String unId = srcFeed.id + "-" + rssItem.getLink();
			unId = EncryptUtil.toHexString(EncryptUtil.digest( unId.getBytes(ENCODE_UTF8),EncryptUtil.MD5));
			indexItem.itemUuid = unId;
			indexItem.alias = "item";
			indexItem.itemTitle = rssItem.getTitle();
			indexItem.itemLink = rssItem.getLink();
			indexItem.itemId = itemId;
			if(rssItem.getDescription() != null){
				indexItem.itemContent = rssItem.getDescription().getValue()+rssItem.getContent().getValue();
//				System.out.println("feedRawURL:"+indexItem.feedRawUrl+" itemLink:"+indexItem.itemLink + " description is not null");
			}else{
//				System.out.println("feedRawURL:"+indexItem.feedRawUrl+" itemLink:"+indexItem.itemLink + " description is null");
			}
//			indexItem.itemContent = rssItem.getDescription().getValue();
			indexItem.itemAuthor = rssItem.getAuthor();
			indexItem.itemPubdate = DateUtil.DateToString(rssItem.getPubDate());
			
			if(isLastUpdate){
				indexItem.updateItemIds = updateItemIds;
				indexItem.isBurner = true;
			}else{
				indexItem.isBurner = false;
			}
			List listCategory = rssItem.getCategories();
			String categoryArray[] = new String[listCategory.size()];
			int i=0;
			for (Iterator iterator = listCategory.iterator(); iterator
					.hasNext();) {
				Category element = (Category) iterator.next();
				categoryArray[i] = element.getValue();
				i++;
			}
			indexItem.itemTag = "";
			indexItem.itemCategories = categoryArray;
			sender.send(indexItem);
			
			logger.info(" send index item:" + rssItem.getLink() + " success...");
			System.out.println(" send index item:" + rssItem.getLink() + " success...");
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
//			System.out.println("feedRawURL:"+indexItem.feedRawUrl+" itemLink:"+indexItem.itemLink + " description is null");
			logger.info(" send index item:" + rssItem.getLink() + " failture...");
		}finally{
			srcFeed = null;
			indexItem = null;
			rssItem = null;
		}
	}
    

}
