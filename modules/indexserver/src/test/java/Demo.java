import org.apache.log4j.Logger;

import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.indexserver.ice.IceClientFactory;


public class Demo {
	private static Logger logger = Logger.getLogger(Demo.class);
	public static void main(String[] args) {
		
	}
	
	private void initIceCheckClient() throws Exception {
		try {
			IceClientFactory.getInstance().initIce("");
			String iceProxy = "CheckManager:tcp -h 192.168.40.5 -p 55000:udp -p 55000";
			CheckManagerPrx checkClient = IceClientFactory.getInstance().getCheckManagerPrx(iceProxy);
			boolean is = checkClient.checker("hello check server! ");
			System.out.println(is);
			logger.info("check message!"+" hello check server! " +is);
			
		} catch (Exception e) {
			e.printStackTrace(System.out);
			throw e;
		}
	}

}
