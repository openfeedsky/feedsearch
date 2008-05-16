import com.feedsky.check.Checker;
import com.feedsky.check.DataManagerException;


public class CheckerTest {
	
	public static void main(String[] args) {
		try {
			Checker checker = new Checker();
			checker.init("hello", "baby");
			
			for (int i = 0; i < 100; i++) {
				boolean is1 = checker.check("hello"+i,true);
				System.out.println(is1);
			}
			
			
			
		} catch (DataManagerException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}

}
