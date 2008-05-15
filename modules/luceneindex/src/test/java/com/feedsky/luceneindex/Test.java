package com.feedsky.luceneindex;

import org.apache.lucene.analysis.cjk.CJKAnalyzer;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.jms.Sender;
import com.feedsky.jms.mcc.MCCJMSConnectionFactory;
import com.feedsky.jms.mcc.MCCJMSSender;
import com.feedsky.luceneindex.domain.IndexItem;
import com.feedsky.luceneindex.work.IndexTaskThread;

public class Test {
	
	public static void main(String[] args){
		try{
			String indexDir = "D:/projectsvn/trunk/luceneindex/index";//索引目录
			
			IndexItem indexItem = new IndexItem();
			for (int i=10500; i<10600; i++)
			{
				indexItem.alias="item";
				indexItem.feedId=1000;
				indexItem.itemAuthor="ihero";
				indexItem.itemId=i;
				indexItem.itemLink="http://www.ihero.cn";
				indexItem.itemPubdate="2007-6-14 08:23:20";
				indexItem.itemUuid="4231efkjsdlfjlgsfdsf";
				indexItem.itemTitle="我们"+i+"都是" + i +"中国人";
				indexItem.itemContent = "整个人类自然也" + i +"陷入了恐慌和混乱之中。并且人类作为高级动物所特有" + i +"的创造能力也几尽丧失,从而导致了科学技术在" + i +"很多年内...事实上,二十一世纪的人类社会一个最典型的问" + i +"题就是移民,由此而来的政治、宗教、科学等等方面的问" + i +"题都应运而生,并对人类";
				
				Sender  sender = new MCCJMSSender("test_index");//发送队列
				MCCJMSConnectionFactory.rebuildJMSConnectionFactory("192.168.40.6", 8888);//发送IP和端口
			
				//IndexTaskThread indexTask = new IndexTaskThread(indexItem,indexDir,new CJKAnalyzer(),getDirectory(indexDir));
				/*indexTask.setSender(sender);
				indexTask.setMaxBufferedDocs(10000);
	            indexTask.setMaxFieldLength(200);
	            indexTask.setMaxMergeDocs(1000);
	            indexTask.setMergeFactor(100);
	            indexTask.setMinMergeDocs(1000);
				indexTask.run();*/
			}
			

		}catch(Exception e){
			e.printStackTrace();
		}
	}
	/**
	 * 获得Directory对象，供 IndexWriter对象使用
	 * @param indexDir
	 * @return
	 */
	public static Directory getDirectory(String indexDir){
		Directory directory = null;
		try{
			directory = FSDirectory.getDirectory(indexDir);
		}catch(Exception e){
			e.printStackTrace();
			//clearLockFiles();
		}
		return directory;
	}
}
