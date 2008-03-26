package com.feedsky.classify.dao;

import java.util.Collection;
import java.util.List;

import com.feedsky.classify.domain.ItemClassify;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public interface ItemClassifyDAO {
	/** table name*/
	public static final String TABLE_NAME = "item_classify";
	
	/** 对应表的字段名*/
	public static final String FIELD_NAME_ID = "id";
	public static final String FIELD_NAME_CLAZZ_INFO = "clazzInfo";
	public static final String FIELD_NAME_SCORE = "score";  
	public static final String FIELD_NAME_TIME = "time"; 
	public static final String FIELD_NAME_ITEM_ID = "itemId";
	public static final String FIELD_NAME_FEED_ID = "feedId";   
	public static final String FIELD_NAME_ITEM_TITLE = "itemTitle";  
	public static final String FIELD_NAME_ITEM_LINK = "itemLink";  
	public static final String FIELD_CLAZZ_CODE = "clazzCode";
	public static final String FIELD_CLAZZ_CHINESE = "clazzChinese";
	

	
	/* 所有的字段名，主要用于插入对象到DB */
	
	public static final String ALL_FEIELD_NAMES = " (" 
												//+ FIELD_NAME_ID + "," //暂时不需要ID字段名
												+ FIELD_NAME_ID + "," + FIELD_NAME_CLAZZ_INFO+ ","
												+ FIELD_NAME_SCORE+ "," + FIELD_NAME_TIME + ","
											    + FIELD_NAME_ITEM_ID + "," + FIELD_NAME_FEED_ID + ","
											    + FIELD_NAME_ITEM_TITLE + "," + FIELD_NAME_ITEM_LINK + ","
											    + FIELD_CLAZZ_CODE + "," + FIELD_CLAZZ_CHINESE 
												+ ") ";

	public long insert(ItemClassify item,String str);
	
	
	public boolean update(ItemClassify item,String str); 
	
	
	
	/**
	 * 根据ID获取Item对象
	 * @param id
	 * @return
	 */
	public ItemClassify loadByID(long id,String str);
	
	
	
	public int getCountBySQL(String sqlStr);
	
	public Collection findBySQL(String sqlStr);

	
	public boolean deleteById(long id,String str) ;
	
	
	/**
	 * 获得总量
	 * @return
	 */
	public int getCount(String str) ;
	
	/**
	 * 根据itemId获得Item
	 * @param itemId
	 * @return
	 */
	public ItemClassify loadByItemId(long itemId,String str) ;
	
	/**
	 * 去某天的某个分类数据的统计
	 */
	public int getCountByDay(String str,String minDay,String maxDay) ;
}
