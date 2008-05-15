/*
 * Created on Apr 26, 2006
 *
 */
package com.feedsky.luceneindex.sync;

import java.io.File;
import java.rmi.Naming;

import org.apache.lucene.index.IndexReader;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Searchable;

import com.feedsky.search.rmi.SearchService;

/**
 * @author Yang Zhao
 *
 * Daemon thread to register RemoteSearchale object onto RMI Registry server.
 * It checks the index directory periodicaly. If the index has been updated, it 
 * rebind a new SearchService object to the registry 
 */
public class SearcherSync implements Runnable {
	private String serverUrl =null;
	private String indexPath =null;
	private boolean isRunning = true;
	
	private final static long INTERVAL_BETWEEN_CHECK = 10000;
	
	public SearcherSync(){
		
	}
	
	public SearcherSync(String serverUrl, String indexPath){
		this.serverUrl = serverUrl;
		this.indexPath = indexPath;
	}
	
	public void run(){
		 long oldVersion=-1;
		 System.out.println("Starting SearchService object binding service..");
		 while(isRunning){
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
	     Naming.rebind(serverUrl, service);
	     //System.out.println("SearchService is bound to registry");

	}

	public void setRunning(boolean isRunning) {
		this.isRunning = isRunning;
	}
	
	

}
