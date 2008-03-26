package com.feedsky.classify.service;

import com.feedsky.classify.dao.ItemClassifyDAO;
import com.feedsky.classify.dao.impl.ItemClassifyDAOImpl;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public abstract class AbstractService {
	 /* item dao*/
	 protected static final ItemClassifyDAO itemDAO = new ItemClassifyDAOImpl();
}
