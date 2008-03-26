package com.feedsky.classify.work.naivebayes;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import org.apache.lucene.index.TermFreqVector;

import com.feedsky.classify.learning.clazz.ClazzResults;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.util.FileUtil;
import com.feedsky.classify.util.MathUtil;
import com.feedsky.dict.DictException;
import com.feedsky.dict.Word;
import com.feedsky.dict.WordDicts;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 * <a href="mailto:tongxiaojun@gmail.com">xiaojun</a>
 */
public class Classifyer {
	//字典
	private WordDicts wordDicts;
	
	public static void main(String[] args) {
		try{
			System.setProperty("clazz.path","D:\\projectsvn\\trunk\\classify\\result\\clazzfile.txt");
			System.setProperty("code.path","D:\\projectsvn\\trunk\\classify\\result\\code.txt");
			System.setProperty("dic.dir","D:\\projectsvn\\trunk\\classify\\dict");
			System.setProperty("IDF.path","D:\\projectsvn\\trunk\\classify\\feedskyDict\\IDFDict.txt");
			
			Classifyer c = new Classifyer("clazz");
			String content = FileUtil.LoadContentByInputStream(new FileInputStream("F:\\sogou\\SogouC\\class\\C000007\\1.txt"), "GBK");
			ClazzResult result = c.consider(content);
			System.out.println(result.getClazzChinese());	
			ArrayList list = c.getClazzValueList(content);
			System.out.println(list.toString().replaceAll("\\[|\\]", ""));
		}catch(Exception e){
			e.printStackTrace();
		}
	}
		
	/**
	 * 读取System中的clazz.file和code.file IDF.file 信息 初始化 wordDict 
	 */
	public Classifyer(String dictName){
		//初始化分类字典
		wordDicts = WordDicts.getInstance(dictName);
	}
	
	public static Classifyer getClassifyerInstance(String clazz,String code,String dictName) throws DictException{
		Classifyer classifyer = null ;
		try {
			classifyer = new Classifyer(clazz,code,dictName);
		} catch (DictException e) {
			throw e;
		}
		return classifyer;
	}
	
	public Classifyer(String clazz,String code,String dictName) throws DictException{
		//初始化分类字典
		try {
			wordDicts = new WordDicts(clazz,code,dictName);
		} catch (DictException e) {
			throw e;
		}
	}
		
	/**
	 * 给定一个文本，判断这个文本属于那个分类。
	 * @param content
	 * @throws Exception 
	 */
	 public ClazzResult consider(String content) throws Exception{
		//分词并得到这段文字的 TermFreqVector 并计算出对应IDF*IF 的值
		KeyWordMap wordMap = KeyWordMap.getKeyWordMap(content);
		ArrayList keywordFrequenceList = wordMap.getWordList();
		
		//计算分类各个数值保存到一个ArrayList 里面；
		ArrayList<ClazzResult> clazzValueList = getClazzValueList(keywordFrequenceList);
		
		//返回最后结果
		ClazzResult clazzResult = getClazzResult(clazzValueList);
		return clazzResult;
	 }
	 
	 /**
	  * 返回最后一个分值最高的结果
	  * @param clazzValueList
	  * @return
	 * @throws Exception 
	  */
	 private ClazzResult getClazzResult(ArrayList<ClazzResult> clazzValueList) throws Exception {
		 ClazzResult result0 = null;
		try {
			result0 = clazzValueList.get(0);
			 ClazzResult result1 = clazzValueList.get(1);
			 Float score0 = result0.score;
			 Float score1 = result1.score;
			 float clearValue = (score0-score1)/score0;
			 result0.setClearValue(clearValue);
			 if(score0 == 0) return null;
		} catch (Exception e) {
			throw new Exception("Error! Get clazz error: " +e);
		}
		 
		return result0;
	}
	 
	/**
	 * 给定一个文本，判断这个文本的分类排序数值列表。
	 * @param content
	 * @throws DictException 
	 */
	 public ArrayList getClazzValueList(String content) throws DictException{
		//分词并得到这段文字的 TermFreqVector 并计算出对应IDF*IF 的值
		KeyWordMap wordMap = KeyWordMap.getKeyWordMap(content);
		ArrayList wordList = wordMap.getWordList();
		
		//计算分类各个数值保存到一个ArrayList 里面；
		ArrayList<ClazzResult> clazzValueList = getClazzValueList(wordList);

		return clazzValueList;
	 }
	 
	 //-------------------------------------供学习调用的接口程序------------------------------//
	 /**
	  *供学习调用的接口程序
	  * @param wordList
	  * @return
	 * @throws DictException 
	  */
	public ClazzResults clazzLearningFeed(String content) throws DictException {
		//分词并得到这段文字的 TermFreqVector 并计算出对应IDF*IF 的值
		KeyWordMap wordMap = KeyWordMap.getKeyWordMap(content);
		ArrayList wordList = wordMap.getWordList();
		
		//计算分类各个数值保存到一个ArrayList 里面；
		ArrayList<ClazzResult> clazzValueList = getClazzValueList(wordList);
		
		ClazzResults clazzResults = new ClazzResults(wordList,clazzValueList);
		return clazzResults;
	}
	
	/**
	 * 根据 TermFreqVector 提出 classResults 列表
	 * @param vector
	 * @return
	 * @throws DictException 
	 */
	public ClazzResults clazzLearningVector(TermFreqVector vector) throws DictException {
		//分词并得到这段文字的 TermFreqVector 并计算出对应IDF*IF 的值
		KeyWordMap wordMap = getWordMapByFreqVector(vector);
		ArrayList wordList = wordMap.getWordList();
		
		//计算分类各个数值保存到一个ArrayList 里面；
		ArrayList<ClazzResult> clazzValueList = getClazzValueList(wordList);
		ClazzResults clazzResults = new ClazzResults(wordList,clazzValueList);
		return clazzResults;
	}
	
	private KeyWordMap getWordMapByFreqVector(TermFreqVector vector){
		KeyWordMap wordMap = new KeyWordMap();
		
		for (int i = 0; i < vector.size(); i++) {
			String text = vector.getTerms()[i];
			int freq = vector.getTermFrequencies()[i];
			Word word = new Word(text,freq);
			wordMap.addRow(word);
		}
		
		return wordMap;
	}
	
	 //-------------------------------------------------------------------//

	/**
	  * 计算该篇文章在每个分类的数值
	  * @param wordList 可以通过 KeywordMap.getWordList 得到
	  * @return
	 * @throws DictException 
	  */
	public ArrayList<ClazzResult> getClazzValueList(List wordList) throws DictException {
		String clazzArray[] = wordDicts.getClazzArray();
		ArrayList<ClazzResult> resultList = new ArrayList<ClazzResult>();
		for (int i = 0; i < clazzArray.length; i++) {
			String clazz = clazzArray[i];
			if(clazz != null && !("".equals(clazz))){
				float countValue = 0; //分类分值
				for (Iterator iter = wordList.iterator(); iter.hasNext();) {
					Word keywordFrequence = (Word) iter.next();
					float clazzValue = wordDicts.getClazzValue(keywordFrequence.keyword, clazz ); //得到词在分类中的分值
					//float IDFValue = wordDicts.getWordIDF(keywordFrequence.keyword);
					//if(IDFValue==0) IDFValue = 1;
					countValue += MathUtil.getResultClazzValue(keywordFrequence.freq,clazzValue,1);
	
				}
				String clazzChinese = wordDicts.getCodeChinese(clazz);
				ClazzResult clazzResult = new ClazzResult(countValue,clazz,clazzChinese);
				resultList.add(clazzResult);
			}
		}
		
		//排序得到最高数值
		Comparator<ClazzResult> comp = new ResultComparator();
		Collections.sort(resultList,comp); 
		
		return resultList;
	}
	public WordDicts getWordDicts() {
		return wordDicts;
	}

	public void setWordDicts(WordDicts wordDicts) {
		this.wordDicts = wordDicts;
	}
	
 class ResultComparator implements Comparator {
			public int compare(Object o1, Object o2) {
				ClazzResult t1 = (ClazzResult) o1;
				ClazzResult t2 = (ClazzResult) o2;
				if (t1.score < t2.score)
					return 1;
				else
					return 0;
			}
		}


 
}