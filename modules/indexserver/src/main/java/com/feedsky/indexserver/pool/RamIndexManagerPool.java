package com.feedsky.indexserver.pool;

import java.util.Iterator;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.feedsky.indexserver.exception.IndexManagerException;
import com.feedsky.indexserver.index.IndexManager;
import com.feedsky.indexserver.index.RamIndexManager;
import com.feedsky.indexserver.utils.CnAnalyzer;
import com.feedsky.jms.Sender;

public class RamIndexManagerPool extends ObjectPool{
	private static Logger logger = Logger.getLogger(RamIndexManagerPool.class);
	private Properties indexWriterProperties ;
	private int ramnum = 1;
	private Sender ramDirSender;

	public RamIndexManagerPool(Properties indexWriterProperties,Sender ramDirSender) {
		this.indexWriterProperties = indexWriterProperties;
		this.ramDirSender = ramDirSender;
		ramnum = Integer.valueOf((String) indexWriterProperties.get("ramnum"));
	}
	
	@Override
	public void createAll() throws IndexManagerException {
		closeAll();
		
		for (int i = 0; i < ramnum; i++) {
			RamIndexManager indexManager = null ;
			try {
				indexManager = new RamIndexManager(indexWriterProperties,new CnAnalyzer(),ramDirSender);
			} catch (IndexManagerException e) {
				logger.info("Error! can't init RamIndexManager Error:"+e);
				throw e;
			}
			if(indexManager != null)unlocked.addElement(indexManager);
		}
		
	}

	@Override
	public void closeAll() throws IndexManagerException {
		Object o;
        if (unlocked.size ( ) > 0){
            Iterator<Object> it = unlocked.iterator();
			while (it.hasNext()){
                   o = it.next();
                   expire(o);
            }
        }
        
        if (locked.size ( ) > 0){
        	Iterator<Object> it = locked.iterator();
			while (it.hasNext()){
                   o = it.next();
                   expire(o);
            }
        }
		
	}
	
	//! 创建后并持有对象,如果不使用 需要再将对象归还对象池
	@Override
	public Object create(String indexPath) throws IndexManagerException {
		RamIndexManager indexManager = null;
		if(indexPath != null){
			indexManager = new RamIndexManager(indexWriterProperties,new CnAnalyzer(),ramDirSender);
			if(indexManager != null)locked.addElement(indexManager);
		}
		return indexManager;
	}

	@Override
	public void expire(Object obj) throws IndexManagerException {
		try {
			if (obj instanceof IndexManager) {
				RamIndexManager indexManager = (RamIndexManager)obj;
				indexManager.close();
				obj = null;
			}
		} catch (IndexManagerException e) {
			logger.info("Error! can't expire Object " +" "+ e );
			throw e;
		}		
	}

	@Override
	boolean validate(Object o) {
		return true;
	}
}
