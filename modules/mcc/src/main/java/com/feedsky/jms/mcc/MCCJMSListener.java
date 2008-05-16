package com.feedsky.jms.mcc;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import javax.jms.Connection;
import javax.jms.Destination;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.MessageListener;
import javax.jms.Session;

import com.feedsky.jms.Listener;
import org.apache.log4j.Logger;

public class MCCJMSListener implements Listener
{
	/* log */
	private static Logger logger = Logger.getLogger(MCCJMSListener.class);
	//
	private String destName = null; //队列名称
	private MessageListener messageListener = null; //消息处理器
	private Connection connection = null;
	private MessageConsumer receiver = null;
	
	public static void main(String[] args) {
		String hostName = "192.168.40.6";
		int port = 8888;
		String destName = "queue_work_190";
		MessageListener messageListener = new SampleListener();
		MCCJMSListener listener = new MCCJMSListener(destName,messageListener);
		MCCJMSConnectionFactory.rebuildJMSConnectionFactory(hostName, port);
		try {
			listener.listen();
            System.out.println("Waiting for messages...");
            System.out.println("Press [return] to quit");

            BufferedReader waiter = new BufferedReader(new InputStreamReader(System.in));
            waiter.readLine();
		} catch (JMSException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	/**
	 * 构造函数
	 */
	public MCCJMSListener(String destName,MessageListener messageListener) {
		this.destName = destName;
		this.messageListener = messageListener;
	}
	public MCCJMSListener() { }
	
	/**
	 * begin listen
	 */
	public void listen() throws JMSException, InterruptedException {
		
		Destination dest = null;
		Session session = null;
		
		//从连接工厂获取连接
		connection = MCCJMSConnectionFactory.getConnectionFactory().createQueueConnection();	
		//
		dest = MCCJMSConnectionFactory.getQueue(destName);
		// create the session
		session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
		// create the receiver
		receiver = session.createConsumer(dest);
		// register a listener
		receiver.setMessageListener(messageListener);

		//start the connection, to enable message receiveֹ
		connection.start();
		logger.info(" listener dest#" + destName + " begin listen ......");

	}
	/**
	 * ֹͣlistener
	 * @throws JMSException 
	 */
	public synchronized void stop() throws JMSException {
		if ( receiver != null)
			receiver.close();
		if (connection != null)
			connection.close();
	}
	/**
	 * @param string
	 */
	public void setDestName(String string) {
		destName = string;
	}
	/**
	 * @param listener
	 */
	public void setMessageListener(MessageListener listener) {
		messageListener = listener;
	}

}
