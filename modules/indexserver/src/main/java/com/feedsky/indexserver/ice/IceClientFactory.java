package com.feedsky.indexserver.ice;

import org.apache.log4j.Logger;

import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.check.appice.CheckManagerPrxHelper;

public class IceClientFactory {
	private static final IceClientFactory instance = new IceClientFactory();
	// Logger
	private static Logger logger = Logger.getLogger(IceClientFactory.class);
	//
	private Ice.Communicator ice = null;
	//
	//CheckServer.Proxy=CheckManager:tcp -h 127.0.0.1 -p 10000:udp -p 10000
	private String checkServer_proxy = "CheckManager:tcp -h 127.0.0.1 -p 10000:udp -p 10000";
	private String configFile = "D:/projectsvn/trunk/indexserver/conf/ice_config.client";
	private CheckManagerPrx checker = null;
	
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
	
	public CheckManagerPrx getCheckManagerPrx(String proxy) {
		if ( checker != null && proxy.equals(checkServer_proxy)) return checker;
		//Create a proxy for the burner feed DB manager
		checkServer_proxy = proxy;
		Ice.ObjectPrx base_check_manager = ice.stringToProxy(checkServer_proxy).ice_twoway().ice_timeout(-1).ice_secure(false);
		
		if (base_check_manager == null) throw new RuntimeException("Cannot create proxy:" + checkServer_proxy);
		//Down-cast the proxy to the burner feed DB manager
		checker =  CheckManagerPrxHelper.checkedCast(base_check_manager);
		if (checker == null) throw new RuntimeException("Invalid proxy:"  + checkServer_proxy);
		return checker;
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
