package com.feedsky.dict;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;

import jdbm.RecordManager;
import jdbm.RecordManagerFactory;
import jdbm.btree.BTree;
import jdbm.helper.StringComparator;

import org.apache.log4j.Logger;


/**
 * @author tongxiaojun
 */
public class IDFDict {
	static Logger logger = Logger.getLogger(IDFDict.class);
    static String DATABASE = "IDFBase";
    static String BTREE_NAME = "IDFDict";
    RecordManager recman;
    long          recid;
    BTree         tree;
    Properties    props;
    public static IDFDict idfDict;

	public IDFDict(String IDFDictPath) throws DictException {
        props = new Properties();
        try {
            recman = RecordManagerFactory.createRecordManager( DATABASE, props );
            recid = recman.getNamedObject( BTREE_NAME );
            if ( recid != 0 ) {
                tree = BTree.load( recman, recid );
                logger.info( "Reloaded existing BTree with " + tree.size() + " word." );
            } else {
            	logger.info( "Created a new empty BTree for IDFDict!" );
                tree = BTree.createInstance( recman, new StringComparator() );
                recman.setNamedObject( BTREE_NAME, tree.getRecid() );
                
                logger.info( "loading Data ..." );
                tree = LoadIDFDict(tree,IDFDictPath,"gbk",",");
                recman.commit();
                logger.info( "loading Data success ..." );
            }
        } catch (Exception e ) {
            logger.info("load IDFDict faile! "+e);
            throw new DictException("load IDF Dict error! word:"+IDFDictPath);
        }
       
    }
	
	public static IDFDict getIDFDictInstance() throws DictException{
		if(idfDict==null) {
			idfDict = new IDFDict(System.getProperty("IDF.path"));
		}
		return idfDict;
	}
	
    public Float get(String word) throws DictException{
    	try {
			Float IDF = (Float)tree.find(word);
			return IDF;
		} catch (Exception e) {
			throw new DictException("get IDF value error! word:"+word);
		}
    }
	
	public static BTree LoadIDFDict(BTree tree,String filePath,String encoding,String separator) throws DictException {
		try {
		   String line = null;
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath),encoding));
		   while ((line = bufferedreader.readLine()) != null) {
			   String [] values = line.split(",");
			   try {
				String word = values[0];
				float IDF = Float.valueOf(values[1]);
				tree.insert(word,IDF,false);
			} catch (Exception e) {
				logger.info("inset word to dict faile! line:"+ line +" e:"+e);
				throw new DictException("inset wrod to IDF Dict error! path:"+filePath);
			}
		   }
		   bufferedreader.close();
	   } catch (Exception except) {
		   logger.info("reader IDFDict faile! "+except);
           throw new DictException("load IDF Dict error! path:"+filePath);
	   } 
	   return tree;
	}
	
	public void close() throws DictException{
		try {
			recman.close();
		} catch (Exception e) {
			logger.info("close IDFDict faile! "+e);
	        throw new DictException("close IDF Dict error!");
		}
	}
	
}
