package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface AccountTypeHandler {
	
	public ArrayList getAccountTypeFromConstCode(String groupId,String constCode,String subConstCode,Map<String, String> requestThreadAttributes);
	public ArrayList getBeneStatusCode(String groupId,String statusCode,Map<String, String> requestThreadAttributes);
}
