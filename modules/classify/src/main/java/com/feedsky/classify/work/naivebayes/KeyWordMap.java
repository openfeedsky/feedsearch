package com.feedsky.classify.work.naivebayes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import com.feedsky.dict.Clazz;
import com.feedsky.dict.Word;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;

/*
 * 分词后 保存为一个频率向量
 * 关键字集合，如果新添加的关键字原来集合有 那么数目+1。
 */
/**
 * @author tongxiaojun
 */
public class KeyWordMap{
	private HashMap<String, Word> wordMap = new HashMap<String, Word>(); //保存 Word 对象 key=text,value=Word
	public Clazz clazz; //保存有这个关键字列表分类信息
	
	/**
	 * 向容器里面添加上一个单词 Token
	 * @param token
	 */
	public  void addWord(CnToken token){
		Object object = wordMap.get(token.termText);
		if(object !=null ){
			Word aton = (Word)object;
			int freq = aton.freq;
			freq +=1;
			aton.freq = freq;
			wordMap.put(token.termText, aton);
		}else{
			Word aton = new Word(token.termText,1);
			wordMap.put(token.termText, aton);
		}
	}
	
	/**
	 * 向容器里面添加一个新的行
	 * @param token
	 */
	public  void addRow(Word word){
		wordMap.put(word.keyword, word);
	}
	
	
	/**
	 * 得到对象的 ArrayList 列表
	 * @return
	 */
	public ArrayList getWordList(){
		ArrayList<Word> wordList = new ArrayList<Word>(); 
		Iterator it = wordMap.keySet().iterator();
	    while (it.hasNext()) {
	        Object key = it.next();
	        Word word = (Word)wordMap.get(key);
	        wordList.add(word);
	    }
		return wordList;
	}
	
	/**
	 * 添加一个 String 返回一个 WordList 列表
	 * 分词并得到这段文字的 TermFreqVector 并计算出对应IDF*IF 的值
	 */
	public static KeyWordMap getKeyWordMap(String content){
		KeyWordMap wordMap = new KeyWordMap();
		ArrayList tokens = Tagger.getFormatSegResult(content);
		for (int i = 0; i < tokens.size(); i++) {
			CnToken token = (CnToken)tokens.get(i);
			String text = token.termText;
			String type = token.type;
			String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
			boolean is = text.matches(regex);
			//if(is==true && (type.matches("n.")||type.matches("a.")||type.matches("v."))){
			/**过滤词性
			方位词(f)
			名词(n*)
			简称略语(j)
			后接成分(k)
			数词(m)
			量词(q)
			代词(r)
			处所词(s)
			时间词(t)
			时语素(tg) 
			**/
			if(is==true && (
					!type.matches("n.")&&
					!type.matches("m")&&
					!type.matches("t.")&&
					!type.matches("f")&&
					!type.matches("j")&&
					!type.matches("k")&&
					!type.matches("q")&&
					!type.matches("r")&&
					!type.matches("s")
					)){
				wordMap.addWord(token);
			}
		}
		return wordMap;
	}
}