package com.feedsky.indexserver.process;

import org.apache.log4j.Logger;
import org.apache.lucene.store.RAMDirectory;

import com.feedsky.indexserver.index.IndexManager;
import com.feedsky.indexserver.pool.IndexManagerPool;

public class IndexRamDirThread implements Runnable {
	private static Logger logger = Logger.getLogger(IndexRamDirThread.class);
	private IndexManagerPool indexManagerPool;
	private Object object;

	public IndexRamDirThread(Object object,ToolBox toolBox) {
		super();
		this.object = object;
		this.indexManagerPool =toolBox.getIndexManagerPool();
	}

	public void run() {
		
			try {
				if (object instanceof RAMDirectory) {
					RAMDirectory dir = (RAMDirectory) object;				
					addDirectory(dir);
				}
			} catch (Exception e) {
				logger.info("cant index object"+object +" "+e);
				e.printStackTrace(System.out);
			}finally{
				try {
					this.indexManagerPool = null;;
					this.object = null;
					Thread.sleep(5);
				} catch (Exception e) {}
			}
		
	}

	/**
	 * 生成单个Item索引
	 * @throws Exception 
	 * @throws Exception 
	 */
	public synchronized boolean addDirectory(RAMDirectory dir) throws Exception {
		boolean isSuccess = true;
		IndexManager indexManager = null ;

			try {
				if(dir==null) return false;
				while((indexManager = (IndexManager)indexManagerPool.checkOut())!=null){
					indexManager.addDirectory(dir);
					isSuccess = true;
					break;
				}
				if(isSuccess==false)logger.info(isSuccess);
				logger.info("-------------------------");
			} catch (Exception e) {
				throw e;
			}finally{
			if(indexManager!= null && indexManagerPool != null)indexManagerPool.checkIn(indexManager);
		}
		
		return isSuccess;
	}	
}
