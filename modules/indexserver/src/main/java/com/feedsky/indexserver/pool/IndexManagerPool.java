package com.feedsky.indexserver.pool;

import java.util.Iterator;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.feedsky.indexserver.exception.IndexManagerException;
import com.feedsky.indexserver.index.IndexManager;
import com.feedsky.indexserver.utils.CnAnalyzer;

public class IndexManagerPool extends ObjectPool{
	private static Logger logger = Logger.getLogger(IndexManagerPool.class);
	private String [] indexDir;
	private Properties indexWriterProperties ;

	public IndexManagerPool(String [] indexDir) {
		this.indexDir = indexDir;
	}
	
	public void setIndexWriterProperties(Properties indexWriterProperties) {
		this.indexWriterProperties = indexWriterProperties;
	}

	@Override
	public void createAll() throws IndexManagerException {
		closeAll();
		if(indexDir==null || (indexDir!= null && indexDir.length == 0)) return ;
		
		for (int i = 0; i < indexDir.length; i++) {
			IndexManager indexManager = null ;
			long max = 0;
			try {
				indexManager = new IndexManager(indexDir[i],indexWriterProperties,new CnAnalyzer());
				max = indexManager.getIndexDocMax();
			} catch (IndexManagerException e) {
				logger.info("Error! can't init IndexManager Path:"+indexDir[i]+" "+e);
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
		IndexManager indexManager = null;
		if(indexPath != null){
			indexManager = new IndexManager(indexPath,indexWriterProperties,new CnAnalyzer());
			if(indexManager != null)locked.addElement(indexManager);
		}
		return indexManager;
	}

	@Override
	public void expire(Object obj) throws IndexManagerException {
		try {
			if (obj instanceof IndexManager) {
				IndexManager indexManager = (IndexManager)obj;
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
