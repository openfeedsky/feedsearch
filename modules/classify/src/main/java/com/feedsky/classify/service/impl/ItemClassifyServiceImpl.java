package com.feedsky.classify.service.impl;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;

import com.feedsky.classify.domain.ItemClassify;
import com.feedsky.classify.service.AbstractService;
import com.feedsky.classify.service.DayCount;
import com.feedsky.classify.service.ItemClassifyService;

/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */

public class ItemClassifyServiceImpl extends AbstractService implements ItemClassifyService{
	
	private static Logger logger = Logger.getLogger(ItemClassifyServiceImpl.class);

	private String dayPattern = "yyyy-MM-dd";
	private String dateHourPattern = "yyyy-MM-dd HH:mm:ss";
	 
	 public int getCount(String str)
	 {
		 int size = itemDAO.getCount(str);
		 return size;
	 }
	 
	 
	 public void update(ItemClassify item,String str)
	 {
		 itemDAO.update(item,str);
	 }
	 
	 public long save(ItemClassify item,String str)
	 {
		 return itemDAO.insert(item,str);
	 }
	 
	 public ItemClassify loadById(long id,String str)
	 {
		return  itemDAO.loadByID(id,str);
	 }
	/**
	 * 根据itemId获得Item
	 * @param itemId
	 * @return
	 */
	 public ItemClassify loadByItemId(long itemId,String str) {
		 return itemDAO.loadByItemId(itemId,str);
	 }
	 
	 
	 
	 public DayCount getCountByDate( String clazzCode,int dayNum ){
		 Date todayDate = new Date();
		 String todayDateStrHour = dateToString(todayDate);
		 
		 Long nowTime = System.currentTimeMillis();
		
		 Map dayMap = new HashMap();
		 for(int i=dayNum; i>=0; i--){
			 Date beforeDate =  new  Date( nowTime - (long)i*24*60*60*1000); 
			 String beforeDateStr = format(beforeDate,dayPattern);
			 dayMap.put(i,beforeDateStr);
		 }
		 
		 Map countMap = new HashMap();
		 for(int i=dayNum; i>=0; i--){
			 String minValue = (String)dayMap.get(i) + " 00:00:00" ;
			 String maxValue = (String)dayMap.get(i-1) + " 00:00:00" ;
			 
			 int countDay = itemDAO.getCountByDay(clazzCode, minValue, maxValue);
			 countMap.put(i, countDay);
		 }
		 
		 DayCount dayCount = new DayCount();
		 dayCount.countMap = countMap;
		 dayCount.dayMap = dayMap;
		 
//		 Iterator it = map.keySet().iterator();
//	     while (it.hasNext()) {
//	        // Get key
//	        String key = (String)it.next();
//	        String value = (String)map.get(key);
//	     }
		 
		 return dayCount;
	 }
	 
	 
	 public  String dateToString(Date date) {
			String dateStr = "";
			if ( date != null){
				try{
					SimpleDateFormat DF = new SimpleDateFormat(dateHourPattern);
					dateStr = DF.format(date);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return dateStr;
	}
	 
	 /**
     * 使用参数Format格式化Date成字符串
     */
    public  String format(Date date,String pattern) {
        return date == null ? "" : new SimpleDateFormat(pattern).format(date);
    }
    
    
}


