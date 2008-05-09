package com.feedsky.indexserver.jms;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.ObjectMessage;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.store.RAMDirectory;

import com.feedsky.indexserver.exception.IndexManagerException;
import com.feedsky.indexserver.pool.BaseThreadPool;
import com.feedsky.indexserver.process.CreateItemDocumentThread;
import com.feedsky.indexserver.process.IndexDocumentThread;
import com.feedsky.indexserver.process.IndexFeedThread;
import com.feedsky.indexserver.process.IndexItemThread;
import com.feedsky.indexserver.process.IndexRamDirThread;
import com.feedsky.indexserver.process.RamIndexDocumentThread;
import com.feedsky.indexserver.process.ToolBox;
import com.feedsky.luceneindex.domain.IndexFeed;
import com.feedsky.luceneindex.domain.IndexItem;

public class IndexMessageListener implements MessageListener{
	private static Logger logger = Logger.getLogger(IndexMessageListener.class);
	private ToolBox toolBox;
	private BaseThreadPool threadPool;
	private int count;
	
	public IndexMessageListener(ToolBox toolBox) {
		super();
		this.toolBox = toolBox;
		this.threadPool = toolBox.getThreadPool();
	}
	
	//修改 有几个目录 新建 几个线程 然后放入线程池
	public void onMessage(Message message) {
		try {
			if (message instanceof ObjectMessage) {
				ObjectMessage objMessage = (ObjectMessage) message;
				Object obj = objMessage.getObject();
				if(obj!=null) processMessage(obj);
			}
		} catch (JMSException e) {
			logger.info("Error! can't get Object :"+e);
		}catch (IndexManagerException e) {
			logger.info("Error! can't process Object :"+e);
		}
	}

	private void processMessage(Object obj) throws IndexManagerException {
		
		String type = (String)toolBox.getPro().get("processType");
		if (obj instanceof IndexItem) {
			if(type!=null&&"createItemDocument".equals(type)){
				final CreateItemDocumentThread thread = new CreateItemDocumentThread(obj,toolBox); 
				threadPool.executor(thread);
			}else if(type!=null&&"indexItem".equals(type)){
				final IndexItemThread thread = new IndexItemThread(obj,toolBox);
				threadPool.executor(thread);
			}else{
				System.exit(1);
				logger.info("Error! can't know how to process Object");
			}
			
			count++;
		}
		
		if (obj instanceof IndexFeed) {
			final IndexFeedThread thread = new IndexFeedThread(obj,toolBox);
			threadPool.executor(thread);
			count++;
		}
		
		
		if (obj instanceof Document) {
			if(type!=null&&"RamIndexDocument".equals(type)){
				final RamIndexDocumentThread thread = new RamIndexDocumentThread(obj,toolBox);
				threadPool.executor(thread);
				count++;
			}else{
				final IndexDocumentThread thread = new IndexDocumentThread(obj,toolBox);
				threadPool.executor(thread);
				count++;
			}
		}
		
		if (obj instanceof RAMDirectory) {
			final IndexRamDirThread thread = new IndexRamDirThread(obj,toolBox);
			threadPool.executor(thread);
			count++;
		}
		
			
		if(count==1000){System.gc(); count=0;}
	}
}
