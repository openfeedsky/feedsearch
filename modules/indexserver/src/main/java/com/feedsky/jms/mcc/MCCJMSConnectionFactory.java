
package com.feedsky.jms.mcc;

import java.util.*;
import javax.jms.Queue;
import javax.jms.QueueConnectionFactory;
import org.mom4j.jms.ConnectionFactoryImpl;
import org.mom4j.jms.QueueImpl;
import org.mom4j.xcp.XcpConnectionFactory;

public final class MCCJMSConnectionFactory
{
    public static long DEFAULT_POLL_SYNC = 1000l;
    public static long DEFAULT_POLL_ASYNC = 1000l;
    private static final Map queues = Collections.synchronizedMap(new HashMap());
    private static final Map factorys = Collections.synchronizedMap(new HashMap());
    private static int defaultPort = 8888;
    private static String defaultHostName = "192.168.40.6";
    
    public MCCJMSConnectionFactory()
    {
    }

    public static void rebuildJMSConnectionFactory(String hostName, int port,long pollSync,long pollAsync)
    {
        defaultPort = port;
        defaultHostName = hostName;
        DEFAULT_POLL_SYNC = pollSync;
        DEFAULT_POLL_ASYNC = pollAsync;
        QueueConnectionFactory factory = new ConnectionFactoryImpl(defaultHostName, defaultPort, pollSync, pollAsync);
        if(factorys.get((new StringBuilder(String.valueOf(defaultHostName))).append(defaultPort).toString()) != null)
            factorys.remove((new StringBuilder(String.valueOf(defaultHostName))).append(defaultPort).toString());
        factorys.put((new StringBuilder(String.valueOf(defaultHostName))).append(defaultPort).toString(), factory);
    }

    public static Queue getQueue(String queueName)
    {
        Queue queue = (Queue)queues.get(queueName);
        if(queue != null)
        {
            return queue;
        } else
        {
            queue = new QueueImpl(queueName);
            queues.put(queueName, queue);
            return queue;
        }
    }

    public static synchronized QueueConnectionFactory getConnectionFactory(String host, int port,long pollSync,long pollAsync)
    {
        QueueConnectionFactory factory = (QueueConnectionFactory)factorys.get((new StringBuilder(String.valueOf(host))).append(port).toString());
        if(factory != null)
        {
            return factory;
        } else
        {
            factory = new ConnectionFactoryImpl(host, port, pollSync, pollAsync);
            factorys.put((new StringBuilder(String.valueOf(host))).append(port).toString(), factory);
            return factory;
        }
    }

    public static QueueConnectionFactory getConnectionFactory()
    {
        return getConnectionFactory(defaultHostName, defaultPort,DEFAULT_POLL_SYNC,DEFAULT_POLL_ASYNC);
    }

    public static synchronized void close()
    {
        synchronized(queues)
        {
            for(Iterator iter = queues.values().iterator(); iter.hasNext(); iter.remove())
                iter.next();

            queues.clear();
        }
        synchronized(factorys)
        {
            for(Iterator iter = factorys.values().iterator(); iter.hasNext(); iter.remove())
                iter.next();

            factorys.clear();
        }
        XcpConnectionFactory.closeAllXcpConnection();
    }



}
