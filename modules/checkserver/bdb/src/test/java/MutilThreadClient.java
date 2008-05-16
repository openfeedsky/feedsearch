import Ice.Communicator;
import Ice.Properties;
import Ice.TimeoutException;
import Ice.Util;

import com.feedsky.check.appice.CheckException;
import com.feedsky.check.appice.CheckManagerPrx;
import com.feedsky.check.appice.CheckManagerPrxHelper;
import com.feedsky.command.util.EncryptUtil;

public class MutilThreadClient extends Thread
{
	private String configFile;
	private Communicator communicator;
	private static Integer messageSize=20; //默认1M 数据
	private static Integer threadSize=2;
	private String clientName;
	private static Integer timeout=10; //默认 10ms
	private String proxy;
	
	public static void main(String[] args) {
		String configFile = "E:/feedskback/search/trunk/base_system/checkserver4bdb/conf/ice_config.client";
        
        if(args != null && args.length == 3)
        {
            System.out.println(args);
            configFile = args[0];
            messageSize = Integer.valueOf(args[1]);
            threadSize = Integer.valueOf(args[2]);
            timeout = Integer.valueOf(args[3]);
            System.out.println("messageSize:"+messageSize+" threadSize:"+threadSize+" timeout:"+timeout);
        }
        
        Communicator communicator = Util.initialize(new String[] {(new StringBuilder("--Ice.Config=")).append(configFile).toString()});
        
        MutilThreadClient client = new MutilThreadClient();
        client.initIce(communicator, messageSize, threadSize,"A","CheckManager:tcp -h  192.168.50.77 -p 5050:udp -p 5050");
        client.start();
        
        
        MutilThreadClient client1 = new MutilThreadClient();
        client1.initIce(communicator, messageSize, threadSize,"B","CheckManager:tcp -h  192.168.50.78 -p 5050:udp -p 5050");
        client1.start();

        MutilThreadClient client2 = new MutilThreadClient();
        client2.initIce(communicator, messageSize, threadSize,"C","CheckManager:tcp -h  192.168.50.79 -p 5050:udp -p 5050");
        client2.start();
        
	}
	
	public void initIce(String file,Integer messageSize,Integer threadSize,String clientName)
    {
        this.configFile = file;  
        this.messageSize = messageSize;
        this.threadSize = threadSize;
        this.clientName = clientName;
        communicator = Util.initialize(new String[] {(new StringBuilder("--Ice.Config=")).append(configFile).toString()});
    }
	
	public void initIce(Communicator communicator,Integer messageSize,Integer threadSize,String clientName,String proxy)
    {
        this.messageSize = messageSize;
        this.threadSize = threadSize;
        this.clientName = clientName;
        this.communicator = communicator;
        this.proxy = proxy;
    }
	
	public void run() {	        
		final CheckManagerPrx check = CheckManagerPrxHelper.checkedCast(communicator.stringToProxy(proxy).ice_twoway().ice_timeout(timeout).ice_secure(false));
		
		for (int i = 0; i < threadSize; i++) {
			SendThrad sendThread = new SendThrad();
			sendThread.init(check,"Thread"+i,clientName);
			sendThread.start();
		}
	}
	
	static class SendThrad extends Thread{
		private CheckManagerPrx check;
		private String clientName;
		
		public void init(CheckManagerPrx check,String name,String clientName)
		{
			this.check=check;
			this.clientName = clientName;
			this.setName(name);
		}
		
		@Override
		public void run() {
			super.run();
		        try {
		        	for (int i = 0; i < Integer.MAX_VALUE; i++) {
		        		boolean is =true;
		        		String md5 = EncryptUtil.getLinkMd5("id:"+i+Math.random(),"utf-8");
		        		String key = clientName+":"+this.getName()+":"+i+":"+md5;
		        		String value = new StringBuilder(new String(new byte[128*messageSize])).append(key).toString();
		        		float length = (float)(value.getBytes().length*8)/(float)(1024);
		        		
		        		long start = System.currentTimeMillis();
		        		try {
		        			send(key,value);
		        		} catch (CheckException e) {
							e.printStackTrace();
						}
		    			System.out.println(clientName+":"+this.getName()+":"+i+":"+key+" "+length+"k save:"+is+" time:"+(System.currentTimeMillis()-start)+"ms");
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			
		}
		
		
		public boolean send(String key,String value) throws CheckException
		{
			boolean is =false;
			try {
				is = check.save(key,value);
				} catch (TimeoutException e1) {
					is = send(key,value);
					return is;
				}
				return is;
		}
		
	}
	
}
