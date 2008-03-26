package com.feedsky.classify.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.Properties;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.logicalcobwebs.proxool.ProxoolFacade;

import java.sql.Driver;

/**
 * 
 * @author mahaibo(ttitfly)
 */
public final class DBConnectionManager {
    /** 日志对象 */
    protected static Log logger = LogFactory.getLog(DBConnectionManager.class);
    
	protected  static String driver = "com.mysql.jdbc.Driver";
	protected  static String url = "jdbc:mysql://localhost:3306/crawler";
	protected  static String username = "";
	protected  static String password = "";
	protected  static String jndiName = "";
	protected static String jndiInitFactory = null;
	protected static String jndiProviderUrl= null;
	//是否已经初始化连接池
	protected  static boolean hasInitProxool =  false;
	private static Context env = null;
	private static DataSource source = null;
	private static boolean GET_CONNECTION_FROM_JNDI = false;
	private static boolean GET_CONNECTION_FROM_JDBC = false;
	private static boolean GET_CONNECTION_FROM_PROXOOL = false;
	
	//连接池初始化
//	static {
//		if ( System.getProperty("jdbc.drivers") == null || System.getProperty("jdbc.drivers").equals(""))
//			System.setProperty("jdbc.drivers","com.mysql.jdbc.Driver");
//		try {
//			env = (Context) new InitialContext();
//		} catch (NamingException e) {
//			logger.info(e);
//		}
//		
//	}
	public static void buildDBConnectionManagerWithJDBC(String d,String u,String user,String pwd){
		driver = d;
		url = u;
		username = user;
		password = pwd;	
		GET_CONNECTION_FROM_JDBC = true;	
	}
	
	public static void buildDBConnectionManagerWithPROXOOL(String d,String u,String user,String pwd) {
		driver = d;
		url = u;
		username = user;
		password = pwd;	
		GET_CONNECTION_FROM_PROXOOL = true;	
	}
	
	/**
	 * 
	 * @param jndi
	 * @param fatory
	 * @param url
	 */
	public static void buildDBConnectionManagerWithJNDI(String fatory,String url,String jndi){
		if ( System.getProperty("jdbc.drivers") == null || System.getProperty("jdbc.drivers").equals(""))
			System.setProperty("jdbc.drivers",driver);
		jndiName = jndi;
		jndiInitFactory = fatory;
		jndiProviderUrl = url;
		GET_CONNECTION_FROM_JNDI = true;
	}
	
	/**
	 * 供pingserver的jndi来调用的
	 * @param jndi
	 */
	public static void buildDBConnectionManagerWithJNDI(String jndi){
		jndiName = jndi;
		GET_CONNECTION_FROM_JNDI = true;
	}
	
	/**
	 * 通过JNDI引用，获取数据库连接池的连接
	 * @return
	 */
	public static Connection getConnection(String jndi) {
		Connection conn = null;
		try {
			Context context = (Context) new InitialContext();
			DataSource source = (DataSource) context.lookup(jndi);
			conn = source.getConnection();
		} catch (NamingException e) {
			logger.error(e);
			e.printStackTrace();
		} catch (SQLException e) {
			logger.error(e);
			e.printStackTrace();
		}
		return conn;
	} 
	
	/**
	 * 
	 * @return
	 */
	public synchronized static Connection getConnection(){
		if ( GET_CONNECTION_FROM_JNDI )
			return getConnectionByJNDI();
		if ( GET_CONNECTION_FROM_PROXOOL )
			return getConnectionByProxool();
		if ( GET_CONNECTION_FROM_JDBC)
			return getConnectionByJDBC();
		return null;
	}
	/**
	 * 通过黙认的JNDI获取连接
	 * @return
	 */
	public static Connection getConnectionByJNDI() {
		Connection conn = null;
		try {
			if ( env == null){
		        java.util.Hashtable props = new java.util.Hashtable();
		        if (jndiInitFactory != null && !jndiInitFactory.equals("") )
		        	props.put(javax.naming.Context.INITIAL_CONTEXT_FACTORY,
		        			jndiInitFactory);
		        if (jndiProviderUrl != null && !jndiProviderUrl.equals("") )
		        	props.put(javax.naming.Context.PROVIDER_URL,
		        		jndiProviderUrl);
				env = (Context) new InitialContext(props);
			}
			if( source == null)
				source = (DataSource) env.lookup(jndiName);
			conn = source.getConnection();
		} catch (NamingException e) {
			logger.error(e);
			e.printStackTrace();
		} catch (SQLException e) {
			logger.error(e);
			e.printStackTrace();
		}
		return conn;
	}
	
	/**
	 * 通过默认的JDBC配置获取连接
	 * @return
	 */
	public static Connection getConnectionByJDBC() {
		Connection conn  = null;
		try {
			Class.forName(driver);
			conn = DriverManager.getConnection(url, username, password);	
		} catch (ClassNotFoundException e) {
			logger.error(e);
			e.printStackTrace();
		} catch (SQLException e) {
			logger.error(e);
			e.printStackTrace();
		}
		return conn;
	}
	
	/**
	 * 通过proxool连接池实现连接
	 * @return
	 */
	public static Connection getConnectionByProxool() {
		Connection conn  = null;
		try {
			if ( ! hasInitProxool )
				hasInitProxool = initProxool();
			conn = DriverManager.getConnection("proxool.test");
			
		} catch (Exception e) {
			logger.error(e);
			//e.printStackTrace();
		}
		return conn;
	}
	
	private static boolean initProxool() {
		try {
			Class.forName("org.logicalcobwebs.proxool.ProxoolDriver");
			Properties info = new Properties();
			info.setProperty("proxool.maximum-connection-count", "10");
			info.setProperty("proxool.minimum-connection-count", "5");
			info.setProperty("proxool.prototype-count", "5");
		//	info.setProperty("proxool.house-keeping-test-sql", "select CURRENT_DATE");
			info.setProperty("user", username);
			info.setProperty("password", password);
			String alias = "test";
			String driverClass = driver;
			String driverUrl = url;
			String url = "proxool." + alias + ":" + driverClass + ":" + driverUrl;
			ProxoolFacade.registerConnectionPool(url, info);
		} catch (ClassNotFoundException e) {
			logger.error(e);
			//e.printStackTrace();
			return false;
		} catch (Exception e) {
			logger.error(e);
			//e.printStackTrace();
			return false;
		}
		return true;
	}
	
	/**
	 * close 
	 *
	 */
	public static void closeProxool() {
		Enumeration<Driver>  drivers = DriverManager.getDrivers();
		synchronized(drivers){
			while( drivers.hasMoreElements()){
				try {
					DriverManager.deregisterDriver(drivers.nextElement());
				} catch (Exception e) {
					//logger.error(e);
				}
			}
		}
	}
	
	/**
	 * 通过连接字符串，获取数据库的连接
	 * @return
	 */
	public static Connection getConnection(String sqlDriver, String sqlURL, String userID, String pwd) {

		Connection conn  = null;
		try {
			Class.forName(sqlDriver);
			conn = DriverManager.getConnection(sqlURL, userID, pwd);	
		} catch (ClassNotFoundException e) {
			logger.error(e);
			e.printStackTrace();
		} catch (SQLException e) {
			logger.error(e);
			e.printStackTrace();
		}
		return conn;
	}
    
    public static boolean rollback(Connection connection) {
        boolean rolledback = false;
        if (connection != null) {
            try {
                connection.rollback();
                rolledback = true;
            } catch (SQLException ignore) {
            }
        }
        return rolledback;
    }
}
