package com.feedsky.jms.mcc;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.jms.JMSException;
import javax.jms.Queue;
import javax.jms.QueueConnectionFactory;
import javax.naming.NamingException;
import org.mom4j.jms.ConnectionFactoryImpl;
import org.mom4j.jms.QueueImpl;
import org.mom4j.xcp.XcpConnectionFactory;

public final class MCCJMSConnectionFactory {
	
    public static final int DEFAULT_POLL_SYNC    = 1000;
    public static final int DEFAULT_POLL_ASYNC   = 1000;
	private static final Map<String,Queue> queues = Collections.synchronizedMap(new HashMap<String,Queue>());
	private static final Map<String,QueueConnectionFactory> factorys = Collections.synchronizedMap(new HashMap<String,QueueConnectionFactory>());	
	/* 私有的静态变量 */
	private static int defaultPort = 8888;
	private static String defaultHostName = "192.168.40.6" ;//"localhost"; 
	/**
	 * 
	 */
	public  MCCJMSConnectionFactory(){ }
	
	/**
	 * 
	 * @param hostName
	 * @param port
	 */
	public static void rebuildJMSConnectionFactory(String hostName,int port) {
		
		defaultPort = port;
		defaultHostName = hostName;
		
		QueueConnectionFactory factory = new ConnectionFactoryImpl(defaultHostName,
				defaultPort,
                DEFAULT_POLL_SYNC,
                DEFAULT_POLL_ASYNC);
		if ( factorys.get(defaultHostName + defaultPort) != null ){
			factorys.remove(defaultHostName + defaultPort);
		}
		factorys.put(defaultHostName + defaultPort, factory);	
	}
	
	/**
	 * 获取队列目录对象
	 * @param destName
	 * @return
	 * @throws NamingException 
	 */
	public static Queue getQueue(String queueName) {
		Queue queue = queues.get(queueName);
		if (  queue != null){
			return queue;
		}
		queue = new QueueImpl(queueName);
		queues.put(queueName, queue);
		return queue;
	}
	
	/**
	 * 建立一个新的Connection工厂引用
	 * @return
	 * @throws NamingException 
	 * @throws JMSException 
	 */
	public static synchronized QueueConnectionFactory getConnectionFactory(String host,int port){
		QueueConnectionFactory factory = factorys.get(host+port);
		if (  factory != null){
			return factory;
		}
		factory = new ConnectionFactoryImpl(host,
        		port,
                DEFAULT_POLL_SYNC,
                DEFAULT_POLL_ASYNC);
		factorys.put(host+port, factory);
		return factory;
	}
	
	public static QueueConnectionFactory getConnectionFactory() {
		return getConnectionFactory(defaultHostName,defaultPort);
	}
	/**
	 * 关闭连接
	 * @throws Exception
	 */
	public static synchronized void close() {
		synchronized(queues){
			for (Iterator iter = queues.values().iterator(); iter.hasNext();) {
				iter.next();
				iter.remove();
			}
			queues.clear();
		}
		
		synchronized(factorys){
			for (Iterator iter = factorys.values().iterator(); iter.hasNext();) {
				iter.next();
				iter.remove();
			}
			factorys.clear();
		}
		//
		XcpConnectionFactory.closeAllXcpConnection();
	}
}
