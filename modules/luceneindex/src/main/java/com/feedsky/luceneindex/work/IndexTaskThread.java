package com.feedsky.luceneindex.work;

import identify.blog.work.IdentifyBlog;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.Term;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.htmlparser.tags.CompositeTag;
import org.htmlparser.tags.ImageTag;
import org.htmlparser.tags.LinkTag;
import org.htmlparser.util.NodeList;

import com.feedsky.appice.SrcItem;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.classify.work.naivebayes.KeyWordMap;
import com.feedsky.dict.Word;
import com.feedsky.domain.FeedHead;
import com.feedsky.domain.Link;
import com.feedsky.domain.SrcFeed;
import com.feedsky.domain.linkType;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.domain.IndexFeed;
import com.feedsky.luceneindex.domain.IndexItem;
import com.feedsky.luceneindex.domain.KeywordFrequency;
import com.feedsky.luceneindex.info.FeedInfoCreator;
import com.feedsky.luceneindex.info.ItemInfoCreator;
import com.feedsky.luceneindex.util.ChineseUtil;
import com.feedsky.luceneindex.util.DateUtil;
import com.feedsky.luceneindex.util.EncryptUtil;
import com.feedsky.rss.RssReader;
import com.feedsky.search.bean.FeedInfo;
import com.feedsky.search.html.InfoExtra;
import com.feedsky.search.util.LuceneUtil;
import com.feedsky.search.util.MathUtils;
import com.feedsky.util.EncodeDetectUtil;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;
import com.sun.syndication.feed.synd.SyndFeed;
import com.sun.syndication.io.SyndFeedOutput;
/**
 * @author <a href="mailto:ttitfly@163.com">haibo</a>
 */ 
public class IndexTaskThread implements Runnable{
	// Logger
	private static Logger logger = Logger.getLogger(IndexTaskThread.class);
	private Object obj = null;
	private Analyzer analyzer = null;
	private  IndexWriter indexWriter;
	private Sender sender;
	private int mergeFactor = 100;//磁盘里达到多少後会自动合并
	private int maxMergeDocs = 1000;//内存中达到多少会向磁盘写入
	private int minMergeDocs = 1000;//lucene2.0已经取消了
	private int maxFieldLength = 2000;//索引的最大文章长度
	private int maxBufferedDocs = 10000;//这个参数不能要，要不然不会自动合并了
	
	private static long optimizeValue = 0;
	private int maxOptimizeValue = 5000;
	
	private Classifyer classifyer;
	/** 构造器里赋值，原文件漏掉了字段声明（历史遗留 bug）。 */
	private FeedInfoCreator feedInfoCreator;

	
	public IndexTaskThread(){
		
	}
	
    public IndexTaskThread(Object obj,String indexDir,Analyzer analyzer,Directory directory,Classifyer classifyer,FeedInfoCreator feedInfoCreator) {
    	this.obj = obj;
    	this.analyzer = analyzer;
    	this.classifyer = classifyer;
    	this.feedInfoCreator = feedInfoCreator;
    	initIndexWriter(indexDir,directory);
    }
   
    public void initIndexWriter(String indexDir,Directory directory){
    	boolean create = false;//是否创建新的
		if(!IndexReader.indexExists(indexDir)){
			create = true;
		}
		
		indexWriter = getIndexWriter(directory,create);
    }
    /**
     * Executes the GetMethod and prints some satus information.
     */
    public void run() {
    	generatorIndex(obj);
    }
    
    
    public void generatorIndex(Object obj){
    	try{
    		long begin = System.currentTimeMillis();
    		if ( obj instanceof IndexFeed ){ //Feed索引
    			IndexFeed ifeed = (IndexFeed)obj;
/*    			boolean isSuccess = generatorBlogHomePage(ifeed);
    			if(isSuccess){
    				logger.info("generator feed homepage :" + ifeed.feedLink + " success");
    			}else{
    				logger.info("generator feed index :" + ifeed.feedLink + " failture");
    			}*/
    			
    			boolean isSuccess = generatorFeedIndex( ifeed );
    			if( isSuccess ){
    				logger.info("generator feed index :" + ifeed.feedLink + " success");
    			}else{
    				logger.info("generator feed index :" + ifeed.feedLink + " failture");
    			}
    			ifeed = null;
			} else if (obj instanceof IndexItem ){ //Item索引
				IndexItem iitem = (IndexItem)obj;
				boolean isSuccess = generatorItemIndex( iitem );
				if( isSuccess ){
    				logger.info("generator item index :" + iitem.itemLink + " success");
    				//logger.info("generator item index :" + iitem.itemLink + " success");
    				//processIndexItem(iitem);
    				//sender.send(iitem);
    				//logger.info("sender mcc " + iitem.itemLink + " success");
    			}else{
    				logger.info("generator item index :" + iitem.itemLink + " failture");
    			}
				iitem = null;
				
			}else if (obj instanceof SrcFeed ){ //Item索引
				SrcFeed feed = (SrcFeed)obj;
				boolean isSuccess = generatorSrcFeedIndex( feed );
				if( isSuccess ){
    				logger.info("generator item index :" + feed.getRawUrl() + " success");
    			}else{
    				logger.info("generator item index :" + feed.getRawUrl() + " failture");
    			}
				feed = null;
			}else if (obj instanceof Link ){ //Item索引
				Link link = (Link)obj;
				boolean isSuccess = generatorLinkIndex( link );
				if( isSuccess ){
    				logger.info("generator link index :" + link.getPageLink() +" to"+ link.getPageToLink() + " success");
    			}else{
    				logger.info("generator link index :" + link.getPageLink() +" to"+ link.getPageToLink() + " failture");
    			}
				link = null;
			}
    		logger.info("total spend time:" + (System.currentTimeMillis() - begin) + " ms");
    	}catch(Exception e){
    		logger.info(e);
    		e.printStackTrace();
    	}finally{			
    		obj = null;
    		indexWriter = null ;
    		analyzer = null;
    		sender = null;
    	}
    }
 
    private boolean generatorBlogHomePage(IndexFeed ifeed)  {
    	boolean isSuccess = true;//是否索引成功
    	try {
    		IdentifyBlog ib = new IdentifyBlog();
    		List linkList = ib.identify(ifeed.getFeedLink());
    		
			 for (int j = 0; j < linkList.size (); j++){
				 identify.blog.work.Link link = (identify.blog.work.Link)linkList.get(j);
					 Link alink = new Link();
					 alink.setTitle(link.getLinkTitle());
					 alink.setBlogSite(ifeed.getFeedLink());
					 alink.setLinkType("friendLink");
					 alink.setPageLink(ifeed.getFeedLink());
					 alink.setPageToLink(link.getLinkUrl());
					 sender.send(alink);
			 }
		} catch (Exception e) {
			logger.info(" get error "+ifeed.getFeedLink() +"feedId:"+ifeed.getFeedId());
			isSuccess = false;
		}
		return isSuccess;
	}

	private boolean generatorLinkIndex(Link link) {
    	boolean isSuccess = true;//是否索引成功
		optimizeValue ++;
		try{
			Document doc = getLinkDocument(link);
			indexWriter.addDocument(doc);
			//========================= 索引优化 ==================================//
/*			if( ( ( optimizeValue%maxOptimizeValue ) == 0 ) ){
				logger.info("optimize is running.... ,please wait..");
				indexWriter.optimize();
				if( ( optimizeValue%maxOptimizeValue ) == 0){
					optimizeValue = 0;
				}
			}*/
			//========================= 索引优化 end ==================================//
			indexWriter.close();
			
			doc = null;
			logger.info("optimizeValue:"+optimizeValue+",optimizeValue%maxOptimizeValue="+optimizeValue%maxOptimizeValue+" ,generator index feed rawUrl:" +link.getPageLink() +" to"+ link.getPageToLink() + " success");
		}catch(Exception e){
			logger.info(e);
			//clearLockFiles();
			logger.info("generator index feed rawUrl:" +link.getPageLink() +" to"+ link.getPageToLink() +" failture");
			isSuccess = false;
		}finally{
			
			link = null;
			indexWriter = null;
		}
		return isSuccess;
	}

	private Document getLinkDocument(Link link) {
		Document doc = new Document();
		doc.add(new Field("pageLink", ""+link.getPageLink(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("pageLinkMd5", ""+EncryptUtil.getLinkMd5(link.getPageLink(),"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("pageToLink", ""+link.getPageToLink(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("pageToLinkMd5", ""+EncryptUtil.getLinkMd5(link.getPageToLink(),"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("linkTxt", ""+link.getTitle(), Field.Store.YES, Field.Index.TOKENIZED, Field.TermVector.YES) );
		doc.add(new Field("linkType", ""+link.getLinkType(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		String site= link.getBlogSite();
		//格式化 URl http://glif.cn/ 格式化成 http://glif.cn
		//1. 去掉 aaa.html
		//2. 匹配到最后一个 / 并将其删除
		Pattern pattern = Pattern.compile("\\/?(\\w+\\.(asp|php|html|htm|shtml|xml|aspx|do)(\\?.*)?)?$");
		Matcher matcher= pattern.matcher(site);
		site = matcher.replaceAll(""); 
		
		doc.add(new Field("site", ""+site, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("siteMd5", ""+EncryptUtil.getLinkMd5(site,"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		String toSite = getTosite(link.getPageToLink());
		Matcher toMatcher= pattern.matcher(toSite);
		toSite = toMatcher.replaceAll(""); 
		
		doc.add(new Field("toSite", ""+toSite, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		if(toSite!=null ||!"".equalsIgnoreCase(toSite))doc.add(new Field("toSiteMd5", ""+EncryptUtil.getLinkMd5(toSite,"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		//TODO 识别连接地址 的 blog 地址
		return doc;
	}

	private String getTosite(String pageToLink) {
		
		return pageToLink;
	}

	/**
     * 对IndexItem的title,content,tag进行关键字提取和分类，排序
     * @param indexItem
     * @return
     */
    public IndexItem processIndexItem(IndexItem indexItem){
    	
    	Tagger.makeTag= true;//设置词性
    	
    	//处理Title
    	List listTitle = new ArrayList();
    	ArrayList titleResult = Tagger.getFormatSegResult(indexItem.itemTitle);
    	for (Iterator iter = titleResult.iterator(); iter.hasNext();) {
    		KeywordFrequency keywordFrequency = new KeywordFrequency();
			CnToken element = (CnToken) iter.next();
			
			String regex="[a-zA-Z]{3,}|[\u4E00-\u9fa5]{2,5}";
			boolean is = element.termText().matches(regex);
			if(is == true){
				keywordFrequency.setKeyword(element.termText());
				keywordFrequency.setType("title");
				keywordFrequency.setWordType(element.type());
				keywordFrequency.setFrequency(1);
				listTitle.add(keywordFrequency);
			}
			
		}
    	if(listTitle.size() > 0){
    		indexItem.setTitleKeywordFrequency((KeywordFrequency[])(listTitle.toArray(new KeywordFrequency[listTitle.size()])));
    	}
    	
    	//处理Content
    	if((indexItem.itemContent != null) && (!("".equals(indexItem.itemContent)))){
	    	List listContent = processContent(indexItem.itemContent);
			if(listContent.size() > 0){
				indexItem.setContentKeywordFrequency((KeywordFrequency[])listContent.toArray(new KeywordFrequency[listContent.size()]));
			}
    	}
		//处理Tag
		List listTag = new ArrayList();
    	ArrayList tagResult = Tagger.getFormatSegResult(indexItem.itemTag);
    	for (Iterator iter = tagResult.iterator(); iter.hasNext();) {
    		KeywordFrequency keywordFrequency = new KeywordFrequency();
    		CnToken element = (CnToken) iter.next();
    		
    		String regex="[a-zA-Z]{3,}|[\u4E00-\u9fa5]{2,5}";
			boolean is = element.termText().matches(regex);
			if(is == true){
				keywordFrequency.setKeyword(element.termText());
				keywordFrequency.setType("tag");
				keywordFrequency.setWordType(element.type());
				keywordFrequency.setFrequency(1);
				listTag.add(keywordFrequency);
			}
		}
    	if(listTag.size() > 0){
    		indexItem.setTagKeywordFrequency((KeywordFrequency[])(listTag.toArray(new KeywordFrequency[listTag.size()])));
    	}
    	
    	return indexItem;
    }
    
    //处理Content
    public List processContent(String content){
    	ArrayList contentResult = Tagger.getFormatSegResult(content);
    	List listContent = new ArrayList();
    	
    	Hashtable ht = new Hashtable();
    	
    	//计算每个关键字出现的次数
    	for (Iterator iter = contentResult.iterator(); iter.hasNext();) {
    		CnToken element = (CnToken) iter.next();
    		
    		String regex="[a-zA-Z]{3,}|[\u4E00-\u9fa5]{2,5}";
			boolean is = element.termText().matches(regex);
			if(is == true){
	    		String key = ChineseUtil.escape(element.termText().replaceAll(" ", ""));
	    		String value = new String("1"+"|"+element.type());
	    		String str = (String)ht.get(key);
	    		
	    		if(str != null){
	    			String temp[] = str.split("\\|");
	    			if(temp.length > 1){
	    				value = (Long.parseLong(temp[0])+1) + "|" + temp[1];
	    			}
	    		}
	    		ht.put(key, value);
			
			}
		}
    	//根据关键字出现的次数进行排序
    	for(Iterator it = ht.keySet().iterator(); it.hasNext();){  
    		KeywordFrequency kfResult = new KeywordFrequency();
            String key = (String)it.next();  
            String keyChinese = ChineseUtil.unescape(key);
            String value  = (String)ht.get(key);  
            String temp[] = value.split("\\|");
			if(temp.length > 1){
				kfResult.setWordType(temp[1]);
				kfResult.setFrequency(Long.parseLong(temp[0]));
			}
			kfResult.setKeyword(keyChinese);
			kfResult.setType("content");
			
			listContent.add(kfResult);
    	}
    	
    	Comparator<KeywordFrequency> comp = new TermComparator();
		Collections.sort(listContent,comp);
		
		return listContent;
    }
    
    
    /**
	 * 获得Directory对象，供 IndexWriter对象使用
	 * @param indexDir
	 * @return
	 */
	public Directory getDirectory(String indexDir){
		Directory directory = null;
		try{
			directory = FSDirectory.getDirectory(indexDir);
		}catch(Exception e){
			logger.info(e);
			//clearLockFiles();
		}
		return directory;
	}
	
	/**
	 * 获得IndexWriter对象
	 * @param directory
	 * @param create
	 * @return
	 */
	public IndexWriter getIndexWriter(Directory directory,boolean create){
		IndexWriter iw = null;
		try{
			if(IndexReader.isLocked(directory)) directory.clearLock("write.lock");
		    iw = new IndexWriter(directory, analyzer , create);
		    iw.setMaxBufferedDocs(maxBufferedDocs);
		    iw.setMaxFieldLength(maxFieldLength);
//		    iw.setMaxMergeDocs(maxMergeDocs);
		    iw.setMergeFactor(mergeFactor);
		    iw.setUseCompoundFile(true);
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
			//clearLockFiles();
		}
		
		return iw;
	}


	
	/**
	 * 生成Feed索引
	 */
	public synchronized boolean generatorFeedIndex(IndexFeed feed) {
		boolean isSuccess = true;//是否索引成功
		optimizeValue ++;
		try{
			//Document doc = getFeedDocument(feed);
			//检查 feed 是否存在?
			
			SrcItem[] items = feedInfoCreator.getSrcItem(feed.feedId, 50);
			FeedInfo feedInfo = feedInfoCreator.getFeedInfo(items, String.valueOf(feed.feedId)); //这个计算 比较耗费时间
			FeedHead feedHead = feedInfoCreator.getSrcFeedHead(feed.feedId);
			feedInfo.setDescription(feedHead.getDescription());
			feedInfo.setSiteLink(feedHead.getLink());
			
			Document doc = getFeedDocument(feedInfo,feed);
			Term term = new Term("feedId",String.valueOf(feed.feedId));
			indexWriter.deleteDocuments(term);
			indexWriter.addDocument(doc);
			
			//========================= 索引优化 ==================================//
/*			if( ( ( optimizeValue%maxOptimizeValue ) == 0 ) ){
				logger.info("optimize is running.... ,please wait..");
				indexWriter.optimize();
				if( ( optimizeValue%maxOptimizeValue ) == 0){
					optimizeValue = 0;
				}
			}*/
			//========================= 索引优化 end ==================================//
			indexWriter.close();
			
			doc = null;
			logger.info("optimizeValue:"+optimizeValue+",optimizeValue%maxOptimizeValue="+optimizeValue%maxOptimizeValue+" ,generator index feed rawUrl:" + feed.feedLink + " feedId:" + feed.feedId +" success");
		}catch(Exception e){
			logger.info(e);
			//clearLockFiles();
			logger.info("generator index feed rawUrl:" + feed.feedLink + " feedId:" + feed.feedId +" failture");
			isSuccess = false;
		}finally{
			
			feed = null;
			indexWriter = null;
		}
		return isSuccess;
	}
	
	public synchronized boolean generatorSrcFeedIndex(SrcFeed feed) {
		boolean isSuccess = true;//是否索引成功
		optimizeValue ++;
		try{
			Document doc = getSrcFeedDocument(feed);
			indexWriter.addDocument(doc);
			//========================= 索引优化 ==================================//
/*			if( ( ( optimizeValue%maxOptimizeValue ) == 0 ) ){
				logger.info("optimize is running.... ,please wait..");
				indexWriter.optimize();
				if( ( optimizeValue%maxOptimizeValue ) == 0){
					optimizeValue = 0;
				}
			}*/
			//========================= 索引优化 end ==================================//
			indexWriter.close();
			doc = null;
			logger.info("optimizeValue:"+optimizeValue+",optimizeValue%maxOptimizeValue="+optimizeValue%maxOptimizeValue+" ,generator index feed rawUrl:" + feed.getRawUrl() + " feedId:" + feed.getSrcId() +" success");
		}catch(Exception e){
			logger.info(e);
			//clearLockFiles();
			logger.info("generator index feed rawUrl:" + feed.getRawUrl() + " feedId:" + feed.getSrcId() +" failture");
			isSuccess = false;
		}finally{
			feed = null;
			indexWriter = null;
		}
		return isSuccess;
	}
	
	
	private Document getSrcFeedDocument(SrcFeed feed) {
		Document doc = new Document();
		doc.add(new Field("feedId", ""+feed.getSrcId(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("feedLink", ""+feed.getRawUrl(), Field.Store.YES, Field.Index.NO) );
		doc.add(new Field("feedMd5", ""+feed.getDigest(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		if(feed.isCsdn()){
			doc.add(new Field("userType", "csdn", Field.Store.YES, Field.Index.UN_TOKENIZED) );
		}else if(feed.isFeedsky()){
			doc.add(new Field("userType", "feedsky", Field.Store.YES, Field.Index.UN_TOKENIZED) );
		}
		
		doc.add(new Field("feedUpdated", ""+DateUtil.formatForHour(feed.getLastPubDate()), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		
		byte[] bytes =feed.getContent().getBytes();
		String encode = EncodeDetectUtil.encodeName[EncodeDetectUtil.getInstance().detectEncoding(bytes)];
		SyndFeed src = null;
		try {
			src = RssReader.parserFeed(bytes, encode);
		} catch (Exception e2) {
			System.out.println(feed.getContent());
		}
		
		// 转换成rss2.0格式输出
		src.setFeedType(RssReader.FEED_TYPE_RSS_2_0);
		// feed内容
		try{
			SyndFeed srcFeed = (SyndFeed)src.clone();
			doc.add(new Field("feedTitle", ""+srcFeed.getTitle(), Field.Store.YES, Field.Index.TOKENIZED) );
			doc.add(new Field("siteLink", ""+srcFeed.getLink(), Field.Store.YES, Field.Index.NO));
			doc.add(new Field("description", ""+srcFeed.getDescription(), Field.Store.YES,Field.Index.TOKENIZED));
			
		}catch(Exception e){
			logger.info("parser feed error!"+e);
		}
		
		SyndFeedOutput output = new SyndFeedOutput();
		
		FeedInfo feedInfo = null;
		try {
			List items = output.getRssItems(src);
			
			SrcItem [] srcItems = new SrcItem[items.size()];
			for (int i = 0; i < items.size(); i++) {
			  com.sun.syndication.feed.rss.Item rssItem = (com.sun.syndication.feed.rss.Item)items.get(i);
			  SrcItem item = new SrcItem();
			  item.feedId =feed.getSrcId();
			  item.itemContext = rssItem.getContent().getValue()+rssItem.getDescription().getValue();
			  item.link = rssItem.getLink();
			  Date time = rssItem.getPubDate();
			  item.pubDate=time.getTime();
			  item.title = rssItem.getTitle();
			  srcItems[i]=item;
			}
			FeedInfoCreator creator = new FeedInfoCreator();
			creator.setItems(srcItems);
			feedInfo = creator.getFeedInfo(srcItems, feed.getSrcId()+"");
		} catch (Exception e1) {
			logger.info("feed parser error"+e1);
		}
		
		
		//考虑从搜索数据中提取 积分 关键字 分类 作者等信息。
		
		doc.add(new Field("averageRank", ""+feedInfo.getAverageRank(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedRank", ""+feedInfo.getFeedRank(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemNum", ""+feedInfo.getItemNum(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		//--------------------------------保存作者--------------------------------------//
		HashSet authors = feedInfo.getAuthors();
		Iterator it = authors.iterator();
		while (it.hasNext()) {
			String author = (String) it.next();
			doc.add(new Field("author", ""+author, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} 
		//--------------------------------------------------------------//
		
		//--------------------------------保存分类 以及分值--------------------------------------//
		List clazzList = feedInfo.getFeedClazz();
		ClazzResult clazz1 = (ClazzResult) clazzList.get(0);
		ClazzResult clazz2 = (ClazzResult) clazzList.get(1);
		ClazzResult clazz3 = (ClazzResult) clazzList.get(2);
		
		doc.add(new Field("clazz1", ""+clazz1.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("clazz2", ""+clazz2.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("clazz3", ""+clazz3.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		if(clazzList!=null) doc.add(new Field("clazz", ""+clazzList.toString().replaceAll("\\[|\\]", ""), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		//--------------------------------------------------------------//
		
		//---------------------------设置关键字---------------------------------------//
		List wordList = feedInfo.getFeedKeyWords();
		//是否保存做则
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			doc.add(new Field("keyword", ""+word.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		}
		//------------------------------------------------------------------//

		doc.add(new Field("version", ""+1.0, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		//需要设置一个 field 里面保存有对应的版本号码。在制定的时候可以删除 对应的版本。
		feedInfo = null;
		return doc;
	}
	
	private Document getFeedDocument(FeedInfo feedInfo,IndexFeed feed) {
		Document doc = new Document();
		doc.add(new Field("alias", "feed", Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedId", ""+feed.feedId, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedTitle", ""+feedInfo.getFeedTitle(), Field.Store.YES, Field.Index.TOKENIZED) );
		doc.add(new Field("description", ""+feedInfo.getDescription(), Field.Store.YES, Field.Index.TOKENIZED) );
		
		doc.add(new Field("feed", ""+feed.feedLink, Field.Store.YES, Field.Index.NO) );
		doc.add(new Field("feedMd5", ""+EncryptUtil.getLinkMd5(feed.feedLink,"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("site", ""+feedInfo.getSiteLink(), Field.Store.YES, Field.Index.NO) );
		doc.add(new Field("siteMd5", ""+EncryptUtil.getLinkMd5(feedInfo.getSiteLink(),"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		doc.add(new Field("feedContentMd5", ""+feed.feedMd5, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedUpdated", ""+feed.feedUpdated, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		String burnerUrl = feedInfo.getBurnerUrl();
		if(burnerUrl!=null&&!"null".equals(burnerUrl))doc.add(new Field("burnerUrl", ""+feedInfo.getBurnerUrl(), Field.Store.YES, Field.Index.NO) );
		
		doc.add(new Field("averageRank", ""+feedInfo.getAverageRank(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedRank", ""+feedInfo.getFeedRank(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemNum", ""+feedInfo.getItemNum(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		//--------------------------------保存作者--------------------------------------//
		HashSet authors = feedInfo.getAuthors();
		Iterator it = authors.iterator();
		while (it.hasNext()) {
			String author = (String) it.next();
			if(author!=null&&!"null".equals(author))doc.add(new Field("author", ""+author, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} 
		//--------------------------------------------------------------//
		
		//--------------------------------保存分类 以及分值--------------------------------------//
		List clazzList = feedInfo.getFeedClazz();
		ClazzResult clazz1 = (ClazzResult) clazzList.get(0);
		ClazzResult clazz2 = (ClazzResult) clazzList.get(1);
		ClazzResult clazz3 = (ClazzResult) clazzList.get(2);
		
		doc.add(new Field("clazz1", ""+clazz1.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("clazz2", ""+clazz2.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("clazz3", ""+clazz3.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		if(clazzList!=null) doc.add(new Field("clazz", ""+clazzList.toString().replaceAll("\\[|\\]", ""), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		//--------------------------------------------------------------//
		
		//---------------------------设置关键字---------------------------------------//
		List wordList = feedInfo.getFeedKeyWords();
		//是否保存做则
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			Field field = new Field("keyword", ""+word.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED);
			field.setBoost(word.freq);
			if(word!=null&&!"null".equals(word))doc.add(field);
			
		}
		//------------------------------------------------------------------//
		doc.add(new Field("version", ""+feed.version, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		//需要设置一个 field 里面保存有对应的版本号码。在制定的时候可以删除 对应的版本。
		feedInfo = null;
		return doc;
	}

	/**
	 * 生成单个Item索引
	 */
	public synchronized boolean generatorItemIndex(IndexItem item) {
		boolean isSuccess = true;//是否索引成功
		optimizeValue ++;
		try{
			Document doc = getItemDocument(item);
			indexWriter.addDocument(doc);
			
			//========================= 索引优化 ==================================//
/*			if( (( optimizeValue%maxOptimizeValue ) == 0) ){//|| (( optimizeValue%maxOptimizeValue ) == 1)){
				logger.info("optimize is running.... ,please wait..");
				indexWriter.optimize();
				if( ( optimizeValue%maxOptimizeValue ) == 0){
					optimizeValue = 0;
				}
			}*/
			
			indexWriter.close();
			doc = null;
			Thread.sleep(10);
			logger.info("optimizeValue:"+optimizeValue+",optimizeValue%maxOptimizeValue="+optimizeValue%maxOptimizeValue+" ,generator index item link:" + item.itemLink  +" success");
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
			//clearLockFiles();
			logger.info("generator index item link:" + item.itemLink  +" faiture");
			isSuccess = false;
		}finally{
			indexWriter = null;
			item = null;
		}
		
		return isSuccess;
	}
	
	
	public Document getFeedDocument(IndexFeed indexFeed){
		Document doc = new Document();
		doc.add(new Field("feedId", ""+indexFeed.feedId, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedTitle", ""+indexFeed.feedTitle, Field.Store.YES, Field.Index.TOKENIZED, Field.TermVector.YES) );
		doc.add(new Field("feedLink", ""+indexFeed.feedLink, Field.Store.YES, Field.Index.NO) );
		doc.add(new Field("alias", ""+indexFeed.alias, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("feedUpdated", ""+indexFeed.feedUpdated, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		indexFeed = null;
		return doc;
	}
	
	
	public Document getItemDocument(IndexItem indexItem){
		Document doc = new Document();
		String content = LuceneUtil.html2Text(indexItem.itemTitle + indexItem.itemContent);
		
		KeyWordMap keywordMap  = KeyWordMap.getKeyWordMap(content);
		ArrayList wordList = keywordMap.getWordList();
		
		if(content!=null&&!"".equals(content)){
		//---------------------------设置关键字---------------------------------------//
		StringBuffer fingerprint = new StringBuffer();
		//是否保存做则
		int count =0;
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			fingerprint.append(word);//+":"+word.getFreq());
			doc.add(new Field("keyword", ""+word.keyword, Field.Store.YES, Field.Index.UN_TOKENIZED) );
			count++;
			if(count>=10) break;
		}
		String fingerprintMd5 = EncryptUtil.getLinkMd5(fingerprint.toString(),"UTF-8");
		
		
		//-----------------------消除重复---------------------------//
			System.out.println(fingerprintMd5);
		//------------------------------------------------------------------//
		}
		
		//TODO 假如内容为空 将 indexItem 发送到抓取队列。
		//需要考虑 url 和 feedsrc 查询存储
		//根据 blog 地址查询 //做一个缓存去保存 srcId 和 blog 之间的对应关系。
		//根据 feed 地址查询 //查询的时候 根据 feed 地址找到 feedId 然后计算
		
		doc.add(new Field("feedId", ""+indexItem.feedId, Field.Store.YES, Field.Index.UN_TOKENIZED));
		doc.add(new Field("itemId", ""+indexItem.itemId, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemUuid", ""+indexItem.itemUuid, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemTitle", ""+indexItem.itemTitle, Field.Store.YES, Field.Index.TOKENIZED, Field.TermVector.YES) );
		doc.add(new Field("alias", ""+indexItem.alias, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemLink", ""+indexItem.itemLink, Field.Store.YES, Field.Index.NO));
		doc.add(new Field("linkMd5", ""+EncryptUtil.getLinkMd5(indexItem.itemLink,"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED));
		
		if(indexItem.getBlogLink()!=null)doc.add(new Field("feedLink", ""+indexItem.getBlogLink(), Field.Store.YES, Field.Index.NO));
		if(indexItem.getBlogLink()!=null)doc.add(new Field("feedMd5", ""+EncryptUtil.getLinkMd5(indexItem.getBlogLink(),"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED));
		
		
		
		doc.add(new Field("itemContent", ""+ content, Field.Store.YES, Field.Index.TOKENIZED, Field.TermVector.YES));
		doc.add(new Field("itemTag", ""+indexItem.itemTag, Field.Store.YES, Field.Index.TOKENIZED, Field.TermVector.YES) );
		if(indexItem.itemCategories != null){
			for(int i=0;i<indexItem.itemCategories.length;i++){
				doc.add(new Field("itemCategorie", ""+indexItem.itemCategories[i], Field.Store.YES, Field.Index.UN_TOKENIZED, Field.TermVector.YES) );
				content +=indexItem.itemCategories[i]+" ";
			}
		}
		doc.add(new Field("itemAuthor", ""+indexItem.itemAuthor, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		
		//-------------------------设置时间----------------------------------//
		Date date = null;
		String itemPubdate = "";
		String itemDay = "";
		String itemHour = "";
		try {
			date = DateUtil.parseHour(indexItem.itemPubdate);
			itemPubdate = DateUtil.formatHourString(date);
			itemDay = DateUtil.formatForDay(date);
			itemHour = DateUtil.formatForHour(date);
			//System.out.println(itemPubdate+" "+itemDay+" "+itemHour);
		} catch (ParseException e) {
			logger.info("Parse time error:"+e);
		}
		doc.add(new Field("itemPubdate", ""+itemPubdate, Field.Store.YES, Field.Index.UN_TOKENIZED) ); //修改成 yyyymmdd格式
		doc.add(new Field("itemDay", ""+itemDay, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		doc.add(new Field("itemHour", ""+itemHour, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		//添加上 day(yyyymmdd) time(yyyymmdd hhmm) 
		//-----------------------------------------------------------//
		
		//--------------------------------保存 Rank ----------------------------------//
		float itemRank = ItemInfoCreator.getItemRank(wordList); 
		String rank = MathUtils.round(itemRank);
		doc.add(new Field("itemRank", ""+rank, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		//System.out.println("itemRank:"+rank);
		//------------------------------------------------------------------//
		
		//--------------------------------保存分类 以及分值--------------------------------------//
		try {
			ArrayList<ClazzResult> clazzList = classifyer.getClazzValueList(wordList);
			ClazzResult clazz1 = clazzList.get(0);
			ClazzResult clazz2 = clazzList.get(1);
			ClazzResult clazz3 = clazzList.get(2);
			
			doc.add(new Field("clazz1", ""+clazz1.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
			doc.add(new Field("clazz2", ""+clazz2.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
			doc.add(new Field("clazz3", ""+clazz3.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
			if(clazzList!=null) doc.add(new Field("clazz", ""+clazzList.toString().replaceAll("\\[|\\]", ""), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (Exception e1) {
			logger.info("Error! Get clazz ! " +e1);
		}
		
		
		//------------------------------------------------------------------//
		if(indexItem.itemContent==null){
			return doc;
		}
		
		String htmlContent = com.feedsky.search.util.LuceneUtil.toHtml(indexItem.itemContent);
		InfoExtra infoExtra = new InfoExtra();
		//----------------------------------视频识别---------------------------------------//
		try {
			
			List mediaList = infoExtra.getMediaList(htmlContent);
			//System.out.println(indexItem.getItemContent());
			for (int i = 0; i < mediaList.size(); i++) {
				doc.add(new Field("media", ""+mediaList.get(i), Field.Store.YES, Field.Index.UN_TOKENIZED) );
			}
			doc.add(new Field("mediaSize", ""+mediaList.size(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (Exception e) {logger.info("Get Media erroe! "+e);}
		//-----------------------------------------------------------------//
		
		
		//----------------------------------链接提取和识别---------------------------------------//
		try {
			 NodeList nlist = infoExtra.getLinkList(htmlContent); //获得的时候应该识别是否为本站地址
			 for(int i=0;i<nlist.size();i++){
					CompositeTag node = (CompositeTag)nlist.elementAt(i);
					if(node instanceof LinkTag){
						LinkTag link = (LinkTag)node;
						Link toLink = new Link();
						toLink.setTitle(link.getLinkText());
						toLink.setPageToLink(link.getLink());
						toLink.setBlogSite(indexItem.getBlogLink());
						//
						toLink.setBlogSite(indexItem.feedRawUrl);
						toLink.setPageLink(indexItem.itemLink);
						toLink.setLinkType(linkType.pageLink);
						
						sender.send(toLink);
						//System.out.println("send link:"+toLink.getPageToLink()+" success!");
						logger.info("send link:"+toLink.getPageToLink()+" success!");
					}
				}
			 
		} catch (Exception e) {
			logger.info("Get link error! "+e);
		}
		//-----------------------------------------------------------------//
		
		//-----------------------------提取Img------------------------------------//
		try {
			List<ImageTag> imgList = infoExtra.getImgList(htmlContent);
			for (int i = 0; i < imgList.size(); i++) {
				doc.add(new Field("image", ""+imgList.get(i).toTagHtml(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
			}
			doc.add(new Field("imageSize", ""+imgList.size(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (Exception e) {logger.info("Get Media erroe! "+e);}
		
		//---------------------判断是否需要重新抓取页面------------------------//
		
		//-----------------------------------------------------------------//
		indexItem = null;
		return doc;
	}
	

	public void setSender(Sender sender) {
		this.sender = sender;
	}

	public void setMaxBufferedDocs(int maxBufferedDocs) {
		this.maxBufferedDocs = maxBufferedDocs;
	}

	public void setMaxFieldLength(int maxFieldLength) {
		this.maxFieldLength = maxFieldLength;
	}

	public void setMaxMergeDocs(int maxMergeDocs) {
		this.maxMergeDocs = maxMergeDocs;
	}

	public void setMergeFactor(int mergeFactor) {
		this.mergeFactor = mergeFactor;
	}

	public void setMinMergeDocs(int minMergeDocs) {
		this.minMergeDocs = minMergeDocs;
	}
	
	
 
	public static void main(String[] args){
		String str = "" +
				"<td id=tablePropsWidth width=400 colspan=2><font id=LID1 style=COLOR: black; FONT: 9pt/12pt 宋体><hr color=#C0C0C0 noshade>"+
    "<p id=LID2>请尝试以下操作&lt;测试&gt;:</p><ul>"+
     " <li id=instructionsText1>单击"+
      "<a xhref=javascript:location.reload() target=_self>"+
     " <img border=0 src=res://shdoclc.dll/refresh.gif width=13 height=16"+
     "   alt=refresh.gif (82 字节) align=middle></a> <a xhref=javascript:location.reload() target=_self>刷新</a>按钮，或稍后重试。<br>"+
    "  </li>";
		String strResult = LuceneUtil.html2Text(str+"<a>我们&nbsp;&lt;哈哈&gt;</a>");
		System.out.println(strResult);
	}	
}
class TermComparator implements Comparator {

	public int compare(Object o1, Object o2) {
		KeywordFrequency t1 = (KeywordFrequency) o1;
		KeywordFrequency t2 = (KeywordFrequency) o2;
		if (t1.getFrequency() < t2.getFrequency())
			return 1;
		else
			return 0;
	}
}
