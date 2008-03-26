package com.feedsky.classify.listener;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.ObjectMessage;

import org.apache.log4j.Logger;

import com.feedsky.classify.domain.ClassifyInfo;
import com.feedsky.classify.task.ClassifyTask;
import com.feedsky.classify.work.naivebayes.Classifyer1;
import com.feedsky.threadpool.BaseThreadPool;


/**
 * @author <a href="mailto:ttitfly@163.com">haibo</a>
 */ 
public class ClassifyerListener implements MessageListener {
	// Logger
	private static Logger logger = Logger.getLogger(ClassifyerListener.class);
	private static Classifyer1 classifyer ;
	/**
	 * 线程池
	 */
	private BaseThreadPool pool = null;

	
	public ClassifyerListener(BaseThreadPool pool,ClassifyInfo classifyInfo) {
		this.pool = pool;
		classifyer = new Classifyer1(classifyInfo.newClazzFile,classifyInfo.codeFile,classifyInfo.dictDir);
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
    			processTask(obj);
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
	private void processTask(Object obj ){
		if ( obj != null){
            final ClassifyTask classifyTask = new ClassifyTask(obj,classifyer);
            pool.executor(classifyTask);
    	} else {
    		logger.info("task is Null, unknow message !");
    	}   
	}

	
	
	
	

}
