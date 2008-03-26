package com.feedsky.classify.learning.clazz;

import com.feedsky.classify.train.naivebayes.ClazzResult;

/**
 * 保存DocID 和 积分等
 * @author tongxiaojun
 *
 */
public class HitDoc {
	public String itemId;
	public String content;
	public float score;
	
	public HitDoc(String itemId, float score) {
		super();
		this.itemId = itemId;
		this.score = score;
	}
	
}