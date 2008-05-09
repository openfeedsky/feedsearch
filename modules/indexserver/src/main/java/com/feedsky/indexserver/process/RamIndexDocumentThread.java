package com.feedsky.indexserver.process;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;

import com.feedsky.indexserver.index.RamIndexManager;
import com.feedsky.indexserver.pool.RamIndexManagerPool;


public class RamIndexDocumentThread implements Runnable {
	private static Logger logger = Logger.getLogger(RamIndexDocumentThread.class);
	private RamIndexManagerPool indexManagerPool;
	private Object object;

	public RamIndexDocumentThread(Object object,ToolBox toolBox) {
		super();
		this.object = object;
		this.indexManagerPool =toolBox.getRamIndexManagerPool() ;
	}

	public void run() {
		
			try {
				if (object instanceof Document) {
					Document doc = (Document) object;				
					itemDocument(doc);
				}
			} catch (Exception e) {
				logger.info("cant index object"+object +" "+e);
				e.printStackTrace(System.out);
			}finally{
				try {
					this.indexManagerPool = null;;
					this.object = null;
					Thread.sleep(30);
				} catch (Exception e) {}
			}
		
	}

	/**
	 * 生成单个Item索引
	 * @throws Exception 
	 * @throws Exception 
	 */
	public synchronized boolean itemDocument(Document doc) throws Exception {
		boolean isSuccess = true;
		RamIndexManager indexManager = null ;
		
			try {
				if(doc==null) return false;
				while((indexManager = (RamIndexManager)indexManagerPool.checkOut())!=null){
					indexManager.addDocument(doc);
					isSuccess = true;
					break;
				}
				if(isSuccess==false)logger.info(isSuccess);
				logger.info("-------------------------------------------");
			} catch (Exception e) {
				throw e;
			}finally{
			if(indexManager!= null && indexManagerPool != null)indexManagerPool.checkIn(indexManager);
		}
		
		return isSuccess;
	}	
}
