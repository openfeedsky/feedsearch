package com.feedsky.indexserver.creator;

import org.apache.log4j.Logger;

import FeedCenter.FeedManagerPrx;
import FeedCenter.FeedManagerPrxHelper;

import com.feedsky.appice.BurFeedDatabaseManagerPrx;
import com.feedsky.appice.BurFeedDatabaseManagerPrxHelper;
import com.feedsky.appice.SrcFeedDatabaseManagerPrx;
import com.feedsky.appice.SrcFeedDatabaseManagerPrxHelper;
import com.feedsky.rssinfo.appice.RssInfoManagerPrx;
import com.feedsky.rssinfo.appice.RssInfoManagerPrxHelper;

public class IceClientFactory {
	private static final IceClientFactory instance = new IceClientFactory();
	private static Logger logger = Logger.getLogger(IceClientFactory.class);
	private Ice.Communicator ice = null;
	private String proxy_source_feed = "SourceFeed:tcp -p 10000:udp -p 10000";
	private String proxy_burner_feed = "BurnerFeed:tcp -p 10000:udp -p 10000";
	private String proxy_feed_center = "FeedManager:tcp -p 10000:udp -p 10000";
	private String proxy_rss_info = "RssInfoManager:tcp -p 55000:udp -p 55000";
	private String configFile = "E:/projectsvn/trunk/ice/config/config.client";
	private SrcFeedDatabaseManagerPrx sfdb = null;
	private BurFeedDatabaseManagerPrx bfdb = null;
	private FeedManagerPrx fm = null;
	private RssInfoManagerPrx rm = null;
	
	public IceClientFactory(String args[]) {
		//Create a communicator
		ice = Ice.Util.initialize(args);
	}
	
	private IceClientFactory() { 
	}
	
	public void initIce(String file) {
		if ( file != null)
			this.configFile = file;
		//Create a communicator
		ice = Ice.Util.initialize(new String[]{"--Ice.Config="+ this.configFile});
	} 
	
	public static IceClientFactory getInstance() {
		return instance;
	}
	
	public BurFeedDatabaseManagerPrx getBurFeedDatabaseManagerPrx(String proxy) {
		if ( bfdb != null && proxy.equals(proxy_burner_feed))
			return bfdb;
		//Create a proxy for the burner feed DB manager
		proxy_burner_feed = proxy;
		Ice.ObjectPrx base_burner_feed = ice.stringToProxy(proxy_burner_feed).ice_twoway().ice_timeout(-1).ice_secure(false);
		if (base_burner_feed == null)
			throw new RuntimeException("Cannot create proxy:" + proxy_burner_feed);
		//Down-cast the proxy to the burner feed DB manager
		bfdb =  BurFeedDatabaseManagerPrxHelper.checkedCast(base_burner_feed);
		if (bfdb == null)
			throw new RuntimeException("Invalid proxy:"  + proxy_burner_feed);
		return bfdb;
	}

	public SrcFeedDatabaseManagerPrx getSrcFeedDatabaseManagerPrx(String proxy) {
		if (sfdb != null && proxy.equals(proxy_source_feed) )
			return sfdb;
		//Create a proxy for the source feed DB manager
		proxy_source_feed = proxy;
		Ice.ObjectPrx base_source_feed = ice.stringToProxy(proxy_source_feed).ice_twoway().ice_timeout(-1).ice_secure(false);
		if (base_source_feed == null)
			throw new RuntimeException("Cannot create proxy:" + proxy_source_feed);
		//Down-cast the proxy to the source feed DB manager
		sfdb =  SrcFeedDatabaseManagerPrxHelper.checkedCast(base_source_feed);
		if (sfdb == null)
			throw new RuntimeException("Invalid proxy:" + proxy_source_feed);
		return sfdb;
	}
	
	public FeedManagerPrx getFeedManagerPrx(String proxy) {
		if (fm != null && proxy.equals(proxy_feed_center) )
			return fm;
		//Create a proxy for the source feed DB manager
		proxy_feed_center = proxy;
		Ice.ObjectPrx base_source_feed = ice.stringToProxy(proxy_feed_center).ice_twoway().ice_timeout(-1).ice_secure(false);
		if (base_source_feed == null)
			throw new RuntimeException("Cannot create proxy:" + proxy_feed_center);
		//Down-cast the proxy to the source feed DB manager
		fm =  FeedManagerPrxHelper.checkedCast(base_source_feed);
		if (fm == null)
			throw new RuntimeException("Invalid proxy:" + proxy_feed_center);
		return fm;
	}
	
	
	public RssInfoManagerPrx getRssInfoManagerPrx(String proxy) {
		if (rm != null && proxy.equals(proxy_rss_info) )
			return rm;
		//Create a proxy for the source feed DB manager
		proxy_rss_info = proxy;
		Ice.ObjectPrx base_ice_object = ice.stringToProxy(proxy_rss_info).ice_twoway().ice_timeout(-1).ice_secure(false);
		if (base_ice_object == null)
			throw new RuntimeException("Cannot create proxy:" + proxy_rss_info);
		//Down-cast the proxy to the source feed DB manager
		rm =  RssInfoManagerPrxHelper.checkedCast(base_ice_object);
		if (rm == null)
			throw new RuntimeException("Invalid proxy:" + proxy_rss_info);
		return rm;
	}

	public void destroy() {
		if (ice != null) {
		    // Clean up
		    try {
		    	ice.destroy();
		    } catch (Exception e) {
		    	logger.error(e);
		    }
		}
	}

}
