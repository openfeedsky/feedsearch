package com.feedsky.check;

import java.io.IOException;
import java.util.Properties;

import jdbm.RecordManager;
import jdbm.RecordManagerFactory;
import jdbm.btree.BTree;
import jdbm.helper.StringComparator;
import jdbm.helper.Tuple;
import jdbm.helper.TupleBrowser;

import org.apache.log4j.Logger;

public class DataManager {
	private static Logger logger = Logger.getLogger(DataManager.class);
    BTree         tree;
    Properties    props;
    RecordManager recman;
    long          recid;
    String dataBaseName;
    String bTree_Name;
    
    Tuple         tuple = new Tuple();
    TupleBrowser  browser;
    
    public void init(String dataBaseName,String bTree_Name ) throws DataManagerException {
    	props = new Properties();
    	 try {
    		 this.dataBaseName = dataBaseName;
    		 this.bTree_Name = bTree_Name;
    		 recman = RecordManagerFactory.createRecordManager( this.dataBaseName, props );
			 recid = recman.getNamedObject( this.bTree_Name );
			 if ( recid != 0 ) {
			     tree = BTree.load( recman, recid );
			     logger.info( "Reloaded existing BTree with " + tree.size()+ " entry." ); 
			 } else {
			     tree = BTree.createInstance( recman, new StringComparator() );
			     recman.setNamedObject( this.bTree_Name, tree.getRecid());
			     logger.info( "Created a new empty BTree" );
			 }
		} catch (Exception e) {
			throw new DataManagerException("init btree error! error:"+e);
		}
         
    }
    
    public boolean insert(Object key,Object value) throws DataManagerException {
    	try {
    		long start = System.currentTimeMillis();
			tree.insert(key, value, false);
			long end = System.currentTimeMillis();
			logger.info("insert time:" +(end-start)+"ms");
			//make the data persistent in the database
            //recman.commit();
		} catch (Exception e) {
			throw new DataManagerException("insert key:"+key+" value:"+value+" error:"+e);
		}
		return true;
    }
    
    public boolean commit() throws DataManagerException {
    	boolean is = false;
    	 try {
			recman.commit();
			is = true;
		} catch (Exception e) {
			throw new DataManagerException("commit error:"+e);
		}
		return is;
    }
    
    public boolean delete(String key) throws DataManagerException {
    	boolean is = false;
    	 try {
    		tree.remove(key);
			recman.commit();
			is = true;
		} catch (Exception e) {
			throw new DataManagerException("commit error:"+e);
		}
		return is;
    }
    
    public Object getValue(String key) throws DataManagerException{
    	 try {
			Object value = tree.find(key);
			return value;
		} catch (Exception e) {
			throw new DataManagerException("find key:"+key+" error:" +e);
		}
    }
    
    //clear all data
    public void clearAll(){
    	
    }
    
    //
    public void brower() throws DataManagerException{
    	
    	 try {
			browser = tree.browse();
			while ( browser.getNext( tuple ) ) {
			    System.out.println( tuple.getKey()+" "+tuple.getValue() );
			}
		} catch (IOException e) {
			throw new DataManagerException("browser tree error:"+e);
		}
    }

}
