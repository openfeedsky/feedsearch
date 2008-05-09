package com.feedsky.jms;
import javax.jms.Message;

public interface Receiver
{
    public abstract Message receive();
}