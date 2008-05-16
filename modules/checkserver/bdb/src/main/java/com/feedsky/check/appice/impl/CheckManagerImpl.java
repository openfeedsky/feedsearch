package com.feedsky.check.appice.impl;

import org.apache.log4j.Logger;

import Ice.Current;

import com.feedsky.check.appice.CheckException;
import com.feedsky.check.appice._CheckManagerDisp;
import com.feedsky.store.DBManager;
import com.sleepycat.je.DatabaseException;

public class CheckManagerImpl extends _CheckManagerDisp {
	private static Logger logger = Logger.getLogger(CheckManagerImpl.class);
	private DBManager dm;
	
	public CheckManagerImpl(DBManager dm) {
		super();
		this.dm = dm;
	}

	public boolean checker(String key, Current __current) throws CheckException {
		try {
			String value = dm.getValue(key);
			if(value!=null)return true;
		} catch (DatabaseException e) {
			String message = new StringBuilder("check Error! key:").append(key).append(" e:").append(e).toString();
			logger.info(message);
		}
		return false;
	}

	public boolean checkerAndSave(String key,String value, Current __current) throws CheckException {
		try {
			String aValue = dm.getValue(key);
			if(aValue==null){
				dm.put(key,value);
			}else{
				return true;
			}
			
		} catch (DatabaseException e) {
			String message = new StringBuilder("check Error! key:").append(key).append(" e:").append(e).toString();
			logger.info(message);
		}
		return false;
	}

	public boolean delete(String key, Current __current) throws CheckException {
		try {
			boolean is = dm.delete(key);
			return is;
		} catch (DatabaseException e) {
			String message = new StringBuilder("delect Error! key:").append(key).append(" e:").append(e).toString();
			logger.info(message);
		}
		return false;
	}

	public boolean save(String key,String value, Current __current) throws CheckException {
		try {
			boolean is = dm.put(key,value);
			return is;
		} catch (DatabaseException e) {
			String message = new StringBuilder("save Error! key:").append(key).append(" value:").append(value).append(" e:").append(e).toString();
			logger.info(message);
		}
		
		return false;
	}
	
}
