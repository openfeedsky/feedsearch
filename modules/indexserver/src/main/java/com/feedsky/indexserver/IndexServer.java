package com.feedsky.indexserver;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import javax.naming.NamingException;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

import FeedCenter.FeedManagerPrx;

import com.feedsky.appice.SrcFeedDatabaseManagerPrx;
import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.jdbc.dao.DBConnectionManager;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.ConfigFileUtil;
import com.feedsky.dict.DictException;
import com.feedsky.indexserver.creator.FeedInfoSearcher;
import com.feedsky.indexserver.exception.IndexManagerException;
import com.feedsky.indexserver.ice.IceClientFactory;
import com.feedsky.indexserver.jms.IndexMessageListener;
import com.feedsky.indexserver.pool.BaseThreadPool;
import com.feedsky.indexserver.pool.IndexManagerPool;
import com.feedsky.indexserver.pool.RamIndexManagerPool;
import com.feedsky.indexserver.process.ToolBox;
import com.feedsky.jms.Listener;
import com.feedsky.jms.Sender;
import com.feedsky.jms.mcc.MCCJMSConnectionFactory;
import com.feedsky.jms.mcc.MCCJMSListener;
import com.feedsky.jms.mcc.MCCJMSSender;
import com.feedsky.rssinfo.appice.RssInfoManagerPrx;
import com.feedsky.search.client.SearchClient;
import com.lietu.seg.result.Tagger;

public class IndexServer implements Command {
	private static Logger logger = Logger.getLogger(IndexServer.class);
	private static String appName = "IndexServer";
	private Listener listener;
	private Properties pro;
	private IndexManagerPool indexManagerPool;
	private RamIndexManagerPool ramIndexManagerPool;
	private BaseThreadPool threadPool;
	private Classifyer classifyer;
	private Classifyer bgclazz;
	private CheckManagerPrx checkClient;
	private ToolBox toolBox;
	
	
	public static void main(String[] args) {
		IndexServer app = new IndexServer();
        String confPath = null;
        if(args != null && args.length > 0)
        {
            System.out.println(args[0]);
            confPath = args[0];
        }
       int status = -1;
        if(app.initParamsFromConfigFile(confPath)){
        	if(app.startup()){
                Runtime.getRuntime().addShutdownHook(new ShutdownHook(app));
        		logger.info((new StringBuilder(appName+" Server:")).append(" begin startup.....").toString());
        		//System.exit(status);
        	}else{
        		app.shutdown();
        		logger.info((new StringBuilder(appName+" Server:")).append("startup Error!.....").toString());
        		System.exit(status);
        	}
        }
        
	}
	
	
	
	public boolean startup() {
		boolean is = true;
		try {
			//initLog4j();
			initLog4j("IndexServer");
			toolBox = new ToolBox();
			
			toolBox.setPro(pro);
			
			System.setProperty("dic.dir", Parameter.dicPath);
			Tagger.getFormatSegResult("分词初始化!");
			//CnTokenizer.segName=false;
			logger.info("init segment! success!");
			
			if("indexFeed".equals(Parameter.PROCESS_TYPE)){
				initFeedInfoCreator(); //createItem createFeed
				initDataBase();
			}
			
			if(("indexItem".equals(Parameter.PROCESS_TYPE)||
				"createItemDocument".equals(Parameter.PROCESS_TYPE))){

				//init Segment calzz and GirlORBoy
				initSegmentAndClazz();
				
				// init Check server ICE
				initIceCheckClient();
				
				// init RssInfo Manager 
				initRssInfoManager();
			}
			
			//init IndexManagerObjectPool
			if((!"createFeedDocument".equals(Parameter.PROCESS_TYPE)&&
				!"createItemDocument".equals(Parameter.PROCESS_TYPE)&&
				!"RamIndexDocument".equals(Parameter.PROCESS_TYPE))){
				initIndexManagerObjectPool();
			}
						
			// init IndexThread Pool
			initIndexThreadPool();
			
			// init Telnet Admin System
			//initTelnetAdminSystem();
			
			// init Mcc listener
			initIndexListener();
			
			//init IndexManagerObjectPool
			if("RamIndexDocument".equals(Parameter.PROCESS_TYPE)){
				initRamIndexManagerObjectPool();
			}
			
			// start listener
			listener.listen();
		} catch (Exception e) {
			is = false;
			logger.info("Error! init startup : " + e);
			e.printStackTrace();
		}
		return is;
	}
	
	//初始化 RssInfoManger 根据rssId 得到关于Rss 的信息。
	private void initRssInfoManager(){
		com.feedsky.indexserver.creator.IceClientFactory.getInstance().initIce("");
		//FeedIndexParameter.BDB_ICE_PROXY
		RssInfoManagerPrx rssInfoManager = com.feedsky.indexserver.creator.IceClientFactory.getInstance().getRssInfoManagerPrx(Parameter.RSSINFOMANAGER_ICE_PROXY);
		toolBox.setRssInfoManager(rssInfoManager);
		
	}
	
	public void initDataBase(){
		//建立连接数据库
		DBConnectionManager.buildDBConnectionManagerWithJDBC(Parameter.jdbc_driver, Parameter.jdbc_url, Parameter.jdbc_username, Parameter.jdbc_password);
		logger.info("init Database! "+Parameter.jdbc_url+" "+Parameter.jdbc_username+" "+Parameter.jdbc_password);
		
		//判断是否连接成功
		Connection conn = null;
		Statement stmt = null;
		try {
			conn =  DBConnectionManager.getConnection();
			stmt = conn.prepareStatement("");
			stmt.execute("SELECT * FROM rss where 1 limit 1;");
			logger.info("Test Database Success! sql:SELECT * FROM rss where 1 limit 1;");
			} catch (SQLException e) {
			logger.error("insert rss error! "+e);
			e.printStackTrace();
		}finally {
        	if (stmt != null) {
	        	try {
	        		stmt.close();
	        	} catch (SQLException sqlex) {
	        	}
	        	stmt = null;
        	}
        	if (conn != null) {
	        	try {
	        	conn.close();
	        	} catch (SQLException sqlex) {
	        	}
	        	conn = null;
        	}
        }
		
	}
	
	private void initFeedInfoCreator() {
		com.feedsky.indexserver.creator.IceClientFactory.getInstance().initIce("");
		SrcFeedDatabaseManagerPrx BDBiceClient = com.feedsky.indexserver.creator.IceClientFactory.getInstance().getSrcFeedDatabaseManagerPrx(FeedIndexParameter.BDB_ICE_PROXY);
		FeedManagerPrx iceFeedManager = com.feedsky.indexserver.creator.IceClientFactory.getInstance().getFeedManagerPrx(FeedIndexParameter.FEEDMANAGER_ICE_PROXY);
		SearchClient searchClient = new SearchClient(FeedIndexParameter.CLUSTER_FILE);
		FeedInfoSearcher feedInfoCreator = new FeedInfoSearcher(searchClient.getMulti(),BDBiceClient, iceFeedManager);
		toolBox.setFeedInfoCreator(feedInfoCreator);
	}

	private void initIceCheckClient() throws Exception {
		try {
			IceClientFactory.getInstance().initIce("");
			String iceProxy = Parameter.CHECK_ICE_PROXY;
			checkClient = IceClientFactory.getInstance().getCheckManagerPrx(iceProxy);
			
			boolean is = checkClient.checker("hello check server! ");
			logger.info("check message!"+" hello check server! " +is);
			toolBox.setCheckClient(checkClient);
			
		} catch (Exception e) {
			e.printStackTrace(System.out);
			throw e;
		}
	}

	private void initLog4j(String fileName) throws IOException
    {
        Properties props = new Properties();

        FileInputStream istream = new FileInputStream(Parameter.log4jConfiguration);
        props.load(istream);
        istream.close();

        String basePath = ((String)props.get("log4j.appender.R.File")).trim();
        if(basePath.substring(basePath.length() - 1, basePath.length()).equals("/"))
        {
            basePath = (new StringBuilder(String.valueOf(basePath))).append(fileName).append(".log").toString();
            props.put("log4j.appender.R.File", basePath);
        } else
        {
            System.out.println(basePath);
        }
        PropertyConfigurator.configure(props);
    }
	
	private void initSegmentAndClazz() throws DictException {
		try {
			System.setProperty("clazz.path", Parameter.classPath);
			System.setProperty("code.path", Parameter.codePath);
			System.setProperty("IDF.path", Parameter.IDFPath);
			
			classifyer = new Classifyer("clazz.db");
			
			String bgClazz = Parameter.gbclassPath;
			String bgCode = Parameter.gbcodePath;

			bgclazz =Classifyer.getClassifyerInstance(bgClazz,bgCode,"gbclazz.db");
			
			toolBox.setClassifyer(classifyer);
			toolBox.setBgclazz(bgclazz);
		} catch (DictException e) {
			throw e;
		}

		
	}

	private void initIndexThreadPool() {
		threadPool = new BaseThreadPool(Parameter.minPoolSize,Parameter.maximumPoolSize);
		threadPool.setKeepAliveTime(Parameter.keepAliveTime);
		toolBox.setThreadPool(threadPool);
	}

	// init IndexManagerObjectPool
	private boolean initIndexManagerObjectPool() throws IndexManagerException {
		try {
			indexManagerPool = new IndexManagerPool(Parameter.indexDirs);
			indexManagerPool.setIndexWriterProperties(pro); //将索引参数传递进去
			indexManagerPool.createAll();
			toolBox.setIndexManagerPool(indexManagerPool);
			
		} catch (IndexManagerException e) {
			logger.info("Error! init IndexManagerObjectPool " + e);
			throw e;
		}
		return true;
	}
	
	// init ram IndexManagerObjectPool
	private boolean initRamIndexManagerObjectPool() throws IndexManagerException {
		try {
			ramIndexManagerPool = new RamIndexManagerPool(pro,toolBox.getLinkSender());
			ramIndexManagerPool.createAll();
			toolBox.setRamIndexManagerPool(ramIndexManagerPool);
		} catch (IndexManagerException e) {
			logger.info("Error! init RamIndexManagerObjectPool " + e);
			throw e;
		}
		return true;
	}
	
	/**
	 * 初始化消息监听器
	 * @throws NamingException 
	 */
	private void initIndexListener(){

		try {
			/*初始化监听器*/
			Sender linkSender = new MCCJMSSender(Parameter.sendLinkDestName);
			toolBox.setLinkSender(linkSender);
			
			Sender documentSender = new MCCJMSSender(Parameter.sendDocumentDestName);
			toolBox.setDocumentSender(documentSender);
			
			/*初始化消息监听处理对象*/
			IndexMessageListener indexListener =  new IndexMessageListener(toolBox);

			//初始化listener
			//messageListener做为参数传递给MCCJMSListener,监听只需要传递监听类和监听的队列
			listener = new MCCJMSListener(Parameter.listenDestName,indexListener);
			
			//初始化连接工厂
			MCCJMSConnectionFactory.rebuildJMSConnectionFactory(Parameter.mccHostName, Parameter.mccPort,Parameter.pollSync,Parameter.pollAsync);
			logger.info(Parameter.listenDestName + " "+Parameter.mccHostName+" "+Parameter.mccPort+" "+Parameter.pollSync+" "+Parameter.pollAsync);
		} catch (Exception e) {
			logger.info("Error! init Listener Error!" + e);
			e.printStackTrace();
			//System.exit(0);
		}
		
	}
	
	public boolean shutdown() {
		try {
			logger.info("generator index begin shutdown...");
			
			//停止消息监听
			if (listener != null) listener.stop();
			//关闭 MCC
			MCCJMSConnectionFactory.close();
		
			if ( threadPool != null){
				threadPool.shutdownAfterProcessingCurrentlyQueuedTasks();
				threadPool.shutdownNow();
				threadPool = null;
			}
			
			logger.info("generator index shutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("generator index shutdown......failed");
			logger.error(e);
			return false;
		}
		return true;
	}
	/**
	 * 从配置文件中读取参数变量值到程序中
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="D:/projectsvn/trunk/indexserver/conf"+File.separator + "generator_index_item_service_config.properties";
			ConfigFileUtil config = ConfigFileUtil.getInstance();
			
			pro = null;
			if (path != null && !path.equals("")) {
				pro = config.getProperties(new FileInputStream(path));
			} else {
				config.setConfigFile(configFile);
				pro = config.getProperties();
			}
			if (pro != null) {
				Parameter.log4jConfiguration = pro.getProperty("log4j.Configuration");
				//read index dirs
				String dirs = pro.getProperty("indexDirs");
				Parameter.indexDirs = dirs.split(" ");
				//## Init MCC ##
				Parameter.listenDestName = pro.getProperty("listenDestName");
				Parameter.sendLinkDestName = pro.getProperty("sendLinkDestName");
				Parameter.sendDocumentDestName = pro.getProperty("sendDocumentDestName");
				Parameter.mccHostName = pro.getProperty("mcc.HostName");
				Parameter.mccPort = Integer.valueOf(pro.getProperty("mcc.Port"));
				
				try{
					Parameter.pollSync = Long.valueOf(pro.getProperty("pollSync")).longValue();
				} catch(Exception e){
					Parameter.pollSync = 100l;
				}
				
				try{
					Parameter.pollAsync =  Long.valueOf(pro.getProperty("pollAsync")).longValue();
				} catch(Exception e){
					Parameter.pollAsync = 100l;
				}
				
				//## init Thread pool ##
				try{
					Parameter.minPoolSize = Integer.valueOf(pro.getProperty("minPoolSize")).intValue();
				} catch(Exception e){
					Parameter.minPoolSize = 10;
				}
				
				try{
					Parameter.maximumPoolSize = Integer.valueOf(pro.getProperty("maximumPoolSize")).intValue();
				} catch(Exception e){
					Parameter.maximumPoolSize = 15;
				}
				
				try{
					Parameter.keepAliveTime = Integer.valueOf(pro.getProperty("keepAliveTime")).intValue();
				} catch(Exception e){
					Parameter.keepAliveTime = 15;
				}
				//## init segment property ##
				Parameter.dicPath = pro.getProperty("dic.path");
				Parameter.classPath = pro.getProperty("clazz.path");
				Parameter.codePath = pro.getProperty("code.path");
				Parameter.IDFPath = pro.getProperty("IDF.path");
				
				Parameter.gbclassPath = pro.getProperty("gbclazz.path");
				Parameter.gbcodePath = pro.getProperty("gbcode.path");		
				
				Parameter.CHECK_ICE_PROXY = pro.getProperty("check.ice.proxy");
				Parameter.RSSINFOMANAGER_ICE_PROXY = pro.getProperty("rssInfoManager.ice.proxy");
				
				Parameter.PROCESS_TYPE = pro.getProperty("processType");
				
				if("indexFeed".equals(Parameter.PROCESS_TYPE)){
					FeedIndexParameter.BDB_ICE_PROXY = pro.getProperty("bdb.ice.proxy");
					FeedIndexParameter.FEEDMANAGER_ICE_PROXY = pro.getProperty("feedManager.proxy");
					FeedIndexParameter.CLUSTER_FILE = pro.getProperty("cluster.file");
					
//					#### JDBC Init ####
					Parameter.jdbc_driver = pro.getProperty("jdbc_driver");
					Parameter.jdbc_url = pro.getProperty("jdbc_url");
					Parameter.jdbc_username = pro.getProperty("jdbc_username");
					Parameter.jdbc_password = pro.getProperty("jdbc_password");
				}
				
			} else {
				System.out.println("Init para error!");
				logger.info("Init para error!");
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		
		return true;
	}
	
	 static class FeedIndexParameter
	  {
			public static String CLUSTER_FILE;
			public static String FEEDMANAGER_ICE_PROXY;
			public static String BDB_ICE_PROXY;
			public static String ICE_PROXY;
	  }
	 
    static class Parameter
    {
		public static String sendDocumentDestName;
		public static String PROCESS_TYPE;
		public static String CHECK_ICE_PROXY;
		public static String dicPath;
		public static String IDFPath ;
		public static String codePath;
		public static String classPath;
		public static String gbclassPath;
		public static String gbcodePath;
		
		public static String RSSINFOMANAGER_ICE_PROXY;
		public static int keepAliveTime;
		public static int maximumPoolSize;
		public static int minPoolSize ;
		
		public static int mccPort;
		public static String mccHostName;
		
		static long pollSync;
		static long pollAsync;
		
		static String databaseName;
		static String [] indexDirs;
		static String log4jConfiguration;
		static String iceServerConfig;
		static String sendLinkDestName;
		static String listenDestName;
		
		static String jdbc_driver;
		static String jdbc_url;
		static String jdbc_username;
		static String jdbc_password;
    }

}
