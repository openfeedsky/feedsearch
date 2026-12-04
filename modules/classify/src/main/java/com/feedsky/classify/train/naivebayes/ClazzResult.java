package com.feedsky.classify.train.naivebayes;

/**
 * @author tongxiaojun
 */
public class ClazzResult {
	public Float score;
	public String clazz;
	public String clazzChinese;
	public Float clearValue;
	
	
	public ClazzResult(Float score, String clazz,String clazzChinese) {
		super();
		this.score = score;
		this.clazz = clazz;
		this.clazzChinese = clazzChinese;
	}
	
	public ClazzResult(Float score, String clazz) {
		super();
		this.score = score;
		this.clazz = clazz;
	}
	
	public String getClazzChinese() {
		return clazzChinese;
	}

	public void setClazzChinese(String clazzChinese) {
		this.clazzChinese = clazzChinese;
	}

	public String getClazz() {
		return clazz;
	}

	public void setClazz(String clazz) {
		this.clazz = clazz;
	}


	public Float getScore() {
		return score;
	}


	public void setScore(Float score) {
		this.score = score;
	}
	
	public Float getClearValue() {
		return clearValue;
	}

	public void setClearValue(Float clearValue) {
		this.clearValue = clearValue;
	}

	@Override
	public String toString() {
		return clazzChinese +":"+score ;
	}

}
