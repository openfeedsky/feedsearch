package com.feedsky.classify.learning;

import java.util.ArrayList;

import junit.framework.TestCase;

import org.apache.lucene.index.IndexReader;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;

import com.feedsky.classify.learning.clazz.FindSimilarity;
import com.feedsky.classify.learning.clazz.HitDoc;
import com.feedsky.classify.work.naivebayes.KeyWordMap;

/**
 * @author tongxiaojun
 */
public class FindSimilarityTest extends TestCase {
	private IndexSearcher searcher;
	private FindSimilarity findSimilarity;

	protected void setUp() throws Exception {
		IndexReader reader = IndexReader.open("F:\\dictindex\\DictIndex6");
		searcher = new IndexSearcher(reader);
		findSimilarity = new FindSimilarity(searcher);
		System.setProperty("dic.dir", "D:\\projectsvn\\trunk\\DictCreater\\index\\dict");
		
		//-Ddic.dir=D:\projectsvn\trunk\DictCreater\index\dict
	}

	protected void tearDown() throws Exception {
	}

	public void testFindSimilarity() {
		assertNotNull(findSimilarity);
	}

	public void testFindList() {
		String content="数据挖掘 系统效率优化和瓶颈测试方案";
		KeyWordMap keywordMap = KeyWordMap.getKeyWordMap(content);
		ArrayList list = findSimilarity.find(keywordMap,10);
		System.out.println("docs: "+list.size());
		Boolean b = false;
		if(list.size()<1) b=true;
		
		for (int i = 0; i < list.size(); i++) {
			HitDoc doc = (HitDoc)list.get(i);
			System.out.println(doc.itemId);
			System.out.println(doc.score);
		}
		
		assertTrue(b);
	}
	
	public void testFind() {
		String content="数据挖掘 系统效率优化和瓶颈测试方案";
		KeyWordMap keywordMap = KeyWordMap.getKeyWordMap(content);
		Hits hits = findSimilarity.find(keywordMap);
		System.out.println("hits: "+hits.length());
		Boolean b = false;
		if(hits.length()<1) b=true;
		assertTrue(b);
/*		try {
			for (int i = 0; i < hits.length(); i++) {
				Document doc = hits.doc(i);
				TermFreqVector keyfreq = searcher.getIndexReader().getTermFreqVector(hits.id(i),"itemContent");

					for (int k = 0; k < keyfreq.size(); k++) {
						System.out.println(keyfreq.getTerms()[k]);
					}

			
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}*/
	}
	


}
