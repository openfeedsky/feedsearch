package com.feedsky.web.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class PropertiesUtil {

	/*获取配置文件*/
	public static Properties getProperties(String configPath) {

		Properties pro = new Properties();
		try {
			pro.load(
					PropertiesUtil.class.getClassLoader().getResourceAsStream(configPath));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return pro;
	}
}
