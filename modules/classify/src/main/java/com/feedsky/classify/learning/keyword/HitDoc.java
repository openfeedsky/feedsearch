package com.feedsky.classify.learning.keyword;

import com.feedsky.classify.train.naivebayes.ClazzResult;

/**
 * 保存DocID 和 积分等
 * @author tongxiaojun
 *
 */
public class HitDoc {
	int docId;
	String itemId;
	ClazzResult result;
	float mingque;
	
	public HitDoc(int docId, String itemId, ClazzResult result, float mingque) {
		super();
		this.docId=docId;
		this.itemId = itemId;
		this.result = result;
		this.mingque = mingque;
	}
}