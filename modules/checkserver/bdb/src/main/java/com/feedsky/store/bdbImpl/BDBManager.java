package com.feedsky.store.bdbImpl;

import org.apache.log4j.Logger;

import com.feedsky.bdb.BDBEnvUtil;
import com.feedsky.bdb.BDBUtil;
import com.feedsky.store.DBManager;
import com.sleepycat.je.*;
public class BDBManager implements DBManager {
	private static Logger logger = Logger.getLogger(BDBManager.class);
	private Environment env;
	private Database db;
	private String dbDir;
	private String dbName;
	
	public BDBManager(String dbDir,String dbName) {
		super();
		this.dbDir = dbDir;
		this.dbName = dbName;
	}
	
	public void init()throws DatabaseException{
		try {
			env=BDBEnvUtil.getEnv(dbDir);  
			//两个Database对象对同一个库操作，库名字为bdb2    
			db=BDBUtil.openDB(env, dbName, true);//可以写入  
		} catch (Exception e) {
			String message = new StringBuilder("init BDB Error! e:").append(e).toString();
			throw new DatabaseException(message);
		}
	}
	
	public long count() throws DatabaseException{
		return db.count();
	}
	
	//输入一个key 删除这个数值
	public boolean delete(String key) throws DatabaseException{
		try {
			DatabaseEntry theKey = new DatabaseEntry(); 
			theKey.setData((key).getBytes("UTF-8")); 
			if(db.delete(null, theKey)==OperationStatus.SUCCESS){
				db.sync();
				return true;
			}
		} catch (Exception e) {
			String message = new StringBuilder("delete error! key:").append(key).toString();
			throw new DatabaseException(message);
		}
		return false;
	}

	public String getValue(String key) throws DatabaseException{
		try {
			DatabaseEntry theKey = new DatabaseEntry(); 
			theKey.setData((key).getBytes("UTF-8")); 
			
			DatabaseEntry value=new DatabaseEntry();
			 //db2读取db1写入的数据。  
			 if (db.get(null, theKey, value, LockMode.DEFAULT) == OperationStatus.SUCCESS) {  
			   return new String(value.getData(),"UTF-8");  
			 }
			 
		} catch (Exception e) {
			String message = new StringBuilder("getValue error! key:").append(key).toString();
			throw new DatabaseException(message);
		}  
		return null;
	}

	public boolean put(String aKey, String aValue) throws DatabaseException{  
		logger.info(aKey);
	     try {
	    	 DatabaseEntry theKey = new DatabaseEntry();  
			 DatabaseEntry theData = new DatabaseEntry();  
			 theKey.setData((aKey).getBytes("UTF-8"));  
			 theData.setData((aValue).getBytes("UTF-8"));  
			 OperationStatus is = db.put(null, theKey, theData);//db1是可写的库，写入记录。
			 db.sync();
			 if(is==is.SUCCESS){
				 return true;
			 }else{
				 return false;
			 }
			
		} catch (Exception e) {
			String message = new StringBuilder("insert error! key:").append(aKey).append(" value:").append(aValue).toString();
			throw new DatabaseException(message);
		}
	}
	
	public boolean close() throws DatabaseException{
		try {
			db.sync();
			env.sync();
			BDBUtil.closeDB(db);
			BDBEnvUtil.closeEnv(env);
			return true;
		} catch (Exception e) {
			String message = new StringBuilder("close database error! ").append(db.getDatabaseName()).toString();
			throw new DatabaseException(message);
		}
	}

}
