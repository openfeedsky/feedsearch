package com.feedsky.jms.mcc;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.ObjectMessage;
import javax.jms.TextMessage;

public class SampleListener implements MessageListener {

	public void onMessage(Message message) {
		if (message instanceof TextMessage) {
			TextMessage text = (TextMessage) message;
			try {
				String context = text.getText();
				System.out.println((new StringBuilder("Received: ")).append(
						context).toString());
				MCCJMSSender sender = new MCCJMSSender("testQueue1");
				sender.send(context);
			} catch (JMSException exception) {
				System.err.println((new StringBuilder(
						"Failed to get message text: ")).append(exception)
						.toString());
			}
		} else if (message instanceof ObjectMessage)
			try {
				ObjectMessage tm = (ObjectMessage) message;
				Object test = null;
				if (tm != null) {
					test = tm.getObject();
					// System.out.println(test.getRawUrl());
				} else {
					System.out.println(" get nothing");
				}
			} catch (JMSException e) {
				e.printStackTrace();
			}
	}
}