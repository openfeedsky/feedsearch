package com.feedsky.classify.learning.clazz;

import java.util.ArrayList;

import com.feedsky.classify.train.naivebayes.ClazzResult;

/**
 * @author tongxiaojun
 */
public class ClazzResults {
	public String content;
	public ArrayList<ClazzResult> clazzList;
	public ArrayList keywordLit;
	
	public ClazzResults(String content, ArrayList<ClazzResult> clazzList) {
		super();
		this.content = content;
		this.clazzList = clazzList;
	}
	
	public ClazzResults(ArrayList keywordList, ArrayList<ClazzResult> clazzList) {
		super();
		this.keywordLit=keywordList;
		this.clazzList = clazzList;
	}
	
}
