package com.feedsky.classify.train.naivebayes;

/**
 * @author tongxiaojun
 */
public class Result {
	public Float score;
	public String clazz;
	
	public Result(float score,String clazz) {
		super();
		this.score = score;
		this.clazz = clazz;
	}
}
