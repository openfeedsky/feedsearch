package com.feedsky.dict;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import jdbm.RecordManager;
import jdbm.RecordManagerFactory;
import jdbm.btree.BTree;
import jdbm.helper.StringComparator;

import org.apache.log4j.Logger;

import com.feedsky.classify.util.FileUtil;

/**
 * @author tongxiaojun
 */
public class ClazzDict {
	static Logger logger = Logger.getLogger(IDFDict.class);
    static String DATABASE = "ClazzData";
    static String BTREE_NAME = "ClazzData";
    RecordManager recman;
    long          recid;
    BTree         tree;
    Properties    props;
    private String separator = "  ";
    
	private  Map codeMap = new HashMap();
	private  Map<String,String> codeChineseMap = new HashMap<String,String>();
	private  String classCodeArray[];
	
    public static ClazzDict ClazzDict;
	//"E:\\TDDownload\\Classification\\Classifier4J-0.6-dist\\boyorgirl\\IDFDict.txt"
    
    public static void main(String[] args) {
    	System.setProperty("clazz.dic", "D:\\projectsvn\\trunk\\classify\\result\\clazzfile.txt");
    	System.setProperty("code.dic", "D:\\projectsvn\\trunk\\classify\\result\\code.txt");
		try {
			long start = System.currentTimeMillis();
			ClazzDict dict =ClazzDict.getClazzDictInstance("clazz");
			Float idf = (Float)dict.getClazzValue("china","C000018");
			System.out.println(idf);
			long end = System.currentTimeMillis();
			System.out.println("time:"+(end-start));
			
			for (int i = 0; i < 100000; i++) {
				Object an = dict.getClazzValue("china","C000020");
				long end3 =System.currentTimeMillis();
				System.out.println(an+" "+(end3-end));
				end = System.currentTimeMillis();
			}
			
			long end2 =System.currentTimeMillis();
			System.out.println("time:"+(end2-end));
		} catch (Exception e) {
		}
	}
    
    public static ClazzDict getClazzDictInstance(String dictName) throws DictException{
		try {
			String codePath = System.getProperty("code.path");
			String clazzPath = System.getProperty("clazz.path");
			if(clazzPath==null) {
				System.out.println("Error! need clazz data Path! please set it in system property with key clazz.dic");
				System.exit(0);
			}
			
			if(ClazzDict==null) {
				ClazzDict = new ClazzDict(clazzPath,codePath,dictName);
			}
		} catch (Exception e) {
			throw new DictException(" Error! Get clazzDict instance " +e);
		}
		return ClazzDict;
	}
    
	public ClazzDict(String dict,String code,String dictName) throws DictException {
        props = new Properties();
        DATABASE = dictName;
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
                tree = LoadLinesByEncodingReturnBTree(tree,dict,"gbk",separator);
                recman.commit();
                logger.info( "loading Data success ..." );
            }
            
            if(codeMap.keySet().size() == 0){
    			initCodeFile(code);
    		}
            
        } catch (Exception e ) {
            logger.info("load IDFDict faile! "+e);
            throw new DictException("load IDF Dict error! word:"+dict);
        }
        
		
       
    }
	
	public float getClazzValue(String keyword,String clazz) throws DictException{
		try {
			Object object = getValue(keyword);
			if(object!=null){
				String value[] = (String[])getValue(keyword);
				int num = 0;
				try {
					num = ((Integer)(codeMap.get(clazz))).intValue();
				} catch (Exception e) {
					throw new DictException("Error! get word from clazz :"+clazz+" word:"+keyword);
				}
				float result = Float.parseFloat(value[num]);
				return result;
			}
		} catch (Exception e) {
			throw new DictException("Error! can't get clazz info clazz:"+clazz +" keyword:"+keyword +" "+e);
		}
		return 0;
	}
	
	public String getCodeChinese(String code){
		String codeChinese = codeChineseMap.get(code);
		return codeChinese;
	}
	
	private void initCodeFile(String codePath){
		
		if(codePath==null) {
			System.out.println("Error! need clazz code Path! please set it in system property with key code.dic");
			System.exit(0);
		}
		
		List lines = FileUtil.LoadLinesByEncoding(codePath,"gbk");
		//classCodeArray = new String[lines.size()];
		
		int size = 0;
	    for (Iterator iter = lines.iterator(); iter.hasNext();) {
			String line = (String) iter.next();
			if((!line.equals("")) && (line.indexOf(",") != -1)){
				size ++;
			}
		}
	    classCodeArray = new String[size];
		int i=0;
		for (Iterator iter = lines.iterator(); iter.hasNext();) {
			String line = (String) iter.next();
			if((!line.equals("")) && (line.indexOf(",") != -1)){
				 String str[] = line.trim().split(",");
				
				 if(str.length > 1){
					 String code = str[0].trim();
					 String chinese = str[1].trim();
					 codeMap.put(code,i);
					 classCodeArray[i] = code;
					 codeChineseMap.put(code,chinese);
				 }
				 i++;
			 }
			
		}

	}
	

	public  String[] getClassCodeArray() {
		return classCodeArray;
	}



	private Object getValue(String word) throws DictException{
    	try {
    		Object info = (Object)tree.find(word);
			return info;
		} catch (Exception e) {
			throw new DictException("Error! get clazz value error! word:"+word);
		}
    }
	
	private static BTree LoadLinesByEncodingReturnBTree(BTree btree,String filePath,String encoding,String separator) {
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath),encoding));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   if (!s1.equals("")) {
				    
				    String str[] = s1.replaceAll("\n", "").trim().split(separator);
				    if(str.length > 1){
				        String key = str[0].replaceAll(" ", "");
				        
				        String value[] = new String[str.length-1];
				        for(int i=1;i<str.length;i++){
				        	 value[i-1] = str[i].replaceAll(" ", "");
				        }
				        btree.insert(key, value, false);
				    }
					
			   }
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return btree;
	}
	
	public void close() throws Exception{
		try {
			recman.close();
		} catch (RuntimeException e) {
			logger.info("close IDFDict faile! "+e);
	        throw new Exception("close IDF Dict error!");
		}
	}
}
