package com.feedsky.rssinfo.store;

import java.util.List;

import com.feedsky.model.Rss;

public interface RssInfoJdbcDAO {
	/** table name*/
	public static final String TABLE_NAME = "rss";
	
	/** 对应表的字段名*/
	public static final String FIELD_ID="id";
	public static final String FIELD_RSS_ID = "rssId";
	public static final String FIELD_TITLE = "title";  
	public static final String FIELD_RSS_LINK = "rssLink"; 
	public static final String FIELD_RSS_LINK_MD5 = "rssLinkMd5";
	public static final String FIELD_LINK = "link";   
	public static final String FIELD_LINK_MD5 = "linkMd5";  
	public static final String FIELD_SITE = "site";  
	public static final String FIELD_RSS_TYPE = "rssType";
	public static final String FIELD_CRAWLER_LEVEL = "crawlerLevel";
	public static final String FIELD_DESCRIPTION = "description";
	public static final String FIELD_UPDATES = "updates";
	public static final String FIELD_LANG = "lang";
	
	 public static final String FIELD_TAGS = "tags";
	 public static final String FIELD_IMG = "img";
	 public static final String FIELD_FRIENDS = "friends";
	 public static final String FIELD_CLAZZ = "clazz";
	 public static final String FIELD_CLAZZS = "clazzs";
	 public static final String FIELD_GENDER = "gender";
	 public static final String FIELD_RSS_RANK = "rssRank";
	 public static final String FIELD_PAGERANK = "pagerank";
	 public static final String FIELD_AGE = "age";
	 public static final String FIELD_IS_ACTIVE = "isActive";
	 public static final String FIELD_CONTACT = "contact";
	 public static final String FIELD_ADDR = "addr";
	 public static final String FIELD_UPDATE_TIME = "updateTime";
	 public static final String FIELD_CREATE_TIME = "createTime";
	 public static final String FIELD_GIRL = "girl";
	 public static final String FIELD_BOY = "boy";
	 public static final String FIELD_STATE = "state";

	/* 所有的字段名，主要用于插入对象到DB */
	
	public static final String ALL_FEIELD_NAMES = " (" 
												 + FIELD_RSS_ID + ","+ FIELD_CREATE_TIME  
												//+ FIELD_PROJECT_ID+ "," + FIELD_ITEM_ID + ","
											    //+ FIELD_ITEM_TITLE + "," + FIELD_FEED_ID + ","
											    // + FIELD_ITEM_LINK + "," + FIELD_ITEM_PUBDATE + ","
											    // + FIELD_ITEM_SCORE + "," + FIELD_ITEM_CLASS + ","
											    //+ FIELD_ITEM_POLARITY +"," + FIELD_ITEM_INTRO
												+ ") ";

	public long insert(Rss result);
	
	public boolean update(Rss result); 
	
	public Rss loadByID(long id);
			
	public boolean deleteById(long id) ;
		
	public void batchInsert(List results) ;

	public int getCount(long num) ;

}