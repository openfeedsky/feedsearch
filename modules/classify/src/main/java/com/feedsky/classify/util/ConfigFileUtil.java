package com.feedsky.classify.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.io.File;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class ConfigFileUtil {

	private static final ConfigFileUtil INSTANCE = new ConfigFileUtil();

	/** 属性对象 */
	private Properties properties = null;

	private String configFile = null;

	/**
	 * 构造函数
	 */
	private ConfigFileUtil() {
	}

	public static ConfigFileUtil getInstance() {
		return INSTANCE;
	}

	/**
	 * @return
	 */
	public String getConfigFile() {
		return configFile;
	}

	/**
	 * @return
	 */
	public Properties getProperties() {

		if (properties == null) {

			try {
				properties = new Properties();
				if (this.configFile == null || this.configFile.equals("")) {
					this.configFile = "conf" + File.separator
							+ "config.properties";
					System.out.println(configFile);
				}
				InputStream in = new FileInputStream(configFile);
				//.getResourceAsStream(configFile);
				properties.load(in);
				if ( in != null)
					in.close();
			} catch (IOException e) {
				e.printStackTrace();
				properties = null;
			} catch(Exception e) {
				e.printStackTrace();
				properties = null;
			} 
		}

		return properties;
	}

	/**
	 * @return
	 */
	public Properties getProperties(InputStream input) {

		if (properties == null) {
			try {
				properties = new Properties();
				properties.load(input);
			} catch (IOException e) {
				e.printStackTrace();
				properties = null;
			}
		}
		return properties;
	}

	public void setProperties(Properties properties) {
		this.properties = properties;
	}

	/**
	 * @param string
	 */
	public void setConfigFile(String string) {
		configFile = string;
	}
	
	public static void main(String[] args) {
		Properties aa = ConfigFileUtil.getInstance().getProperties();
		System.out.println(aa.size());
	}
}
