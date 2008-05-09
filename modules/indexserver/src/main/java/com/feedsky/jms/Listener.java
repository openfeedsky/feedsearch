package com.feedsky.jms;

import javax.jms.JMSException;
import javax.jms.MessageListener;
import javax.naming.NamingException;

public interface Listener
{
    public abstract void listen()throws JMSException, NamingException, InterruptedException;
    
    public abstract void stop()throws JMSException;
    
    public abstract void setDestName(String s);

    public abstract void setMessageListener(MessageListener messagelistener);
}
