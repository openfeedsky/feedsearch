package Demo;

public class MathM {
	public static void main(String[] args) {
		System.out.println("设定每天新增3万的博客,每个博客三天更新一片文章。每台电脑每天抓取86.4个feed.");
		double wenzhang = 0;
		int blog = 0;
		for (int j = 1; j < 12; j++) {
			double num = 0;
			for (int i = 1; i < 30; i++) {
				blog =blog+3;
				wenzhang = wenzhang+(double)blog*(1d/3d);
				num = blog/86.4;
				num = (java.lang.Math.round(num)+1);
				//System.out.println("抓取"+blog+"万个Feed, 需要多少"+num+"台电脑");
			}
			
			System.out.println("第"+j+"个月:博客数量:"+blog+"万个 文章数量:"+wenzhang+"万篇文章"+"需要多少"+num+"台电脑");
		}
		

		
	}
}
