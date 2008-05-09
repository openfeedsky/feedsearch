package com.feedsky.check;

import java.io.IOException;
import java.util.Date;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.KeywordAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexModifier;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.check.util.CnAnalyzer;
import com.feedsky.check.util.DateUtil;
import com.feedsky.check.util.EncryptUtil;

public class LuceneCheck implements Runnable {
	private static Logger logger = Logger.getLogger(LuceneCheck.class);
	private String dir;
	private Checker checker;
	private String checkType = "url";
	private Properties pro;
	
	//使用 telnet 做控制 可以输入 index path 然后做清理工作。
	//可以输入一个 indexpath 的列表 然后执行
	
	public LuceneCheck(String dir, Checker checker,String checkType) {
		super();
		this.dir = dir;
		this.checker = checker;
		this.checkType = checkType;
	}

	public void run(){
		logger.info("start check "+dir);
		IndexReader reader = null;
		IndexModifier writer = null;
		Directory fsDir = null;
			try {
				fsDir = FSDirectory.getDirectory(dir);
				if(IndexReader.isLocked(fsDir))IndexReader.unlock(fsDir);
				
				reader = IndexReader.open(fsDir);
				int max = reader.maxDoc();
				int count = 0;

				
				
				if("optimize".equals(checkType)){
					writer = new IndexModifier(fsDir,new KeywordAnalyzer(),false);
					logger.info("do optimize "+dir+" ................ maxDoc:"+reader.maxDoc()) ;
				}else{
					writer = new IndexModifier(fsDir,new CnAnalyzer(),false);
					if(pro!=null){
						writer.setMergeFactor(Integer.valueOf(pro.getProperty("mergeFactor")));
						//writer.setMaxMergeDocs(Integer.valueOf(pro.getProperty("maxMergeDocs")));
					}
					
					for (int j = 0; j < max; j++) {
						try {
							Document doc = reader.document(j);
							boolean is = true;
							CheckBean checkBean = null;
							
							if("url".equals(checkType)){
								 is =checkByUrlMd5(doc);
								 checkBean = checkTime(doc);
							}else if("content".equals(checkType)){
								 is =checkByContent(doc);
								 checkBean = checkTime(doc);
							}else if("uid".equals(checkType)){
								 is =checkByUid(doc);
								 checkBean = new CheckBean(false,doc);
							}
							logger.info("-------DocId:"+j+"--------");
							if(is==true) {
								logger.info("del docId:"+j+" title:"+doc.get("itemLink")+" "+dir);
								writer.deleteDocument(j);
								++count;
							}else if(is!=true&&checkBean.is==true){
								writer.deleteDocument(j);
								//writer.addDocument(checkBean.doc);
								writer.flush();
								logger.info("reinsert doc "+checkBean.doc.get("itemLink"));
							}
							
						} catch (Exception e) {
							logger.info("error! can't check docId:"+j+" e:"+e);
						}
					}
					reader.close();
				}
				
				logger.info("Del doc count "+dir+":"+count);
			} catch (Exception e) {
				logger.info("error!  can't reader dir"+dir +" e:"+e);
			}finally{
				try {
					logger.info("start optimize "+dir);
					long start = System.currentTimeMillis();
					writer.optimize();
					long end = System.currentTimeMillis();
					logger.info("start optimize success "+dir +" time"+(end-start)+"ms");
					writer.close();
					if(reader!=null) reader.close();
				} catch (IOException e) {}
			}
		}
	
	private CheckBean checkTime(Document doc) {
		
		boolean check = false;
		CheckBean checkBean = null;
		try {
			String itemPubdateOld = doc.get("itemPubdate");
			String year = itemPubdateOld.substring(0,4);
			if(year.equals("2007")||year.equals("2006")||year.equals("2005")||year.equals("2004")||
					year.equals("2003")||year.equals("2002")||year.equals("2001")||year.equals("2000")){
				
			}else{
				 check = true;
			}
			/*double pubdate  = Double.parseDouble(itemPubdateOld);
			double start = 19900101080000d;
			double end = 20071030092208d;
			if(pubdate>end||pubdate<start)check = true;*/
			//Date date = DateUtil.parseHourStr(itemPubdateOld);
			
			/*Date dateStart = DateUtil.parseHour("1999-12-24 12:59:00");
			Date today = new Date();
			
			if(date.before(dateStart)||date.after(today)) {
				date = new Date();
				check = true;
			}*/
			
			Date date = new Date();
			
			if(date != null){
				String itemPubdate = DateUtil.formatHourString(date);
				String itemDay = DateUtil.formatForDay(date);
				String itemHour = DateUtil.formatForHour(date);
				
				doc.add(new Field("itemPubdate", ""+itemPubdate, Field.Store.YES, Field.Index.UN_TOKENIZED) ); //修改成 yyyymmdd格式
				doc.add(new Field("itemDay", ""+itemDay, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc.add(new Field("itemHour", ""+itemHour, Field.Store.YES, Field.Index.UN_TOKENIZED) );
			}
			
			checkBean = new CheckBean(check,doc);
		} catch (Exception e) {
			logger.info("Error! Parse time error :"+e);
		}
		return checkBean;
	}
	
	class CheckBean{
		boolean is;
		Document doc;
		
		public CheckBean(boolean is, Document doc) {
			super();
			this.is = is;
			this.doc = doc;
		}
		
	}

	//按照 信息指纹去处重复
	private boolean checkByContent(Document doc) throws DataManagerException{
		boolean is = false;
		String [] keywords = doc.getValues("keyword");
		if(keywords==null) return true;
		
		StringBuffer sb = new StringBuffer();
		for (int k = 0; keywords!=null && k < keywords.length; k++) {
			sb.append(keywords[k]);
		}
		String fingerprint = EncryptUtil.getLinkMd5(sb.toString(),"UTF-8");
		if(fingerprint==null) return true;
		
		is = checker.check(fingerprint,true);
		
		return is;
	}
	
	
	//按照 信息指纹去处重复
	private boolean checkByUid(Document doc) throws DataManagerException{
		boolean is = false;
		String uid = doc.get("uid");
		if(uid==null) return true;
		is = checker.check(uid,true);
		return is;
	}
	
	//按照 Url 去处重复
	private boolean checkByUrlMd5(Document doc) throws DataManagerException{
		boolean is = false;
		String urlMd5 = doc.get("itemLink");
		if(urlMd5==null) return true;
		is = checker.check(urlMd5,true);
		return is;
	}
	
	public static void main(String [] args) {
		String [] dirs = null;
		if(args!=null){
			dirs = args;
		}else{
			logger.info("error! need index dirs!");
			return;
		}
	}
}
