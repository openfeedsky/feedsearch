package com.feedsky.classify.train.naivebayes;

import java.util.HashMap;
import java.util.Iterator;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.Term;
import org.apache.lucene.index.TermEnum;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.dict.KeywordClazz;

/**
 * @author tongxiaojun
 */
public class MMClassify {
	
	private static Logger logger = Logger.getLogger(MMClassify.class);
	private static String indexDir = "D:\\projectsvn\\trunk\\classify\\indexFile";//索引目录
	private  IndexSearcher searcher ;
	private  IndexReader reader;
	private HashMap clazzMap = new HashMap();
	public HashMap keyWorddict;

	
	public static void main(String[] args) {
//		Matrix matrix = new Matrix(10,2);
//		matrix.set(0, 1, 0.5);
//		matrix.set(1, 1, 0.5);
//	//	System.out.println(matrix);
		MMClassify mm = new MMClassify();
		mm.init();
		mm.process();
		// System.out.println(mm.matrix);
	}
	
	public static MMClassify initDict() {
		logger.info("init Dict start!");
		MMClassify mm = new MMClassify();
		mm.init();
		mm.process();
		logger.info("init Dict Success!");
		return mm;
	}
	
	public void init(){
		try{
			Directory directory = FSDirectory.getDirectory(indexDir);
			reader = IndexReader.open(directory);
		    searcher = new IndexSearcher(reader);
		 	   
		    clazzMap.put("C000007", "汽车");
		    clazzMap.put("C000008", "财经");
		    clazzMap.put("C000010", "IT");	
		    clazzMap.put("C000013", "健康");
		    clazzMap.put("C000014", "体育");
		    clazzMap.put("C000016", "旅游");
		    clazzMap.put("C000020", "教育");
		    clazzMap.put("C000022", "招聘");
		    clazzMap.put("C000023", "文化");
		    clazzMap.put("C000024", "军事");
   
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public void process(){
		try{
			//提取所有关键词的Term集合
		    TermEnum terms = reader.terms();
		    
		    keyWorddict = new HashMap();
		    while (terms.next()) {
		    	//提取其中一个Term
				Term term = terms.term();
				String keyWord = term.text();
				//判断该关键词的所属域
				if(term.field().equals("itemContent")){
				    BooleanQuery booleanQuery = new BooleanQuery();
				    Query keywordQuery = new TermQuery(new Term("itemContent",keyWord));
				    booleanQuery.add(keywordQuery,Occur.MUST);
				    //到索引文件里做全部搜索
				    Hits hits = searcher.search(keywordQuery);

				    KeywordClazz list = new KeywordClazz(keyWord);


				    for (int i = 0; i < hits.length(); i++) {
						Document doc = (Document)hits.doc(i);
						float score = hits.score(i);
						//doc.get("clazzName");获得分类编号
						ClazzResult result = new ClazzResult(score,doc.get("clazzName"));
						list.addResult(result);
					}
				    HashMap map = list.resultMap;
				    
				    Iterator it = map.keySet().iterator();
				    while (it.hasNext()) {
				        // Get key
				        String key = (String)it.next();
				        Float score = (Float)map.get(key);
				        
				        //该关键词所在的分类以及分值
				        String outline=keyWord+" clazz:"+(String)clazzMap.get(key)+"  score:"+list.getValue(key)+" --hot:"+list.getHot(key);
				        
				        System.out.println(outline);
				        logger.info(outline);
				    }
				    keyWorddict.put(keyWord, list);
				    
				    
				    //matrix = new Matrix(hits.length(),2);
				}
				
				
				
				 //FileUtil.writeFileByLine(out.toString(), "D:\\projectsvn\\trunk\\classify\\out.txt", "gbk", true);
				
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}

}

