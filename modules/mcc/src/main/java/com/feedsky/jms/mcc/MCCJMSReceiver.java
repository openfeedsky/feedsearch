package com.feedsky.jms.mcc;

import javax.jms.Connection;
import javax.jms.Destination;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageConsumer;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.log4j.Logger;

import com.feedsky.jms.Receiver;

public class MCCJMSReceiver implements Receiver{

	/*log */
	private static Logger logger = Logger.getLogger(MCCJMSSender.class);
	
	//队列名称
	private String destName = null;

	public MCCJMSReceiver(String destName) 
	{
		this.destName = destName;
	}
	
	/**
	 * 接收消息
	 */
	public Message receive() {
		Connection conn = null; 
		Destination dest = null;
		Session session = null;
		MessageConsumer receiver = null;
		Message message = null;
		try {
			//从连接工厂获取连接
			conn = MCCJMSConnectionFactory.getConnectionFactory().createQueueConnection("system", "system");	
			//
			dest = MCCJMSConnectionFactory.getQueue(destName);

			// create the session
			session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE);

			// create the sender
			receiver = session.createConsumer(dest);

			// start the connection, to enable message receiver
			conn.start();
			message = receiver.receive();
			
		} catch (JMSException exception) {
			logger.error(exception);
		} finally {
			if ( conn != null)
				try {
					conn.close();
				} catch (JMSException e) {
					logger.error(e);
				}
		}
		return message;
	}
	
    public static void main(String[] args) {
    
    	String destName = "queue_result_189";
		MCCJMSReceiver receiver = new MCCJMSReceiver(destName);
		try {
			//重建连接工厂
			Message message = receiver.receive();
			if (message instanceof TextMessage) {
	            TextMessage text = (TextMessage) message;
	           
					System.out.println("Received: " + text.getText());
				
	        } else if (message != null) {
	            System.out.println("Received non text message");
	        }
			
			//close JMSConnectionFactory
			MCCJMSConnectionFactory.close();
		} catch (JMSException e) {
			e.printStackTrace();
		}
    }
}
