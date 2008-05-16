module com{
	module feedsky{
		module check{
			module appice{
			
				exception ErrorBase {
					string message;
				};
	
				exception RuntimeError extends ErrorBase {	
				};
	
				exception CheckException extends ErrorBase {
				};
			
				interface CheckManager{
						bool checker(string content) throws CheckException;
						bool checkerAndSave(string content) throws CheckException;
						bool save(string content) throws CheckException;
						bool delete(string content) throws CheckException;
					};
			};
		};
	};
};


