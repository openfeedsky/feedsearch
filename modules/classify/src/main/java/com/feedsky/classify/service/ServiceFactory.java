package com.feedsky.classify.service;

import com.feedsky.classify.service.impl.ItemClassifyServiceImpl;


/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public final class ServiceFactory {
	
	private final static ItemClassifyService itemClassifyService;
	
	
	static{
		itemClassifyService = new ItemClassifyServiceImpl();
		
	}

	public static ItemClassifyService getItemClassifyService() {
		return itemClassifyService;
	}

	
}
