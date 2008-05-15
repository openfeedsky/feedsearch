package com.feedsky.luceneindex.listener;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.ObjectMessage;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.store.Directory;

import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.info.FeedInfoCreator;
import com.feedsky.luceneindex.work.IndexTaskThread;
/**
 * @author <a href="mailto:ttitfly@163.com">haibo</a>
 */ 
public class LuceneMessageListener implements MessageListener {
	// Logger
	private static Logger logger = Logger.getLogger(LuceneMessageListener.class);
	private   static Analyzer analyzer = new CnAnalyzer();//CJKAnalyzer();
	private int mergeFactor = 100;
	private int maxMergeDocs = 1000;
	private int minMergeDocs = 1000;
	private int maxFieldLength = 2000;
	private int maxBufferedDocs = 10000;
	private String indexDir ;
	private Sender sender;
	private static Directory directory ;
	private Classifyer classifyer;
	private FeedInfoCreator feedInfoCreator;
	public LuceneMessageListener(String indexDir,Directory directory,Classifyer classifyer,FeedInfoCreator feedInfoCreator) {
		this.indexDir = indexDir;
		this.directory = directory;
		this.classifyer= classifyer;
		this.feedInfoCreator =feedInfoCreator;
		
	}
	
	/**
	 * 
	 */
	public void onMessage(Message message) {
		
        try {
        	//判断是否是对象消息实体
    		if (message instanceof ObjectMessage) {
    			ObjectMessage objectMessage = (ObjectMessage)message;
    			Object obj = objectMessage.getObject();
    			processIndexTask(obj);
    		} else {
    			logger.info(" unknow message !");
    		}
        } catch (JMSException exception) {
        	exception.printStackTrace();
        	logger.info("Failed to get message: " + exception);
        } catch (Throwable e) {
        	e.printStackTrace();
        	logger.error("Failed to get message: " + e);
        } 
	}
	
	/**
	 * 处理消息任务
	 * @param 
	 */
	private void processIndexTask(Object obj ){
		if ( obj != null){
            final IndexTaskThread indexTask = new IndexTaskThread(obj,indexDir,analyzer,directory,classifyer,feedInfoCreator);
            indexTask.setSender(sender);
            indexTask.setMaxBufferedDocs(maxBufferedDocs);
            indexTask.setMaxFieldLength(maxFieldLength);
            indexTask.setMaxMergeDocs(maxMergeDocs);
            indexTask.setMergeFactor(mergeFactor);
            indexTask.setMinMergeDocs(minMergeDocs);
            
            indexTask.run();
    	} else {
    		logger.info("task is Null, unknow message !");
    	}   
	}

	public void setSender(Sender sender) {
		this.sender = sender;
	}

	public void setMaxBufferedDocs(int maxBufferedDocs) {
		this.maxBufferedDocs = maxBufferedDocs;
	}

	public void setMaxFieldLength(int maxFieldLength) {
		this.maxFieldLength = maxFieldLength;
	}

	public void setMaxMergeDocs(int maxMergeDocs) {
		this.maxMergeDocs = maxMergeDocs;
	}

	public void setMergeFactor(int mergeFactor) {
		this.mergeFactor = mergeFactor;
	}

	public void setMinMergeDocs(int minMergeDocs) {
		this.minMergeDocs = minMergeDocs;
	}
	

	
	
}
