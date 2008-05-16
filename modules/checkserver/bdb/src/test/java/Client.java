import Ice.Application;
import Ice.Properties;

import com.feedsky.check.appice.CheckException;
import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.check.appice.CheckManagerPrxHelper;
import com.feedsky.command.util.EncryptUtil;

public class Client extends Application
{
	private static Integer size=1; //默认1M 数据
	private static Integer timeout=10; //默认 10ms
    public Client()
    {
    }

    public static void main(String args[])
    {
        String configFile = "E:/feedskback/search/trunk/base_system/checkserver4bdb/conf/ice_config.client";
        
        if(args != null && args.length > 0)
        {
            System.out.println(args[0]);
            configFile = args[0];
            size = Integer.valueOf(args[1]);
            timeout = Integer.valueOf(args[2]);
        }
        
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
        
        communicator().flushBatchRequests();
        System.out.println(proxy);
        
        CheckManagerPrx check = CheckManagerPrxHelper.checkedCast(communicator().stringToProxy(proxy)
        		.ice_twoway().ice_timeout(timeout).ice_secure(false).ice_compress(true));
        
        long start1 = System.currentTimeMillis();
        try {
        	for (int i = 0; i < Integer.MAX_VALUE; i++) {
        		boolean is =true;
        		
        		String key = EncryptUtil.getLinkMd5("id:"+i,"utf-8");
        		System.out.println(key);
        		String value = new StringBuilder(new String(new byte[130688*size])).append(key).toString();
        		
				try {
					long start = System.currentTimeMillis();
					is = check.save(key,value);

					System.out.println(i+" "+" time:"+(System.currentTimeMillis()-start)+"ms");
				} catch (Exception e1) {
					e1.printStackTrace();
				}
    			
				float length = (float)(value.getBytes().length*8)/(float)(1024*1024);
    			//is  = check.checker(key);
    			String log = new StringBuilder(length+"m save ").append(is).toString();
    			System.out.println(log);
    			
    			try {
					Thread.sleep(5);
				} catch (InterruptedException e) {
			}
				
				
			}
        	System.out.println("time:"+(System.currentTimeMillis()-start1));
		} catch (Exception e) {
			e.printStackTrace();
		}

        return 0;
    }
}
