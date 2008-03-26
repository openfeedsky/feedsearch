package com.feedsky.classify.task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;

import com.feedsky.classify.domain.ItemClassify;
import com.feedsky.classify.service.ItemClassifyService;
import com.feedsky.classify.service.ServiceFactory;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.work.naivebayes.Classifyer1;
import com.feedsky.luceneindex.domain.IndexFeed;
import com.feedsky.luceneindex.domain.IndexItem;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class ClassifyTask implements Runnable{
	 private static Logger logger = Logger.getLogger(ClassifyTask.class);
	 private Classifyer1 classifyer;
	 private Object obj = null;
	 
	 public ClassifyTask(Object obj,Classifyer1 classifyer) {
	    	this.obj = obj;
	    	this.classifyer = classifyer;
	 }
	 
	 public void run() {
		 if ( obj instanceof IndexFeed ){
 		
		 } else if (obj instanceof IndexItem ){ 
			 IndexItem iitem = (IndexItem)obj;
			 String content = iitem.itemContent;
//			 ClazzResult result = classifyer.consider(content);
			 List  resultList = classifyer.getClazzValueList(content);
			 ClazzResult result = (ClazzResult)resultList.get(0);
			 //如果不属于任何一个分类
			 if(result.score.intValue() == 0){
				 logger.info(iitem.itemLink + ":" + " is not classyied,beacuse it's score is 0");
				 return ;
			 }
			 ItemClassify itemClassify = new ItemClassify();
			 itemClassify.setClazzCode(result.clazz);
			 itemClassify.setFeedId(iitem.feedId);
			 itemClassify.setItemId(iitem.itemId);
			 itemClassify.setItemLink(iitem.itemLink);
			 itemClassify.setItemTitle(iitem.itemTitle);
			 itemClassify.setScore(result.score);
			 itemClassify.setTime(dateToString(new Date()));
//				public String clazzChinese;
			 StringBuffer strBuffer = new StringBuffer();
//			 
			 for(int i=0;i<resultList.size();i++){
				 ClazzResult element = (ClazzResult)resultList.get(i);
				 if(i != resultList.size()-1){
					 strBuffer.append(element.clazz+":"+element.score+",");
				 }else{
					 strBuffer.append(element.clazz+":"+element.score);
				 }
			 }
			itemClassify.setClazzInfo(strBuffer.toString());
			 //save();
			 save(itemClassify);
		 }
		 
		 
	 }
	 
	 public void save(ItemClassify itemClassify){
		 //db save
		 ItemClassifyService itemService = ServiceFactory.getItemClassifyService();
//		 long num = (itemClassify.itemId % 100);
		 itemService.save(itemClassify, itemClassify.clazzCode);
		 logger.info("save " + itemClassify.itemLink +  " success...,classify:" + itemClassify.clazzCode+":" + itemClassify.clazzChinese);
	 }
	 
	
		public static String dateToString(Date date) {
			String dateStr = "";
			if ( date != null){
				try{
					SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					
					
//					Long nowTime = System.currentTimeMillis();
//					Date beforeDate =  new  Date( nowTime - (long)4*24*60*60*1000);
//					dateStr = DF.format(beforeDate);
					
					dateStr = DF.format(date);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return dateStr;
		}
}
