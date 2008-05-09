package com.feedsky.jms.mcc;

import com.feedsky.jms.Receiver;
import java.io.PrintStream;
import javax.jms.*;
import org.apache.log4j.Logger;

public class MCCJMSReceiver implements Receiver {

	public MCCJMSReceiver(String destName) {
		this.destName = null;
		this.destName = destName;
	}

	public Message receive() {
		Connection conn;
		Message message;
		conn = null;
		javax.jms.Destination dest = null;
		Session session = null;
		MessageConsumer receiver = null;
		message = null;
		try {
			conn = MCCJMSConnectionFactory.getConnectionFactory().createQueueConnection("system", "system");
			javax.jms.Destination dest1 = MCCJMSConnectionFactory.getQueue(destName);
			Session session1 = conn.createSession(false, 1);
			MessageConsumer receiver1 = session.createConsumer(dest);
			conn.start();
			message = receiver.receive();
		} catch (JMSException exception) {
			logger.error(exception);
		}

		if (conn != null)
			try {
				conn.close();
			} catch (JMSException e) {
				logger.error(e);
			}

		if (conn != null)
			try {
				conn.close();
			} catch (JMSException e) {
				logger.error(e);
			}
		if (conn != null)
			try {
				conn.close();
			} catch (JMSException e) {
				logger.error(e);
			}
		return message;
	}

	public static void main(String args[]) {
		String destName = "queue_result_189";
		MCCJMSReceiver receiver = new MCCJMSReceiver(destName);
		try {
			Message message = receiver.receive();
			if (message instanceof TextMessage) {
				TextMessage text = (TextMessage) message;
				System.out.println((new StringBuilder("Received: ")).append(
						text.getText()).toString());
			} else if (message != null)
				System.out.println("Received non text message");
			MCCJMSConnectionFactory.close();
		} catch (JMSException e) {
			e.printStackTrace();
		}
	}

	private static Logger logger = Logger.getLogger(MCCJMSSender.class);
	private String destName;

}
