package com.feedsky.check;

import org.apache.log4j.Logger;

public class Checker {
	private DataManager dataManager;
	private static Logger logger = Logger.getLogger(Checker.class);
	private int count = 0;
	private int bTreeBuffer =1000;
	
	public static void main(String[] args) {
		try {
			Checker checker = new Checker();
			checker.init("content_md5", "md5_tree");
			boolean is = checker.check("hello world",true);
			System.out.println(is);
			checker.dataManager.brower();
		} catch (DataManagerException e) {
			e.printStackTrace();
		}
		
	}
	
	// ------------------------------------------------------------------//
	// inti need database_name and btree_name                                                      //
	//------------------------------------------------------------------//
	public void init(String dataBase_name,String bTree_name) throws DataManagerException{
		dataManager = new DataManager();
		dataManager.init(dataBase_name, bTree_name);
	}
	
	// retuen flase is the data in database; else not in database and must insert one recode to it;
	public synchronized boolean check(String content,boolean isSave) throws DataManagerException{
		boolean is = false; 
		if(dataManager!=null && dataManager.getValue(content)!= null) {
			is = true;
			logger.info("re content: "+content);
		}else{
			if(isSave==true){
				dataManager.insert(content, true);
				if(count>=bTreeBuffer) {
					dataManager.commit();
					logger.info("inset count:"+count +" "+content);
					count = 0;
				}
				count++;
			}
		}
		return is;
	}
	
	// retuen flase is the data in database; else not in database and must insert one recode to it;
	public synchronized boolean delete(String content) throws DataManagerException{
		boolean is = dataManager.delete(content);
		return is;
	}
	
	

	public DataManager getDataManager() {
		return dataManager;
	}

	public void setBTreeBuffer(int treeBuffer) {
		bTreeBuffer = treeBuffer;
	}


}
