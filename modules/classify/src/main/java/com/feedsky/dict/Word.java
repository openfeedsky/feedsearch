package com.feedsky.dict;

/**
 * @author tongxiaojun
 */
public class Word {
	public String keyword;
	public int freq;
	
	public Word(String keyword, int freq) {
		super();
		this.keyword = keyword;
		this.freq = freq;
	}

	public int getFreq() {
		return freq;
	}

	public void setFreq(int freq) {
		this.freq = freq;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	@Override
	public String toString() {
		return keyword+": "+freq;
	}

}
