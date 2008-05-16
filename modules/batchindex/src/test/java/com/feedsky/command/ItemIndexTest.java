package com.feedsky.command;

import java.util.Date;
import org.apache.log4j.Logger;

import com.feedsky.jms.Sender;
import com.feedsky.jms.mcc.MCCJMSConnectionFactory;
import com.feedsky.jms.mcc.MCCJMSSender;
import com.feedsky.luceneindex.domain.IndexItem;
import com.feedsky.util.DateUtil;

public class ItemIndexTest {
	private static Logger logger = Logger.getLogger(ItemIndexTest.class);
	private Sender sender;
	
	public static void main(String[] args) {
		ItemIndexTest test = new ItemIndexTest();
		test.initMcc();
		
		
		for (int i = 0; i < 2000000; i++) {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {}
			
			test.sendIndexItemMessage(i);
			
		}
	}
	
	public void initMcc(){
		sender = new MCCJMSSender("item_index");
		MCCJMSConnectionFactory.rebuildJMSConnectionFactory("192.168.40.4", 4444);
	}
	
	public void sendIndexItemMessage(int i){
    	IndexItem indexItem = new IndexItem();
		try{
			
			indexItem.feedId = 10000+i;
			indexItem.feedRawUrl = "";
			String unId = "hello world";
			indexItem.itemUuid = unId;
			indexItem.alias = "item";
			indexItem.itemTitle = "chomd 改变文件模式，文件模式控制与该文件有关的访问权。Linux有3个安全级别：所有者";
			indexItem.itemLink = "www.google.com"+i;
			indexItem.itemId = 10000;
			
			indexItem.itemContent = "您的搜索结果将来自各种博客发布平台上的博客内容，而不仅仅是来自 Google 自家提供的博客服务 Blogger 的内容。我们的'博客搜索”索引是即时连续更新的，因此您可以得到最精确，最及时的搜索结果。您能搜索各种语言的博客内容，不仅包括英语，还包括法语，意大利语，德语，西班牙语，中文，韩文，巴西葡萄牙语及其他语言。";
			indexItem.itemAuthor = "";
			indexItem.itemPubdate = DateUtil.DateToString(new Date());
			
			indexItem.isBurner = true;
			indexItem.itemTag = "";
			
			sender.send(indexItem);
			
			System.out.println(" send index item: " + indexItem.itemLink +" itemId: success...");
			//System.out.println(" send index item:" + srcItem.link +" ,itemId:" + srcItem.id +  " success...");
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
//			System.out.println("feedRawURL:"+indexItem.feedRawUrl+" itemLink:"+indexItem.itemLink + " description is null");
			//logger.info(" send index item:" + srcItem.link + " failture...");
		}finally{
			
			indexItem = null;
			//srcItem = null;
		}
	}

}
