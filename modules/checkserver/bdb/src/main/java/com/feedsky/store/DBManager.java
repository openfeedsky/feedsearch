package com.feedsky.store;

import com.sleepycat.je.DatabaseException;

public interface DBManager {
	public void init()throws DatabaseException;
	public String getValue(String key) throws DatabaseException;
	public boolean put(String key,String value) throws DatabaseException;
	public boolean delete(String key) throws DatabaseException;
	public boolean close() throws DatabaseException;
	public long count() throws DatabaseException;
}
