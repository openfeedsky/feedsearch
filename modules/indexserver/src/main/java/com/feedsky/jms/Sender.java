package com.feedsky.jms;

import java.io.Serializable;
import java.util.List;

public interface Sender {

	public abstract void send(String s);

	public abstract void sendDataBySingle(List list);

	public abstract void sendDataByGroup(List list, int i);

	public abstract void send(Serializable serializable);

	public abstract void setDestName(String s);

	public abstract void setTimeToLive(long l);

	public abstract void setPriorit(int i);
}