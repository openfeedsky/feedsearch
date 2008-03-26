package com.feedsky.classify.service;

import com.feedsky.classify.domain.ItemClassify;

/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public interface ItemClassifyService {
	
	public void update(ItemClassify item,String str);
	
	public long save(ItemClassify item,String str);
	

	 /**
		 * 获得总量
		 * @return
		 */
	public int getCount(String str) ;

	public ItemClassify loadById(long id,String str);
	 
	/**
	 * 根据itemId获得Item
	 * @param itemId
	 * @return
	 */
	 public ItemClassify loadByItemId(long itemId,String str) ;
	 
	 public DayCount getCountByDate( String clazzCode,int dayNum );
}
