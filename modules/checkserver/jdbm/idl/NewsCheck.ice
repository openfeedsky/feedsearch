module com{
	module feedsky{
		module checknews{
			module appice{
			
				exception ErrorBase {
					string message;
				};
	
				exception RuntimeError extends ErrorBase {	
				};
	
				exception CheckException extends ErrorBase {
				};
			
				interface CheckNewsManager{
						bool checkerNewsByFeedId(string feedId) throws CheckException;
						bool checkerNewsByFeedUrl(string feedUrl) throws CheckException;
					};
			};
		};
	};
};


