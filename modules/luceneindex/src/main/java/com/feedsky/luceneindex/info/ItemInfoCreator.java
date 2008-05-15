package com.feedsky.luceneindex.info;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.feedsky.appice.SrcItem;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.classify.work.naivebayes.KeyWordMap;
import com.feedsky.dict.DictException;
import com.feedsky.dict.Word;
import com.feedsky.dict.WordDict;
import com.feedsky.search.bean.ItemInfo;
import com.feedsky.search.util.SrcItemUtils;

public class ItemInfoCreator {
	private Classifyer classifyer; //分类器
	
	public ItemInfoCreator() {
		super();
	}
	
	public ItemInfoCreator(Classifyer classifyer) {
		super();
		this.classifyer = classifyer;
	}

	public void setClassifyer(Classifyer classifyer) {
		this.classifyer = classifyer;
	}
	
	

	public Classifyer getClassifyer() {
		return classifyer;
	}

	/**
	 * 获得 Item 的描述
	 * @param item
	 * @return
	 */
	public static String getDescription(SrcItem item){
		String description = SrcItemUtils.getDescriptionTxt(item);
		if(description!=null)description = description.replaceAll(" *", "");
		return description;
	}
	
	/**
	 * 获得 Item 的内容
	 * @param item
	 * @return
	 */
	public static String getContent(SrcItem item){
		String content = SrcItemUtils.getContentTxt(item);
		return content;
	}
	
	/**
	 * 得到做则
	 * @param  SrcItem item
	 * @return
	 */
	public static String getAuthor(SrcItem item){
		String author = SrcItemUtils.getAuthor(item);
		return author;
	}
	
	//---------------------------------------------------------------//
	//下面是加工处理过的内容                                                    //
	//---------------------------------------------------------------//
	/**
	 * 获得 ItemInfo 类 里面包含 分类 关键字 和 Rank 
	 * @param item
	 * @return
	 */
	public ItemInfo getItemInfo(SrcItem item) throws DictException{
		ItemInfo itemInfo =  new ItemInfo();
		
		String author = SrcItemUtils.getAuthor(item);
		itemInfo.setAuthor(author);
		//提取关键字列表
		List wordList = getItemKeywords(item);
		itemInfo.setKeywords(wordList);
		
		//获得分类信息
		ArrayList<ClazzResult> clazzList = classifyer.getClazzValueList(wordList);
		itemInfo.setClazz(clazzList);
		
		//求 Rank 信息；
		itemInfo.setItemRank(getItemRank(item));
		
		//求 PageRank 信息
		itemInfo.setPageRank(getPageRank(item.link));
		
		return itemInfo;
	}
	
	/**
	 * 根据 SrcItem  获得分类列表
	 * @param item
	 * @return
	 */
	public  ArrayList<ClazzResult> getClazzList(SrcItem item)throws DictException{
		List wordList = getItemKeywords(item);
		if(wordList==null) return null;
		ArrayList<ClazzResult> clazzList = classifyer.getClazzValueList(wordList);
		return clazzList;
	}
		
	
	/**
	 * 根据 SrcItem  获得关键字列表
	 * @param item
	 * @return
	 */
	public static ArrayList<Word> getItemKeywords(SrcItem item){
		String title = item.title;
		String description = SrcItemUtils.getDescriptionTxt(item);
		String content = SrcItemUtils.getContentTxt(item);
		if(content == null) content = "";
		KeyWordMap keywordMap  = KeyWordMap.getKeyWordMap(title + description + content);
		ArrayList wordList = keywordMap.getWordList();
		return wordList;
	}
	
	/**
	 * 根据 SrcItem 求 ItemRank 的数值
	 * @param item
	 * @return
	 */
	public static float getItemRank(SrcItem item){
		float itemRank = 0;
		List wordList = getItemKeywords(item);
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			float IDF = WordDict.getInstance().getWordIDF(word.getKeyword());
			itemRank +=IDF;
		}
		return itemRank;
	}
	
	/**
	 * 根据 SrcItem 求 ItemRank 的数值
	 * @param item
	 * @return
	 */
	public static float getItemRank(List wordList){
		float itemRank = 0;
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			float IDF = WordDict.getInstance().getWordIDF(word.getKeyword());
			itemRank +=IDF;
		}
		return itemRank;
	}
	
	public static int getPageRank(String link){
		String[] urls = link.split("\\/");
		int rank = 0;
		if(urls.length==3) rank = calculatePageRank(urls[2]);
		return rank;
	}
	

	
	/**
	 * 根据URl 得到PageRank
	 * @param url
	 * @return
	 */
	public  static int calculatePageRank(String url) {
        int rank = 0;
        BufferedReader in = null;
        try {
            in = new BufferedReader(new InputStreamReader(new URL("http://localhost/pr/index.php?url="+url).openConnection().getInputStream()));
            in.readLine();
            String rankline = in.readLine();
            if(rankline!=null &&!"".equals(rankline))rank = Integer.parseInt(rankline);
        } catch(Exception e) {
            return rank;
        }finally{
        	try {
				if(in!=null){
					in.close();
				}
			} catch (IOException e) {
			}
        }
        return rank;
    }
	
	//分类
	//关键字
	//文章专业程度
	//other
	//pagerank
	
	//年龄 取向 ？
	//性别 取向 ?
	//地域 取向 ？
}
