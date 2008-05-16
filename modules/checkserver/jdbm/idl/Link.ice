module com{
	module feedsky{
		module LinkSystem{
			module appice{
			
				exception ErrorBase {
					string message;
				};
	
				exception RuntimeError extends ErrorBase {	
				};
	
				exception LinkManagerException extends ErrorBase {
				};
				
				struct links {
					string dstMd5;
					string srcMd5;
					string title;
				};

				struct pages {
					string uriMd5;
					string uri;
					long rssId;
					float rank;
				};
				
				interface LinkManager{
					int getLinkNum(string url)throws LinkManagerException; //给定 url 返回外链数目
					sequence<links> getLinks(string url ) throws LinkManagerException;//给定url 返回反向连接的具体连接地址,引用标题
					float getpagerank(string url) throws LinkManagerException; //给定url 得到 rank ;
					int getRssLinkNum(long rssId)throws LinkManagerException; //给定 rssId 返回这个 rss 所有文章的外链数量
					};
			};
		};
	};
};


