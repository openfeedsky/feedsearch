package com.feedsky.indexserver.process;

import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.Term;

import com.feedsky.dict.Word;
import com.feedsky.indexserver.bean.FeedInfo;
import com.feedsky.indexserver.creator.FeedInfoSearcher;
import com.feedsky.indexserver.index.IndexManager;
import com.feedsky.indexserver.pool.IndexManagerPool;
import com.feedsky.indexserver.utils.DateUtil;
import com.feedsky.indexserver.utils.EncryptUtil;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.domain.IndexFeed;
import com.feedsky.model.Rss;
import com.feedsky.rssinfo.store.jdbc.RssInfoDAOImpl;

public class IndexFeedThread implements Runnable{
	private static Logger logger = Logger.getLogger(IndexItemThread.class);
	private IndexManagerPool indexManagerPool;
	private Object object;
	private Sender documentSender;
	private FeedInfoSearcher feedInfoSearcher;

	public IndexFeedThread(Object object,ToolBox toolBox) {
		this.object = object;
		this.indexManagerPool =toolBox.getIndexManagerPool() ;
		this.documentSender = toolBox.getDocumentSender();
		this.feedInfoSearcher = toolBox.getFeedInfoCreator();
	}

	//整合数据库 修改 发送队列对象为 indexFeed
	public void run() {
		
			try {
				if(object instanceof IndexFeed){
					IndexFeed indexFeed = (IndexFeed) object;				
					feedIndex(indexFeed);
				}
			} catch (Exception e) {
				logger.info("cant index object"+object +" "+e);
				e.printStackTrace(System.out);
			}finally{
				try {
					this.indexManagerPool = null;;
					this.object = null;
					this.documentSender = null;;
					this.feedInfoSearcher = null;
					Thread.sleep(30);
				} catch (Exception e) {}
			}
		
	}
	
	private synchronized void feedIndex(IndexFeed feed) throws Exception {
		boolean isSuccess = true;
		IndexManager indexManager = null ;

			try {
				long start = System.currentTimeMillis();
				FeedInfo feedInfo = feedInfoSearcher.getFeedInfo(feed.feedId,50);
				if(feedInfo==null || (feedInfo!= null && feedInfo.getItemNum()==0)){
					documentSender.send(feed);
					logger.info("send to error mcc Id:"+feed.getFeedId());
					return;
				}
				
				Rss rssInfo = getRssInfo(feedInfo,feed);
				rssInfo.setState("done");
				RssInfoDAOImpl rssInfoDao = new RssInfoDAOImpl();
				
				//判断rssId 为feedId 的条目是否存在
				if(rssInfoDao.loadByID(feed.feedId)==null){
					Rss rss = new Rss();
					rss.setRssId(feed.feedId);
					rssInfoDao.insert(rss);
					rssInfoDao.update(rssInfo); //RssInfo 更新
				}else{
					rssInfoDao.update(rssInfo); //RssInfo 更新
				}
				
				
				Document doc = getFeedDocument(feedInfo,feed);
				
				//判断feedId 是否存在。如果存在先删除！
				Term term = new Term("feedId",""+feed.feedId);
				
				long end = System.currentTimeMillis();
				logger.info("getDoc:"+(end-start)+"ms");
				if(doc==null) return;
				while((indexManager = (IndexManager)indexManagerPool.checkOut())!=null){
					indexManager.delete(term); //删除feedId 相同的
					indexManager.addDocument(doc);
					isSuccess = true;
					break;
				}
				
				long end2 = System.currentTimeMillis();
				if(isSuccess==false)logger.info(isSuccess);
				logger.info("all:"+(end2-start)+"ms");
				if(isSuccess==true)logger.info("rssId:"+feed.feedId);
				logger.info("-------------------------------------------");
			} catch (Exception e) {
				throw e;
			}finally{
			if(indexManager!= null && indexManagerPool != null)indexManagerPool.checkIn(indexManager);
		}
	}
	
	private Rss getRssInfo(FeedInfo feedInfo,IndexFeed feed){
		Rss rss = new Rss();
		rss.setRssId(feed.feedId);
		rss.setTitle(feedInfo.getFeedTitle());
		
		rss.setRssLink(feedInfo.getSrcUrl());
		if(!"".equals(feedInfo.getSrcUrl()))rss.setRssLinkMd5(EncryptUtil.getLinkMd5(feedInfo.getSrcUrl(),"UTF-8"));
		
		rss.setLink(feedInfo.getSiteLink());
		if(!"".equals(feedInfo.getSiteLink()))rss.setLinkMd5(EncryptUtil.getLinkMd5(feedInfo.getSiteLink(),"UTF-8"));
		
		//rss.setSite();
		rss.setRssType(feedInfo.getRssType());
		//rss.setCrawlerLevel();
		rss.setDescription(feedInfo.getDescription());
		//rss.setUpdates();
		//rss.setLang();
		
		//---------------------------设置关键字---------------------------------------//
		List<Word> wordList = feedInfo.getfeedKeyWordList();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; wordList!=null && i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			if(word!=null&&!"null".equals(word))sb.append(word.getKeyword()).append(" ");
		}
		rss.setTags(sb.toString());
		//rss.setImg();
		//rss.setFriends();
		

		List<Word> clazzList = feedInfo.getfeedClazzList();
		if(clazzList!=null&&clazzList.size()>3){
			StringBuilder clazzStr = new StringBuilder(clazzList.get(0).keyword); //<IT 教育 法制>
			clazzStr.append(clazzList.get(1));
			clazzStr.append(clazzList.get(2));
			
			rss.setClazz(clazzStr.toString()); 
			rss.setClazzs(clazzList.toString().replaceAll("\\[|\\]",""));
		}
		
		
		List<Word> genders = feedInfo.getGenderList();
		if(genders!=null&&genders.size()>=1){
			Word word = (Word)genders.get(0);
			Field field = new Field("gender", ""+word.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			if(word!=null&&!"null".equals(word))rss.setGender(word.getKeyword());
		}
		
		for (int i = 0; genders!=null && i < genders.size(); i++) {
			Word word = (Word)genders.get(i);
			if("boy".equals(word.keyword))rss.setBoy(word.freq);
			if("girl".equals(word.keyword))rss.setBoy(word.freq);
		}

		rss.setRssRank(feedInfo.getFeedRank());
		/***********************
		rss.setPagerank();
		rss.setAge();
		rss.setIsActive();
		rss.setContact();
		rss.setAddr();
		**************************/
		
		rss.setUpdataTime(DateUtil.formatHourString(new Date()));
		//rss.setCreateTime();
		 
		return rss;
	}

	private Document getFeedDocument(FeedInfo feedInfo,IndexFeed feed) {
		Document doc = new Document();
		doc.add(new Field("alias", "feed", Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedId", ""+feed.feedId, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedTitle", ""+feedInfo.getFeedTitle(), Field.Store.YES, Field.Index.TOKENIZED) );
		doc.add(new Field("description", ""+feedInfo.getDescription(), Field.Store.YES, Field.Index.TOKENIZED) );
		
		doc.add(new Field("feed", ""+feedInfo.getSrcUrl(), Field.Store.YES, Field.Index.NO) );
		if(feedInfo!=null&&0!=feedInfo.getSrcUrl().length())doc.add(new Field("feedMd5", ""+EncryptUtil.getLinkMd5(feedInfo.getSrcUrl(),"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("site", ""+feedInfo.getSiteLink(), Field.Store.YES, Field.Index.NO) );
		if(feedInfo.getSiteLink()!=null&&feedInfo.getSiteLink().length()!=0)doc.add(new Field("siteMd5", ""+EncryptUtil.getLinkMd5(feedInfo.getSiteLink(),"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("feedUpdated", ""+DateUtil.formatHourString(new Date()), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		String burnerUrl = feedInfo.getBurnerUrl();
		if(burnerUrl!=null&&!"null".equals(burnerUrl))doc.add(new Field("burnerUrl", ""+feedInfo.getBurnerUrl(), Field.Store.YES, Field.Index.NO) );
		
		doc.add(new Field("averageRank", ""+feedInfo.getAverageRank(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedRank", ""+feedInfo.getFeedRank(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemNum", ""+feedInfo.getItemNum(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		//-----------------------------feedskyName--------------------------------------//
		String feedskyName = feedInfo.getFeedskyName();
		if(feedskyName!=null&&feedskyName.length()!=0){
			doc.add(new Field("userType", "feedsky", Field.Store.YES, Field.Index.UN_TOKENIZED));
			doc.add(new Field("feedskyName", ""+feedskyName, Field.Store.YES, Field.Index.UN_TOKENIZED));
		}
		
		//--------------------------------保存作者--------------------------------------//
		HashSet authors = feedInfo.getAuthors();
		if(authors!=null){
			Iterator it = authors.iterator();
			while (it.hasNext()) {
				String author = (String) it.next();
				if(author!=null&&!"null".equals(author)&&!"".equals(author.trim()))doc.add(new Field("author", ""+author, Field.Store.YES, Field.Index.UN_TOKENIZED) );
			}
		} 
		//--------------------------------------------------------------//
		
		//--------------------------------保存分类 以及分值--------------------------------------//
		List<Word> clazzList = feedInfo.getfeedClazzList();
		if(clazzList!=null&&clazzList.size()>3){
			Word clazz1 = (Word) clazzList.get(0);
			Word clazz2 = (Word) clazzList.get(1);
			Word clazz3 = (Word) clazzList.get(2);
			
			Field field1 = new Field("clazz1", ""+clazz1.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			field1.setBoost(clazz1.freq);
			doc.add(field1);
			
			Field field2 = new Field("clazz2", ""+clazz2.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			field1.setBoost(clazz2.freq);
			doc.add(field2);
			
			Field field3 = new Field("clazz3", ""+clazz3.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			field3.setBoost(clazz3.freq);
			doc.add(field3);
			
			if(clazzList!=null) doc.add(new Field("clazz", ""+clazzList.toString().replaceAll("\\[|\\]", ""), Field.Store.YES, Field.Index.UN_TOKENIZED) );
			//--------------------------------------------------------------//
		}
		
		
		//---------------------------设置关键字---------------------------------------//
		List<Word> wordList = feedInfo.getfeedKeyWordList();
		//是否保存做则
		for (int i = 0; wordList!=null && i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			Field field = new Field("keyword", ""+word.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			field.setBoost(word.freq);
			
			if(logger.isDebugEnabled()){
				logger.debug(word.keyword+": "+word.freq);
			}
			
			if(word!=null&&!"null".equals(word))doc.add(field);
			
		}
		
		//------------------------------保存男女-------------------------------------//
		List<Word> genders = feedInfo.getGenderList();
		if(genders!=null&&genders.size()>=1){
			Word word = (Word)genders.get(0);
			Field field = new Field("gender", ""+word.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			if(word!=null&&!"null".equals(word))doc.add(field);
		}
		
		for (int i = 0; genders!=null && i < genders.size(); i++) {
			Word word = (Word)genders.get(i);
			Field field = new Field(word.keyword, ""+word.freq, Field.Store.YES, Field.Index.UN_TOKENIZED);
			if(word!=null&&!"null".equals(word))doc.add(field);
		}
		//-------------------------------------------------------------------------//
		doc.add(new Field("media", ""+feedInfo.getMediasize(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("image", ""+feedInfo.getImagesize(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		feedInfo = null;
		return doc;
	}
}
