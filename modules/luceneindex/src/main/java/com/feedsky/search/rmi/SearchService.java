package com.feedsky.search.rmi;

import java.rmi.RemoteException;

import org.apache.lucene.search.RemoteSearchable;
import org.apache.lucene.search.Searchable;

/**
 * @author Yang zhao
 *
 * Search Service Provoder on a Lucene cluster server
 */
public class SearchService extends RemoteSearchable implements Searchable {
    
	public SearchService (Searchable local) throws RemoteException {
		super(local);
	}
	
//	public static void main(String[] args) {
//		
//		String name="//"+args[0]+"/Searchable";
//		String indexPath = LuceneConstants.INDEX_DIRECTORY;
//
//		try{
//			  if (System.getSecurityManager() == null) {
//			      System.setSecurityManager(new RMISecurityManager());
//			    }
//
//		     Searchable searcher = new IndexSearcher(indexPath);
//	    	 SearchService service = new SearchService(searcher);
//	         Naming.rebind(name, service);
//	         System.out.println("SearchService bound in registry");
//		}catch(Exception e){
//			 System.err.println("SearchService exception: "+e.getMessage());	
//		}
//	}
}
