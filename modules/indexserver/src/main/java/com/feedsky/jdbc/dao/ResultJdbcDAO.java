package com.feedsky.jdbc.dao;
/*package com.feedsky.feedfinder.jdbc.dao;

import java.util.List;

import com.feedsky.topicDT.db.Result;

 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 
public interface ResultJdbcDAO {
	*//** table name*//*
	public static final String TABLE_NAME = "result";
	
	*//** 对应表的字段名*//*
	public static final String FIELD_RESULT_ID = "result_id";
	public static final String FIELD_PROJECT_ID = "project_id";  
	public static final String FIELD_ITEM_ID = "item_id"; 
	public static final String FIELD_ITEM_TITLE = "item_title";
	public static final String FIELD_FEED_ID = "feed_id";   
	public static final String FIELD_ITEM_LINK = "item_link";  
	public static final String FIELD_ITEM_PUBDATE = "item_pubdate";  
	public static final String FIELD_ITEM_SCORE = "item_score";
	public static final String FIELD_ITEM_CLASS = "item_class";
	public static final String FIELD_ITEM_POLARITY = "item_polarity";
	public static final String FIELD_ITEM_INTRO = "item_intro";
	

	
	 所有的字段名，主要用于插入对象到DB 
	public static final String ALL_FEIELD_NAMES = " (" 
												*//** + FIELD_RESULT_ID + "," *//* 
												+ FIELD_PROJECT_ID+ "," + FIELD_ITEM_ID + ","
											    + FIELD_ITEM_TITLE + "," + FIELD_FEED_ID + ","
											    + FIELD_ITEM_LINK + "," + FIELD_ITEM_PUBDATE + ","
											    + FIELD_ITEM_SCORE + "," + FIELD_ITEM_CLASS + ","
											    + FIELD_ITEM_POLARITY +"," + FIELD_ITEM_INTRO
												+ ") ";

	public long insert(Result result,long num);
		
	public boolean update(Result result,long num); 

	public Result loadByID(long id,long num);
	
	//public int getCountBySQL(String sqlStr);
	
	//public Collection findBySQL(String sqlStr);
	
	public boolean deleteById(long id,long num) ;
	
	public List findByProjectId(long projectId) ;
	
	public void batchInsert(List results) ;

	public int getCount(long num) ;
	

}
*/