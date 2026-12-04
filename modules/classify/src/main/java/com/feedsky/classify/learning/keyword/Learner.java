package com.feedsky.classify.learning.keyword;

import java.io.File;
import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.TermFreqVector;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.classify.learning.clazz.ClazzResults;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.work.naivebayes.Classifyer1;

/**
 * @author tongxiaojun
 */
public class Learner {
	private static Logger logger = Logger.getLogger(Learner.class);
	private static String contentField="itemContent";
	private static Classifyer1 c;
	private String sogouIndexDir;
	private String resultIndexDir;
	private String newClazzFile;
	private String codeFile;
	private String dictDir;
	
	public void init(String sogouIndexDir,String resultIndexDir,String newClazzFile,String codeFile,String dictDir){
		this.sogouIndexDir = sogouIndexDir;
		this.resultIndexDir = resultIndexDir;
		this.newClazzFile = newClazzFile;
		this.codeFile = codeFile;
		this.dictDir = dictDir;
	}
	
	public  void learning() {
	/*	1.使用分类系统分类语料库
		2.得到高分值数据
		3.将数据保存并索引
		4.使用训练功能得到新的 分类字典*/
		c = new Classifyer1(newClazzFile,codeFile,dictDir);
		File sourceDir = new File(sogouIndexDir); //sogou 语料数据
		File resultDir = new File(resultIndexDir); //结果保存数据 
		
		try {
			//------------------初始化结果保存索引--------------------//
			ArrayList<HitDoc> docList=new ArrayList<HitDoc>(); //结果列表
			Directory resultIndexDir = FSDirectory.getDirectory(resultDir);
			IndexReader.unlock(resultIndexDir); //解锁
			IndexWriter resultWriter =new IndexWriter(resultDir, new WhitespaceAnalyzer()); //将结果写到一个索引中
			
			//--------------------初始化资源索引-------------------------//
			Directory indexDir = FSDirectory.getDirectory(sourceDir);
			IndexReader reader = IndexReader.open(indexDir);
			int maxDoc = reader.maxDoc();
			
			//-------------------遍历索引文件并提出高分文档-----------------//
			for (int i = 0; i < maxDoc; i++) {
				TermFreqVector termFreqVector = reader.getTermFreqVector(i, contentField);
				ClazzResults clazzResults = c.clazzLearningVector(termFreqVector);
				ArrayList<ClazzResult> clazzList = clazzResults.clazzList;
				
				Document doc = reader.document(i);
				String itemId = doc.get("itemId");
				//提取明确度List
				for (int j = 0; j <clazzList.size() ; j++) {
					ClazzResult result = clazzList.get(j);
					String classzz = result.clazz;
					Float score = result.score;
					
					System.out.println("class:"+result.clazz+" score:"+result.score);
					if(j == 0){
						ClazzResult result1 = (ClazzResult)clazzList.get(j+1);
						float score1 =result1.score;
						float mingque = (score-score1)/score;
						System.out.println("明确度："+mingque);
						//只有明确度大于0.5的才能非常确定分类明确
						if(mingque>0.5){
							HitDoc hitdoc = new HitDoc(i, itemId, result,mingque);
							docList.add(hitdoc);
						}
					}
				}
				
				System.out.println("=================="+i+"======================");
			}
			System.out.println(maxDoc);
			//只有明确度的List才索引到新的目录下
			//-------------------便利结果列表 并保存到结果索引中-----------------//
			for (int i = 0; i < docList.size(); i++) {
				HitDoc hitDoc =docList.get(i);
				int docId = hitDoc.docId;
				Document doc = reader.document(docId);
				String itemId = doc.get("itemId");
				TermFreqVector termVector = reader.getTermFreqVector(docId, "itemContent");
				StringBuffer content = new StringBuffer();
				
				for (int j = 0; j < termVector.size(); j++) {
					String text = termVector.getTerms()[j];
					int freq = termVector.getTermFrequencies()[j];
					
					String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
					boolean is = text.matches(regex);
					
					if(is==true){
						for (int k = 0; k < freq; k++) {
							content.append(text+" ");
						}
					}
				}
				
				Document itemDoc = getDocument(itemId, content.toString(), hitDoc.result.clazz,hitDoc.result.score,hitDoc.mingque);
				System.out.println(content.toString());
				resultWriter.addDocument(itemDoc);
				
			}
			
			resultWriter.close();
			
//			//-------------------打印出结果-----------------//
//			IndexReader resultIndexReader = IndexReader.open(resultIndexDir);
//			int max = resultIndexReader.maxDoc();
//			for (int i = 0; i < max; i++) {
//				TermFreqVector vector = resultIndexReader.getTermFreqVector(i, "itemContent");
//				System.out.println("============================");
//				for (int j = 0; j < vector.size(); j++) {
//					int freq = vector.getTermFrequencies()[j];
//					String text = vector.getTerms()[j];
//					System.out.println("text:"+text+" "+"freq:"+freq);
//				}
//				System.out.println("============================");
//				Thread.sleep(100);
//				
//			}
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}
	
	public static Document getDocument (String itemId,String content,String clazzName,Float score,Float mingque){
		Document doc = new Document();
		doc.add(new Field("fileName",itemId, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("clazzName",clazzName, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("score",""+score, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("mingque",""+mingque, Field.Store.YES,Field.Index.UN_TOKENIZED));
		doc.add(new Field("itemContent", content,Field.Store.NO, Field.Index.TOKENIZED, Field.TermVector.YES));
		
		return doc;
	}
	
	public static void main(String[] args){
		Learner learner = new Learner();
		learner.init("", "", "D:\\projectsvn\\trunk\\classify\\doc\\clazz.txt", "D:\\projectsvn\\trunk\\classify\\sogou\\code.txt", "D:\\projectsvn\\trunk\\classify\\dict");
		learner.learning();
	}

}
