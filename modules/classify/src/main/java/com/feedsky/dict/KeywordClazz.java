package com.feedsky.dict;

import java.util.HashMap;
import java.util.Iterator;

import com.feedsky.classify.train.naivebayes.ClazzResult;
/**
 * 关键词是各个分类里的分值
 *
 * @author tongxiaojun
 */
public class KeywordClazz{
	public HashMap resultMap = new HashMap();
	public String keyword ;
	
	public KeywordClazz(String keyword) {
		super();
		this.keyword = keyword;
	}

	public void addResult(ClazzResult result){
		Object score = resultMap.get(result.clazz);
		if(score !=null ){
			float scorez =(Float)score;
			score = scorez + result.score;
			resultMap.put(result.clazz, score);
		}else{
			resultMap.put(result.clazz, result.score);
		}
	}
	
	public Float getValue(String clazz){
		
		Object score = resultMap.get(clazz);
		if(score!=null){
			float countScore = (float)0.000000001;
		    Iterator it = resultMap.keySet().iterator();
		    while (it.hasNext()) {
		        // Get key
		        Object key = it.next();
		        Float sc = (Float)resultMap.get(key);
		        countScore += sc;
		    }
		    
			float scoreAve=(Float)score/countScore;
			return scoreAve;
		}
		
		return (float)0;
	}
	
	public Float getHot(String clazz){
		
		Object score = resultMap.get(clazz);
		if(score!=null){
			return (Float)score;
		}
		
		return (float)0;
	}
	
}