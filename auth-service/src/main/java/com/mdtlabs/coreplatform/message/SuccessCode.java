package com.mdtlabs.coreplatform.message;

public enum SuccessCode {
    
    HEALTH_CHECK(30000);
	
	private int key;

	SuccessCode(int key) {
		this.key = key;
	}

	public int getKey() {
		return this.key;
	}
}
