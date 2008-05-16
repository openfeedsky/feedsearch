package Demo;

import java.io.IOException;
import java.rmi.Naming;
import java.rmi.RMISecurityManager;
import java.rmi.registry.LocateRegistry;

import org.apache.lucene.search.IndexSearcher;

public class SearchServerDemo {
	
	public static void main(String[] args) {
		try {
			IndexSearcher searcher = new IndexSearcher("D:/temp/itemindex6"); //读取索引并生成 IndexSearch 
			initRMI(5001); //注册服务接口
			SearchService service = new SearchService(searcher); //包装成 RemoteSearchable 接口
			Naming.rebind("//" + "localhost:5001" + "/searchable", service); //绑定服务
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	//设置安全配置 注册服务端口
	private static  void initRMI(int port) {
		//第一安全配置
    	if (System.getSecurityManager() == null) {
            System.setSecurityManager( new RMISecurityManager() );
        }
    	try{
			LocateRegistry.createRegistry(port);
	     }catch(Exception e){
	     }
		
	}
	
}
