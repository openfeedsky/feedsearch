package com.feedsky.jms.mcc;

import com.feedsky.jms.Sender;
import java.io.Serializable;
import java.util.List;
import javax.jms.*;
import org.apache.log4j.Logger;

public class MCCJMSSender implements Sender {

	public static void main(String args[]) {
		String hostName = "192.168.40.6";
		int port = 8888;
		MCCJMSConnectionFactory.rebuildJMSConnectionFactory(hostName, port,10l,10l);
		String queueName = "feedUpdate";
		Sender sender = new MCCJMSSender(queueName);
		sender.setPriorit(3);
		sender.setTimeToLive(0L);
		long begin = System.currentTimeMillis();
		for (int i = 0; i < 1000; i++) {
			// Feed feed = new Feed();
			// feed.setRawUrl("http://lb198678.koook.com/blog/diaryRss.k");
			// sender.send(feed);
		}

		System.out.println(System.currentTimeMillis() - begin);
	}

	public MCCJMSSender(String destName) {
		this.destName = null;
		timeToLive = 0L;
		priorit = 4;
		this.destName = destName;
	}

	public synchronized void send(String textMessage) {
		QueueConnection conn = null;
		javax.jms.Destination dest = null;
		Session session = null;
		MessageProducer sender = null;
		try {
			conn = MCCJMSConnectionFactory.getConnectionFactory().createQueueConnection();
			dest = MCCJMSConnectionFactory.getQueue(destName);
			session = conn.createSession(false, 1);
			sender = session.createProducer(dest);
			TextMessage message = session.createTextMessage();
			message.setText(textMessage);
			sender.setDeliveryMode(2);
			sender.setTimeToLive(timeToLive);
			sender.setPriority(priorit);
			sender.send(message);
			sender.close();
			session.close();
		} catch (JMSException exception) {
			logger.error(exception);
			exception.printStackTrace();
		}
	}

	public void sendDataBySingle(List list) {
		for (int i = 0; i < list.size(); i++)
			if (list.get(i) != null)
				send((Serializable) list.get(i));

	}

	/*
	 * public void sendDataByGroup(List list, int arraySize) { if(arraySize < 1)
	 * arraySize = 10; BatchTask batchTask = new BatchTask(); int pos = 0; int i =
	 * 0; for(int n = list.size(); i < n; i++) if(list.get(i) != null) {
	 * batchTask.addTask((Task)list.get(i)); if(++pos == arraySize || i == n -
	 * 1) { send(batchTask); pos = 0; batchTask = new BatchTask(); } }
	 *  }
	 */

	public void sendDataByGroup(List list, int i) {
		// TODO Auto-generated method stub

	}

	public synchronized void send(Serializable objectMessage) {
		QueueConnection conn = null;
		javax.jms.Destination dest = null;
		Session session = null;
		MessageProducer sender = null;
		try {
			conn = MCCJMSConnectionFactory.getConnectionFactory()
					.createQueueConnection();
			dest = MCCJMSConnectionFactory.getQueue(destName);
			session = conn.createSession(false, 1);
			sender = session.createProducer(dest);
			ObjectMessage message = null;
			message = session.createObjectMessage();
			message.setObject(objectMessage);
			sender.setDeliveryMode(2);
			sender.setTimeToLive(timeToLive);
			sender.setPriority(priorit);
			sender.send(message);
			sender.close();
			session.close();
		} catch (JMSException exception) {
			logger.error(exception);
			exception.printStackTrace();
		}
	}

	public void setDestName(String string) {
		destName = string;
	}

	public void setPriorit(int JMSPriorit) {
		priorit = JMSPriorit;
	}

	public void setTimeToLive(long timeTolive) {
		timeToLive = timeTolive;
	}

	private static Logger logger = Logger.getLogger(MCCJMSSender.class);

	private String destName;

	private long timeToLive;

	private int priorit;

}