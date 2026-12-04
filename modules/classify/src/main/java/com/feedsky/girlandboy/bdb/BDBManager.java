package com.feedsky.girlandboy.bdb;

import java.io.File;
import java.io.UnsupportedEncodingException;

import org.apache.log4j.Logger;
import org.apache.lucene.store.Directory;

import com.sleepycat.je.Cursor;
import com.sleepycat.je.Database;
import com.sleepycat.je.DatabaseConfig;
import com.sleepycat.je.DatabaseEntry;
import com.sleepycat.je.DatabaseException;
import com.sleepycat.je.Environment;
import com.sleepycat.je.EnvironmentConfig;
import com.sleepycat.je.LockMode;
import com.sleepycat.je.OperationStatus;

/**
 * @author tongxiaojun
 */
public class BDBManager {
	private static Logger logger = Logger.getLogger(BDBManager.class);
	private  Environment myDbEnvironment;
	public static String girlDBName = "girlDB";
	public static String boyDBName = "boyDB";
	private Database girlDB;
	private Database boyDB;
	
	
	public void init(String dbpath){
		myDbEnvironment = null;
		try {
			File dbFile = new File(dbpath);
			EnvironmentConfig envConfig = new EnvironmentConfig();
			envConfig.setAllowCreate(true); // true�����ھʹ���,false��������򿪻���ʧ��
			myDbEnvironment = new Environment(dbFile, envConfig);// ��������·��
			newdb(girlDBName); 
			logger.info("new girlDB success!");
			
			newdb(boyDBName);
			logger.info("new boyDB success!");
			
			java.util.List myDbNames = myDbEnvironment.getDatabaseNames(); // �õ����е���ݿ������
			for (int i = 0; i < myDbNames.size(); i++) {
				System.out.println("Database Name: "+ (String) myDbNames.get(i));
			}
		} catch (Exception dbe) {
			logger.error("init dbd error!"+dbe);
		}
	}
	
	private void newdb(String dbName) throws DatabaseException{
		DatabaseConfig dbConfig = new DatabaseConfig();
		dbConfig.setAllowCreate(true); // transactionΪnull����֧������
		dbConfig.setDeferredWrite(false); //��д�뻺����
		Database myDatabase = myDbEnvironment.openDatabase(null, dbName,dbConfig); // �򿪿⣬Ҫ�ṩһ����ݿ�������Ϊ����
		
		if(dbName.equals(girlDBName)) girlDB = myDatabase;
		if(dbName.equals(boyDBName)) boyDB = myDatabase;
		
		
	}
	
	public boolean wirter(String key,String value,String dbName,String charset) {
		boolean success = true;
		try {
			String aKey = key;
			String aData = value;
			
			DatabaseEntry theKey = new DatabaseEntry(aKey.getBytes(charset));
			DatabaseEntry theData = new DatabaseEntry(aData.getBytes(charset));

			if(dbName.equals(girlDBName)) girlDB.put(null, theKey, theData); 
			if(dbName.equals(boyDBName))boyDB.put(null, theKey, theData);
		} catch (UnsupportedEncodingException e) {
			logger.info("encodeing error! key:"+ key+" value:"+value +" "+e);
			success = false;
		} catch (DatabaseException e) {
			logger.info("insert error! key:"+ key+" value:"+value+" "+e);
			success = false;
		}
		return success;
	}
	
	public String get(String key,String dbName,String charset) throws UnsupportedEncodingException, DatabaseException{
		
		String aKey = key;
		DatabaseEntry theKey = new DatabaseEntry(aKey.getBytes(charset));
		DatabaseEntry theData = new DatabaseEntry();
		
		if(girlDBName.equals(dbName)){
			if (girlDB.get(null, theKey, theData, LockMode.DEFAULT) == OperationStatus.SUCCESS)
			{
				byte[] retData = theData.getData();
				String foundData = new String(retData, charset);
				return foundData;
			}
		}
		
		if(boyDBName.equals(dbName)){
			if (boyDB.get(null, theKey, theData, LockMode.DEFAULT) == OperationStatus.SUCCESS)
			{
				byte[] retData = theData.getData();
				String foundData = new String(retData, charset);
				return foundData;
			}
		}
		return null;
		
	}
	
	public void close(){
		try {
			
			if(boyDB!=null) boyDB.close(); boyDB = null ;
			if(girlDB!=null) girlDB.close(); boyDB = null;
			
			if (myDbEnvironment != null) {
				myDbEnvironment.cleanLog(); // �ڹر�ǰҲ���ִ��һ��cleaner������һ����־�ļ�����Ϊdelete������˷�һЩ�ռ�
				myDbEnvironment.close();
				myDbEnvironment = null;
			}
		} catch (DatabaseException dbe) {
			logger.error("close BDB Error! "+ dbe);
		}
	}
	
	public Database getBoyDB() {
		return boyDB;
	}

	public Database getGirlDB() {
		return girlDB;
	}

	public Environment getMyDbEnvironment() {
		return myDbEnvironment;
	}
	
	public DbCursor getCursor(String dbName,String charset) throws DatabaseException{
		DbCursor cursor = new DbCursor();
		cursor.init(dbName, charset);
		return cursor;
	}
	
	public class DbCursor{
			Cursor cursor;
			String charset;
			
			public void init(String DbName,String charset) throws DatabaseException{
				  if(girlDBName.equals(DbName)) cursor = girlDB.openCursor(null, null);
				  if(boyDBName.equals(DbName)) cursor = boyDB.openCursor(null,null);
				  this.charset = charset;
			}
			
			public DataEntry next() throws UnsupportedEncodingException, DatabaseException{
				DatabaseEntry foundKey = new DatabaseEntry();
				DatabaseEntry foundData = new DatabaseEntry();
				 // ͨ��cursor.getNex����4�����¼
				 while (cursor.getNext(foundKey, foundData, LockMode.DEFAULT) == OperationStatus.SUCCESS) {
				        String keyString = new String(foundKey.getData(), charset);
				        String dataString = new String(foundData.getData(), charset);
				        DataEntry entry = new DataEntry(keyString,dataString);
				        return entry;
				    }
				 return null;
			}
			
			public void close() throws DatabaseException{
				 cursor.close();
			}	   
		}
	
	public class DataEntry{
		private String key;
		private String value;
		
		public DataEntry(String key, String value) {
			super();
			this.key = key;
			this.value = value;
		}

		public String getKey() {
			return key;
		}

		public void setKey(String key) {
			this.key = key;
		}

		public String getValue() {
			return value;
		}

		public void setValue(String value) {
			this.value = value;
		}

	}

}
