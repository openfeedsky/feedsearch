package com.feedsky.classify.learning.clazz;

import java.io.IOException;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Similarity;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;

import com.feedsky.classify.work.naivebayes.KeyWordMap;
import com.feedsky.dict.Word;

/**
 * @author tongxiaojun
 */
public class FindSimilarity {
	private static Logger logger = Logger.getLogger(FindSimilarity.class);
	private IndexSearcher searcher;
	
	public FindSimilarity(IndexSearcher searcher) {
		super();
		this.searcher = searcher;
	}

	/**
	 * 给一个 keywordMap 返回 num 长度的 ArrayList
	 */
	public ArrayList find(KeyWordMap keywordMap,int num){
		ArrayList resultList = new ArrayList();
		Hits hits = find(keywordMap);
		try {
			if(hits!=null && hits.length()<num){
				for (int i = 0; i < hits.length(); i++) {
					Document doc = (Document)hits.doc(i);
					String itemId = doc.get("itemId");
					float score = hits.score(i);
					HitDoc resultDoc = new HitDoc(itemId,score);
					resultList.add(resultDoc);
				}
			}else{
				for (int i = 0; i < num; i++) {
					Document doc = (Document)hits.doc(i);
					String itemId = doc.get("itemId");
					float score = hits.score(i);
					HitDoc resultDoc = new HitDoc(itemId,score);
					resultList.add(resultDoc);
				}
			}
			
		} catch (Exception e) {
			logger.info(e);
			e.printStackTrace();
		}
		return resultList;
		
	}
	
	/**
	 * 在指定的索引里面,寻找同类文章。现在是 sogou 语料库。 这个关键字列表是已经过滤好的。
	 */
	public Hits find(KeyWordMap keywordMap){
		BooleanQuery query = new BooleanQuery();
		//迭代关键字
		ArrayList keywordList = keywordMap.getWordList();
		for (int i = 0; i < keywordList.size(); i++) {
			Word word = (Word)keywordList.get(i);
			TermQuery termQuery = new TermQuery(new Term("itemContent",word.keyword));
			float boost = (float)Similarity.getDefault().tf(word.freq); //通过DF设置权重
			termQuery.setBoost(boost);
			query.add(termQuery,Occur.SHOULD);
		}
		
		//需要考虑排除掉已经搜索到的数据
		Hits hits=null;
		try {
			hits = searcher.search(query);
		} catch (IOException e) {
			e.printStackTrace();
			logger.info(e);
		}
		
		return hits;
	}
}


