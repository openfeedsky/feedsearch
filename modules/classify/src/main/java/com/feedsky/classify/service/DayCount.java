package com.feedsky.classify.service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author tongxiaojun
 */
public class DayCount{
	public Map dayMap = new HashMap();
	public Map countMap = new HashMap();
	public Map getCountMap() {
		return countMap;
	}
	public void setCountMap(Map countMap) {
		this.countMap = countMap;
	}
	public Map getDayMap() {
		return dayMap;
	}
	public void setDayMap(Map dayMap) {
		this.dayMap = dayMap;
	}
	
}
