package com.feedsky.classify.util;

import org.apache.lucene.search.Similarity;
/**
 * 计算分值
 * @author tongxiaojun
 */
public class MathUtil {

	/**
	 * 
	 * @param freq 该词的频率
	 * @param clazzValue  某个词在二维表里的值
	 * @return
	 */
	public static float getResultClazzValue(int freq,float clazzValue,float IDF){
		float tf = (float)Similarity.getDefault().tf(freq);
		return clazzValue*tf*IDF;
	}
}
