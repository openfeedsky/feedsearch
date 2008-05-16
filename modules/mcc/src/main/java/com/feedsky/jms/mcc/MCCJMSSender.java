package com.feedsky.jms.mcc;


import java.io.Serializable;
import java.util.List;

import javax.jms.DeliveryMode;
import javax.jms.Destination;
import javax.jms.JMSException;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.QueueConnection;
import javax.jms.Session;
import javax.jms.TextMessage;
import org.apache.log4j.Logger;

import com.feedsky.domain.BatchTask;
import com.feedsky.domain.Feed;
import com.feedsky.domain.Task;
import com.feedsky.jms.Sender;

public class MCCJMSSender implements Sender{
	/*log */
	private static Logger logger = Logger.getLogger(MCCJMSSender.class);
	//队列名称
	private String destName = null;
    //消息过期时间
	private long timeToLive = 0; 
	//消息优先级
	private int priorit = 4;
	
	public static void main(String[] args) 
	{
		String hostName = "192.168.40.6";
		//String hostName = "localhost";
		int port = 8888;
		MCCJMSConnectionFactory.rebuildJMSConnectionFactory(hostName, port);
		String queueName = "feedUpdate";
		Sender sender = new MCCJMSSender(queueName);
		sender.setPriorit(3);
		sender.setTimeToLive(0);
		long begin = System.currentTimeMillis();
		Feed feed ;
		for (int i=0; i<1000; i++){
			feed = new Feed();
			feed.setRawUrl("http://lb198678.koook.com/blog/diaryRss.k");
			sender.send(feed);
		}
		System.out.println(System.currentTimeMillis() - begin);
	}
	/**
	 * 构造函数
	 * @param destName
	 */
	public MCCJMSSender(String destName) 
	{
		this.destName = destName;
	}

	public synchronized void send(String textMessage) 
	{
		QueueConnection conn = null; 
		Destination dest = null;
		Session session = null;
		MessageProducer sender = null;
		try {
			//从连接工厂获取连接
			conn = MCCJMSConnectionFactory.getConnectionFactory().createQueueConnection();	
			//
			dest = MCCJMSConnectionFactory.getQueue(destName);
			//
			session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE);
			// create the sender
			sender = session.createProducer(dest);
			//create textMessage
			TextMessage message = session.createTextMessage();
			message.setText(textMessage);
			sender.setDeliveryMode(DeliveryMode.PERSISTENT);
			sender.setTimeToLive(timeToLive);
			sender.setPriority(priorit);
			// send message
			sender.send(message);
			sender.close();
			session.close();
		} catch (JMSException exception) {
			logger.error(exception);
			exception.printStackTrace();
		} 
	}
	
	/**
	 * 发送数据，每次只发送一个.
	 * @param list 要发送的数据的List集合
	 */
	public void sendDataBySingle(List<Task> list)
	{
		for (int i=0; i < list.size(); i++) {
			if ( list.get(i) != null){
				this.send(list.get(i));
			}
		}
	}
	
	/**
	 * 批发送任务数据.
	 * @param list 要发送的数据的List集合
	 * @param arraySize 每次发送数据的个数
	 */
	public void sendDataByGroup(List<Task> list,int arraySize)
	{
		if ( arraySize <1 )
			arraySize = 10;
		BatchTask batchTask = new BatchTask();
		int pos = 0;
		for (int i=0,n=list.size(); i < n; i++) {
			if ( list.get(i) != null){
				batchTask.addTask(list.get(i));
				++pos;
				if ( pos == arraySize || i == n - 1){
					send(batchTask);
					pos = 0;
					batchTask = new BatchTask();
				}
			}
		}
	}

	
	/**
	 *  发送序列化对象消息
	 * @param objectMessage
	 */
	public synchronized void send(Serializable objectMessage) {
		QueueConnection conn = null; 
		Destination dest = null;
		Session session = null;
		MessageProducer sender = null;
		try {
			//从连接工厂获取连接
			conn = MCCJMSConnectionFactory.getConnectionFactory().createQueueConnection();	
			//
			dest = MCCJMSConnectionFactory.getQueue(destName);
			//
			session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE);
			// create the sender
			sender = session.createProducer(dest);
			//创建消息实体
			ObjectMessage message = null;
			message = session.createObjectMessage();
			message.setObject(objectMessage);
			sender.setDeliveryMode(DeliveryMode.PERSISTENT);
			sender.setTimeToLive(timeToLive);
			sender.setPriority(priorit);
			//发送消息
			sender.send(message);
			sender.close();
			session.close();
		} catch (JMSException exception) {
			logger.error(exception);
			exception.printStackTrace();
		}
	}
	/**
	 * 
	 */
	public void setDestName(String string) {
		destName = string;		
	}
	public void setPriorit(int JMSPriorit) {
		priorit = JMSPriorit;
	}
	public void setTimeToLive(long timeTolive) {
		timeToLive = timeTolive;
	}

}
