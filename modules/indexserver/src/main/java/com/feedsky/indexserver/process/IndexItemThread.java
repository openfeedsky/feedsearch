package com.feedsky.indexserver.process;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.htmlparser.tags.CompositeTag;
import org.htmlparser.tags.ImageTag;
import org.htmlparser.tags.LinkTag;

import com.feedsky.check.appice.CheckException;
import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.classify.work.naivebayes.KeyWordMap;
import com.feedsky.dict.DictException;
import com.feedsky.dict.Word;
import com.feedsky.indexserver.html.InfoExtra;
import com.feedsky.indexserver.index.IndexManager;
import com.feedsky.indexserver.pool.IndexManagerPool;
import com.feedsky.indexserver.utils.DateUtil;
import com.feedsky.indexserver.utils.EncryptUtil;
import com.feedsky.indexserver.utils.LuceneUtil;
import com.feedsky.indexserver.utils.MathUtils;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.domain.IndexItem;
import com.feedsky.luceneindex.domain.Link;
import com.feedsky.luceneindex.domain.linkType;
import com.feedsky.rssinfo.appice.RssInfoManagerException;
import com.feedsky.rssinfo.appice.RssInfoManagerPrx;
import com.feedsky.rssinfo.appice.RuntimeError;


public class IndexItemThread implements Runnable {
	private static Logger logger = Logger.getLogger(IndexItemThread.class);
	private IndexManagerPool indexManagerPool;
	private Object object;
	private Sender linkSender;
	private Sender documentSender;
	private CheckManagerPrx iceClient;
	private Classifyer classifyer;
	private Classifyer gbclazz;
	private RssInfoManagerPrx rssInfoManager;

	public IndexItemThread(Object object,ToolBox toolBox) {
		super();
		this.object = object;
		this.indexManagerPool =toolBox.getIndexManagerPool() ;
		this.linkSender = toolBox.getLinkSender();
		this.documentSender = toolBox.getDocumentSender();
		this.iceClient = toolBox.getCheckClient();
		this.classifyer = toolBox.getClassifyer();
		this.gbclazz = toolBox.getBgclazz();
		this.rssInfoManager = toolBox.getRssInfoManager();
	}

	public void run() {
		
			try {
				if (object instanceof IndexItem) {
					IndexItem indexItem = (IndexItem) object;				
					itemIndex(indexItem);
				}
			} catch (Exception e) {
				logger.info("cant index object"+object +" "+e);
				e.printStackTrace(System.out);
			}finally{
				try {
					this.indexManagerPool = null;;
					this.object = null;
					this.linkSender = null;;
					this.documentSender = null;;
					this.iceClient = null;;
					this.classifyer = null;;
					this.gbclazz = null;;
					Thread.sleep(30);
				} catch (Exception e) {}
			}
		
	}

	/**
	 * 生成单个Item索引
	 * @throws Exception 
	 * @throws Exception 
	 */
	public synchronized boolean itemIndex(IndexItem item) throws Exception {
		boolean isSuccess = true;
		IndexManager indexManager = null ;

			try {
				long start = System.currentTimeMillis();
				//item.setAlias("item");
				Document doc = getItemDoc(item);
				long end = System.currentTimeMillis();
				logger.info("getDoc:"+(end-start)+"ms");
				if(doc==null) return false;
				while((indexManager = (IndexManager)indexManagerPool.checkOut())!=null){
					indexManager.addDocument(doc);
					isSuccess = true;
					break;
				}
				
				long end2 = System.currentTimeMillis();
				if(isSuccess==false)logger.info(isSuccess);
				if(item.getItemContent()!=null)logger.info("length: "+item.getItemContent().length());
				logger.info("all:"+(end2-start)+"ms");
				if(isSuccess==true){
					logger.info("pubdate:"+item.getItemPubdate());
					logger.info("link:"+item.itemLink);
				}
				logger.info("-------------------------------------------");
			} catch (Exception e) {
				throw e;
			}finally{
			if(indexManager!= null && indexManagerPool != null)indexManagerPool.checkIn(indexManager);
		}
		
		return isSuccess;
	}

	private Document getItemDoc(IndexItem indexItem) {
		Document doc = new Document();
		
		//---------------------------去除Html 提取原文内容---------------------------------------//
		String content = null;
		ArrayList wordList = null;
		try {
			content = LuceneUtil.html2Text(indexItem.itemTitle + indexItem.itemContent); //去除html内容
			KeyWordMap keywordMap  = KeyWordMap.getKeyWordMap(content);  //关键字提取
			wordList = keywordMap.getWordList();
		} catch (Exception e) {
			logger.info("Error! can't get wordlist:"+content+" "+e);
			return null;
		}
		
		if(content!=null&&!"".equals(content.trim())){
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
			String fingerprintMd5 = EncryptUtil.getLinkMd5(indexItem.itemLink,"UTF-8");//EncryptUtil.getLinkMd5(fingerprint.toString(),"UTF-8");
			//提供信息指纹
			//---------------------------消除重复-------------------------------------//
			if(fingerprintMd5!=null){
				try {
					boolean is = iceClient.checker(fingerprintMd5); //验证服务
					if(is==true) {
						logger.info("reinsert item:"+indexItem.getItemLink());
						return null;
					}
				} catch (CheckException e) {
					logger.info("Error! can't check " +e);
				} catch (Exception e){
					logger.info("Error! can't check " +e);
					System.exit(0);
				}
				}
			}else{
				logger.info("this item enpty!");
				return null;
			}
		//------------------------------------------------------------------//
		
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
		if(indexItem.getItemLink()!=null)doc.add(new Field("linkMd5", ""+EncryptUtil.getLinkMd5(indexItem.itemLink,"UTF-8"), Field.Store.YES, Field.Index.UN_TOKENIZED));
		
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
		try {
			Date date = DateUtil.parseHour(indexItem.itemPubdate);
			Date dateStart = DateUtil.parseHour("1999-12-24 12:59:00");
			Date today = new Date();
			if(date.before(dateStart)) date = new Date();
			if(date.after(today)) date = new Date();
			
			if(date != null){
				String itemPubdate = DateUtil.formatHourString(date);
				String itemDay = DateUtil.formatForDay(date);
				String itemHour = DateUtil.formatForHour(date);
				
				doc.add(new Field("itemPubdate", ""+itemPubdate, Field.Store.YES, Field.Index.UN_TOKENIZED) ); //修改成 yyyymmdd格式
				doc.add(new Field("itemDay", ""+itemDay, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc.add(new Field("itemHour", ""+itemHour, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				logger.info("itemDay:"+itemDay+" itemHour"+itemHour);
			}
		} catch (ParseException e) {
			logger.info("Error! Parse time error :"+e);
		}

		float itemRank = 0l;
		//--------------------------------保存 Rank ----------------------------------//
		try {
			itemRank = getItemRank(wordList); 
			String rank = MathUtils.round(itemRank); //计算 Rank
			doc.add(new Field("itemRank", ""+rank, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (Exception e2) {
			logger.info("Error! create itemRank :"+e2);
		}
		//System.out.println("itemRank:"+rank);
		//------------------------------------------------------------------//
		if(itemRank<20){ //TODO 这个数值需要计算
			//--------------------------------保存分类 以及分值--------------------------------------//
			try {
				long start = System.currentTimeMillis();
				ArrayList<ClazzResult> clazzList = classifyer.getClazzValueList(wordList); //自动分类
				long end = System.currentTimeMillis();
				//System.out.println("=========classifyer time "+(end-start) +"ms");
				ClazzResult clazz1 = clazzList.get(0);
				ClazzResult clazz2 = clazzList.get(1);
				ClazzResult clazz3 = clazzList.get(2);
				
				doc.add(new Field("clazz1", ""+clazz1.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc.add(new Field("clazz2", ""+clazz2.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc.add(new Field("clazz3", ""+clazz3.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				if(clazzList!=null) doc.add(new Field("clazz", ""+clazzList.toString().replaceAll("\\[|\\]", ""), Field.Store.YES, Field.Index.UN_TOKENIZED) );
				
				start = System.currentTimeMillis();
				ArrayList<ClazzResult> gbClazzList = gbclazz.getClazzValueList(wordList); //男女识别分类
				if(gbClazzList!=null){
					ClazzResult gbclazz = gbClazzList.get(0);
					if(gbclazz!=null && gbclazz.score!=0) doc.add(new Field("gender", ""+gbclazz.clazzChinese, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				}
				end = System.currentTimeMillis();
				//System.out.println("==================gbclass time "+(end-start) +"ms");
				
			} catch (Exception e1) {
				logger.info("Error! Get clazz ! :" +e1);
				e1.printStackTrace(System.out);
			}
			//-----------------------------------------------------------------------------------//
			
		}
		
		
		if(indexItem.itemContent==null){
			return doc;
		}
		String htmlContent = LuceneUtil.toHtml(indexItem.itemContent); //html 转码

		//----------------------------------视频识别---------------------------------------//
		try {
			
			List mediaList = InfoExtra.getMediaList(htmlContent); //提取视频
			//System.out.println(indexItem.getItemContent());
			for (int i = 0; i < mediaList.size(); i++) {
				doc.add(new Field("media", ""+mediaList.get(i), Field.Store.YES, Field.Index.UN_TOKENIZED) );
			}
			doc.add(new Field("mediaSize", ""+mediaList.size(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (Exception e) {logger.info("Get Media erroe! :"+e);}
		//-----------------------------------------------------------------//
		
		//----------------------------------链接提取和识别---------------------------------------//
		try {
			  org.htmlparser.util.NodeList nlist = InfoExtra.getLinkList(htmlContent); //获得的时候应该识别是否为本站地址
			 for(int i=0; nlist!= null && i<nlist.size();i++){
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
						linkSender.send(toLink);
						//System.out.println("send link:"+toLink.getPageToLink()+" success!");
						//logger.info("send link:"+toLink.getPageToLink()+" success!");
					}
				}
			 
		} catch (Exception e) {
			logger.info("Error! Get link error! :"+e);
		}
		//-----------------------------------------------------------------//
		
		//-----------------------------提取Img------------------------------------//
		try {
			List<ImageTag> imgList = InfoExtra.getImgList(htmlContent); //提取图片
			for (int i = 0; i < imgList.size(); i++) {
				doc.add(new Field("image", ""+imgList.get(i).toHtml(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
			}
			doc.add(new Field("imageSize", ""+imgList.size(), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (Exception e) {logger.info("Error! Get img error! :"+e);}
		
		//---------------------判断是否需要重新抓取页面------------------------//
		
		//-----------------------------------------------------------------//
		
		//---------------------添加RssInfo 信息 (bbs news 话题广告等)------------------------//
		try {
			rssInfoManager.updates(""+indexItem.feedId); //通知文章更新
			String rssType = rssInfoManager.getRssTypeByFeedId(""+indexItem.feedId);
			if(rssType!=null)doc.add(new Field("rssType", rssType, Field.Store.YES, Field.Index.UN_TOKENIZED) );
		} catch (RssInfoManagerException e) {
			logger.info("Error! Get rssInfo error! :"+e);
		} catch (RuntimeError e) {
			//e.printStackTrace();
		}
		
		//-----------------------------------------------------------------//
		doc.add(new Field("indexTime",DateUtil.formatYYYYMMDDHH(new Date()), Field.Store.YES, Field.Index.UN_TOKENIZED) );
		indexItem = null;
		return doc;
	}
	
	/**
	 * 根据 SrcItem 求 ItemRank 的数值
	 * @param item
	 * @return
	 * @throws DictException 
	 */
	public  float getItemRank(List wordList) throws DictException{
		float itemRank = 0;
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			float IDF =  classifyer.getWordDicts().getWordIDF(word.getKeyword());
			itemRank +=IDF;
		}
		return itemRank;
	}
	

	
}
