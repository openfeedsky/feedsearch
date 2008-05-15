package com.feedsky.index;

import java.util.ArrayList;

import com.feedsky.classify.work.naivebayes.KeyWordMap;
import com.feedsky.dict.Word;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;

public class Keyword {
	public static void main(String[] args) {
		System.setProperty("dic.dir", "D:/projectsvn/trunk/luceneindex/dict");
		String line = "上个计划是一个方案大而全，但具体执行需要落实到具体需求情况。下面是个人认为比较重要的功能摘录下来并做了时间上的合并调整。砍掉实现困难部分 提取核心功能 一共需要五周左右时间";
		KeyWordMap keywordMap  = KeyWordMap.getKeyWordMap(line);
		ArrayList wordList = keywordMap.getWordList();
		
		for (int i = 0; i < wordList.size(); i++) {
			Word word = (Word)wordList.get(i);
			System.out.println(word.keyword+" "+word.freq);
		}
	}
	

}
