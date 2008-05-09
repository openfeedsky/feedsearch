package com.feedsky.bdb;

import java.util.Date;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import com.feedsky.appice.SrcItem;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.domain.IndexItem;
import com.feedsky.util.DateUtil;
import com.feedsky.util.EncryptUtil;

public class ProcessItemIndex  implements Runnable{
	
//	 Logger
	private static Logger logger = Logger.getLogger(ProcessItemIndex.class);

	private static final String ENCODE_UTF8 = "UTF-8";
	private Sender sender ;
	private SrcItem srcItem;
	
	public ProcessItemIndex(SrcItem srcItem,Sender sender){
		this.sender = sender;
		this.srcItem = srcItem;
		
	}
	public void run() {
		sendIndexItemMessage();
	}
	
	
	
	public void sendIndexItemMessage(){
    	IndexItem indexItem = new IndexItem();
		try{
			
			indexItem.feedId = srcItem.feedId;
			indexItem.feedRawUrl = "";
			String unId = srcItem.feedId + "-" + srcItem.link;
			unId = EncryptUtil.toHexString(EncryptUtil.digest( unId.getBytes(ENCODE_UTF8),EncryptUtil.MD5));
			indexItem.itemUuid = unId;
			indexItem.alias = "item";
			indexItem.itemTitle = srcItem.title;
			indexItem.itemLink = srcItem.link;
			indexItem.itemId = srcItem.id;
			
			indexItem.itemContent = StringUtils.substringBetween(srcItem.itemContext,  "<description>","</description>" ); ;

//			indexItem.itemContent = rssItem.getDescription().getValue();
			indexItem.itemAuthor = "";
			indexItem.itemPubdate = DateUtil.DateToString(new Date(srcItem.pubDate));
			
			indexItem.isBurner = true;
			indexItem.itemTag = "";
			
			sender.send(indexItem);
			
			logger.info(" send index item:" + srcItem.link +" ,itemId:" + srcItem.id + " success...");
			System.out.println(" send index item:" + srcItem.link +" ,itemId:" + srcItem.id +  " success...");
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
//			System.out.println("feedRawURL:"+indexItem.feedRawUrl+" itemLink:"+indexItem.itemLink + " description is null");
			logger.info(" send index item:" + srcItem.link + " failture...");
		}finally{
			
			indexItem = null;
			srcItem = null;
		}
	}
    

}
