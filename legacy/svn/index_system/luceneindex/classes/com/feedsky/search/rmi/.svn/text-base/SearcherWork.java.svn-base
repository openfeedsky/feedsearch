/*
 * Created on Apr 26, 2006
 *
 */
package com.feedsky.search.rmi;

import java.rmi.Naming;

import org.apache.log4j.Logger;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Searchable;
import org.apache.lucene.store.Directory;

/**
 * @author Yang Zhao
 *
 * Daemon thread to register RemoteSearchale object onto RMI Registry server.
 * It checks the index directory periodicaly. If the index has been updated, it 
 * rebind a new SearchService object to the registry 
 */
public class SearcherWork  {
//	 Logger
	private static Logger logger = Logger.getLogger(SearcherWork.class);
	private String serverUrl =null;
	private Directory directory =null;
	
	public SearcherWork(){
		
	}
	
	public SearcherWork(String serverUrl, Directory directory,String indexDir){
		this.serverUrl = serverUrl;
		this.directory = directory;
		
	}
	
	public void run(){
		try{
			 Searchable searcher = new IndexSearcher(directory);
			 SearchService service = new SearchService(searcher);
			 Naming.rebind(serverUrl, service);//绑定RemoteSearchable，实际是IndexSearcher
			 logger.info("RMI Server bind " + serverUrl + " success");
			 System.out.println("RMI Server bind " + serverUrl + " success");
		}catch(Exception e){
			logger.info(e);
			System.out.println(e);
		}
	}
	
	/*
	public void run(){
		long oldVersion=-1;
		 System.out.println("Starting SearchService object binding service..");
		 for(;;){
		   File file = new File(indexPath);
		   if(file!=null && IndexReader.indexExists(file)){
		      try{
			   long currVersion = IndexReader.getCurrentVersion(file);
			    if(currVersion > oldVersion){
			  	   register();
			  	   oldVersion = currVersion;
			    }			  
			   }catch(Exception ex){
			   System.out.println("Exception when register Service Obj: "+ ex.getMessage());
			  }
			        
		   }
		   else{
		   	 //System.out.println("Index has not been created");
		   }
            
		   try{
		     Thread.sleep(INTERVAL_BETWEEN_CHECK);
		   }catch(Exception e){
			 e.printStackTrace();
		   }
		}
	}
	
	private void register()throws Exception{
	     Searchable searcher = new IndexSearcher(indexPath);
	     SearchService service = new SearchService(searcher);
	     Naming.rebind(objName, service);
	     //System.out.println("SearchService is bound to registry");

	}*/
}
