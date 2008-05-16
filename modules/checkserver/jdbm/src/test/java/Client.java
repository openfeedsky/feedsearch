import Ice.Application;
import Ice.Properties;

import com.feedsky.check.appice.CheckException;
import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.check.appice.CheckManagerPrxHelper;

public class Client extends Application
{

    public Client()
    {
    }

    public static void main(String args[])
    {
        String configFile = "D:/projectsvn/trunk/checkserver/conf/ice_config.client";
        Client app = new Client();
        int status = app.main("Client", args, configFile);
        System.exit(status);
    }

    public int run(String arg0[])
    {
        Properties properties = communicator().getProperties();
        String proxyProperty = "CheckServer.Proxy";
        
        String proxy = properties.getProperty(proxyProperty);
        if(proxy.length() == 0)
        {
            System.err.println("property `DatabaseManager.Proxy' not set");
            return 1;
        }
        CheckManagerPrx check = CheckManagerPrxHelper.checkedCast(communicator().stringToProxy(proxy).ice_twoway().ice_timeout(-1).ice_secure(false));
        
        try {
        	for (int i = 0; i < 1000; i++) {
        		boolean is =true;
				try {
					is = check.checker("a"+i);
					System.out.println(is+" notSave");
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
    			 			
    			is  = check.checker("hello3"+i);
    			System.out.println(is+" save");
    			
    			is  = check.checker("hello3"+i);
    			System.out.println(is+" save2");
    			try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
				}
			}
			
		} catch (CheckException e) {}

        return 0;
    }
}
