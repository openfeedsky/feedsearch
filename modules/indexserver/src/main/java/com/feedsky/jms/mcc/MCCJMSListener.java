package com.feedsky.jms.mcc;

import com.feedsky.jms.Listener;
import java.io.*;
import javax.jms.*;
import org.apache.log4j.Logger;

public class MCCJMSListener implements Listener {

	public static void main(String args[]) {
		String hostName = "192.168.40.6";
		int port = 8888;
		String destName = "queue_work_190";
		MessageListener messageListener = new SampleListener();
		MCCJMSListener listener = new MCCJMSListener(destName, messageListener);
		MCCJMSConnectionFactory.rebuildJMSConnectionFactory(hostName, port,10l,20l);
		try {
			listener.listen();
			System.out.println("Waiting for messages...");
			System.out.println("Press [return] to quit");
			BufferedReader waiter = new BufferedReader(new InputStreamReader(
					System.in));
			waiter.readLine();
		} catch (JMSException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public MCCJMSListener(String destName, MessageListener messageListener) {
		this.destName = null;
		this.messageListener = null;
		connection = null;
		receiver = null;
		this.destName = destName;
		this.messageListener = messageListener;
	}

	public MCCJMSListener() {
		destName = null;
		messageListener = null;
		connection = null;
		receiver = null;
	}

	public void listen() throws JMSException, InterruptedException {
		javax.jms.Destination dest = null;
		Session session = null;
		connection = MCCJMSConnectionFactory.getConnectionFactory()
				.createQueueConnection();
		dest = MCCJMSConnectionFactory.getQueue(destName);
		session = connection.createSession(false, 1);
		receiver = session.createConsumer(dest);
		receiver.setMessageListener(messageListener);
		connection.start();
		logger.info((new StringBuilder(" listener dest#")).append(destName)
				.append(" begin listen ......").toString());
	}

	public synchronized void stop() throws JMSException {
		if (receiver != null)
			receiver.close();
		if (connection != null)
			connection.close();
	}

	public void setDestName(String string) {
		destName = string;
	}

	public void setMessageListener(MessageListener listener) {
		messageListener = listener;
	}

	private static Logger logger = Logger.getLogger(MCCJMSListener.class);
	private String destName;
	private MessageListener messageListener;
	private Connection connection;
	private MessageConsumer receiver;

}