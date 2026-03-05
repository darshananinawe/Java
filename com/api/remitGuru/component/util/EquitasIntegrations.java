package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.EquitasIntegrationsController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.EquitasIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.EquitasSinglepayoutReqDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.service.EquitasIntegrationService; 
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;




public class EquitasIntegrations {
	
	static String token = "token";
	static String readTimedOut = "readTimeOut";
	static String connectionTimedOut = "connectionTimeOut";
	static String apiBaseUrl = "baseUrl";
	RGUserController rgUserCntrl = new RGUserController();

    private static final ConcurrentHashMap<String, TokenCache> TOKEN_CACHE = new ConcurrentHashMap<String, TokenCache>();
    private static final ReentrantLock GLOBAL_TOKEN_LOCK = new ReentrantLock(true);
    private static final ConcurrentHashMap<String, CircuitBreaker> CIRCUIT_BREAKERS = new ConcurrentHashMap<String, CircuitBreaker>();
    //private static final SimpleDateFormat TOKEN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
    private static final SimpleDateFormat TOKEN_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
    private static volatile long lastCleanupTime = System.currentTimeMillis();
    private EquitasIntegrationsController controller = new EquitasIntegrationsController();

	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			IntegrationsController intCntrl = new IntegrationsController();
		
			HashMap<String,String> propMap = intCntrl.getApiPropDetails(groupId,"GET_ACCESS_TOKEN");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	private static class TokenCache {
	    final String accessToken;
	    final Date expiresAt;
	    final long createdAt;
	    
	    TokenCache(String token, Date expiry) {
	        this.accessToken = token;
	        this.expiresAt = expiry;
	        this.createdAt = System.currentTimeMillis();
	    }
	    
	    boolean isValid() {
	        if (expiresAt == null || accessToken == null || accessToken.isEmpty()) {
	            Logger.log("[TokenCache] Validation FAILED - Token or expiry is null/empty", 
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	            return false;
	        }
	        
	        Date now = new Date();
	        Calendar cal = Calendar.getInstance();
	        cal.setTime(now);
	        cal.add(Calendar.MINUTE, 5); // 5 minute buffer
	        Date bufferTime = cal.getTime();
	        
	        boolean isValid = expiresAt.after(bufferTime);
	        
	        Logger.log("[TokenCache] Validation check - ExpiresAt: " + expiresAt + 
	                  ", BufferTime: " + bufferTime + ", IsValid: " + isValid, 
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        
	        return isValid;
	    }
	}

	private static class CircuitBreaker {
	    private int failureCount = 0;
	    private long lastFailureTime = 0;
	    private volatile boolean isOpen = false;
	    
	    synchronized boolean allowRequest() {
	        Logger.log("[CircuitBreaker] allowRequest called - isOpen: " + isOpen + 
	                  ", failureCount: " + failureCount + ", lastFailureTime: " + lastFailureTime,
	                  "EquitasIntegrations.java", "allowRequest", null, Logger.DEBUG, null);
	        
	        if (!isOpen) {
	            Logger.log("[CircuitBreaker] Circuit is CLOSED - allowing request", 
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	            return true;
	        }
	        
	        long timeSinceLastFailure = System.currentTimeMillis() - lastFailureTime;
	        Logger.log("[CircuitBreaker] Time since last failure: " + timeSinceLastFailure + "ms (threshold: 60000ms)",
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        
	        if (timeSinceLastFailure > 60000L) {
	            Logger.log("[CircuitBreaker] 60 seconds passed - RESETTING circuit breaker",
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	            reset();
	            return true;
	        }
	        
	        Logger.log("[CircuitBreaker] Circuit still OPEN - blocking request",
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	        return false;
	    }
	    
	    synchronized void recordSuccess() {
	        Logger.log("[CircuitBreaker] Recording SUCCESS - resetting circuit breaker",
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	        reset();
	    }
	    
	    synchronized void recordFailure() {
	        failureCount++;
	        lastFailureTime = System.currentTimeMillis();
	        
	        Logger.log("[CircuitBreaker] Recording FAILURE #" + failureCount + " at " + lastFailureTime,
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	        
	        if (failureCount >= 5) {
	            isOpen = true;
	            Logger.log("[CircuitBreaker] THRESHOLD REACHED - Opening circuit breaker (failureCount: " + failureCount + ")",
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.ERROR, null);
	        }
	    }
	    
	    private void reset() {
	        Logger.log("[CircuitBreaker] RESET - Before: failureCount=" + failureCount + ", isOpen=" + isOpen,
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        failureCount = 0;
	        isOpen = false;
	        Logger.log("[CircuitBreaker] RESET - After: failureCount=0, isOpen=false",
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	    }
	}

	public Map getAccessToken(EquitasIntegrationRequestDTO requestDto, String callingApi) {
	    String apiname = "GET_ACCESS_TOKEN";      
	    String groupId = requestDto.getGroupId();
	    String cacheKey = groupId + "_" + apiname;
	    Map respResult = new HashMap();
	    long startTime = System.currentTimeMillis();
	    
	    Logger.log("[" + callingApi + "] ========== TOKEN REQUEST STARTED ==========", 
	              "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	    Logger.log("[" + callingApi + "] Request parameters - GroupId: " + groupId + ", CacheKey: " + cacheKey,
	              "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	    
	    // Validation
	    if (groupId == null || groupId.trim().isEmpty()) {
	        Logger.log("[" + callingApi + "] VALIDATION FAILED - GroupId is null or empty",
	                  "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	        respResult.put("status", "F");
	        respResult.put("error", "Invalid groupId");
	        respResult.put("access_token", "");
	        return respResult;
	    }
	    
	    // Auto cleanup
	    Logger.log("[" + callingApi + "] Checking auto cleanup requirement",
	              "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	    autoCleanupTokenCache();
	    
	    // LAYER 1: Check memory cache
	    Logger.log("[" + callingApi + "] LAYER 1: Checking memory cache for key: " + cacheKey,
	              "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	    
	    TokenCache cachedToken = TOKEN_CACHE.get(cacheKey);
	    
	    if (cachedToken != null) {
	        Logger.log("[" + callingApi + "] Cache entry FOUND - Token: " + 
	                  (cachedToken.accessToken != null ? cachedToken.accessToken.substring(0, Math.min(10, cachedToken.accessToken.length())) + "..." : "null") +
	                  ", ExpiresAt: " + cachedToken.expiresAt + ", CreatedAt: " + new Date(cachedToken.createdAt),
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        if (cachedToken.isValid()) {
	            long cacheHitTime = System.currentTimeMillis() - startTime;
	            Logger.log("[" + callingApi + "] CACHE HIT - Returning valid token from memory (took " + cacheHitTime + "ms)",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            respResult.put("access_token", cachedToken.accessToken);
	            respResult.put("expires_in", formatTokenDate(cachedToken.expiresAt));
	            respResult.put("status", "S");
	            return respResult;
	        } else {
	            Logger.log("[" + callingApi + "] Cache entry INVALID/EXPIRED - Proceeding to next layer",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        }
	    } else {
	        Logger.log("[" + callingApi + "] Cache entry NOT FOUND - Proceeding to acquire lock",
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	    }
	    
	    // LAYER 2: Cache miss - acquire lock
	    Logger.log("[" + callingApi + "] LAYER 2: Attempting to acquire GLOBAL_TOKEN_LOCK (timeout: 10 seconds)",
	              "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	    
	    boolean lockAcquired = false;
	    long lockStartTime = System.currentTimeMillis();
	    
	    try {
	        lockAcquired = GLOBAL_TOKEN_LOCK.tryLock(10, TimeUnit.SECONDS);
	        long lockWaitTime = System.currentTimeMillis() - lockStartTime;
	        
	        if (!lockAcquired) {
	            Logger.log("[" + callingApi + "] LOCK ACQUISITION FAILED - Timeout after " + lockWaitTime + "ms",
	                      "EquitlasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            respResult.put("status", "F");
	            respResult.put("error", "Service busy");
	            respResult.put("access_token", "");
	            return respResult;
	        }
	        
	        Logger.log("[" + callingApi + "] LOCK ACQUIRED successfully in " + lockWaitTime + "ms",
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        
	        // LAYER 3: Double-check cache
	        Logger.log("[" + callingApi + "] LAYER 3: Double-checking cache after lock acquisition",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        cachedToken = TOKEN_CACHE.get(cacheKey);
	        if (cachedToken != null && cachedToken.isValid()) {
	            long doubleCheckTime = System.currentTimeMillis() - startTime;
	            Logger.log("[" + callingApi + "] TOKEN FOUND in double-check - Another thread updated cache (took " + doubleCheckTime + "ms)",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            respResult.put("access_token", cachedToken.accessToken);
	            respResult.put("expires_in", formatTokenDate(cachedToken.expiresAt));
	            respResult.put("status", "S");
	            return respResult;
	        }
	        
	        Logger.log("[" + callingApi + "] Double-check FAILED - Cache still empty/invalid",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        // LAYER 4: Check database
	        Logger.log("[" + callingApi + "] LAYER 4: Querying database for token",
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        
	        ArrayList tokenValues = new ArrayList();
	        tokenValues.add(groupId);
	        tokenValues.add(apiname);
	        
	        long dbStartTime = System.currentTimeMillis();
	        ArrayList tokenResult = controller.getEquitasTokenFromDB(tokenValues);
	        long dbQueryTime = System.currentTimeMillis() - dbStartTime;
	        
	        Logger.log("[" + callingApi + "] Database query completed in " + dbQueryTime + "ms - Result size: " + 
	                  (tokenResult != null ? tokenResult.size() : 0),
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        if (tokenResult != null && !tokenResult.isEmpty()) {
	            Logger.log("[" + callingApi + "] Database result found - Parsing token data",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            Object[] row = (Object[]) tokenResult.get(0);
	            String dbToken = row[2] != null ? row[2].toString().trim() : null;
	            Object expiryObj = row[3];
	            
	            Logger.log("[" + callingApi + "] DB Token: " + (dbToken != null ? dbToken.substring(0, Math.min(10, dbToken.length())) + "..." : "null") +
	                      ", ExpiryObj: " + expiryObj + " (type: " + (expiryObj != null ? expiryObj.getClass().getSimpleName() : "null") + ")",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            if (dbToken != null && !dbToken.isEmpty() && expiryObj != null) {
	                Date expiresAt = convertToDate(expiryObj);
	                
	                Logger.log("[" + callingApi + "] Converted expiry date: " + expiresAt,
	                          "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	                
	                if (expiresAt != null) {
	                    Date now = new Date();
	                    Calendar cal = Calendar.getInstance();
	                    cal.setTime(now);
	                    cal.add(Calendar.MINUTE, 5);
	                    Date bufferTime = cal.getTime();
	                    
	                    Logger.log("[" + callingApi + "] Expiry validation - Now: " + now + 
	                              ", BufferTime: " + bufferTime + ", ExpiresAt: " + expiresAt,
	                              "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	                    
	                    if (expiresAt.after(bufferTime)) {
	                        Logger.log("[" + callingApi + "] VALID TOKEN from DB - Caching and returning",
	                                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	                        TOKEN_CACHE.put(cacheKey, new TokenCache(dbToken, expiresAt));
	                        respResult.put("access_token", dbToken);
	                        respResult.put("expires_in", formatTokenDate(expiresAt));
	                        respResult.put("status", "S");
	                        return respResult;
	                    } else {
	                        Logger.log("[" + callingApi + "] DB token EXPIRED - Will generate new token",
	                                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	                    }
	                } else {
	                    Logger.log("[" + callingApi + "] Failed to convert expiry date - Skipping DB token",
	                              "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	                }
	            } else {
	                Logger.log("[" + callingApi + "] DB token or expiry is null/empty - Token: " + 
	                          (dbToken != null) + ", Expiry: " + (expiryObj != null),
	                          "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            }
	        } else {
	            Logger.log("[" + callingApi + "] No token found in database",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        }
	        
	        // LAYER 5: Circuit breaker check
	        Logger.log("[" + callingApi + "] LAYER 5: Checking circuit breaker status",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        CircuitBreaker breaker = CIRCUIT_BREAKERS.get(cacheKey);
	        if (breaker == null) {
	            Logger.log("[" + callingApi + "] No circuit breaker found - Creating new one",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            breaker = new CircuitBreaker();
	            CircuitBreaker existing = CIRCUIT_BREAKERS.putIfAbsent(cacheKey, breaker);
	            if (existing != null) {
	                breaker = existing;
	                Logger.log("[" + callingApi + "] Another thread created breaker - Using existing one",
	                          "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            }
	        }
	        
	        if (!breaker.allowRequest()) {
	            Logger.log("[" + callingApi + "] CIRCUIT BREAKER OPEN - Request blocked",
	                      "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            respResult.put("status", "F");
	            respResult.put("error", "Service temporarily unavailable");
	            respResult.put("access_token", "");
	            return respResult;
	        }
	        
	        Logger.log("[" + callingApi + "] Circuit breaker allows request - Proceeding",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        // LAYER 6: Generate new token
	        Logger.log("[" + callingApi + "] LAYER 6: Generating NEW ACCESS TOKEN from API",
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        
	        long tokenGenStartTime = System.currentTimeMillis();
	        respResult = generateNewAccessToken(requestDto, apiname, callingApi);
	        long tokenGenTime = System.currentTimeMillis() - tokenGenStartTime;
	        
	        Logger.log("[" + callingApi + "] Token generation completed in " + tokenGenTime + "ms - Status: " + respResult.get("status"),
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        
	        if ("S".equals(respResult.get("status"))) {
	            Logger.log("[" + callingApi + "] Token generation SUCCESSFUL - Recording success in circuit breaker",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            breaker.recordSuccess();
	            
	            String token = (String) respResult.get("access_token");
	            String expiryStr = (String) respResult.get("expires_in");
	            
	            Logger.log("[" + callingApi + "] New token details - Token length: " + 
	                      (token != null ? token.length() : 0) + ", Expiry: " + expiryStr,
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            if (token != null && !token.isEmpty() && expiryStr != null) {
	                try {
	                    Date expiry = parseTokenDate(expiryStr);
	                    Logger.log("[" + callingApi + "] Caching new token - Expiry date: " + expiry,
	                              "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	                    TOKEN_CACHE.put(cacheKey, new TokenCache(token, expiry));
	                    Logger.log("[" + callingApi + "]  Token successfully cached in memory",
	                              "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	                } catch (Exception e) {
	                    Logger.log("[" + callingApi + "] Cache update FAILED - " + e.getMessage(),
	                              "EquitasIntegrations.java", apiname, e, Logger.ERROR, groupId);
	                }
	            } else {
	                Logger.log("[" + callingApi + "] Cannot cache - Token or expiry is null/empty",
	                          "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            }
	        } else {
	            Logger.log("[" + callingApi + "] Token generation FAILED - Recording failure in circuit breaker",
	                      "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            breaker.recordFailure();
	        }
	        
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	        Logger.log("[" + callingApi + "] Thread INTERRUPTED during lock acquisition",
	                  "EquitasIntegrations.java", apiname, e, Logger.ERROR, groupId);
	        respResult.put("status", "F");
	        respResult.put("error", "Request interrupted");
	        respResult.put("access_token", "");
	    } catch (Exception e) {
	        Logger.log("[" + callingApi + "] UNEXPECTED ERROR in getAccessToken - " + e.getMessage(),
	                  "EquitasIntegrations.java", apiname, e, Logger.CRITICAL, groupId);
	        respResult.put("status", "F");
	        respResult.put("error", "Token retrieval failed");
	        respResult.put("access_token", "");
	    } finally {
	        if (lockAcquired) {
	            Logger.log("[" + callingApi + "] Releasing GLOBAL_TOKEN_LOCK",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            GLOBAL_TOKEN_LOCK.unlock();
	            Logger.log("[" + callingApi + "] Lock released successfully",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        }
	        
	        long totalTime = System.currentTimeMillis() - startTime;
	        Logger.log("[" + callingApi + "] ========== TOKEN REQUEST COMPLETED in " + totalTime + "ms ==========",
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	    }
	    
	    return respResult;
	}

	private Map generateNewAccessToken(EquitasIntegrationRequestDTO requestDto, String apiname, String callingApi) {
	    Map respResult = new HashMap();
	    String res = "";
	    String status = "F";
	    String groupId = requestDto.getGroupId();
	    Date now = new Date();
	    long startTime = System.currentTimeMillis();
	    
	    Logger.log("[" + callingApi + "] ========== GENERATE NEW TOKEN STARTED ==========",
	              "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	    
	    try {
	        Logger.log("[" + callingApi + "] Step 1: Creating APIHandler instance",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
	        api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	        
	        Logger.log("[" + callingApi + "] Step 2: Integration details retrieved - IntgCallFlag: " + api.getIntgCallFlag(),
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        if (!"Y".equals(api.getIntgCallFlag())) {
	            Logger.log("[" + callingApi + "] Integration DISABLED - IntgCallFlag is not 'Y'",
	                      "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            respResult.put("status", "F");
	            respResult.put("error", "Integration disabled");
	            respResult.put("access_token", "");
	            return respResult;
	        }
	        
	        Logger.log("[" + callingApi + "] Step 3: Fetching configuration properties",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        String readTimeOut = getPropVal(groupId, readTimedOut);
	        String connectionTimeOut = getPropVal(groupId, connectionTimedOut);
	        String userName = getPropVal(groupId, "userName");
	        String password = getPropVal(groupId, "password");
	        String grantType = getPropVal(groupId, "grantType");
	        
	        Logger.log("[" + callingApi + "] Config - ReadTimeout: " + readTimeOut + 
	                  ", ConnectionTimeout: " + connectionTimeOut + ", Username: " + userName + 
	                  ", GrantType: " + grantType,
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        Logger.log("[" + callingApi + "] Step 4: Setting up API request parameters",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        api.setReqMethod("POST");
	        api.setPostQueryParamFlag(false);
	        int connTimeout = Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut);
	        int readTimeout = Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut);
	        api.setConnectionTimeOut(connTimeout);
	        api.setReadTimeOut(readTimeout);
	        
	        Logger.log("[" + callingApi + "] Timeouts set - Connection: " + connTimeout + "ms, Read: " + readTimeout + "ms",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        String apiUrl = java.text.MessageFormat.format(api.getApiUrl(), getPropVal(groupId, apiBaseUrl), grantType);
	        api.setApiUrl(apiUrl);
	        
	        Logger.log("[" + callingApi + "] API URL: " + apiUrl,
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        
	        Logger.log("[" + callingApi + "] Step 5: Creating Basic Auth header",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        String userCredentials = userName + ":" + password;
	        Base64Coder base64 = new Base64Coder();
	        String basicAuth = new String(base64.encodeString(userCredentials));
	        
	        HashMap reqPropertyMap = new HashMap();
	        reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
	        reqPropertyMap.put("Authorization", "Basic " + basicAuth);
	        api.setReqPropertyMap(reqPropertyMap);
	        
	        Logger.log("[" + callingApi + "] Headers configured - Content-Type and Authorization set",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
	        
	        Logger.log("[" + callingApi + "] Step 6: Deleting old token from database",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        ArrayList delData = new ArrayList();
	        delData.add(groupId);
	        delData.add(apiname);
	        
	        try {
	            intgCntrl.deleteAccessTokenData(delData);
	            Logger.log("[" + callingApi + "] Old token deleted successfully",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        } catch (Exception e) {
	            Logger.log("[" + callingApi + "] Delete old token error (non-critical): " + e.getMessage(),
	                      "EquitasIntegrations.java", apiname, e, Logger.INFO, groupId);
	        }
	        
	        Logger.log("[" + callingApi + "] Step 7: Inserting API call details",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        ArrayList insData = new ArrayList(); 
	        insData.add(groupId);
	        insData.add(requestDto.getUserId() != null ? requestDto.getUserId() : "SYSTEM");
	        insData.add(apiname);
	        insData.add(api.getApiUrl());
	        insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
	        
	        int insertResult = -1;
	        try {
	            insertResult = intgCntrl.insertEquitasApiDetails(insData);
	            Logger.log("[" + callingApi + "] API details inserted - Insert result: " + insertResult,
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        } catch (Exception e) {
	            Logger.log("[" + callingApi + "] Insert API details error (non-critical): " + e.getMessage(),
	                      "EquitasIntegrations.java", apiname, e, Logger.INFO, groupId);
	        }
	        
	        Logger.log("[" + callingApi + "] Step 8: Checking StopFlag",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        if ("N".equals(api.getStopFlag())) {
	            Logger.log("[" + callingApi + "] StopFlag is 'N' - Proceeding with API call",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            
	            long apiCallStart = System.currentTimeMillis();
	            res = api.executeApi();
	            long apiCallTime = System.currentTimeMillis() - apiCallStart;
	            
	            Logger.log("[" + callingApi + "] API call completed in " + apiCallTime + "ms - Response length: " + 
	                      (res != null ? res.length() : 0),
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	        } else {
	            Logger.log("[" + callingApi + "] StopFlag is NOT 'N' (value: " + api.getStopFlag() + ") - Service unavailable",
	                      "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            respResult.put("status", "F");
	            respResult.put("error", "Service unavailable");
	            respResult.put("access_token", "");
	            return respResult;
	        }
	        
	        Logger.log("[" + callingApi + "] Step 9: Validating API response",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        if (res == null || res.trim().isEmpty()) {
	            Logger.log("[" + callingApi + "]  API response is NULL or EMPTY",
	                      "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            respResult.put("status", "F");
	            respResult.put("error", "Empty API response");
	            respResult.put("access_token", "");
	            return respResult;
	        }
	        
	        Logger.log("[" + callingApi + "] API Response (first 200 chars): " + 
	                  res.substring(0, Math.min(200, res.length())),
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        Logger.log("[" + callingApi + "] Step 10: Parsing JSON response",
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = 
	            new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
	        
	        ArrayList reqData = new ArrayList();
	        reqData.add(res);
	        Map resultHM = trjsonp.readJSONRequestData(reqData);
	        
	        Logger.log("[" + callingApi + "] JSON parsed - Contains 'access_token': " + res.contains("access_token"),
	                  "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	        
	        if (res.contains("access_token")) {
	            Logger.log("[" + callingApi + "] Access token found in response - Processing",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            
	            status = "S";
	            String access_token = resultHM.get("access_token") == null ? "" : resultHM.get("access_token").toString();
	            String expires_in_seconds = resultHM.get("expires_in") == null ? "" : resultHM.get("expires_in").toString();
	            
	            Logger.log("[" + callingApi + "] Extracted - Token length: " + access_token.length() + 
	                      ", Expires in: " + expires_in_seconds + " seconds",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            if (access_token.isEmpty()) {
	                Logger.log("[" + callingApi + "]  Access token is EMPTY in response",
	                          "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	                respResult.put("status", "F");
	                respResult.put("error", "Invalid token received");
	                respResult.put("access_token", "");
	                return respResult;
	            }
	            
	            Logger.log("[" + callingApi + "] Step 11: Calculating token expiry",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            long tokenExpiryHours = 24;
	            try {
	                if (expires_in_seconds != null && !expires_in_seconds.trim().isEmpty()) {
	                    long tokenExpirySeconds = Long.parseLong(expires_in_seconds.trim());
	                    tokenExpiryHours = tokenExpirySeconds / 3600;
	                    if (tokenExpiryHours <= 0) {
	                        Logger.log("[" + callingApi + "] Calculated expiry hours is <=0, using default 24 hours",
	                                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	                        tokenExpiryHours = 24;
	                    }
	                    
	                    Logger.log("[" + callingApi + "] Expiry calculation - Seconds: " + tokenExpirySeconds + 
	                              ", Hours: " + tokenExpiryHours,
	                              "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	                }
	            } catch (Exception e) {
	                Logger.log("[" + callingApi + "] Failed to parse expires_in, using default 24h - Error: " + e.getMessage(),
	                          "EquitasIntegrations.java", apiname, e, Logger.INFO, groupId);
	            }
	            
	            Calendar cal = Calendar.getInstance();
	            cal.setTime(now);
	            cal.add(Calendar.HOUR, (int)tokenExpiryHours);
	            Date newExpiry = cal.getTime();
	            String formattedExpiry = formatTokenDate(newExpiry);
	            
	            Logger.log("[" + callingApi + "] Token expiry calculated - Current: " + now + 
	                      ", Expiry: " + newExpiry + " (" + formattedExpiry + ")",
	                      "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            
	            respResult.put("access_token", access_token);
	            respResult.put("expires_in", formattedExpiry);
	            respResult.put("status", "S");
	            
	            Logger.log("[" + callingApi + "] Step 12: Saving token to database",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            ArrayList updData = new ArrayList();
	            updData.add(groupId);
	            updData.add(apiname);
	            updData.add(access_token);
	            updData.add(formattedExpiry);
	            updData.add("SYSTEM");
	            
	            try {
	                controller.updateAccessTokenInDB(updData);
	                Logger.log("[" + callingApi + "] Token saved to database successfully",
	                          "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	            } catch (Exception e) {
	                Logger.log("[" + callingApi + "] Database save FAILED - " + e.getMessage(),
	                          "EquitasIntegrations.java", apiname, e, Logger.ERROR, groupId);
	            }
	            
	            Logger.log("[" + callingApi + "] Step 13: Updating API call audit details",
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            
	            insData.add("" + insertResult);
	            insData.add(res);
	            insData.add(status);
	            insData.add(access_token);
	            insData.add(expires_in_seconds);
	            insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());
	            
	            try {
	                intgCntrl.updateEquitasApiDetails(insData);
	                Logger.log("[" + callingApi + "] API audit details updated successfully",
	                          "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            } catch (Exception e) {
	                Logger.log("[" + callingApi + "] API audit update error (non-critical): " + e.getMessage(),
	                          "EquitasIntegrations.java", apiname, e, Logger.INFO, groupId);
	            }
	            
	        } else {
	            String error = resultHM.get("Error") == null ? "Unknown error" : resultHM.get("Error").toString();
	            Logger.log("[" + callingApi + "] API returned ERROR - " + error,
	                      "EquitasIntegrations.java", apiname, null, Logger.ERROR, groupId);
	            Logger.log("[" + callingApi + "] Full response: " + res,
	                      "EquitasIntegrations.java", apiname, null, Logger.DEBUG, groupId);
	            respResult.put("error", error);
	            respResult.put("status", "F");
	            respResult.put("access_token", "");
	        }
	        
	        respResult.put("status", status);
	        
	    } catch (Exception e) {
	        Logger.log("[" + callingApi + "] CRITICAL ERROR in token generation - " + e.getMessage(),
	                  "EquitasIntegrations.java", apiname, e, Logger.CRITICAL, groupId);
	       
	        respResult.put("status", "F");
	        respResult.put("error", "Token generation failed");
	        respResult.put("access_token", "");
	    } finally {
	        long totalTime = System.currentTimeMillis() - startTime;
	        Logger.log("[" + callingApi + "] ========== GENERATE NEW TOKEN COMPLETED in " + totalTime + "ms - Status: " + status + " ==========",
	                  "EquitasIntegrations.java", apiname, null, Logger.INFO, groupId);
	    }
	    
	    return respResult;
	}

	// Helper methods
	private void autoCleanupTokenCache() {
	    long now = System.currentTimeMillis();
	    
	    if (now - lastCleanupTime > 3600000L) {
	        Logger.log("[AutoCleanup] Cleanup check triggered - Last cleanup: " + new Date(lastCleanupTime),
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        
	        synchronized (EquitasIntegrations.class) {
	            if (now - lastCleanupTime > 3600000L) {
	                Logger.log("[AutoCleanup] Starting token cache cleanup - Cache size before: " + TOKEN_CACHE.size(),
	                          "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	                
	                long cleanupStart = System.currentTimeMillis();
	                cleanupExpiredTokens();
	                long cleanupTime = System.currentTimeMillis() - cleanupStart;
	                
	                lastCleanupTime = now;
	                
	                Logger.log("[AutoCleanup] Cleanup completed in " + cleanupTime + "ms - Cache size after: " + TOKEN_CACHE.size(),
	                          "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	            }
	        }
	    }
	}

	private static void cleanupExpiredTokens() {
	    try {
	        Date now = new Date();
	        int removedCount = 0;
	        int totalCount = TOKEN_CACHE.size();
	        
	        Logger.log("[CleanupExpired] Starting cleanup - Current time: " + now + ", Total tokens: " + totalCount,
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        
	        Iterator<Map.Entry<String, TokenCache>> iterator = TOKEN_CACHE.entrySet().iterator();
	        while (iterator.hasNext()) {
	            Map.Entry<String, TokenCache> entry = iterator.next();
	            if (entry.getValue().expiresAt.before(now)) {
	                Logger.log("[CleanupExpired] Removing expired token - Key: " + entry.getKey() + 
	                          ", Expired at: " + entry.getValue().expiresAt,
	                          "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	                iterator.remove();
	                removedCount++;
	            }
	        }
	        
	        Logger.log("[CleanupExpired] Cleanup complete - Removed: " + removedCount + "/" + totalCount + " tokens",
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.INFO, null);
	        
	    } catch (Exception e) {
	        Logger.log("[CleanupExpired] Cleanup failed silently - " + e.getMessage(),
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", e, Logger.INFO, null);
	    }
	}

	private String formatTokenDate(Date date) {
	    synchronized (TOKEN_DATE_FORMAT) {
	        // Oracle format: 2026-02-08T10:18:59.123456
	        SimpleDateFormat oracleFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
	        String formatted = oracleFormat.format(date);
	        Logger.log("[DateFormat] Formatted date: " + date + " " + formatted,
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        return formatted;
	    }
	}
	private Date parseTokenDate(String dateStr) throws ParseException {
	    synchronized (TOKEN_DATE_FORMAT) {
	        try {
	            Date parsed = TOKEN_DATE_FORMAT.parse(dateStr);
	            Logger.log("[DateParse] Parsed date string: " + dateStr + " " + parsed,
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	            return parsed;
	        } catch (ParseException e) {
	            Logger.log("[DateParse] Failed to parse date: " + dateStr + " - " + e.getMessage(),
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", e, Logger.ERROR, null);
	            throw e;
	        }
	    }
	}
	private Date convertToDate(Object expiryObj) {
	    try {
	        Logger.log("[ConvertToDate] Converting object - Type: " + 
	                  (expiryObj != null ? expiryObj.getClass().getName() : "null") + 
	                  ", Value: '" + expiryObj + "'",
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	        
	        Date result = null;
	        if (expiryObj instanceof java.sql.Timestamp) {
	            result = new Date(((java.sql.Timestamp) expiryObj).getTime());
	            Logger.log("[ConvertToDate] Converted from Timestamp: " + result,
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	            return result;
	        } 
	        
	        // Already Date
	        if (expiryObj instanceof Date) {
	            result = (Date) expiryObj;
	            Logger.log("[ConvertToDate] Already a Date: " + result,
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	            return result;
	        }
	        
	        // String format - try multiple formats
	        if (expiryObj instanceof String) {
	            String dateStr = expiryObj.toString().trim();
	            
	            
	            SimpleDateFormat[] formats = {
	                // Oracle default timestamp to_char formats
	                new SimpleDateFormat("dd-MM-yy hh:mm:ss.SSSSSSSSS a"),   // 09-02-26 12:40:02.916000000 PM
	                new SimpleDateFormat("dd-MM-yy hh:mm:ss.SSS a"),         // 09-02-26 12:40:02.916 PM
	                new SimpleDateFormat("dd-MM-yy hh:mm:ss a"),             // 09-02-26 12:40:02 PM
	               
	                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"),    // 2026-02-08T10:18:59.123456
	                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS"),       
	                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"),           
	                
	                // Standard formats
	                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS"),         // 2026-02-08 10:18:59.123
	                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"),             // 2026-02-08 10:18:59
	                new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS"),         
	                new SimpleDateFormat("dd-MM-yyyy HH:mm:ss"),             
	            };
	            
	            for (SimpleDateFormat format : formats) {
	                try {
	                    result = format.parse(dateStr);
	                    Logger.log("[ConvertToDate] Parsed with format '" + format.toPattern() + "': " + result,
	                              "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	                    return result;
	                } catch (ParseException pe) {
	                    // Log which format failed and try next
	                    Logger.log("[ConvertToDate] Format '" + format.toPattern() + "' FAILED for: '" + dateStr + "'",
	                              "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.DEBUG, null);
	                }
	            }
	            
	            // If all formats fail
	            Logger.log("[ConvertToDate] All formats FAILED for string: '" + dateStr + "'",
	                      "EquitasIntegrations.java", "GET_ACCESS_TOKEN", null, Logger.ERROR, null);
	        }
	        
	        return null;
	        
	    } catch (Exception e) {
	        Logger.log("[ConvertToDate] Conversion FAILED - " + e.getMessage(),
	                  "EquitasIntegrations.java", "GET_ACCESS_TOKEN", e, Logger.ERROR, null);
	        return null;
	    }
	}
	public Map<String, String> getAccessTokenTemp(EquitasIntegrationRequestDTO requestDto) 
	{
		String apiname = "GET_ACCESS_TOKEN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", grantType = "", expires_in = "";
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		String access_token="";
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Map<String, String> respResult = new HashMap<String, String>();
		
		Logger.log("\n start api calling : " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());
		
		LocalDateTime now = LocalDateTime.now();
        String groupId = requestDto.getGroupId();

        try {
            ArrayList<String> tokenValues = new ArrayList<>();
            tokenValues.add(groupId);
            tokenValues.add("GET_ACCESS_TOKEN");

            ArrayList tokenResult = controller.getEquitasTokenFromDB(tokenValues);
    		Logger.log("\n tokenResult from DB : " + tokenResult.size() + "\n apiname : " + apiname, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());
    		Logger.log("\n getIntgCallFlag : " + api.getIntgCallFlag() + "\n apiname : " + apiname, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());

    		if (tokenResult == null || tokenResult.isEmpty()) 
    		{
    		    Logger.log("\n 1st time access Token call if db null  : " + tokenResult.size() + "\n apiname : " + apiname, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());

            	if("Y".equals(api.getIntgCallFlag()))
        		{
        			api.setReqMethod("POST");
        			api.setPostQueryParamFlag(false);
        	
        			try
        			{
        				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
        				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
        				userName 			= getPropVal(requestDto.getGroupId(),"userName");
        				password 			= getPropVal(requestDto.getGroupId(),"password");
        				grantType 			= getPropVal(requestDto.getGroupId(),"grantType");
        			}
        			catch (Throwable t) 
        			{
        				Logger.log("Error while getting prop values : ", "EquitasIntegrations.java", apiname, t, Logger.CRITICAL, requestDto.getGroupId());
        			}
        			
        			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n grantType : " + grantType,"EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
        			
        			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
        			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
        			
        			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),grantType));
        			
        			String userCredentials = userName + ":" + password;
        			
        			Base64Coder base64 = new Base64Coder();
        			String basicAuth = new String(base64.encodeString(userCredentials));
        			
        			Logger.log("basicAuth :" + basicAuth+":", "EquitasIntegrations.java", logname, null, Logger.CONF,requestDto.getGroupId());
        			
        			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
        			
        			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
        			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
        			
        			api.setReqPropertyMap(reqPropertyMap);	
        			
        			Logger.log("getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
        				
        			int insertResult = -1;
        			
        			ArrayList<String> insData = new ArrayList<String>();
        			
        			insData.add(requestDto.getGroupId());	//0 groupId
        			insData.add(apiname);					//2 apiName

        			EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
        			
        			try
        			{
        				insertResult = intgCntrl.deleteAccessTokenData(insData);
        			}
        			catch(Throwable t)
        			{
        				Logger.log("Error while calling deleteAccessTokenData tfData : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
        			}
        			
        			insertResult = -1;
        			
        			insData = new ArrayList<String>();
        			
        			insData.add(requestDto.getGroupId());	//0 groupId
        			insData.add(requestDto.getUserId());	//1 userId
        			insData.add(apiname);					//2 apiName
        			insData.add(api.getApiUrl());			//3 request
        			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

        			intgCntrl = new EquitasIntegrationsController();
        			
        			try
        			{
        				insertResult = intgCntrl.insertEquitasApiDetails(insData);
        			}
        			catch(Throwable t)
        			{
        				Logger.log("Error while calling insertEquitasApiDetails tfData : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
        			}
        			
//        			if(insertResult > 0)
//        			{
        				if("N".equals(api.getStopFlag()))
        				{
        					res = api.executeApi();
        				}
        				else
        				{
        					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());	
        				}
//        			}
        			
        			Logger.log("res :" + res, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
        			
        			if(!"".equals(res))
        			{
        				try
        				{
        					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
        					
        					ArrayList<String> reqData = new ArrayList<String>();
        					
        					reqData.add(res);						
        					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
        										
        					if(res.contains("access_token"))
        					{		
        						status = "S";
        						access_token = resultHM.get("access_token") == null ? "" :resultHM.get("access_token");				
        						expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
        						
        						respResult.put("access_token", access_token);
        						respResult.put("expires_in", expires_in);
        						
        				        String tokenExpiryTimeStr = String.valueOf(expires_in); // seconds as string
        				        long tokenExpiryHours = 24; 

        				        try {
        				            if (tokenExpiryTimeStr != null && !tokenExpiryTimeStr.trim().isEmpty()) {
        				                long tokenExpirySeconds = Long.parseLong(tokenExpiryTimeStr.trim());
        				                tokenExpiryHours = tokenExpirySeconds / 3600; // seconds--hours
        				            }
        				        } catch (Exception e) {
        				            Logger.log("Invalid tokenExpiryTime value: " + tokenExpiryTimeStr + ", using default 24 hours",
        				                    "TokenManagerDB.java", "getToken",e, Logger.ERROR, requestDto.getGroupId());
        				        }
        				        LocalDateTime newExpiry = now.plusHours(tokenExpiryHours);
        				        try {
        				            String formattedExpiry = newExpiry.format(FLEXIBLE_FORMATTER);

        				            ArrayList<String> updData = new ArrayList<>();
        				            updData.add(groupId);
        				            updData.add("GET_ACCESS_TOKEN");
        				            updData.add(access_token);
        				            updData.add(formattedExpiry);
        				            updData.add("SYSTEM");

        				            controller.updateAccessTokenInDB(updData);

        				        } catch (Exception e) {
        				           
        				            Logger.log("Token generated but DB update failed","TokenManagerDB.java", "getToken",e, Logger.ERROR, groupId);
        				        }
        						
        					}
        					else
        					{
        						String error = resultHM.get("Error") == null ? "" :resultHM.get("Error");
        						respResult.put("error", error);
        					}	
        				}
        				catch(Throwable t)
        				{
        					Logger.log("Error in parsing response : " + res, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
        				}
        				
        				respResult.put("status", status);
        				
        				int updateResult = -1;
        				
        				if(null != res && !"".equals(res))
        				{
        					insData.add(""+insertResult);	//5
        					insData.add(res);				//6
        					insData.add(status);			//7
        					insData.add((String)respResult.get("access_token") == null ? "" : (String)respResult.get("access_token"));	//8 access_token			
        					insData.add(expires_in);		//9 expires_in
        					insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	
        	
        					try
        					{
        						updateResult = intgCntrl.updateEquitasApiDetails(insData);
        					}
        					catch(Throwable t)
        					{
        						Logger.log("Error while calling updateEquitasApiDetails tfData : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
        					}
        				}
        			}			
        		}		

        		Logger.log("respResult :" + respResult, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());	
            	
            }
            else {
    		    Logger.log("\n inside else of access token start  : " + tokenResult.size() + "\n apiname : " + apiname, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());

                Object[] row = (Object[]) tokenResult.get(0);
                String dbToken = row[2] != null ? row[2].toString() : null;
                String expiryStr = row[3] != null ? row[3].toString().trim() : null;
    		    Logger.log("\n dbTokent  : " + dbToken + "\n expiryStr : " + expiryStr, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());

                if (dbToken != null && expiryStr != null) {

                    try {
                        LocalDateTime expiresAt = LocalDateTime.parse(expiryStr, FLEXIBLE_FORMATTER);

                        if (expiresAt.isAfter(now)) {
                            Logger.log("Using valid access token from DB","TokenManagerDB.java", "getToken",null, Logger.INFO, groupId);
                           	
        					respResult.put("access_token", dbToken);
        					respResult.put("expires_in", expiryStr);
        					respResult.put("status", "S");  
        					                            
                        }else {
                            Logger.log("token expires_in generating new token","TokenManagerDB.java", "getToken",null, Logger.INFO, groupId);

                        	if("Y".equals(api.getIntgCallFlag()))
                    		{
                    			api.setReqMethod("POST");
                    			api.setPostQueryParamFlag(false);
                    	
                    			try
                    			{
                    				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
                    				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
                    				userName 			= getPropVal(requestDto.getGroupId(),"userName");
                    				password 			= getPropVal(requestDto.getGroupId(),"password");
                    				grantType 			= getPropVal(requestDto.getGroupId(),"grantType");
                    			}
                    			catch (Throwable t) 
                    			{
                    				Logger.log("Error while getting prop values : ", "EquitasIntegrations.java", apiname, t, Logger.CRITICAL, requestDto.getGroupId());
                    			}
                    			
                    			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n grantType : " + grantType,"EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
                    			
                    			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
                    			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
                    			
                    			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),grantType));
                    			
                    			String userCredentials = userName + ":" + password;
                    			
                    			Base64Coder base64 = new Base64Coder();
                    			String basicAuth = new String(base64.encodeString(userCredentials));
                    			
                    			Logger.log("basicAuth :" + basicAuth+":", "EquitasIntegrations.java", logname, null, Logger.CONF,requestDto.getGroupId());
                    			
                    			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
                    			
                    			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
                    			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
                    			
                    			api.setReqPropertyMap(reqPropertyMap);	
                    			
                    			Logger.log("getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
                    				
                    			int insertResult = -1;
                    			
                    			ArrayList<String> insData = new ArrayList<String>();
                    			
                    			insData.add(requestDto.getGroupId());	//0 groupId
                    			insData.add(apiname);					//2 apiName

                    			EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
                    			
                    			try
                    			{
                    				insertResult = intgCntrl.deleteAccessTokenData(insData);
                    			}
                    			catch(Throwable t)
                    			{
                    				Logger.log("Error while calling deleteAccessTokenData tfData : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
                    			}
                    			
                    			insertResult = -1;
                    			
                    			insData = new ArrayList<String>();
                    			
                    			insData.add(requestDto.getGroupId());	//0 groupId
                    			insData.add(requestDto.getUserId());	//1 userId
                    			insData.add(apiname);					//2 apiName
                    			insData.add(api.getApiUrl());			//3 request
                    			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

                    			intgCntrl = new EquitasIntegrationsController();
                    			
                    			try
                    			{
                    				insertResult = intgCntrl.insertEquitasApiDetails(insData);
                    			}
                    			catch(Throwable t)
                    			{
                    				Logger.log("Error while calling insertEquitasApiDetails tfData : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
                    			}
                    			
//                    			if(insertResult > 0)
//                    			{
                    				if("N".equals(api.getStopFlag()))
                    				{
                    					res = api.executeApi();
                    				}
                    				else
                    				{
                    					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());	
                    				}
//                    			}
                    			
                    			Logger.log("res :" + res, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
                    			
                    			if(!"".equals(res))
                    			{
                    				try
                    				{
                    					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
                    					
                    					ArrayList<String> reqData = new ArrayList<String>();
                    					
                    					reqData.add(res);						
                    					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
                    										
                    					if(res.contains("access_token"))
                    					{		
                    						status = "S";
                    						access_token = resultHM.get("access_token") == null ? "" :resultHM.get("access_token");				
                    						expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
                    						
                    						respResult.put("access_token", access_token);
                    						respResult.put("expires_in", expires_in);
                    						
                    						String tokenExpiryTimeStr = String.valueOf(expires_in); // seconds as string
                     				        long tokenExpiryHours = 24; 

                     				        try {
                     				            if (tokenExpiryTimeStr != null && !tokenExpiryTimeStr.trim().isEmpty()) {
                     				                long tokenExpirySeconds = Long.parseLong(tokenExpiryTimeStr.trim());
                     				                tokenExpiryHours = tokenExpirySeconds / 3600; // seconds--hours
                     				            }
                     				        } catch (Exception e) {
                     				            Logger.log("Invalid tokenExpiryTime value: " + tokenExpiryTimeStr + ", using default 24 hours",
                     				                    "TokenManagerDB.java", "getToken",e, Logger.ERROR, requestDto.getGroupId());
                     				        }
                     				        LocalDateTime newExpiry = now.plusHours(tokenExpiryHours);
                     				        try {
                     				            String formattedExpiry = newExpiry.format(FLEXIBLE_FORMATTER);

                     				            ArrayList<String> updData = new ArrayList<>();
                     				            updData.add(groupId);
                     				            updData.add("GET_ACCESS_TOKEN");
                     				            updData.add(access_token);
                     				            updData.add(formattedExpiry);
                     				            updData.add("SYSTEM");

                     				            controller.updateAccessTokenInDB(updData);

                     				        } catch (Exception e) {
                     				           
                     				            Logger.log("Token generated but DB update failed","TokenManagerDB.java", "getToken",e, Logger.ERROR, groupId);
                     				        }
                    					}
                    					else
                    					{
                    						String error = resultHM.get("Error") == null ? "" :resultHM.get("Error");
                    						respResult.put("error", error);
                    					}	
                    				}
                    				catch(Throwable t)
                    				{
                    					Logger.log("Error in parsing response : " + res, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
                    				}
                    				
                    				respResult.put("status", status);
                    				
                    				int updateResult = -1;
                    				
                    				if(null != res && !"".equals(res))
                    				{
                    					insData.add(""+insertResult);	//5
                    					insData.add(res);				//6
                    					insData.add(status);			//7
                    					insData.add((String)respResult.get("access_token") == null ? "" : (String)respResult.get("access_token"));	//8 access_token			
                    					insData.add(expires_in);		//9 expires_in
                    					insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	
                    	
                    					try
                    					{
                    						updateResult = intgCntrl.updateEquitasApiDetails(insData);
                    					}
                    					catch(Throwable t)
                    					{
                    						Logger.log("Error while calling updateEquitasApiDetails tfData : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
                    					}
                    				}
                    			}			
                    		}		

                    		Logger.log("respResult :" + respResult, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());	
                        	
                        }

                    } catch (Exception e) {                       
                        Logger.log("Expiry parse failed, will generate fresh token. Expiry=" + expiryStr,"TokenManagerDB.java", "getToken",e, Logger.ERROR, groupId);
                    }
                }
                
    		    Logger.log("\n inside else of access token end  : " + tokenResult.size() + "\n apiname : " + apiname, "EquitasIntegrations.java", apiname, null, Logger.INFO,requestDto.getGroupId());

            }

        } catch (Exception e) {            
            Logger.log("token call failed, will generate fresh token","TokenManagerDB.java", "getToken",e, Logger.ERROR, groupId);
        }
        
		return respResult;
	}
	
	public HashMap<String, String> getCustomer360Integration(EquitasIntegrationRequestDTO requestDto) 
	{		
		HashMap<String,String> respMap =new HashMap<String,String>();
		
		String apiName = "FETCH_CUSTOMER_360", status = "F", readTimeOut = "", connectionTimeOut = "", branchId = "", user_Id = "", token = "", channelID = "", transactionType = "", transactionSubType = "", res = "";			
		apiName = apiName.toUpperCase();
		String userAgent = "";
		String logname = apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id				= propMap.get("userID") == null ? "" : propMap.get("userID");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				userAgent			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api Customer_360 Integration properties not found", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(channelID); //channelID
		    reqValueList.add(transactionType); //transactionType
		    reqValueList.add(transactionSubType); //transactionSubType
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //externalReferenceId
		    reqValueList.add(requestDto.getReqBranchId() == null ? "" : requestDto.getReqBranchId()); //branchID
			reqValueList.add(user_Id); //userID
			reqValueList.add(token); //token
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId()); //customerId

			api.setReqValueList(reqValueList);			
			
			Logger.log("Customer_360 Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			api.setRequestBodyData();
				
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("After insertCust360Data insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log("Customer_360 Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

				String errorMsg = "", msgHdr = "", msgBdy = "", apiStatus = "", customerResponse = "", customerAccountDetails = "", customerRelationship ="", productName ="", categoryType ="";
				
				try 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
								
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{
						String getCustomer360Rep = tempRespMap.containsKey("getCustomer360Rep") ? (String)tempRespMap.get("getCustomer360Rep") : "";
						msgHdr = tempRespMap.containsKey("msgHdr") ? (String)tempRespMap.get("msgHdr") : "";
						
						if(null != getCustomer360Rep && !"".equals(getCustomer360Rep))
						{
							reqData = new ArrayList();
							reqData.add(getCustomer360Rep);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
	
							if(tempRespMap != null)
							{
								msgHdr = tempRespMap.containsKey("msgHdr") ? (String)tempRespMap.get("msgHdr") : "";
								msgBdy = tempRespMap.containsKey("msgBdy") ? (String)tempRespMap.get("msgBdy") : "";
							}
						}
						
						if(null != msgHdr && !"".equals(msgHdr))  
						{
							reqData = new ArrayList();
							reqData.add(msgHdr);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
	
							if(tempRespMap != null)
							{
								apiStatus = tempRespMap.containsKey("result") ? (String)tempRespMap.get("result") : "";
								errorMsg = tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
							}
						}
												
						if(null != msgBdy && !"".equals(msgBdy))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(msgBdy);
							JSONObject finalOutput = new JSONObject();

							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							String customer360Details = tempRespMap.containsKey("customer360Details") ? (String)tempRespMap.get("customer360Details") : "";
							/*
							if(null != customer360Details && !"".equals(customer360Details))
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(customer360Details); 
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								customerResponse = tempRespMap.containsKey("customerResponse") ? (String)tempRespMap.get("customerResponse") : "";
								customerAccountDetails = tempRespMap.containsKey("customerAccountDetails") ? (String)tempRespMap.get("customerAccountDetails") : "";
							}							
							*/
							if(null != customer360Details && !"".equals(customer360Details))
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(customer360Details); 
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								customerResponse = tempRespMap.containsKey("customerResponse") ? (String)tempRespMap.get("customerResponse") : "";
								customerAccountDetails = tempRespMap.containsKey("customerAccountDetails") ? (String)tempRespMap.get("customerAccountDetails") : "";
								 
								Logger.log("\n customerResponse ::: "+ customerResponse + "\n customerAccountDetails :::" +customerAccountDetails + " \n customer360Details :::" +customer360Details , "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
								Logger.log("\n res ::: "+ res, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
								Logger.log("\n tempRespMap ::: "+ tempRespMap, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());

								JSONObject jsonObject = new JSONObject(res);
 
								// Extract category type from customer details
								categoryType = jsonObject.getJSONObject("getCustomer360Rep").getJSONObject("msgBdy")
										.getJSONObject("customer360Details").getJSONObject("customerResponse")
										.getJSONObject("customerBasicInquiry").getString("categoryType");

								Logger.log(
										"categoryType :: " + categoryType ,
										"EquitasIntegrations.java", logname, null, Logger.INFO,
										requestDto.getGroupId());
								
								
								// Extract account details array
								JSONArray accountDetails = jsonObject.getJSONObject("getCustomer360Rep")
										.getJSONObject("msgBdy").getJSONObject("customer360Details")
										.getJSONObject("customerAccountDetails").getJSONArray("accountDetails");

								Logger.log(
										"categoryType :: " + categoryType + "\n  Product Name: ::: " + productName
												+ "\n customerRelationship :::" + customerRelationship,
										"EquitasIntegrations.java", logname, null, Logger.INFO,
										requestDto.getGroupId());
								JSONArray multiJsonArray = new JSONArray();

								for (int i = 0; i < accountDetails.length(); i++) {
									JSONObject account = accountDetails.getJSONObject(i);
									JSONObject record = new JSONObject();
									record.put("productName", account.getString("productName"));
									record.put("customerRelationship", account.getString("customerRelationship"));
									record.put("accountId", account.getString("accountId"));
									record.put("categoryType", categoryType);

									Logger.log(
											"categoryType :: " + categoryType + "\n  Product Name: ::: " + account.getString("productName")
													+ "\n customerRelationship :::" + customerRelationship
													+ "\n accountId :::" + account.getString("accountId"),
											"EquitasIntegrations.java", logname, null, Logger.INFO, 
											requestDto.getGroupId());

									multiJsonArray.put(record);
								}

								finalOutput.put("CustomerValidationData", multiJsonArray);
								
								Logger.log(
										"Final JSON Output: :: " + finalOutput.toString(2) ,
										"EquitasIntegrations.java", logname, null, Logger.INFO,
										requestDto.getGroupId()); 
							}	
							if("OK".equalsIgnoreCase(apiStatus))
								status = "S";
							
							respMap.put("customerResponse", (String)tempRespMap.get("customerResponse") == null ? "" : (String)tempRespMap.get("customerResponse"));
							respMap.put("customerAccountDetails", (String)tempRespMap.get("customerAccountDetails") == null ? "" : (String)tempRespMap.get("customerAccountDetails"));							
							respMap.put("CustomerValidationData", finalOutput.toString(2) == null ? "" : finalOutput.toString(2));	
 
						}
					}
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				respMap.put("status", status.trim());								
				respMap.put("message", apiStatus.trim());								
				respMap.put("apiStatus", apiStatus.trim());								
				respMap.put("error", errorMsg.trim());	
				 
			 
				
				// update Customer_360 Integration data
				int updateResult = 0;
				
				customerData.add(""+insertResult);	//5
				customerData.add(res.trim());		//6
				customerData.add(status.trim());	//7
				customerData.add("");				//8 access_token			
				customerData.add("");				//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				Logger.log("Error in insertCust360Data : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
		}
		else
		{
			Logger.log("Customer_360 Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}	
		
		Logger.log("Customer_360 Integration respResult : " + respMap , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		
		return respMap;
	}

	public HashMap<String, String> getGenerateOTPIntegration(EquitasIntegrationRequestDTO requestDto) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		String apiName = "GENERATE_OTP", status = "F", readTimeOut = "", connectionTimeOut = "", branchId = "", user_Id = "", token = "", channelID = "", transactionType = "", transactionSubType = "", res = "";			
		apiName = apiName.toUpperCase();
		String xForwardedFor = "" ,userAgent = "";
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String mobNo		    = requestDto.getMobileNo() == null ? "" : requestDto.getMobileNo();
		String logname 			= apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
		  try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4004 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();		
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4004 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id 			= propMap.get("userID") == null ? "" : propMap.get("userID");
				token 				= propMap.get("token") == null ? "" : propMap.get("token");
				userAgent 			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				xForwardedFor 		= propMap.get("xForwardedFor") == null ? "" : propMap.get("xForwardedFor");
			}
			else
			{
				Logger.log("Api GenerateOTP Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("X-Forwarded-For", xForwardedFor);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(channelID); //channelID
		    reqValueList.add(transactionType); //transactionType
		    reqValueList.add(transactionSubType); //transactionSubType
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //externalReferenceId
		    reqValueList.add(requestDto.getReqBranchId() == null ? "" : requestDto.getReqBranchId()); //branchID
			reqValueList.add(user_Id);
			reqValueList.add(token);
			reqValueList.add(requestDto.getMobileNo());
			reqValueList.add(requestDto.getOtpId());

			api.setReqValueList(reqValueList);	
			
			Logger.log("Generate_OTP Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("GenerateOTP Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
	
			//insert in to Audit table 
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("After insertGenerateOTP  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("GenerateOTP Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("generateOTPResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("GenerateOTP Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("msg",resultHM.get("msg") == null ? "" : resultHM.get("msg"));
				
				String apiStatus="P";
				
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							apiStatus = "S";
							respResult.put("apiStatus",apiStatus);
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing GenerateOTP Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				// update Generate OTP Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				int updateResult = -1;
				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateGenerateOTP : " + customerData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("GenerateOTP Integration updateGenerateOTP updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			else
			{
				Logger.log("Error in updateGenerateOTP : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("GenerateOTP Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("GenerateOTP Integration final result : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getValidateOTPIntegration(EquitasIntegrationRequestDTO requestDto)
	{
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "VALIDATE_OTP";
		apiName = apiName.toUpperCase();
		String xForwardedFor = "", userAgent = "";
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String mobNo		    = requestDto.getMobileNo() == null ? "" : requestDto.getMobileNo();
		String otp 			    = requestDto.getOtp() == null ? "" : requestDto.getOtp();
		String logname 			= apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
		try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4005 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "",channelID = "", transactionType = "", transactionSubType = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4005 Error in  getApiPropDetails()  ", "API_Integrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id 			= propMap.get("userID") == null ? "" : propMap.get("userID");
				token 				= propMap.get("token") == null ? "" : propMap.get("token");
				userAgent 			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				xForwardedFor 		= propMap.get("xForwardedFor") == null ? "" : propMap.get("xForwardedFor");
			}
			else
			{
				Logger.log("Api ValidateOTP Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("X-Forwarded-For", xForwardedFor);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(channelID); //channelID
		    reqValueList.add(transactionType); //transactionType
		    reqValueList.add(transactionSubType); //transactionSubType
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //externalReferenceId
		    reqValueList.add(requestDto.getReqBranchId() == null ? "" : requestDto.getReqBranchId()); //branchID
			reqValueList.add(user_Id);
			reqValueList.add(token);
			reqValueList.add(mobNo);
			reqValueList.add(otp);

			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			Logger.log("ValidateOTP Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			//insert in to Audit table 
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
					
			Logger.log("Before  insertEquitasApiDetails :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert ValidateOTP", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			Logger.log("After insertEquitasApiDetails  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("ValidateOTP Integration executeApi response() : " + res , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("validateOTPResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("ValidateOTP Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("msg",resultHM.get("msg") == null ? "" : resultHM.get("msg"));
				
				String apiStatus="P";
				
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							apiStatus = "S";
							respResult.put("apiStatus",apiStatus);
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing ValidateOTP Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				// update ValidateOTP Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				int updateResult = -1;
				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling ValidateOTP : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("ValidateOTP Integration updateValidateOTPData updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				// update ValidateOTP Integration data end
			}
			else
			{
				Logger.log("Error in insertValidateOTPData : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("ValidateOTP Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("ValidateOTP Integration final response :: " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> holdMarkingIntegration(EquitasIntegrationRequestDTO requestDto) 
	{		
		HashMap<String,String> respMap =new HashMap<String,String>();
		
		String apiName = "HOLD_MARKING", status = "F", readTimeOut = "", connectionTimeOut = "", branchId = "", user_Id = "", token = "", channelID = "", transactionType = "", transactionSubType = "", res = "", holdDesc = "", earmarkType = "";			
		apiName = apiName.toUpperCase();
		String userAgent = "";
		String logname = apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4006 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4006 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id				= propMap.get("userID") == null ? "" : propMap.get("userID");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				holdDesc			= propMap.get("holdDesc") == null ? "" : propMap.get("holdDesc");
				earmarkType			= propMap.get("earmarkType") == null ? "" : propMap.get("earmarkType");
				userAgent			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				
			}
			else
			{
				Logger.log("Api  holdMarkingIntegration Integration properties not found", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);
			
			LocalDate currentdate = LocalDate.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			String currentDate = currentdate.format(formatter);
			
			LocalDate currentdateOne = LocalDate.now();
			String currentDateOnee = currentdateOne.format(formatter);
			
			currentdateOne = currentdateOne.plusMonths(3);
			String currentDateOne = currentdateOne.format(formatter);
			
			requestDto.setEndDate(currentDateOne);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getRgtn() == null ? "" : requestDto.getRgtn());
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" :requestDto.getExternalReferenceId());
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" :requestDto.getExternalReferenceId());
			reqValueList.add(requestDto.getAccountNumber() == null ? "" : requestDto.getAccountNumber());
			reqValueList.add(requestDto.getHoldAmount() == null ? "" : requestDto.getHoldAmount());
			reqValueList.add(holdDesc);
			reqValueList.add(requestDto.getEndDate() == null ? "" : requestDto.getEndDate());
			reqValueList.add(earmarkType);
			reqValueList.add(user_Id); //userID
			reqValueList.add(token); //token

			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
				
			Logger.log("holdMarkingIntegration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling holdMarkingIntegration insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("After holdMarkingIntegration insertResult :: " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log("holdMarkingIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

				String errorMsg = "", msgHdr = "", msgBdy = "", apiStatus = "", customerResponse = "", customerAccountDetails = "";
				
				try 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
								
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{
						String fundResponse = tempRespMap.containsKey("createUPIHoldFundsResponse") ? (String)tempRespMap.get("createUPIHoldFundsResponse") : "";
						
						if(null != fundResponse && !"".equals(fundResponse))
						{
							reqData = new ArrayList();
							reqData.add(fundResponse);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
	
							if(tempRespMap != null)
							{
								msgHdr = tempRespMap.containsKey("msgHdr") ? (String)tempRespMap.get("msgHdr") : "";
								msgBdy = tempRespMap.containsKey("msgBdy") ? (String)tempRespMap.get("msgBdy") : "";
							}
						}
						
						if(null != msgHdr && !"".equals(msgHdr))
						{
							reqData = new ArrayList();
							reqData.add(msgHdr);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
	
							if(tempRespMap != null)
							{
								apiStatus = tempRespMap.containsKey("result") ? (String)tempRespMap.get("result") : "";
								errorMsg = tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
							}
							
							if("OK".equalsIgnoreCase(apiStatus))
							{
								status = "S";
								respMap.put("apiStatus", status.trim());
							}
							else
							{
								respMap.put("errorMsg", errorMsg.trim());
							}
						}
												
						if(null != msgBdy && !"".equals(msgBdy))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(msgBdy);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							String responseCode  = tempRespMap.containsKey("responseCode") ? (String)tempRespMap.get("responseCode") : "";
							String holdNumber 	 = tempRespMap.containsKey("holdNumber") ? (String)tempRespMap.get("holdNumber") : "";
							String transactionID = tempRespMap.containsKey("transactionID") ? (String)tempRespMap.get("transactionID") : "";
							String accountNumber = tempRespMap.containsKey("accountNumber") ? (String)tempRespMap.get("accountNumber") : "";
							
							respMap.put("responseCode", responseCode.trim());
							respMap.put("holdNumber", holdNumber.trim());
							respMap.put("transactionID", transactionID.trim());							
							respMap.put("accountNumber", accountNumber.trim());	
							
							//insert HoldMarking Data
							
							ArrayList<String> insertHoldMarkingData = new ArrayList<String>();
							
							insertHoldMarkingData.add(requestDto.getGroupId());	//0 groupId
							insertHoldMarkingData.add(requestDto.getUserId());	//1 userId
							insertHoldMarkingData.add(requestDto.getRgtn() == null ? "" : requestDto.getRgtn());	//2 rgtn
							insertHoldMarkingData.add(holdNumber);		//3 holdNumber
							insertHoldMarkingData.add(transactionID);	//4 transactionID
							insertHoldMarkingData.add("SYSTEM");		//5 createdBy
							
							int insertHoldMarkingResult = -1;
							try
							{
								
								insertHoldMarkingResult = integContrl.insertHoldMarkingData(insertHoldMarkingData);
								
								Logger.log("insertHoldMarkingResult :" + insertHoldMarkingResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling insertHoldMarkingResult", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
							}
							
							Logger.log("After insertHoldMarkingResult  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						}
					}
				} 
				catch (Exception e) 
				{
					Logger.log("Error in holdMarkingIntegration response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				respMap.put("status", status.trim());								
				respMap.put("message", apiStatus.trim());								
				respMap.put("apiStatus", apiStatus.trim());								
				respMap.put("error", errorMsg.trim());	
				
				// update accountFundTransfer Integration data
				int updateResult = 0;
				
				customerData.add(""+insertResult);	//5
				customerData.add(res.trim());		//6
				customerData.add(status.trim());	//7
				customerData.add("");				//8 access_token			
				customerData.add("");				//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				Logger.log("Error in holdMarkingIntegration : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
		}
		else
		{
			Logger.log("holdMarkingIntegration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}	
		
		Logger.log("holdMarkingIntegration respResult : " + respMap , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		
		return respMap;
	}
	
	public HashMap<String, String> fetchAdhar(EquitasIntegrationRequestDTO requestDto) 
	{ 	
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "PAN_AADHAR_LINK_STATUS";
		apiName = apiName.toUpperCase();
		String userAgent = "";
		String status 			= "F";
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String customerId		= requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId();
		String logname		 	= apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
		  try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4007 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "", channelID = "", transactionType = "", transactionSubType = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4007 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id 			= propMap.get("userID") == null ? "" : propMap.get("userID");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				userAgent			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api fetchAdhar Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(channelID); //channelID
		    reqValueList.add(transactionType); //transactionType
		    reqValueList.add(transactionSubType); //transactionSubType
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //externalReferenceId
		    reqValueList.add(requestDto.getReqBranchId() == null ? "" : requestDto.getReqBranchId()); //branchID
			reqValueList.add(user_Id);
			reqValueList.add(token);
			reqValueList.add(customerId);

			api.setReqValueList(reqValueList);			
			
			Logger.log("fetchAdhar Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table 
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling fetchAdhar insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("After fetchAdhar  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("fetchAdhar Integration executeApi response() : " + res , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("fetchPANAadhaarLinkStatusResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("panAadhaarLinkDetail"));
					Map<String,String> responseHmNew3 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew3);
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("fetchAdhar Integration parse Response resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("panNo",resultHM.get("panNo") == null ? "" : resultHM.get("panNo"));
				respResult.put("panAadhaarLinkStatus",resultHM.get("panAadhaarLinkStatus") == null ? "" : resultHM.get("panAadhaarLinkStatus"));
				if (resultHM.get("panNo") != null && !"".equals(resultHM.get("panNo"))) 
				{
					try
					{
						ArrayList userPanDtlsReq = new ArrayList();
						userPanDtlsReq.add(requestDto.getGroupId());
						userPanDtlsReq.add(requestDto.getCustomerId());
						userPanDtlsReq.add(resultHM.get("panNo"));
						int updatePanResult = integContrl.updatePanDetails(userPanDtlsReq);
						Logger.log("Update Pan details result : " + updatePanResult, "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling fetchAdhar insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) 
						{
							apiStatus = "S";
							respResult.put("apiStatus",apiStatus);
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing fetchAdhar Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				
				// update fetchAdhar Integration data
				int updateResult = 0;
				
				customerData.add(""+insertResult);	//5
				customerData.add(res.trim());		//6
				customerData.add(status.trim());	//7
				customerData.add("");				//8 access_token			
				customerData.add("");				//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("fetchAdhar Integration  updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			else
			{
				Logger.log("Error in fetchAdhar : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("fetchAdhar Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("fetchAdhar Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	 
	 public HashMap<String, String> fetchBalance(EquitasIntegrationRequestDTO requestDto) 
	 { 	
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "FETCH_BALANCE";
		apiName = apiName.toUpperCase();
		String userAgent = "";
		String groupId			= requestDto.getGroupId() == null ? "OEQ" : requestDto.getGroupId();
		String accountId		= requestDto.getAccountId() == null ? "" : requestDto.getAccountId();
		String logname		 	= apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4007 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "", channelID = "", transactionType = "", transactionSubType = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4007 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id				= propMap.get("userID") == null ? "" : propMap.get("userID");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				userAgent			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api fetchBalance Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(channelID); //channelID
		    reqValueList.add(transactionType); //transactionType
		    reqValueList.add(transactionSubType); //transactionSubType
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID
		    reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //externalReferenceId
		    reqValueList.add(requestDto.getReqBranchId() == null ? "" : requestDto.getReqBranchId()); //branchID
			reqValueList.add(user_Id); //userID
			reqValueList.add(token); //token
			reqValueList.add(accountId); //accountId

			api.setReqValueList(reqValueList);
			
			String res = "";
			
			api.setRequestBodyData();
	
			Logger.log("fetchBalance Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			//insert in to Audit table 
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling fetchBalance insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("After fetchBalance insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("fetchBalance Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				String netBalance = "";
				
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("fetchAccountBalanceDetailsResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);

					reqData = new ArrayList<String>();
					reqData.add(responseHmNew.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					respResult.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(responseHmNew.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);
					respResult.putAll(responseHmNew2);
					
					netBalance = respResult.get("netBalance") == null ? "0" : respResult.get("netBalance");
					
					Logger.log("fetchBalance netBalance value :: " + netBalance , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					String encrypAccountId = "";
					
					
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						encrypAccountId = encDec.encryptString(accountId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in fetchBalance()", "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
					
					
					
							ArrayList<String> customerMonthData = new ArrayList<String>();
							customerMonthData.add(netBalance); 
							customerMonthData.add(groupId); 
							customerMonthData.add(encrypAccountId);
							
							
							int updateResultMonth = -1;
							
							try
							{
								updateResultMonth = integContrl.updateAvgMonthlyBalanceData(customerMonthData);
								   
								Logger.log("updateResultMonth ::  "+updateResultMonth,"EquitasIntegrations.java",logname,null,Logger.INFO );
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling AccountBalanceDetails : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
							}
							
							
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("fetchBalance Integration parse Response resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				String result = respResult.get("result") == null ? "" : respResult.get("result");
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				String apiStatus="F";
				
				if(null != respResult && !respResult.isEmpty())
				{
					try 
					{
						if("OK".equals(result)) 
						{
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing fetchBalance Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				
				respResult.put("apiStatus",apiStatus);
				respResult.put("netBalance",netBalance);

				int updateResult = 0;
				
				customerData.add(""+insertResult);	//5
				customerData.add(res.trim());		//6
				customerData.add(apiStatus.trim());	//7
				customerData.add("");				//8 access_token			
				customerData.add("");				//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling fetchBalance updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("fetchBalance Integration updateCust360Data updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			else
			{
				Logger.log("Error in fetchBalance : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("fetchBalance Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("fetchBalance Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	 
	 public HashMap<String, String> getExRates(EquitasIntegrationRequestDTO requestDto) 
	 { 	
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "GET_EX_RATES";
		apiName = apiName.toUpperCase();
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String logname		 	= apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(groupId,apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
						
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4008 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "", channelID = "", transactionType = "", transactionSubType = "";			
			
			try
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id				= propMap.get("userID") == null ? "" : propMap.get("userID");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
			}
			catch(Throwable t)
			{	
				Logger.log(" 4008 Error in get readTimeOut connectionTimeOut ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			Logger.log("\n  propMap "+ propMap, "API_Integrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", "Basic YWRtaW46YWRtaW4=");
			api.setReqPropertyMap(reqPropertyMap);
		
			ArrayList<String> reqValueList = new ArrayList<String>();			
			Logger.log("1 after CurrencyPairs " + requestDto.getExRateCurrency(), "EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			reqValueList.add(requestDto.getExRateCurrency() == null ? "" : requestDto.getExRateCurrency()); //{currencyPairList}
			reqValueList.add(requestDto.getClientGenRefNo()  == null ? "" : requestDto.getClientGenRefNo()); //{clientGeneratedRefNumber}
		
			api.setReqValueList(reqValueList);
			
			String res = "";
			
			api.setRequestBodyData();
	
			Logger.log(" getExRates Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			//insert in to Audit table 
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log(" Error while calling  getExRates insertEquitasApiDetails insertResult : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log( "After getExRates insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getExRates getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped in getExRates : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("getExRates Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" getExRates Integration parse Response resultHM : " + resultHM , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
						
				String result = resultHM.get("responseDesc") == null ? "" : resultHM.get("responseDesc");
				respResult.put("result",result);
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("timeStamp",resultHM.get("timeStamp") == null ? "" : resultHM.get("timeStamp"));
				respResult.put("clientGeneratedRefNumber",resultHM.get("clientGeneratedRefNumber") == null ? "" : resultHM.get("clientGeneratedRefNumber"));
				//respResult.put("rates",resultHM.get("rates") == null ? "" : resultHM.get("rates"));
				
				try 
				{
					
				JSONArray ary = new JSONArray(resultHM.get("rates"));
				
				Logger.log("ary getExRates Data : " + ary.length(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				JSONObject jsonobject = null;
				
					for(int i=0; i < ary.length(); i++) 
					{
						jsonobject = ary.getJSONObject(i);
						
						Logger.log("MidRate jsonobject Data : " + jsonobject, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
						String currencyPair  = String.valueOf(jsonobject.get("currencyPair")) == null ? "" : String.valueOf(jsonobject.get("currencyPair"));
						String midRate  = String.valueOf(jsonobject.get("midRate")) == null ? "" : String.valueOf(jsonobject.get("midRate"));
						String bidRate  = String.valueOf(jsonobject.get("bidRate")) == null ? "" : String.valueOf(jsonobject.get("bidRate"));
						String askRate  = String.valueOf(jsonobject.get("askRate")) == null ? "" : String.valueOf(jsonobject.get("askRate"));
						
						respResult.put("currencyPair",currencyPair);
						respResult.put("midRate",midRate);
						respResult.put("bidRate",bidRate);
						respResult.put("askRate",askRate);
						
						Logger.log("MidRate : " + midRate, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
					}
				} catch (Exception e) 
				{
					Logger.log("Error in reading response " + res, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}

				String apiStatus="F";
				
				if(null != respResult && !"".equals(respResult))
				{
					if("Success".equalsIgnoreCase(result)) 
					{
						apiStatus = "S";
					}
				}
				
				respResult.put("apiStatus",apiStatus);
				
				
				// update getExRates Integration data
				int updateResult = 0;
				
				customerData.add(""+insertResult);	//5
				customerData.add(res.trim());		//6
				customerData.add(apiStatus.trim());	//7
				customerData.add("");				//8 access_token			
				customerData.add("");				//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	//10 customerId	

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getExRates updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log(" getExRates Integration updateResult : " + updateResult , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
			}
			else
			{
				Logger.log(" Error in getExRates insertEquitasApiDetails : "  + customerData , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log(" getExRates Integration is stopped due to issues " + api.toString() , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log(" getExRates Integration respResult : " + respResult , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}

	public Map<String, String> singleTxnFetch(EquitasIntegrationRequestDTO requestDto) 
	{
		HashMap<String,String> respMap =new HashMap<String,String>();
		
		String apiName = "SINGLETXNFETCH", status = "F", readTimeOut = "", connectionTimeOut = "", res = "";			
		apiName = apiName.toUpperCase();
		String logname = apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4009 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4009 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				
				requestDto.setHostCode((propMap.get("hostCode") == null ? "" : propMap.get("hostCode")).trim());
				requestDto.setTxnBranch((propMap.get("txnBranch") == null ? "" : propMap.get("txnBranch")).trim());
				requestDto.setPaymentTxnType((propMap.get("paymentTxnType") == null ? "" : propMap.get("paymentTxnType")).trim());
				requestDto.setNetworkCode((propMap.get("networkCode") == null ? "" : propMap.get("networkCode")).trim());
				requestDto.setSourceCode((propMap.get("sourceCode") == null ? "" : propMap.get("sourceCode")).trim());
			}
			else
			{
				Logger.log("Api singleTxnFetch Integration properties not found", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
						
			reqValueList.add(requestDto.getSourceCode() == null ? "" : requestDto.getSourceCode()); //sourceCode 0
		    reqValueList.add(requestDto.getHostCode() == null ? "" : requestDto.getHostCode()); //hostCode 1
		    reqValueList.add(requestDto.getTxnBranch() == null ? "" : requestDto.getTxnBranch()); //txnBranch 2
		    reqValueList.add(requestDto.getSourceRefNo() == null ? "" : requestDto.getSourceRefNo()); //sourceRefNo 3
		    reqValueList.add(requestDto.getRelatedRefNo() == null ? "" : requestDto.getRelatedRefNo()); //relatedRefNo 4
		    reqValueList.add(requestDto.getTxnID() == null ? "" : requestDto.getTxnID()); //txnRefNo 5
		    reqValueList.add(requestDto.getPaymentTxnType() == null ? "" : requestDto.getPaymentTxnType()); //paymentTxnType 6
		    reqValueList.add(requestDto.getNetworkCode() == null ? "" : requestDto.getNetworkCode()); //networkCode 7
		    reqValueList.add(requestDto.getAdditional_field1() == null ? "" : requestDto.getAdditional_field1()); //getAdditional_field1 8
		    reqValueList.add(requestDto.getAdditional_field2() == null ? "" : requestDto.getAdditional_field2()); //getAdditional_field2 9
		    reqValueList.add(requestDto.getAdditional_field3() == null ? "" : requestDto.getAdditional_field3()); //getAdditional_field3 10


			api.setReqValueList(reqValueList);			
			
			Logger.log("singleTxnFetch Integration  getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			api.setRequestBodyData();
				
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling singleTxnFetch insertEquitasApiDetails tfData : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("After singleTxnFetch insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(logname + " Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

				String errorMsg = "", txnDetail = "", txnStatus = "";
				
				try 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
								
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{
						txnStatus = tempRespMap.containsKey("txnStatus") ? (String)tempRespMap.get("txnStatus") : "";
						txnDetail = tempRespMap.containsKey("txnDetail") ? (String)tempRespMap.get("txnDetail") : "";
							
						if(!"".equals(txnDetail))
						{
							txnDetail = txnDetail.replaceAll("]]>", "").trim();
							txnDetail = txnDetail.replace("<TxnAmt Ccy=\\\"", "<TxnAmt Ccy=\"").replace("<sndrCharge1 Ccy=\\\"", "<sndrCharge1 Ccy=\"").replace("<ChargeDebitAmount Ccy=\\\"", "<ChargeDebitAmount Ccy=\"").replace("<Amt Ccy=\\\"", "<Amt Ccy=\"").replace("\\\">", "\">"); 
						}
						
						if("S".equalsIgnoreCase(txnStatus))
							status = "S";
					}
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				respMap.put("status", status.trim());								
				respMap.put("txnDetail", txnDetail.trim());				
				respMap.put("message", res);					
				respMap.put("txnStatus", txnStatus);
				
				// update Customer_360 Integration data
				int updateResult = 0;
				String TrnRefno = "", EventSrno = "", AmtTag = "", AcCcy = "", AcAmt = "", FcyAmt = "", AcBranch = "", AcNo = "", DrCrIndicator = "", LcyAmt = "", TrnCode = "",  IsReversal = "", OtherId2 = "", Ccy2 = "", EndToEndId = "", InstructionDt = "", CrValDt = "", DrValDt = "", ActvnDt = "", OrigValDate = "", ServiceLevelCd = "", BankOperCd = "", isGPI = "", Nm = "", AdrLine1 = "", NmDBTRAcc = "", OtherId = "", Ccy = "", AccountCtry = "", ReferenceNo = "", Branch = "",  SourceCode = "", HostCode = "", UserId = "", MakerDtTm = "", AuthId = "", AuthDtTm = "", SourceReference = "", UserReference = "", NetworkCode = "", PaymentType = "", PaymentTxnType = "", TransferType = "", Channel = "", Customer = "", QueueCode = "", Status = "";
				
				customerData.add(""+insertResult);	//5
				customerData.add(res.trim());		//6
				customerData.add(status.trim());	//7
				customerData.add("");				//8 access_token			
				customerData.add("");				//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());				//10 customerId	
				customerData.add(requestDto.getRelatedRefNo() == null ? "" : requestDto.getRelatedRefNo());	//11 refNo	

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(!"".equals(txnStatus))
				{	
					WiseIntegrationsController intgCntrl1 = new WiseIntegrationsController();
					ArrayList updTxnData = new ArrayList();
					ArrayList<String> dealReqData = new ArrayList<String>();
					ArrayList dealResData = new ArrayList();
					dealReqData.add(requestDto.getGroupId());
					dealReqData.add(requestDto.getTxnRefNo());
					
					String statusCode = "", subStatusCode = "";
					
					try
					{
						dealResData = integContrl.getDealData(dealReqData);
						
						Logger.log("getDealData result ::" + dealResData.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getDealCreationTimeStamp", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
					}
					String sendCurrencyCode = "", recvCurrencyCode = "", sendAmount = "", recvAmount = "", dealId = "", dealBookRate = "",txnRgtn = "";
					if(null != dealResData && dealResData.size() >0)
					{
						for(int i=0;i<dealResData.size();i++)
						{
							String [] tempTwo = (String []) dealResData.get(0);
							
							recvCurrencyCode	= (tempTwo[1] == null ? "" : tempTwo[1]).trim();
							recvAmount		= (tempTwo[3] == null ? "" : tempTwo[3]).trim();
							dealId		= (tempTwo[4] == null ? "" : tempTwo[4]).trim();
							dealBookRate		= (tempTwo[5] == null ? "" : tempTwo[5]).trim();
							txnRgtn		= (tempTwo[6] == null ? "" : tempTwo[6]).trim();
							requestDto.setRgtn(txnRgtn);
							Logger.log("txnRgtn ::" + txnRgtn + "\n getRgtn : " + requestDto.getRgtn() + "\n dealBookRate : " + dealBookRate, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						}
					}
					
					if("S".equalsIgnoreCase(txnStatus))
					{
						statusCode = "107";
						subStatusCode = "10701";
						EquitasIntegrationRequestDTO remitAPIReqDTO = new EquitasIntegrationRequestDTO();
						RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
						try
						{
							requestDto.setDealId(dealId);
							requestDto.setUtilisationCcy(recvCurrencyCode);
							requestDto.setUtilisationAmt(recvAmount);
							requestDto.setRgtn(requestDto.getRgtn());
							
							EquitasIntegrationService equitService = new EquitasIntegrationService();
							
							Logger.log("requestDto ::" + requestDto + "\n getRgtn : " + requestDto.getRgtn() + "\n dealBookRate : " + dealBookRate, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
							remitAPIResDTO = equitService.dealUtiliseService(requestDto);
							Logger.log("remitAPIResDTO ::" + remitAPIResDTO + "\n getRgtn : " + requestDto.getRgtn() + "\n dealBookRate : " + dealBookRate, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
							 
						}
						catch (Throwable e) {
							// TODO: handle exception
							Logger.log("Exception while calling deal utilization api : ", "EquitasIntegrations.java", logname, e, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						//send pdf email
						EventHandler eh = new EventHandler();

						eh.setGroupId(requestDto.getGroupId());
						eh.setUserId(requestDto.getUserId());
						eh.setLoginId(requestDto.getUserId());//agencyid
		 				eh.setRgtn(requestDto.getRgtn());
						eh.setEventName("TXN_BOOKING_MAIL_PDF");					
						eh.raiseEvent();
						
						//send pdf SMS
						eh = new EventHandler();

						eh.setGroupId(requestDto.getGroupId());
						eh.setUserId(requestDto.getUserId());
						eh.setLoginId(requestDto.getUserId());//agencyid
		 				eh.setRgtn(requestDto.getRgtn());
						eh.setEventName("TXN_BOOKING_MAIL_PDF_SMS");					
						eh.raiseEvent();
					}
					else 
					{
						
						EquitasIntegrationRequestDTO remitAPIReqDTO = new EquitasIntegrationRequestDTO();
						RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
						try
						{
							requestDto.setDealId(dealId);
							requestDto.setCancellationCcy(recvCurrencyCode);
							requestDto.setCancellationAmt(recvAmount);
							requestDto.setCancellationNearRate(dealBookRate);
							EquitasIntegrationService equitService = new EquitasIntegrationService();
							remitAPIResDTO = equitService.dealCancelService(remitAPIReqDTO);
							
							Logger.log("dealCancelService remitAPIResDTO ::" + remitAPIResDTO + "\n getRgtn : " + requestDto.getRgtn() + "\n dealBookRate : " + dealBookRate, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

							
						}
						catch (Throwable e) {
							// TODO: handle exception
							Logger.log("Exception while calling deal utilization api : ", "EquitasIntegrations.java", logname, e, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						//send pdf email
						EventHandler eh = new EventHandler();

						eh.setGroupId(requestDto.getGroupId());
						eh.setUserId(requestDto.getUserId());
						eh.setLoginId(requestDto.getUserId());
		 				eh.setRgtn(requestDto.getRgtn());
						eh.setEventName("TRANSACTION_FAIL_MAIL");					
						eh.raiseEvent();
						
						//send pdf SMS
						eh = new EventHandler();

						eh.setGroupId(requestDto.getGroupId());
						eh.setUserId(requestDto.getUserId());
						eh.setLoginId(requestDto.getUserId());
		 				eh.setRgtn(requestDto.getRgtn());
						eh.setEventName("TRANSACTION_FAIL_SMS");					
						eh.raiseEvent();
					}
					
				}
				
				if(null != txnDetail && !"".equals(txnDetail))
				{
					HashMap<ArrayList,Object>  resultHM = null;
					HashMap<ArrayList,Object>  CommonHdr = null;
					HashMap<ArrayList,Object>  InputInfo = null;
					HashMap<ArrayList,Object>  CurrentInfo = null;
					HashMap<ArrayList,Object>  CurrentInfo1 = null;
					HashMap<ArrayList,Object>  CurrentInfo2 = null;
					HashMap<ArrayList,Object>  CurrentInfo3 = null;
					HashMap<ArrayList,Object>  CurrentInfo4 = null;
					HashMap<ArrayList,Object>  CurrentInfo5 = null;
					HashMap<ArrayList,Object>  accounting2 = null;
					
					Object accounting = null;
					
					try
					{
				        XmlParser xmlParser = new XmlParser(txnDetail);

						Map<String,Object> xmlMap = xmlParser.parseXML(txnDetail);
						 
						try
						{
							Logger.log("INSIDE TRY : ", "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
							
							resultHM		= (HashMap<ArrayList,Object>) xmlMap.get("COMMON_XML_FOR_NOTIF_IR");
							CommonHdr		= (HashMap<ArrayList,Object>) resultHM.get("CommonHdr");
							InputInfo		= (HashMap<ArrayList,Object>) resultHM.get("InputInfo");
							CurrentInfo		= (HashMap<ArrayList,Object>) resultHM.get("CurrentInfo");
							CurrentInfo1	= (HashMap<ArrayList,Object>) CurrentInfo.get("PmtinfId");
							CurrentInfo2	= (HashMap<ArrayList,Object>) CurrentInfo.get("Dbtr");
							CurrentInfo3	= (HashMap<ArrayList,Object>) CurrentInfo2.get("PstlAdr");
							CurrentInfo4	= (HashMap<ArrayList,Object>) CurrentInfo.get("DbtrAcct");
							CurrentInfo5	= (HashMap<ArrayList,Object>) CurrentInfo.get("ChrgAcct");

							accounting = resultHM.get("Accounting");
														
							Logger.log("InputInfo : " + CurrentInfo, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
					
							if(null != CommonHdr && CommonHdr.size() > -1)
							{
								ReferenceNo	= (String) CommonHdr.get("ReferenceNo")	== null ? "" : (String) CommonHdr.get("ReferenceNo");
								Branch		= (String) CommonHdr.get("Branch")	== null ? "" : (String) CommonHdr.get("Branch");
								SourceCode	= (String) CommonHdr.get("SourceCode")	== null ? "" : (String) CommonHdr.get("SourceCode");
								HostCode		= (String) CommonHdr.get("HostCode")	== null ? "" : (String) CommonHdr.get("HostCode");
								UserId		= (String) CommonHdr.get("UserId")	== null ? "" : (String) CommonHdr.get("UserId");
								MakerDtTm	= (String) CommonHdr.get("MakerDtTm")	== null ? "" : (String) CommonHdr.get("MakerDtTm");
								AuthId		= (String) CommonHdr.get("AuthId")	== null ? "" : (String) CommonHdr.get("AuthId");
								AuthDtTm		= (String) CommonHdr.get("AuthDtTm")	== null ? "" : (String) CommonHdr.get("AuthDtTm");
								SourceReference= (String) CommonHdr.get("SourceReference")	== null ? "" : (String) CommonHdr.get("SourceReference");
								UserReference= (String) CommonHdr.get("UserReference")	== null ? "" : (String) CommonHdr.get("UserReference");
								NetworkCode	= (String) CommonHdr.get("NetworkCode")	== null ? "" : (String) CommonHdr.get("NetworkCode");
								PaymentType	= (String) CommonHdr.get("PaymentType")	== null ? "" : (String) CommonHdr.get("PaymentType");
								PaymentTxnType= (String) CommonHdr.get("PaymentTxnType")	== null ? "" : (String) CommonHdr.get("PaymentTxnType");
								TransferType	= (String) CommonHdr.get("TransferType")	== null ? "" : (String) CommonHdr.get("TransferType");
								Channel		= (String) CommonHdr.get("Channel")	== null ? "" : (String) CommonHdr.get("Channel");
								Customer		= (String) CommonHdr.get("Customer")	== null ? "" : (String) CommonHdr.get("Customer");
								QueueCode	= (String) CommonHdr.get("QueueCode")	== null ? "" : (String) CommonHdr.get("QueueCode");
								Status		= (String) CommonHdr.get("Status")	== null ? "" : (String) CommonHdr.get("Status");
								// String MessageInfo = (String) CommonHdr.get("MessageInfo")	== null ? "" : (String) CommonHdr.get("MessageInfo");
							}
							
							//CurrentInfo
							
							if(null != CurrentInfo1 && CurrentInfo1.size() > 0)					
								EndToEndId	= (String) CurrentInfo1.get("EndToEndId") == null ? "" : (String) CurrentInfo1.get("EndToEndId");
							
							if(null != CurrentInfo && CurrentInfo.size() > 0)	
							{
								InstructionDt= (String) CurrentInfo.get("EndToEndId") == null ? "" : (String) CurrentInfo.get("EndToEndId");
								CrValDt		= (String) CurrentInfo.get("CrValDt") == null ? "" : (String) CurrentInfo.get("CrValDt");
								DrValDt		= (String) CurrentInfo.get("DrValDt") == null ? "" : (String) CurrentInfo.get("DrValDt");
								ActvnDt		= (String) CurrentInfo.get("ActvnDt") == null ? "" : (String) CurrentInfo.get("ActvnDt");
								OrigValDate	= (String) CurrentInfo.get("OrigValDate") == null ? "" : (String) CurrentInfo.get("OrigValDate");
								ServiceLevelCd= (String) CurrentInfo.get("ServiceLevelCd") == null ? "" : (String) CurrentInfo.get("ServiceLevelCd");
								BankOperCd	= (String) CurrentInfo.get("BankOperCd") == null ? "" : (String) CurrentInfo.get("BankOperCd");
								isGPI		= (String) CurrentInfo.get("isGPI")	== null ? "" : (String) CurrentInfo.get("isGPI");
							}
							
							if(null != CurrentInfo2 && CurrentInfo2.size() > 0)
								Nm			= (String) CurrentInfo2.get("Nm") == null ? "" : (String) CurrentInfo2.get("Nm");
							
							if(null != CurrentInfo3 && CurrentInfo3.size() > 0)
								AdrLine1		= (String) CurrentInfo3.get("AdrLine1")	== null ? "" : (String) CurrentInfo3.get("AdrLine1");
							
							if(null != CurrentInfo4 && CurrentInfo4.size() > 0)
							{
								NmDBTRAcc	= (String) CurrentInfo4.get("Nm") == null ? "" : (String) CurrentInfo4.get("Nm");
								OtherId		= (String) CurrentInfo4.get("OtherId") == null ? "" : (String) CurrentInfo4.get("OtherId");
								Ccy			= (String) CurrentInfo4.get("Ccy") == null ? "" : (String) CurrentInfo4.get("Ccy");
								AccountCtry	= (String) CurrentInfo4.get("AccountCtry") == null ? "" : (String) CurrentInfo4.get("AccountCtry");
							}
							
							if(null != CurrentInfo5 && CurrentInfo5.size() > 0)
							{
								OtherId2		= (String) CurrentInfo5.get("OtherId") == null ? "" : (String) CurrentInfo5.get("OtherId");
								Ccy2			= (String) CurrentInfo5.get("Ccy") == null ? "" : (String) CurrentInfo5.get("Ccy");
							}
							
							HashMap<ArrayList,Object> accountingHM  = null;
							
							if(null != accounting)
							{
								if(accounting.toString().startsWith("["))
								{
									ArrayList<String> accountingArr = new ArrayList();
									accountingArr = (ArrayList<String>) accounting;

									Logger.log("accountingArr.size() : "+accountingArr.size(), "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
									
									if(null != accountingArr && accountingArr.size() > -1)
									{
										for (int i = 0; i < accountingArr.size(); i++) 
										{
											Object accountingVal = accountingArr.get(i);												

											Logger.log("accountingVal : "+accountingVal, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
											
											accountingHM = (HashMap<ArrayList,Object>)accountingVal;
											
											Logger.log("accountingHM : "+accountingHM, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
											
											if(null != accountingHM && accountingHM.size() > 0)
											{
												//Accounting
												TrnRefno		+= ((String) accountingHM.get("TrnRefno") == null ? "" : (String) accountingHM.get("TrnRefno"))+"|";
												EventSrno	+= ((String) accountingHM.get("EventSrno") == null ? "" : (String) accountingHM.get("EventSrno"))+"|";
												AmtTag		+= ((String) accountingHM.get("AmtTag") == null ? "" : (String) accountingHM.get("AmtTag"))+"|";
												AcCcy		+= ((String) accountingHM.get("AcCcy") == null ? "" : (String) accountingHM.get("AcCcy"))+"|";
												AcAmt		+= ((String) accountingHM.get("AcAmt") == null ? "" : (String) accountingHM.get("AcAmt"))+"|";
												FcyAmt		+= ((String) accountingHM.get("FcyAmt")	== null ? "" : (String) accountingHM.get("FcyAmt"))+"|";
												AcBranch		+= ((String) accountingHM.get("AcBranch") == null ? "" : (String) accountingHM.get("AcBranch"))+"|";
												AcNo			+= ((String) accountingHM.get("AcNo")	== null ? "" : (String) accountingHM.get("AcNo"))+"|";
												DrCrIndicator+= ((String) accountingHM.get("DrCrIndicator")	== null ? "" : (String) accountingHM.get("DrCrIndicator"))+"|";
												LcyAmt		+= ((String) accountingHM.get("LcyAmt")	== null ? "" : (String) accountingHM.get("LcyAmt"))+"|";
												TrnCode		+= ((String) accountingHM.get("TrnCode") == null ? "" : (String) accountingHM.get("TrnCode"))+"|";
												IsReversal	+= ((String) accountingHM.get("IsReversal")	== null ? "" : (String) accountingHM.get("IsReversal"))+"|";								
											}
										}
									}
									Logger.log("accountingArr : "+accountingArr, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
								}
								else
								{
									accountingHM = (HashMap<ArrayList,Object>) accounting;
									
									Logger.log("accountingHM : "+accountingHM, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
									
									if(null != accountingHM && accountingHM.size() > 0)
									{
										//Accounting
										TrnRefno		= (String) accountingHM.get("TrnRefno") == null ? "" : (String) accountingHM.get("TrnRefno");
										EventSrno	= (String) accountingHM.get("EventSrno") == null ? "" : (String) accountingHM.get("EventSrno");
										AmtTag		= (String) accountingHM.get("AmtTag") == null ? "" : (String) accountingHM.get("AmtTag");
										AcCcy		= (String) accountingHM.get("AcCcy") == null ? "" : (String) accountingHM.get("AcCcy");
										AcAmt		= (String) accountingHM.get("AcAmt") == null ? "" : (String) accountingHM.get("AcAmt");
										FcyAmt		= (String) accountingHM.get("FcyAmt")	== null ? "" : (String) accountingHM.get("FcyAmt");
										AcBranch		= (String) accountingHM.get("AcBranch") == null ? "" : (String) accountingHM.get("AcBranch");
										AcNo			= (String) accountingHM.get("AcNo")	== null ? "" : (String) accountingHM.get("AcNo");
										DrCrIndicator= (String) accountingHM.get("DrCrIndicator")	== null ? "" : (String) accountingHM.get("DrCrIndicator");
										LcyAmt		= (String) accountingHM.get("LcyAmt")	== null ? "" : (String) accountingHM.get("LcyAmt");
										TrnCode		= (String) accountingHM.get("TrnCode") == null ? "" : (String) accountingHM.get("TrnCode");
										IsReversal	= (String) accountingHM.get("IsReversal")	== null ? "" : (String) accountingHM.get("IsReversal");
										
									}
								}
							}

							if(!"".equals(AcAmt == null ? "" : AcAmt) && AcAmt.lastIndexOf("|") > -1)
								AcAmt = AcAmt.substring(0, AcAmt.length()-1);
							
							if(!"".equals(AcCcy == null ? "" : AcCcy) && AcCcy.lastIndexOf("|") > -1)
								AcCcy = AcCcy.substring(0, AcCcy.length()-1);
							
							if(!"".equals(TrnRefno == null ? "" : TrnRefno) && TrnRefno.lastIndexOf("|") > -1)
								TrnRefno = TrnRefno.substring(0, TrnRefno.length()-1);
								
							if(!"".equals(EventSrno == null ? "" : EventSrno) && EventSrno.lastIndexOf("|") > -1)
								EventSrno = EventSrno.substring(0, EventSrno.length()-1);
								
							if(!"".equals(AmtTag == null ? "" : AmtTag) && AmtTag.lastIndexOf("|") > -1)
								AmtTag = AmtTag.substring(0, AmtTag.length()-1);
								
							if(!"".equals(FcyAmt == null ? "" : FcyAmt) && FcyAmt.lastIndexOf("|") > -1)
								FcyAmt = FcyAmt.substring(0, FcyAmt.length()-1);
								
							if(!"".equals(AcBranch == null ? "" : AcBranch) && AcBranch.lastIndexOf("|") > -1)
								AcBranch = AcBranch.substring(0, AcBranch.length()-1);
								
							if(!"".equals(AcNo == null ? "" : AcNo) && AcNo.lastIndexOf("|") > -1)
								AcNo = AcNo.substring(0, AcNo.length()-1);
								
							if(!"".equals(DrCrIndicator == null ? "" : DrCrIndicator) && DrCrIndicator.lastIndexOf("|") > -1)
								DrCrIndicator = DrCrIndicator.substring(0, DrCrIndicator.length()-1);
								
							if(!"".equals(LcyAmt == null ? "" : LcyAmt) && LcyAmt.lastIndexOf("|") > -1)
								LcyAmt = LcyAmt.substring(0, LcyAmt.length()-1);	
								
							if(!"".equals(TrnCode == null ? "" : TrnCode) && TrnCode.lastIndexOf("|") > -1)
								TrnCode = TrnCode.substring(0, TrnCode.length()-1);
								
							if(!"".equals(IsReversal == null ? "" : IsReversal) && IsReversal.lastIndexOf("|") > -1)
								IsReversal = IsReversal.substring(0, IsReversal.length()-1);
															
							Logger.log("IsReversal : " + IsReversal + "\n AcAmt : " + AcAmt + "\n AcCcy : " + AcCcy, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
															
							ArrayList xmlParseData = new ArrayList();
							
							xmlParseData.add(requestDto.getGroupId()); // groupId 	0 
							xmlParseData.add(requestDto.getUserId());	//userId 1
							xmlParseData.add(requestDto.getUserId());	//loginId 2
							xmlParseData.add(requestDto.getTxnRefNo());	//txnRefNo	3
							xmlParseData.add(ReferenceNo); //ReferenceNoCHR	4
							xmlParseData.add(Branch); //BranchCHR 5	
							xmlParseData.add(SourceCode); //SourceCodeCHR 6
							xmlParseData.add(HostCode);	//HostCodeCHR 7
							xmlParseData.add(UserId); //UserIdCHR 8	
							xmlParseData.add(MakerDtTm); //MakerDtTmCHR 9
							xmlParseData.add(AuthId); //AuthIdCHR 10
							xmlParseData.add(SourceReference); //SourceReferenceCHR 11
							xmlParseData.add(UserReference); //UserReferenceCHR 12
							xmlParseData.add(NetworkCode); //NetworkCodeCHR 13
							xmlParseData.add(PaymentType); //PaymentTypeCHR	14 
							xmlParseData.add(PaymentTxnType); //PaymentTxnTypeCHR 15
							xmlParseData.add(TransferType); //TransferTypeCHR 16
							xmlParseData.add(Channel); //ChannelCHR 17	
							xmlParseData.add(Customer); //CustomerCHR 18
							xmlParseData.add(QueueCode); //QueueCodeCHR	 19
							xmlParseData.add(Status); //StatusCHR 20
							xmlParseData.add(EndToEndId); //EndToEndIdCI 21
							xmlParseData.add(InstructionDt); //InstructionDtCI 22
							xmlParseData.add(CrValDt); //CrValDtCI 23
							xmlParseData.add(DrValDt); //DrValDtCI 24
							xmlParseData.add(ActvnDt); //ActvnDtCI 25
							xmlParseData.add(OrigValDate); //OrigValDateCI 26
							xmlParseData.add(ServiceLevelCd); //ServiceLevelCdCI 27
							xmlParseData.add(BankOperCd); //BankOperCdCI 28
							xmlParseData.add(isGPI); //isGPICI 29
							xmlParseData.add(Nm); //Nm1CI 30
							xmlParseData.add(AdrLine1); //AdrLine1CI  31
							xmlParseData.add(NmDBTRAcc); //NmDBTRAccCI 32
							xmlParseData.add(OtherId); //OtherIdCI 33
							xmlParseData.add(Ccy); //CcyCI 34
							xmlParseData.add(AccountCtry); //AccountCtryCI 35
							xmlParseData.add(OtherId2); //OtherId2CI 36
							xmlParseData.add(Ccy2); //Ccy2CI 37
							xmlParseData.add(TrnRefno); //TrnRefnoACC 38
							xmlParseData.add(EventSrno); //EventSrnoACC 39
							xmlParseData.add(AmtTag); //AmtTagACC 40
							xmlParseData.add(AcCcy); //AcCcyACC 41
							xmlParseData.add(AcAmt); //AcAmtACC 42
							xmlParseData.add(FcyAmt); //AcBranchACC 43
							xmlParseData.add(AcBranch); //AcNoACC 44
							xmlParseData.add(AcNo); //DrCrIndicatorACC 45
							xmlParseData.add(DrCrIndicator); //DrCrIndicatorACC 46
							xmlParseData.add(LcyAmt); //LcyAmtACC 47
							xmlParseData.add(TrnCode); //TrnCodeACC 48
							xmlParseData.add(IsReversal); //IsReversalACC 49
							xmlParseData.add(requestDto.getUserId()); //IsReversalACC 50
							xmlParseData.add(txnStatus); //txnStatus 51
							xmlParseData.add(""); //gpiUetr 52
							Logger.log("xmlParseData arraylist :" + xmlParseData, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
							
							int insResult = -1;

							try
							{
								insResult = intgCntrl.addOBPMDTxnDetails(xmlParseData);
								
								Logger.log("Txn Details insResult : " + insResult, "EquitasIntegrations.java", logname, null, Logger.INFO,requestDto.getGroupId());
							}
							catch(Throwable t)
							{
								Logger.log("Error: in calling method addOBPMDtl : ", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
							}								
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing XML Inner catch : ", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
						}
					}
					catch (Throwable t) 
					{
						Logger.log("Error in parsing XML Outer catch : ","EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());							
					}
				}
			}
			else
			{
				Logger.log("Error in singleTxnFetch : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
		}
		else
		{
			Logger.log("Integration is stopped in singleTxnFetch due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}	
		
		Logger.log("singleTxnFetch Integration respResult  : " + respMap , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		
		return respMap;
	}
	
	public HashMap<String, String> updateHoldMarkingIntegration(EquitasIntegrationRequestDTO requestDto)
	{ 
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "UPDATE_ACCOUNT_FUND_TRANSFER";
		apiName = apiName.toUpperCase();
		String userAgent = "";
		String status 			= "F";
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		
		String logname		 	= apiName+"_EquitasIntegrations";
		
		Logger.log("Inside updateHoldMarkingIntegration custData ::"+requestDto.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);

		APIHandler api = new APIHandler(groupId,apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4010 Error in calling  method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "", flgBenefAcctType ="", earmarkType ="", transactionAmount ="", creditAccountNumber ="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4009 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				branchId 				= propMap.get("branchID") == null ? "" : propMap.get("branchID");
				user_Id 				= propMap.get("userID") == null ? "" : propMap.get("userID");
				token 					= propMap.get("token") == null ? "" : propMap.get("token");
				flgBenefAcctType 		= propMap.get("flgBenefAcctType") == null ? "" : propMap.get("flgBenefAcctType");
				earmarkType 			= propMap.get("earmarkType") == null ? "" : propMap.get("earmarkType");
			//	transactionAmount 		= propMap.get("transactionAmount") == null ? "" : propMap.get("transactionAmount");
				creditAccountNumber 	= propMap.get("creditAccountNumber") == null ? "" : propMap.get("creditAccountNumber");
				userAgent 				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				
			}
			else
			{
				Logger.log("Api updateHoldMarkingIntegration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			//select Query
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			ArrayList<String> holdMarkingData = new ArrayList<String>();
			ArrayList holdMarkingResult = new ArrayList();
			
			holdMarkingData.add(requestDto.getGroupId());	//0 groupId
			holdMarkingData.add(requestDto.getRgtn());	//1 transactionID
			
			
			try
			{
				
				holdMarkingResult = integContrl.getHoldMarkingData(holdMarkingData);
				
				Logger.log("getHoldMarkingData ::" + holdMarkingResult.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getHoldMarkingData", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			String transactionID = "", sendAccId = "";
			
			if(holdMarkingResult != null && holdMarkingResult.size() > 0)
			{
				String [] temp = (String []) holdMarkingResult.get(0);
				
				requestDto.setHoldNumber(temp[0] == null ? "" : temp[0]);
				
				transactionID	= (temp[1] == null ? "" : temp[1]).trim();	
				
				requestDto.setTransactionID(transactionID);
				requestDto.setNarrative(transactionID);
				
				Logger.log("getHoldMarkingData transactionID ::" + transactionID, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(branchId); //0
			reqValueList.add(user_Id); // 1
			reqValueList.add(token); //2
			reqValueList.add(flgBenefAcctType); //3
			reqValueList.add(requestDto.getDebitAccountNumber() == null ? "" : requestDto.getDebitAccountNumber()); //4
			reqValueList.add(requestDto.getHoldNumber() == null ? "" : requestDto.getHoldNumber()); //5
			reqValueList.add(earmarkType); //6
			reqValueList.add(requestDto.getTransactionAmount() == null ? "" : requestDto.getTransactionAmount()); //7
			reqValueList.add(requestDto.getNarrative() == null ? "" : requestDto.getNarrative()); //8
			reqValueList.add(creditAccountNumber); //9
			reqValueList.add(requestDto.getTransactionID() == null ? "" : requestDto.getTransactionID()); //10
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" :requestDto.getExternalReferenceId()); //11
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" :requestDto.getExternalReferenceId()); //12
			
			api.setReqValueList(reqValueList);			
			
			Logger.log("updateHoldMarkingIntegration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table 
			
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
					
			Logger.log("Before updateHoldMarkingIntegration insertEquitasApiDetails  :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				 insertResult = integContrl.insertEquitasApiDetails(customerData);
				  
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert updateHoldMarkingIntegration", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After updateHoldMarkingIntegration insertEquitasApiDetails  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside updateHoldMarkingIntegration getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" updateHoldMarkingIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("initiateDigiOrderUPIResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
					
					
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" updateHoldMarkingIntegration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				String responseCode = resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
				//respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("responseCode",resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode"));
				respResult.put("executionType",resultHM.get("executionType") == null ? "" : resultHM.get("executionType"));
				respResult.put("balanceHoldAmount",resultHM.get("balanceHoldAmount") == null ? "" : resultHM.get("balanceHoldAmount"));
				respResult.put("holdNumber",resultHM.get("holdNumber") == null ? "" : resultHM.get("holdNumber"));
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							status = "OK";
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing updateHoldMarkingIntegration  Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				// Update Account Fund TransferData Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				
				Logger.log("Update updateHoldMarkingIntegration Before  customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				int updateResult = -1;
				try
				{
					 updateResult = integContrl.updateEquitasApiDetails(customerData);
					  
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertUpdateAccountFundTransferData : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateHoldMarkingIntegration Integration  updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in updateHoldMarkingIntegration : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("updateHoldMarkingIntegration Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("updateHoldMarkingIntegration Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}

	// Deal Utilise
	
	public HashMap<String, String> getDealUtiliseIntegration(EquitasIntegrationRequestDTO requestDto)
	{ 
		
		HashMap<String,String> respResult = new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "DEAL_UTILISE_API";
		apiName = apiName.toUpperCase();
		String status 			= "F";
		String userAgent = "";
		
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		
		String logname		 	= apiName+"_EquitasIntegrations";
		
		Logger.log("Inside DealUtiliseAPI requestDto :"+requestDto.toString(), "API_Integrations.java", logname, null, Logger.DEBUG,groupId);

		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4010 Error in calling  method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "", channelID = "",  transactionType = "", transactionSubType = "";			
			String eventType ="", productType ="", productName ="";
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4010 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				branchId 			= propMap.get("branchID") == null ? "" : propMap.get("branchID");
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id 			= propMap.get("userID") == null ? "" : propMap.get("userID");
				token 				= propMap.get("token") == null ? "" : propMap.get("token");
				eventType 			= propMap.get("eventType") == null ? "" : propMap.get("eventType");
				productType 		= propMap.get("productType") == null ? "" : propMap.get("productType");
				productName 		= propMap.get("productName") == null ? "" : propMap.get("productName");
				userAgent 			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api DealUtiliseAPI Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);
			
			
			// Query to get creation time stamp
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			ArrayList<String> dealCreationTime = new ArrayList<String>();
			ArrayList dealCreationTimeData = new ArrayList();
			
			dealCreationTime.add(requestDto.getGroupId() == null ? "" : requestDto.getGroupId());	//0 groupId
			dealCreationTime.add(requestDto.getDealId() == null ? "" : requestDto.getDealId());	//1 dealId
			
			try
			{
				dealCreationTimeData = integContrl.getDealCreationTimeStamp(dealCreationTime);
				
				Logger.log("getDealCreationTimeStamp ::" + dealCreationTimeData.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getDealCreationTimeStamp", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			String dealTimeCreation= "", utilisationDate ="", dealCreationTImeStamp = "";
			
			if(dealCreationTimeData != null && dealCreationTimeData.size() > 0)
			{
				String [] tempDealCreation = (String []) dealCreationTimeData.get(0);				
				
				dealCreationTImeStamp = (tempDealCreation[1] == null ? "" : tempDealCreation[1]).trim();				
				
			}
			
			LocalDateTime currentDateTime = LocalDateTime.now();
			// Formatter for full timestamp (creationTimestamp)
			DateTimeFormatter creationTimestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			dealCreationTImeStamp = currentDateTime.format(creationTimestampFormatter);
			
			// Formatter for date only (utilisationDate)
			DateTimeFormatter cancellationDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			 utilisationDate = currentDateTime.format(cancellationDateFormatter);

			requestDto.setUtilisationDate(utilisationDate);
			requestDto.setCreationTimestamp(dealCreationTImeStamp);
			
			Logger.log(
				    "\n======= Utilisation & Deal Details =======" +
				    "\nUtilisation Date       :: " + utilisationDate +
				    "\nDeal Creation Timestamp:: " + dealCreationTImeStamp +
				    "\ngetUtilisationDate     :: " + requestDto.getUtilisationDate() +
				    "\ngetUtilisationAmt      :: " + requestDto.getUtilisationAmt() +
				    "\ngetUtilisationCcy      :: " + requestDto.getUtilisationCcy() +
				    "\ngetDealId              :: " + requestDto.getDealId() +
				    "\n=========================================",
				    "EquitasIntegrations.java", logname, null, Logger.INFO, groupId
				);

			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(branchId); //0
			reqValueList.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); //1
			reqValueList.add(token); //2
			reqValueList.add(eventType); //3
			reqValueList.add(requestDto.getDealId() == null ? "" : requestDto.getDealId()); //4
			reqValueList.add(requestDto.getCreationTimestamp() == null ? "" : requestDto.getCreationTimestamp()); //5
			reqValueList.add(productType); //6
			reqValueList.add(productName); //7
			reqValueList.add(requestDto.getUtilisationDate() == null ? "" : requestDto.getUtilisationDate()); //8
			reqValueList.add(requestDto.getUtilisationAmt() == null ? "" : requestDto.getUtilisationAmt()); //9
			reqValueList.add(requestDto.getUtilisationCcy() == null ? "" : requestDto.getUtilisationCcy()); //10
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//11
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//12
			
			api.setReqValueList(reqValueList);			
			
			Logger.log("DealUtiliseAPI Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
					
			Logger.log("Before  DealUtiliseAPIData :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert DealUtiliseAPIData", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After insertDealUtiliseData  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside DealUtiliseAPIData getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" insertDealUtiliseData Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("utiliseTradeResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
					
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" DealUtiliseAPIData Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("externalReferenceId",resultHM.get("externalReferenceId") == null ? "" : resultHM.get("externalReferenceId"));
				respResult.put("responseTimeStamp",resultHM.get("responseTimeStamp") == null ? "" : resultHM.get("responseTimeStamp"));
				respResult.put("status",resultHM.get("status") == null ? "" : resultHM.get("status"));
				respResult.put("fmDealId",resultHM.get("fmDealId") == null ? "" : resultHM.get("fmDealId"));
				respResult.put("message",resultHM.get("message") == null ? "" : resultHM.get("message"));
				respResult.put("eventType",resultHM.get("eventType") == null ? "" : resultHM.get("eventType"));
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							status = "OK";
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing DealUtiliseAPIData Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				// Update Account Fund TransferData Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				Logger.log("DealUtiliseAPIData Integration Before  customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				int updateResult = -1;
				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
					   
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling DealUtiliseAPIData : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("DealUtiliseAPIData Integration updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				
			}
			else
			{
				Logger.log("Error in DealUtiliseAPIData : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("DealUtiliseAPIData Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("DealUtiliseAPIData Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	// Deal Cancel
	
	public HashMap<String, String> getDealCancelIntegration(EquitasIntegrationRequestDTO requestDto)
	{ 
		
		HashMap<String,String> respResult = new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "DEAL_CANCEL_API";
		apiName = apiName.toUpperCase();
		String status 			= "F";
		String userAgent = "";
		
		String groupId			= requestDto.getGroupId() == null ? "OEQ" : requestDto.getGroupId(); 
		
		String logname		 	= apiName+"_EquitasIntegrations";
		
		Logger.log("Inside DealCancelAPI : " + " groupId : " + requestDto.getGroupId() + " custData : "+requestDto.toString(), "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
		Logger.log("groupId :"+groupId, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId); 

		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(groupId, api.getApiName());  

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4011 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "",channelID = "", transactionType = "", transactionSubType = "";
			String eventType ="", productType ="", productName ="";
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4011 Error in  getApiPropDetails()  ", "API_Integrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		 = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	 = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				branchId			 = propMap.get("branchID") == null ? "" : propMap.get("branchID");
				channelID			 = propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		 = propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	 = propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id 			 = propMap.get("userID") == null ? "" : propMap.get("userID");
				token 				 = propMap.get("token") == null ? "" : propMap.get("token");
				eventType 			 = propMap.get("eventType") == null ? "" : propMap.get("eventType");
				productType 		 = propMap.get("productType") == null ? "" : propMap.get("productType");
				productName 		 = propMap.get("productName") == null ? "" : propMap.get("productName");
				userAgent 			 = propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api DealCancelAPI Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "API_Integrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			ArrayList<String> dealCreationTime = new ArrayList<String>();
			ArrayList dealCreationTimeData = new ArrayList();
			
			dealCreationTime.add(requestDto.getGroupId() == null ? "" : requestDto.getGroupId());	//0 groupId
			dealCreationTime.add(requestDto.getDealId() == null ? "" : requestDto.getDealId());	//1 dealId
			
			try
			{
				dealCreationTimeData = integContrl.getDealCreationTimeStamp(dealCreationTime);
				
				Logger.log("getDealCreationTimeStamp ::" + dealCreationTimeData.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getDealCreationTimeStamp", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			String dealTimeCreation= "", cancellationDate ="";
			
			if(dealCreationTimeData != null && dealCreationTimeData.size() > 0)
			{
				String [] tempDealCreation = (String []) dealCreationTimeData.get(0);				
				dealTimeCreation	= (tempDealCreation[0] == null ? "" : tempDealCreation[0]).trim();
				Logger.log("DealTimeCreation ::" + dealTimeCreation, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
				
			} 
						
			LocalDateTime currentDateTime = LocalDateTime.now();

			// Formatter for full timestamp (creationTimestamp)
			DateTimeFormatter creationTimestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			String creationTimestamp = currentDateTime.format(creationTimestampFormatter);

			// Formatter for date only (cancellationDate)
			DateTimeFormatter cancellationDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			 cancellationDate = currentDateTime.format(cancellationDateFormatter);

			requestDto.setCancellationDate(cancellationDate);
			requestDto.setCreationTimestamp(creationTimestamp);

			Logger.log(
				    "\n======= Cancellation Details =======" +
				    "\nCancellation Date        :: " + cancellationDate +
				    "\nCreation Timestamp       :: " + creationTimestamp +
				    "\ngetCancellationDate      :: " + requestDto.getCancellationDate() +
				    "\ngetCancellationAmt       :: " + requestDto.getCancellationAmt() +
				    "\ngetCancellationCcy       :: " + requestDto.getCancellationCcy() +
				    "\ngetCancellationNearRate  :: " + requestDto.getCancellationNearRate() +
				    "\ngetExternalReferenceId   :: " + requestDto.getExternalReferenceId() +
				    "\n===================================",
				    "EquitasIntegrations.java", logname, null, Logger.INFO, groupId
				);

			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(branchId); //0
			reqValueList.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); //1
			reqValueList.add(token); //2
			reqValueList.add(eventType); //3
			reqValueList.add(requestDto.getDealId() == null ? "" : requestDto.getDealId()); //4
			reqValueList.add(requestDto.getCreationTimestamp() == null ? "" : requestDto.getCreationTimestamp()); //5
			reqValueList.add(productType); //6
			reqValueList.add(productName); //7
			reqValueList.add(requestDto.getCancellationDate() == null ? "" : requestDto.getCancellationDate()); //8
			reqValueList.add(requestDto.getCancellationAmt() == null ? "" : requestDto.getCancellationAmt()); //9
			reqValueList.add(requestDto.getCancellationCcy() == null ? "" : requestDto.getCancellationCcy()); //10
			reqValueList.add(requestDto.getCancellationNearRate() == null ? "" : requestDto.getCancellationNearRate()); //11
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//12
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//13
			
			api.setReqValueList(reqValueList);			
			
			Logger.log("DealCancelAPI Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
					
			Logger.log("Before  DealCancelAPIData :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				 insertResult = integContrl.insertEquitasApiDetails(customerData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert DealCancelAPIData", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After DealCancelAPIData  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" DealCancelAPIData Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("cancelTradeResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
					
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" DealCancelAPIData Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("externalReferenceId",resultHM.get("externalReferenceId") == null ? "" : resultHM.get("externalReferenceId"));
				respResult.put("responseTimeStamp",resultHM.get("responseTimeStamp") == null ? "" : resultHM.get("responseTimeStamp"));
				respResult.put("status",resultHM.get("status") == null ? "" : resultHM.get("status"));
				respResult.put("fmDealId",resultHM.get("fmDealId") == null ? "" : resultHM.get("fmDealId"));
				respResult.put("message",resultHM.get("message") == null ? "" : resultHM.get("message"));
				respResult.put("eventType",resultHM.get("eventType") == null ? "" : resultHM.get("eventType"));
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							status = "OK";
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing DealCancelAPIData Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				// Update Account Fund TransferData Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				Logger.log("DealCancelAPIData Integration Before  customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
				
				int updateResult = -1;
				try
				{
					 updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling DealCancelAPIData : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("insertDealCancelData Integration  updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
				
				// Update Account FundT ransferData end
				
				
				//transaction moved to close status
				int updateTxnCloseResult = -1;
				try
				{
					ArrayList txnStatusUpdReq = new ArrayList();
					txnStatusUpdReq.add(requestDto.getGroupId());
					txnStatusUpdReq.add(requestDto.getRgtn());
					updateTxnCloseResult = integContrl.updateTxnCloseStatus(txnStatusUpdReq);
					
					Logger.log("updateTxnCloseStatus update query status : " + updateTxnCloseResult , "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnCloseStatus : " + updateTxnCloseResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("Error in DealCancelAPI : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("DealCancelAPI Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("DealCancelAPI Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}

	// Deal Book
	
	public HashMap<String, String> getDealBookIntegration(EquitasIntegrationRequestDTO requestDto)
	{ 
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
		
		EquitasIntegrationService equitService = new EquitasIntegrationService();
		
		String apiName		= "DEAL_BOOK_API";
		String userAgent = "";
		apiName = apiName.toUpperCase();
		String logname		 	= apiName+"_EquitasIntegrations";
		
		String status = "", groupId = "",userIdd = "",creationTimestamp ="", tradeExternalReference ="", tradeDate ="", tradeTime ="", systemDate ="", comment1 ="", comment2 ="", comment3 ="";
		String fixingDate = "", settlementCurrency ="", exchangeCurrencyOneAmount ="", exchangeCurrencyOneCurrency ="", dealtCurrency = "", valueDate ="", spotDate ="", settlementMethod ="", currency1 = "", currency2 = "";
		String quotation ="", rate ="", spotRate ="", fwdPoints ="", agreedMargin ="", ibPlusMargin ="", sendAmount ="", sendCurrency ="", sendCountryCode = "";
		String sendNotionalAmount = "";
		String recvAmount = "";
		String conversionrateapplied = "";

		groupId		= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		
		if(requestDto.getApiCallFrom().equalsIgnoreCase("INTERNAL"))
		{
			
			ArrayList txnData = new ArrayList();
			ArrayList<String> dealTransactionData = new ArrayList<String>();
			dealTransactionData.add(requestDto.getGroupId());
			dealTransactionData.add(requestDto.getUserId());
			dealTransactionData.add(requestDto.getRgtn());
			
			try
			{
				txnData = integContrl.getDealTransactionDetails(dealTransactionData);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			 /*
			if(txnData != null && txnData.size() > 0)
			{
				String [] temp = (String []) txnData.get(0);
				
				String txnConversionRate = temp[7] == null ? "" : temp[7];
				String txnTotalspread	 = temp[5] == null ? "" : temp[5];
				
				double doubleConversionRate = Double.parseDouble(txnConversionRate);
				double doubleTotalspread    = Double.parseDouble(txnTotalspread);
				
				DecimalFormat df = new DecimalFormat("#.00");
				String finalConversionRate = df.format(doubleConversionRate);
				
				String finalTotalspread = df.format(doubleTotalspread);
				
				Logger.log(" FinalConversionRate ::" + finalConversionRate, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				Logger.log(" FinalTotalspread ::" + finalTotalspread, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				recvAmount = (temp[3] == null) ? "" : temp[3];			

				try {
				   
				    double recv = Double.parseDouble(recvAmount);
				    double rateF = Double.parseDouble(txnConversionRate);
				    double result = recv * rateF;
				  
				    sendNotionalAmount = String.valueOf(result);
				    
				} catch (NumberFormatException e) {				
					sendNotionalAmount = "0";
 					Logger.log("Invalid number format:", "EquitasIntegrations.java",logname, e, Logger.CRITICAL,requestDto.getGroupId());

				}
				
				

				
		        requestDto.setSendCurrency(temp[0] == null ? "" : temp[0]); // 0 sendCurrencyCode 
				requestDto.setCurrency(temp[1] == null ? "" : temp[1]);   // 1 recvCurrencyCode 
				requestDto.setSendAmount(sendNotionalAmount); // 2 sendAmount
				requestDto.setAmount(temp[3] == null ? "" : temp[3]);    // 3 recvAmount || 
				requestDto.setRate(finalConversionRate);     // 4 conversionRate
				requestDto.setSpotRate(finalConversionRate); 
				requestDto.setAgreedMargin(finalTotalspread); // 5 totalspread
				requestDto.setCurrency1(temp[1] == null ? "" : temp[1]);  //  1 recvCurrencyCode
				requestDto.setCurrency2(temp[0] == null ? "" : temp[0]);  // 0 sendCurrencyCode
				requestDto.setDealtCurrency(temp[1] == null ? "" : temp[1]); //1 recvCurrencyCode 
				requestDto.setSettlementCurrency(temp[1] == null ? "" : temp[1]); //1 recvCurrencyCode
				requestDto.setFwdPoints("0.0");
				requestDto.setIbPlusMargin(finalTotalspread); //5 totalspread 
				requestDto.setSendCountry(temp[6] == null ? "" : temp[6]);
				
						
			}*/
			
			if(txnData != null && txnData.size() > 0)
			{
				String[] temp = (String[]) txnData.get(0);

				String txnConversionRate = temp[7] == null ? "" : temp[7];
				String txnTotalspread    = temp[5] == null ? "" : temp[5];

				double doubleConversionRate = 0.0;
				double doubleTotalspread    = 0.0;

				try
				{
				    doubleConversionRate = Double.parseDouble(txnConversionRate);
				}
				catch (NumberFormatException e)
				{
				    Logger.log("Invalid txnConversionRate format: " + txnConversionRate,
				        "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
				}

				try
				{
				    doubleTotalspread = Double.parseDouble(txnTotalspread);
				}
				catch (NumberFormatException e)
				{
				    Logger.log("Invalid txnTotalspread format: " + txnTotalspread,
				        "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
				}

				DecimalFormat df = new DecimalFormat("0.00");
				df.setRoundingMode(RoundingMode.HALF_UP);

				String finalConversionRate = df.format(doubleConversionRate); // booking rate
				String finalTotalspread    = df.format(doubleTotalspread);
				String finalSpotRate       = "";   // askRate from getExRates API
				String finalAgreedMargin   = "";   // askRate - spot/IBR rate

				String recvCurrencyCode = (temp[1] == null) ? "" : temp[1];
				String sendCurrencyCode = (temp[0] == null) ? "" : temp[0];
				recvAmount = (temp[3] == null) ? "" : temp[3];

				Logger.log("FinalConversionRate (before validation) :: " + finalConversionRate,
				    "EquitasIntegrations.java", logname, null, Logger.DEBUG, groupId);
				Logger.log("FinalTotalspread :: " + finalTotalspread,
				    "EquitasIntegrations.java", logname, null, Logger.DEBUG, groupId);
				Logger.log("recvCurrencyCode :: " + recvCurrencyCode + " | recvAmount :: " + recvAmount,
				    "EquitasIntegrations.java", logname, null, Logger.DEBUG, groupId);

				if (recvAmount == null || recvAmount.trim().isEmpty())
				{
				    Logger.log("recvAmount is null or empty, skipping validation. sendNotionalAmount set to 0.",
				        "EquitasIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				    sendNotionalAmount = "0";
				}
				else
				{
				    if ("USD".equalsIgnoreCase(recvCurrencyCode))
				    {
				        try
				        {
				            BigDecimal recvAmountBD = new BigDecimal(recvAmount.trim());
				            BigDecimal thresholdBD  = new BigDecimal("25000");

				            if (recvAmountBD.compareTo(thresholdBD) >= 0
				                    && "BRANCH".equalsIgnoreCase(requestDto.getChannelId()))
				            {
				                // USD >= 25000 + BRANCH: Use PREDEAL_RATE as booking rate
				                // getExRates NOT called; spotRate and agreedMargin fallback to DB
				                Logger.log("USD >= 25000 (BRANCH): Fetching rate from PREDEAL_RATE."
				                    + " recvAmount: " + recvAmount,
				                    "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

				                String propertyRate = EnvProperties.getPropertyValue("PREDEAL_RATE") == null ? "0" : EnvProperties.getPropertyValue("PREDEAL_RATE");

				                if (propertyRate != null && !propertyRate.trim().isEmpty())
				                {
				                    try
				                    {
				                        double propertyRateDouble = Double.parseDouble(propertyRate.trim());
				                        finalConversionRate       = df.format(propertyRateDouble);

				                        Logger.log("USD >= 25000 (BRANCH): finalConversionRate updated from PREDEAL_RATE: "
				                            + finalConversionRate,
				                            "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
				                    }
				                    catch (NumberFormatException e)
				                    {
				                        Logger.log("USD >= 25000 (BRANCH): Invalid format in PREDEAL_RATE: "
				                            + propertyRate + " | Keeping existing finalConversionRate: " + finalConversionRate,
				                            "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
				                    }
				                }
				                else
				                {
				                    Logger.log("USD >= 25000 (BRANCH): PREDEAL_RATE is null/empty."
				                        + " Keeping existing finalConversionRate: " + finalConversionRate,
				                        "EquitasIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				                }

				                // spotRate and agreedMargin fallback to DB values for BRANCH path
				                finalSpotRate     = finalConversionRate;
				                finalAgreedMargin = finalTotalspread;

				                Logger.log("USD >= 25000 (BRANCH): finalSpotRate (fallback): " + finalSpotRate
				                    + " | finalAgreedMargin (fallback): " + finalAgreedMargin,
				                    "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
				            }
				            else
				            {
				                // USD < 25000 or non-BRANCH: Call getExRates for askRate
				                Logger.log("USD < 25000 (or non-BRANCH): Calling getExRates API for askRate."
				                    + " recvAmount: " + recvAmount,
				                    "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

				                Map<String, String> exRateResultMap = new HashMap<String, String>();

				                try
				                {
				                    Date todayeDate = new Date();
				                    String clientGeneratedRefNumber = ("" + new SecureRandom().nextInt())
				                        .replace("-", "").substring(0, 4)
				                        + new SimpleDateFormat("yyyyMMddHHmmssSSS", Locale.ENGLISH).format(todayeDate);

				                    requestDto.setClientGenRefNo(clientGeneratedRefNumber.trim());
				                    requestDto.setExRateCurrency(recvCurrencyCode + sendCurrencyCode);

				                    Logger.log("USD getExRates call. clientGeneratedRefNumber: " + clientGeneratedRefNumber
				                        + " | ExRateCurrency: " + requestDto.getExRateCurrency(),
				                        "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

				                    exRateResultMap = getExRates(requestDto);

				                    Logger.log("USD getExRates API response: " + exRateResultMap,
				                        "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
				                }
				                catch (Throwable t)
				                {
				                    Logger.log("USD: Error calling getExRates API.",
				                        "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				                }

				                if (exRateResultMap != null
				                    && exRateResultMap.get("askRate") != null
				                    && !exRateResultMap.get("askRate").trim().isEmpty())
				                {
				                    String askRateStr = exRateResultMap.get("askRate").trim();

				                    try
				                    {
				                        double askRateDouble         = Double.parseDouble(askRateStr);
				                        double currentConversionRate = Double.parseDouble(finalConversionRate);
				                        double agreedMarginDouble     = currentConversionRate - askRateDouble;

				                        finalSpotRate     = df.format(askRateDouble);
				                        finalAgreedMargin = df.format(agreedMarginDouble);

				                        Logger.log("USD getExRates: askRate (spotRate): " + finalSpotRate
				                            + " | bookingRate (finalConversionRate): " + finalConversionRate
				                            + " | agreedMargin: " + finalAgreedMargin,
				                            "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
				                    }
				                    catch (NumberFormatException e)
				                    {
				                        Logger.log("USD getExRates: Invalid format in askRate: " + askRateStr
				                            + " | Keeping existing finalConversionRate: " + finalConversionRate,
				                            "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
				                    }
				                }
				                else
				                {
				                    Logger.log("USD getExRates: askRate is null/empty in exRateResultMap."
				                        + " Keeping existing finalConversionRate: " + finalConversionRate,
				                        "EquitasIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				                }
				            }
				        }
				        catch (NumberFormatException e)
				        {
				            Logger.log("USD: Invalid recvAmount format: " + recvAmount
				                + " | Skipping USD validation. Keeping existing finalConversionRate: " + finalConversionRate,
				                "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
				        }
				    }
				    else
				    {
				        // Non-USD: Call getExRates (same logic applies for all currencies)
				        Logger.log("Non-USD flow. recvCurrencyCode: " + recvCurrencyCode
				            + " | Calling getExRates API for askRate.",
				            "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

				        Map<String, String> exRateResultMap = new HashMap<String, String>();

				        try
				        {
				            Date todayeDate = new Date();
				            String clientGeneratedRefNumber = ("" + new SecureRandom().nextInt())
				                .replace("-", "").substring(0, 4)
				                + new SimpleDateFormat("yyyyMMddHHmmssSSS", Locale.ENGLISH).format(todayeDate);

				            requestDto.setClientGenRefNo(clientGeneratedRefNumber.trim());
				            requestDto.setExRateCurrency(recvCurrencyCode + sendCurrencyCode);

				            Logger.log("Non-USD getExRates call. clientGeneratedRefNumber: " + clientGeneratedRefNumber
				                + " | ExRateCurrency: " + requestDto.getExRateCurrency(),
				                "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

				            exRateResultMap = getExRates(requestDto);

				            Logger.log("Non-USD getExRates API response: " + exRateResultMap,
				                "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
				        }
				        catch (Throwable t)
				        {
				            Logger.log("Non-USD: Error calling getExRates API.",
				                "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				        }

				        if (exRateResultMap != null
				            && exRateResultMap.get("askRate") != null
				            && !exRateResultMap.get("askRate").trim().isEmpty())
				        {
				            String askRateStr = exRateResultMap.get("askRate").trim();

				            try
				            {
				                double askRateDouble         = Double.parseDouble(askRateStr);
				                double currentConversionRate = Double.parseDouble(finalConversionRate);
				                double agreedMarginDouble     = askRateDouble - currentConversionRate;

				                finalSpotRate     = df.format(askRateDouble);
				                finalAgreedMargin = df.format(agreedMarginDouble);

				                Logger.log("Non-USD getExRates: askRate (spotRate): " + finalSpotRate
				                    + " | bookingRate (finalConversionRate): " + finalConversionRate
				                    + " | agreedMargin: " + finalAgreedMargin,
				                    "EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
				            }
				            catch (NumberFormatException e)
				            {
				                Logger.log("Non-USD getExRates: Invalid format in askRate: " + askRateStr
				                    + " | Keeping existing finalConversionRate: " + finalConversionRate,
				                    "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
				            }
				        }
				        else
				        {
				            Logger.log("Non-USD getExRates: askRate is null/empty."
				                + " Keeping existing finalConversionRate: " + finalConversionRate,
				                "EquitasIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				        }
				    }

				    // sendNotionalAmount = recvAmount * finalConversionRate (for all)
				    try
				    {
				        double recv   = Double.parseDouble(recvAmount);
				        double rateF  = Double.parseDouble(finalConversionRate);
				        double result = recv * rateF;
				        sendNotionalAmount = df.format(result);

				        Logger.log("sendNotionalAmount: " + sendNotionalAmount
				            + " | recvAmount: " + recvAmount
				            + " | finalConversionRate: " + finalConversionRate,
				            "EquitasIntegrations.java", logname, null, Logger.DEBUG, groupId);
				    }
				    catch (NumberFormatException e)
				    {
				        sendNotionalAmount = "0";
				        Logger.log("Invalid number format in sendNotionalAmount calculation."
				            + " recvAmount: " + recvAmount
				            + " | finalConversionRate: " + finalConversionRate,
				            "EquitasIntegrations.java", logname, e, Logger.CRITICAL, requestDto.getGroupId());
				    }
				}

				requestDto.setSendCurrency(temp[0] == null ? "" : temp[0]);          // 0 sendCurrencyCode
				requestDto.setCurrency(temp[1] == null ? "" : temp[1]);              // 1 recvCurrencyCode
				requestDto.setSendAmount(sendNotionalAmount);                         // sendNotionalAmount
				requestDto.setAmount(temp[3] == null ? "" : temp[3]);                // 3 recvAmount
				requestDto.setRate(finalConversionRate);                             // booking rate (txnConversionRate)
				requestDto.setSpotRate(finalSpotRate);                               // askRate from getExRates API
				requestDto.setAgreedMargin(finalAgreedMargin);                       // askRate - spot/IBR rate
				requestDto.setCurrency1(temp[1] == null ? "" : temp[1]);             // 1 recvCurrencyCode
				requestDto.setCurrency2(temp[0] == null ? "" : temp[0]);             // 0 sendCurrencyCode
				requestDto.setDealtCurrency(temp[1] == null ? "" : temp[1]);         // 1 recvCurrencyCode
				requestDto.setSettlementCurrency(temp[1] == null ? "" : temp[1]);    // 1 recvCurrencyCode
				requestDto.setFwdPoints("0.0");
				requestDto.setIbPlusMargin(finalTotalspread);                        // 5 totalspread from DB
				requestDto.setSendCountry(temp[6] == null ? "" : temp[6]);           // 6 sendCountryCode
			}
			
		}
		
		status 							= "F";
		sendCurrency					= requestDto.getSendCurrency() == null ? "" : requestDto.getSendCurrency();
		exchangeCurrencyOneCurrency		= requestDto.getCurrency() == null ? "" : requestDto.getCurrency();
		sendAmount						= requestDto.getSendAmount() == null ? "" : requestDto.getSendAmount();
		exchangeCurrencyOneAmount		= requestDto.getAmount() == null ? "" : requestDto.getAmount();
		rate							= requestDto.getRate() == null ? "" : requestDto.getRate();
		spotRate						= requestDto.getSpotRate() == null ? "" : requestDto.getSpotRate();
		agreedMargin					= requestDto.getAgreedMargin() == null ? "" : requestDto.getAgreedMargin();
		currency1						= requestDto.getCurrency1() == null ? "" : requestDto.getCurrency1();
		currency2						= requestDto.getCurrency2() == null ? "" : requestDto.getCurrency2();
		dealtCurrency 					= requestDto.getDealtCurrency() == null ? "" : requestDto.getDealtCurrency();
		settlementCurrency				= requestDto.getSettlementCurrency() == null ? "" : requestDto.getSettlementCurrency();
		fwdPoints						= requestDto.getFwdPoints() == null ? "" : requestDto.getFwdPoints();
		ibPlusMargin					= requestDto.getIbPlusMargin() == null ? "" : requestDto.getIbPlusMargin();
			
		
		Logger.log("Inside DealBookAPI custData :"+requestDto.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);

		Logger.log("Inside DealBookAPI requestDto.getCurrency2() :"+requestDto.getCurrency2() + "| Currency2 ::" + currency2, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName.toUpperCase());

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4012 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "",channelID = "", transactionType = "", transactionSubType = "", partyId = "", partyName ="", id ="", name ="", eventType ="", trader ="";			
			String sourceSystem ="", tradeStatus ="", productType ="", productName ="", deliverable ="", fixingSource ="", cutoff ="", buySellType ="", quoteBasis ="";
			String partyIdOne ="", partyNameOne ="", idOne= ""; 
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4012 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				branchId 			= propMap.get("branchID") == null ? "" : propMap.get("branchID");
				channelID			= propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		= propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	= propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				user_Id 			= propMap.get("userID") == null ? "" : propMap.get("userID");
				token 				= propMap.get("token") == null ? "" : propMap.get("token");
				partyId				= propMap.get("partyId") == null ? "" : propMap.get("partyId");
				partyName			= propMap.get("partyName") == null ? "" : propMap.get("partyName");
				id					= propMap.get("id") == null ? "" : propMap.get("id");
				name				= propMap.get("name") == null ? "" : propMap.get("name");
				eventType	= propMap.get("eventType") == null ? "" : propMap.get("eventType");
				trader			= propMap.get("trader") == null ? "" : propMap.get("trader");
				sourceSystem	= propMap.get("sourceSystem") == null ? "" : propMap.get("sourceSystem");
				tradeStatus		= propMap.get("tradeStatus") == null ? "" : propMap.get("tradeStatus");
				productType		= propMap.get("productType") == null ? "" : propMap.get("productType");
				productName		= propMap.get("productName") == null ? "" : propMap.get("productName");
				deliverable		= propMap.get("deliverable") == null ? "" : propMap.get("deliverable");
				fixingSource	= propMap.get("fixingSource") == null ? "" : propMap.get("fixingSource");
				cutoff			= propMap.get("cutoff") == null ? "" : propMap.get("cutoff");
				buySellType		= propMap.get("buySellType") == null ? "" : propMap.get("buySellType");
				quoteBasis		= propMap.get("quoteBasis") == null ? "" : propMap.get("quoteBasis");
				partyIdOne		= propMap.get("partyIdOne") == null ? "" : propMap.get("partyIdOne");
				partyNameOne	= propMap.get("partyNameOne") == null ? "" : propMap.get("partyNameOne");
				idOne			= propMap.get("idOne") == null ? "" : propMap.get("idOne");
				
				comment1		= propMap.get("comment1") == null ? "" : propMap.get("comment1");
				comment2		= propMap.get("comment2") == null ? "" : propMap.get("comment2");
				comment3		= propMap.get("comment3") == null ? "" : propMap.get("comment3");
				quotation		= propMap.get("quotation") == null ? "" : propMap.get("quotation");
				settlementMethod	= propMap.get("settlementMethod") == null ? "" : propMap.get("settlementMethod");
				userAgent		= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api logname Integration properties not found  ", "EquitasIntegrations.java", "logname", null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);
			
			LocalDateTime currentDateTime = LocalDateTime.now();
			DateTimeFormatter creationTimestampFormatterr = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			//String creationTimestampDate = currentDateTime.format(creationTimestampFormatterr);
			String yyyymmddthhmmss = currentDateTime.format(creationTimestampFormatterr);
			
			Logger.log("CreationTimestampDate ::" + yyyymmddthhmmss, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			// Get today's date
	        LocalDate today = LocalDate.now();
	        
	        // Get the next day's date
	        LocalDate nextDay = today.plusDays(1);
	        
	        // Get the day of the week for the next day
	        DayOfWeek nextDayOfWeek = nextDay.getDayOfWeek();
	        
	        LocalDate checkNextWeekendDate;
	        
	        // Check if the next day is Saturday or Sunday
	        if (nextDayOfWeek == DayOfWeek.SATURDAY) {
	        	 // Get the next day's date
	            checkNextWeekendDate = today.plusDays(2);
	        } 
	        else if(nextDayOfWeek == DayOfWeek.SUNDAY){
	        	checkNextWeekendDate = today.plusDays(1);
	        }else {
	        	checkNextWeekendDate = nextDay;
	        }
	        
	        // Define a custom format
	        DateTimeFormatter holidayCheckFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	        
	        // Convert LocalDate to String with custom format
	        String checkNextWeekendDateStr = checkNextWeekendDate.format(holidayCheckFormatter);
	        ArrayList spotDateReq = new ArrayList();
	        ArrayList spotDateRes = new ArrayList();
	        boolean nextHoliday = true;
	        spotDateReq.add(requestDto.getGroupId());
	        spotDateReq.add(requestDto.getSendCurrency());
	        spotDateReq.add(requestDto.getSendCountry());
	        spotDateReq.add(checkNextWeekendDateStr);
	        try
			{
	        	do {
	        		Logger.log("spotDare Request Data : " + checkNextWeekendDateStr + " || " +  spotDateReq, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
	        		spotDateRes = integContrl.getSpotRateDate(spotDateReq);
	        		Logger.log("spotDateRes Response Data : " + spotDateRes + " || " +  spotDateRes.size(), "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
	        		if(spotDateRes.size() >= 1)
	        		{
	        			checkNextWeekendDate = checkNextWeekendDate.plusDays(1);
	        			checkNextWeekendDateStr = checkNextWeekendDate.format(holidayCheckFormatter);
	        		}
	        		else
	        		{
	        			nextHoliday = false;
	        		}
	        	}while(nextHoliday);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			requestDto.setCreationTimestamp(yyyymmddthhmmss);
			
			LocalDate currentdate = LocalDate.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			//String tradeDateTime = currentdate.format(formatter);
			String yyyymmdd = currentdate.format(formatter);
			
			Logger.log("TradeDateTime ::" + yyyymmdd, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			requestDto.setTradeDate(yyyymmdd);
			
			LocalTime currentTime = LocalTime.now();
	        DateTimeFormatter formattertime = DateTimeFormatter.ofPattern("HH:mm:ss");
	       
	        //String tradeTimeFormate = currentTime.format(formattertime);
	        String hhmmss = currentTime.format(formattertime);
	        
	        Logger.log("TradeTimeFormate ::" + hhmmss, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
	        
	        requestDto.setTradeTime(hhmmss);
	        requestDto.setSystemDate(yyyymmdd);
	        requestDto.setCaptureDate(yyyymmddthhmmss);
	        
	        Logger.log("Capture Date ::" + requestDto.getCaptureDate(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
	        
	        LocalDate futureDate  = currentdate.plusDays(4);
	        
	        DateTimeFormatter formatFuture = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			String fourDayFrom = futureDate .format(formatFuture);
	        
			requestDto.setFixingDate(yyyymmdd);
			requestDto.setValueDate(yyyymmdd);
			requestDto.setSpotDate(checkNextWeekendDateStr);
			requestDto.setSettlementDate(yyyymmdd);
			
			Logger.log("SettlementDate ::" + requestDto.getSettlementDate(), "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			
			
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(branchId); //0
			reqValueList.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); //1
			reqValueList.add(token); //2
			reqValueList.add(partyId); //3
			reqValueList.add(partyName); //4
			reqValueList.add(id); //5
			reqValueList.add(name); //6
			reqValueList.add(eventType); //7
			reqValueList.add(requestDto.getCreationTimestamp() == null ? "" : requestDto.getCreationTimestamp()); //8
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//9
			reqValueList.add(requestDto.getTradeDate() == null ? "" : requestDto.getTradeDate()); //10
			reqValueList.add(requestDto.getTradeTime() == null ? "" : requestDto.getTradeTime()); //11
			reqValueList.add(trader); //12
			reqValueList.add(requestDto.getSystemDate() == null ? "" : requestDto.getSystemDate()); //13
			reqValueList.add(requestDto.getCaptureDate() == null ? "" : requestDto.getCaptureDate()); //14
			reqValueList.add(sourceSystem); //15
			reqValueList.add(tradeStatus); //16
			reqValueList.add(comment1); //17
			reqValueList.add(comment2); //18
			reqValueList.add(comment3); //19
			reqValueList.add(productType); //20
			reqValueList.add(productName); //21
			reqValueList.add(deliverable); //22
			reqValueList.add(requestDto.getFixingDate() == null ? "" : requestDto.getFixingDate()); //23
			reqValueList.add(requestDto.getSettlementDate() == null ? "" : requestDto.getSettlementDate()); //24
			reqValueList.add(settlementCurrency); //25
			reqValueList.add(fixingSource); //26
			reqValueList.add(cutoff); //27
			reqValueList.add(exchangeCurrencyOneAmount); //28
			reqValueList.add(exchangeCurrencyOneCurrency); //29
			reqValueList.add(requestDto.getSendAmount() == null ? "" : requestDto.getSendAmount()); //30
			reqValueList.add(requestDto.getSendCurrency() == null ? "" : requestDto.getSendCurrency()); //31
			reqValueList.add(buySellType); //32
			reqValueList.add(dealtCurrency); //33
			reqValueList.add(requestDto.getValueDate() == null ? "" : requestDto.getValueDate()); //34
			reqValueList.add(requestDto.getSpotDate() == null ? "" : requestDto.getSpotDate()); //35
			reqValueList.add(settlementMethod); //36
			reqValueList.add(currency1); //37
			reqValueList.add(currency2); //38
			reqValueList.add(quoteBasis); //39
			reqValueList.add(quotation); //40
			reqValueList.add(rate); //41
			reqValueList.add(spotRate); //42
			reqValueList.add(fwdPoints); //43
			reqValueList.add(agreedMargin); //44
			reqValueList.add(ibPlusMargin); //45
			reqValueList.add(partyIdOne); //46
			reqValueList.add(partyNameOne); //47
			reqValueList.add(idOne); //48
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//49
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //conversationID//50
			
			api.setReqValueList(reqValueList);			
			
			Logger.log("insertDealBookData  Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table 
			
			// EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId
					
			Logger.log("Before  insertDealBookData :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
				   
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert insertDealBookData", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After insertDealBookData insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log(" InsertDealBookData Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("bookTradeResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
					
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				Logger.log("deal response for rgtn  ::" + requestDto.getRgtn(),"EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

				Logger.log(" DealBookAPI Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("externalReferenceId",resultHM.get("externalReferenceId") == null ? "" : resultHM.get("externalReferenceId"));
				respResult.put("responseTimeStamp",resultHM.get("responseTimeStamp") == null ? "" : resultHM.get("responseTimeStamp"));
				respResult.put("status",resultHM.get("status") == null ? "" : resultHM.get("status"));
				respResult.put("fmDealId",resultHM.get("fmDealId") == null ? "" : resultHM.get("fmDealId"));
				respResult.put("message",resultHM.get("message") == null ? "" : resultHM.get("message"));
				respResult.put("eventType",resultHM.get("eventType") == null ? "" : resultHM.get("eventType"));
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							status = "OK";
							apiStatus = "S";
							
							//insertQuery
							
							
							ArrayList txnStatusRecord = new ArrayList();
							ArrayList<String> dealTransactionDataOne = new ArrayList<String>();
							dealTransactionDataOne.add(requestDto.getGroupId());
							dealTransactionDataOne.add(requestDto.getUserId());
							dealTransactionDataOne.add(requestDto.getRgtn());
							
							
							try
							{
								txnStatusRecord = integContrl.getDealStatusRecord(dealTransactionDataOne);
								
								Logger.log("GetDealStatusRecord Result ::" + txnStatusRecord.size(),"EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR: Could Not Get Records By getStartTimeEndTime" , "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
							}
							
							ArrayList<String> instCustomerData = new ArrayList<String>();
							int insertResultDeal = -1 ;
							
							String txnReferenceNo = requestDto.getGroupId() + requestDto.getRgtn();
							String dealBookStatus = "Y" , dealStatus = "DONE" ;
							
							instCustomerData.add(requestDto.getGroupId());	//0 groupId
							instCustomerData.add(requestDto.getUserId());  		// 1 UserId
							instCustomerData.add(requestDto.getRgtn()); //2 Rgtn
							instCustomerData.add(txnReferenceNo);				// 3 txnReferenceNo
							instCustomerData.add(resultHM.get("fmDealId") == null ? "" : resultHM.get("fmDealId")); //4 fmDealId
							instCustomerData.add(dealStatus); //5 dealStatus
							instCustomerData.add(dealBookStatus); //6 dealStatus
							instCustomerData.add("");		  //7 dealRemarks
							instCustomerData.add("SYSTEM");			//8 createdBy
							instCustomerData.add(requestDto.getCreationTimestamp() == null ? "" : requestDto.getCreationTimestamp());		//9 dealCreationTime
							instCustomerData.add(rate);				//10 dealBookRate
							instCustomerData.add("DEALBOOK");		//11 dealBookRate
							
							String txnDealStatus = "";
							
							if(txnStatusRecord != null && txnStatusRecord.size() > 0)
							{
								String [] temp = (String []) txnStatusRecord.get(0);
								
								txnDealStatus =  temp[1] == null ? "" : temp[1];
								
							}
							Logger.log("txnDealStatus Result  ::" + txnDealStatus,"EquitasIntegrations.java", logname, null, Logger.INFO, groupId);

							if("INPROGRESS".equalsIgnoreCase(txnDealStatus)) 
							{
								ArrayList<String> updateDealIdData = new ArrayList<String>();
								
								updateDealIdData.add(resultHM.get("fmDealId") == null ? "" : resultHM.get("fmDealId"));	//0 DealId
								updateDealIdData.add(dealStatus);	//1 dealStatus
								updateDealIdData.add("SYSTEM");		//2 updatedBy
								updateDealIdData.add(requestDto.getGroupId());	//3 groupId
								updateDealIdData.add(requestDto.getUserId());	//4 userId
								updateDealIdData.add(requestDto.getRgtn());		//5 rgtn
								updateDealIdData.add(requestDto.getCreationTimestamp() == null ? "" : requestDto.getCreationTimestamp());	//6 dealCreationTime
								
								int updateDealStatus = -1;
								
								try
								{
									updateDealStatus = integContrl.updateDealStatusRecord(updateDealIdData);
									
									Logger.log("updateDealStatusRecord Result  ::" + updateDealStatus,"EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
									
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: Could Not Get Records By updateDealStatusRecord" , "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
								}
								
							}
							else 
							{
								
								try
								{
									insertResultDeal = integContrl.insertDealId(instCustomerData);
									
									Logger.log("insertDealId Result Success ::" + txnStatusRecord.size(),"EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
									
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: Could Not Get Records By insertDealId" , "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
								}
								
							}
							
							Logger.log("Success insertResultDeal :: " + insertResultDeal,"EquitasIntegrations.java", logname, null, Logger.INFO, groupId);
							
							String fmDealId = resultHM.get("fmDealId") == null ? "" : resultHM.get("fmDealId");
							
							if(fmDealId != "") {
								
								RemitAPIResponseDTO	remitAPIResDTO = (RemitAPIResponseDTO) equitService.amlNewPaymentScreeningService(requestDto);
							}
							
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing DealBookAPI Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				// Update Account Fund TransferData Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				Logger.log("logname Integration Before updateDealBookAPI customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				int updateResult = -1;
				try
				{
					 updateResult = integContrl.updateEquitasApiDetails(customerData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling DealBookAPI : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("DealBookAPI Integration  updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
			}
			else
			{
				Logger.log("Error in DealBookAPI : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("DealBookAPI Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("DealBookAPI Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}

	public Map<String, String> singlepayout(EquitasSinglepayoutReqDTO requestDto)
	{
		String apiname = "SINGLEPAYOUT", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "";
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setSourceCode(propMap.get("sourceCode") == null ? "" : propMap.get("sourceCode"));
					requestDto.setHostCode(propMap.get("hostCode") == null ? "" : propMap.get("hostCode"));
					requestDto.setTxnBranch(propMap.get("txnBranch") == null ? "" : propMap.get("txnBranch"));
					requestDto.setTransferType(propMap.get("transferType") == null ? "" : propMap.get("transferType"));
					requestDto.setPrefundedPayments(propMap.get("prefundedPayments") == null ? "" : propMap.get("prefundedPayments"));
					requestDto.setMakerId(propMap.get("makerId") == null ? "" : propMap.get("makerId"));
					requestDto.setLclinstrmprtry(propMap.get("lclinstrmprtry") == null ? "" : propMap.get("lclinstrmprtry"));
					requestDto.setSvclvlprtry(propMap.get("svclvlprtry") == null ? "" : propMap.get("svclvlprtry"));
					requestDto.setRemitterType(propMap.get("remitterType") == null ? "" : propMap.get("remitterType"));
					requestDto.setBeneficiaryType(propMap.get("beneficiaryType") == null ? "" : propMap.get("beneficiaryType"));
					
					requestDto.setFieldLabelRemarks(propMap.get("fieldLabelRemarks") == null ? "" : propMap.get("fieldLabelRemarks"));
					requestDto.setFieldValueRemarks(propMap.get("fieldValueRemarks") == null ? "" : propMap.get("fieldValueRemarks"));
					requestDto.setFieldLabel15CAForm(propMap.get("fieldLabel15CAForm") == null ? "" : propMap.get("fieldLabel15CAForm"));
					requestDto.setFieldValue15CAForm(propMap.get("fieldValue15CAForm") == null ? "" : propMap.get("fieldValue15CAForm"));
					requestDto.setFieldLabelUltimateService(propMap.get("fieldLabelUltimateService") == null ? "" : propMap.get("fieldLabelUltimateService"));
					
					recvMicr = propMap.get("recvr_"+requestDto.getInstdamtccy()) == null ? "" : propMap.get("recvr_"+requestDto.getInstdamtccy());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			if(null != recvMicr && !"".equals(recvMicr))
				requestDto.setRecvr(recvMicr);

			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			Logger.log("\n requestDto.getRecvr() : " + requestDto.getRecvr() ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());	            	
			reqValueList.add((requestDto.getSourceCode() == null ? "" : requestDto.getSourceCode()).trim());	//sourceCode	
			reqValueList.add((requestDto.getHostCode() == null ? "" : requestDto.getHostCode()).trim());		//hostCode	
			reqValueList.add((requestDto.getTxnBranch() == null ? "" : requestDto.getTxnBranch()).trim());		//txnBranch
			reqValueList.add((requestDto.getCredttm() == null ? "" : requestDto.getCredttm()).trim());							//txnBranch
			reqValueList.add((requestDto.getTransferType() == null ? "" : requestDto.getTransferType()).trim());				//transferType
			reqValueList.add((requestDto.getCustomerNo() == null ? "" : requestDto.getCustomerNo()).trim());					//customerNo
			reqValueList.add((requestDto.getPrefundedPayments() == null ? "" : requestDto.getPrefundedPayments()).trim());		//prefundedPayments
			reqValueList.add((requestDto.getMakerId() == null ? "" : requestDto.getMakerId()).trim());							//makerId
			reqValueList.add((requestDto.getRecvr() == null ? "" : requestDto.getRecvr()).trim());								//recvr
			
			reqValueList.add((requestDto.getInstrid() == null ? "" : requestDto.getInstrid()).trim());							//instrid
			reqValueList.add((requestDto.getCdtraccothrid() == null ? "" : requestDto.getCdtraccothrid()).trim());				//cdtraccothrid
			reqValueList.add((requestDto.getCdtraccccy() == null ? "" : requestDto.getCdtraccccy()).trim());					//cdtraccccy
			reqValueList.add((requestDto.getInstdamt() == null ? "" : requestDto.getInstdamt()).trim());						//instdamt
			reqValueList.add((requestDto.getInstdamtccy() == null ? "" : requestDto.getInstdamtccy()).trim());					//instdamtccy
			reqValueList.add((requestDto.getCdtrnm() == null ? "" : requestDto.getCdtrnm()).trim());							//cdtrnm
			reqValueList.add((requestDto.getCdtradrline1() == null ? "" : requestDto.getCdtradrline1()).trim());				//cdtradrline1
			reqValueList.add((requestDto.getCdtradrline2() == null ? "" : requestDto.getCdtradrline2()).trim());				//cdtradrline2
			reqValueList.add((requestDto.getCdtradrline3() == null ? "" : requestDto.getCdtradrline3()).trim());				//cdtradrline3
			reqValueList.add((requestDto.getCdtradrline4() == null ? "" : requestDto.getCdtradrline4()).trim());				//cdtradrline4
			reqValueList.add((requestDto.getCdtrtwnnm() == null ? "" : requestDto.getCdtrtwnnm()).trim());						//cdtrtwnnm
			reqValueList.add((requestDto.getCdtrctry() == null ? "" : requestDto.getCdtrctry()).trim());						//cdtrctry
			reqValueList.add((requestDto.getXchgrate() == null ? "" : requestDto.getXchgrate()).trim());						//xchgrate
			reqValueList.add((requestDto.getEqvtamt() == null ? "" : requestDto.getEqvtamt()).trim());										//eqvtamt
			reqValueList.add((requestDto.getCdtracctiban() == null ? "" : requestDto.getCdtracctiban()).trim());							//cdtracctiban
			reqValueList.add((requestDto.getCdtragtbicfi() == null ? "" : requestDto.getCdtragtbicfi()).trim());							//cdtragtbicfi
			reqValueList.add((requestDto.getIntrmyagt1adrline1() == null ? "" : requestDto.getIntrmyagt1adrline1()).trim());				//intrmyagt1adrline1
			reqValueList.add((requestDto.getIntrmyagt1adrline2() == null ? "" : requestDto.getIntrmyagt1adrline2()).trim());				//intrmyagt1adrline2
			reqValueList.add((requestDto.getIntrmyagt1adrline3() == null ? "" : requestDto.getIntrmyagt1adrline3()).trim());				//intrmyagt1adrline3
			reqValueList.add((requestDto.getIntrmyagt1adrline4() == null ? "" : requestDto.getIntrmyagt1adrline4()).trim());				//intrmyagt1adrline4
			reqValueList.add((requestDto.getIntrmyagt1bicfi() == null ? "" : requestDto.getIntrmyagt1bicfi()).trim());						//intrmyagt1bicfi
			reqValueList.add((requestDto.getIntrmyagt1ctry() == null ? "" : requestDto.getIntrmyagt1ctry()).trim());						//intrmyagt1ctry
			reqValueList.add((requestDto.getPurpcd() == null ? "" : requestDto.getPurpcd()).trim());										//purpcd
			reqValueList.add((requestDto.getPurpprtry() == null ? "" : requestDto.getPurpprtry()).trim());									//purpprtry
						
			reqValueList.add((requestDto.getReqdexctndt() == null ? "" : requestDto.getReqdexctndt()).trim());						//reqdexctndt
			reqValueList.add((requestDto.getDbtraccccy() == null ? "" : requestDto.getDbtraccccy()).trim());						//dbtraccccy
			reqValueList.add((requestDto.getDbtraccnm() == null ? "" : requestDto.getDbtraccnm()).trim());							//dbtraccnm
			reqValueList.add((requestDto.getChrgbr() == null ? "" : requestDto.getChrgbr()).trim());								//chrgbr
			reqValueList.add((requestDto.getDbtracctiban() == null ? "" : requestDto.getDbtracctiban()).trim());					//dbtracctiban
			reqValueList.add((requestDto.getDbtrnm() == null ? "" : requestDto.getDbtrnm()).trim());								//dbtrnm
			reqValueList.add((requestDto.getDbtradrline1() == null ? "" : requestDto.getDbtradrline1()).trim());					//dbtradrline1
			reqValueList.add((requestDto.getDbtradrline2() == null ? "" : requestDto.getDbtradrline2()).trim());					//dbtradrline2
			reqValueList.add((requestDto.getDbtradrline3() == null ? "" : requestDto.getDbtradrline3()).trim());					//dbtradrline3
			reqValueList.add((requestDto.getDbtradrline4() == null ? "" : requestDto.getDbtradrline4()).trim());					//dbtradrline4
			reqValueList.add((requestDto.getDbtrtwnnm() == null ? "" : requestDto.getDbtrtwnnm()).trim());							//dbtrtwnnm
			reqValueList.add((requestDto.getDbtrctry() == null ? "" : requestDto.getDbtrctry()).trim());							//dbtrctry
			reqValueList.add((requestDto.getDbtremailadr() == null ? "" : requestDto.getDbtremailadr()).trim());					//dbtremailadr
			reqValueList.add((requestDto.getDbtraccothrid() == null ? "" : requestDto.getDbtraccothrid()).trim());					//dbtraccothrid
			reqValueList.add((requestDto.getDbtracctpcd() == null ? "" : requestDto.getDbtracctpcd()).trim());						//dbtracctpcd
			reqValueList.add((requestDto.getLclinstrmprtry() == null ? "" : requestDto.getLclinstrmprtry()).trim());				//lclinstrmprtry
			reqValueList.add((requestDto.getSvclvlprtry() == null ? "" : requestDto.getSvclvlprtry()).trim());						//svclvlprtry
			reqValueList.add((requestDto.getActivationDate() == null ? "" : requestDto.getActivationDate()).trim());				//activationDate
			reqValueList.add((requestDto.getAdditionalField1() == null ? "" : requestDto.getAdditionalField1()).trim());			//additionalField1
			reqValueList.add((requestDto.getAdditionalField2() == null ? "" : requestDto.getAdditionalField2()).trim());			//additionalField2
			reqValueList.add((requestDto.getAdditionalField3() == null ? "" : requestDto.getAdditionalField3()).trim());			//additionalField3
			reqValueList.add((requestDto.getAdditionalField4() == null ? "" : requestDto.getAdditionalField4()).trim());			//additionalField4
			reqValueList.add((requestDto.getAdditionalField5() == null ? "" : requestDto.getAdditionalField5()).trim());			//additionalField5
			reqValueList.add((requestDto.getAdditionalField6() == null ? "" : requestDto.getAdditionalField6()).trim());			//additionalField6
			reqValueList.add((requestDto.getAdditionalField7() == null ? "" : requestDto.getAdditionalField7()).trim());			//additionalField7
			reqValueList.add((requestDto.getAdditionalField8() == null ? "" : requestDto.getAdditionalField8()).trim());			//additionalField8
			reqValueList.add((requestDto.getMerchantUserIdentity() == null ? "" : requestDto.getMerchantUserIdentity()).trim());	//merchantUserIdentity
			reqValueList.add((requestDto.getRemitterPAN() == null ? "" : requestDto.getRemitterPAN()).trim());						//remitterPAN
			reqValueList.add((requestDto.getAadharSeedingStatus() == null ? "" : requestDto.getAadharSeedingStatus()).trim());		//aadharSeedingStatus
			reqValueList.add((requestDto.getItDeclaration() == null ? "" : requestDto.getItDeclaration()).trim());					//declaration
			reqValueList.add((requestDto.getDbtrclrsysmmbid() == null ? "" : requestDto.getDbtrclrsysmmbid()).trim());				//dbtrclrsysmmbid
			reqValueList.add((requestDto.getBeneficiaryType() == null ? "" : requestDto.getBeneficiaryType()).trim());				//beneficiaryType
			reqValueList.add((requestDto.getIntermsortcode() == null ? "" : requestDto.getIntermsortcode()).trim());				//intermsortcode
			reqValueList.add((requestDto.getTcsAmount() == null ? "" : requestDto.getTcsAmount()).trim());							//tcsAmount
			reqValueList.add((requestDto.getLRSUtilizedAmt() == null ? "" : requestDto.getLRSUtilizedAmt()).trim());				//lRSUtilizedAmt
			reqValueList.add((requestDto.getEnhancedLRSLimit() == null ? "" : requestDto.getEnhancedLRSLimit()).trim());			//enhancedLRSLimit
			reqValueList.add((requestDto.getTxnFee() == null ? "" : requestDto.getTxnFee()).trim());								//txnFee
			reqValueList.add((requestDto.getCurrencyConversionTax() == null ? "" : requestDto.getCurrencyConversionTax()).trim());	//currencyConversionTax
			reqValueList.add((requestDto.getRemitterType() == null ? "" : requestDto.getRemitterType()).trim());					//remitterType
			reqValueList.add((requestDto.getForeignBankCharges() == null ? "" : requestDto.getForeignBankCharges()).trim());		//foreignBankCharges
			reqValueList.add((requestDto.getGstOnCharges() == null ? "" : requestDto.getGstOnCharges()).trim());					//gstOnCharges
			reqValueList.add((requestDto.getTotalTcsTaxableAmount() == null ? "" : requestDto.getTotalTcsTaxableAmount()).trim());	//totalTcsTaxableAmount
			reqValueList.add((requestDto.getLclinstrmcd() == null ? "" : requestDto.getLclinstrmcd()).trim());						//lclinstrmcd
			reqValueList.add((requestDto.getCtgypurpcd() == null ? "" : requestDto.getCtgypurpcd()).trim());						//ctgypurpcd
			
			reqValueList.add((requestDto.getSndrChgCcy1() == null ? "" : requestDto.getSndrChgCcy1()).trim());						//sndrChgCcy1
			reqValueList.add((requestDto.getSndrChgAmt1() == null ? "" : requestDto.getSndrChgAmt1()).trim());						//sndrChgAmt1
			reqValueList.add((requestDto.getSndrChgCcy2() == null ? "" : requestDto.getSndrChgCcy2()).trim());						//sndrChgCcy2
			reqValueList.add((requestDto.getSndrChgAmt2() == null ? "" : requestDto.getSndrChgAmt2()).trim());						//sndrChgAmt2
			reqValueList.add((requestDto.getSndrChgCcy3() == null ? "" : requestDto.getSndrChgCcy3()).trim());						//sndrChgCcy3
			reqValueList.add((requestDto.getSndrChgAmt3() == null ? "" : requestDto.getSndrChgAmt3()).trim());						//sndrChgAmt3
			reqValueList.add((requestDto.getSndrChgCcy4() == null ? "" : requestDto.getSndrChgCcy4()).trim());						//sndrChgCcy4
			reqValueList.add((requestDto.getSndrChgAmt4() == null ? "" : requestDto.getSndrChgAmt4()).trim());						//sndrChgAmt4
			reqValueList.add((requestDto.getSndrChgCcy5() == null ? "" : requestDto.getSndrChgCcy5()).trim());						//sndrChgCcy5
			reqValueList.add((requestDto.getSndrChgAmt5() == null ? "" : requestDto.getSndrChgAmt5()).trim());						//sndrChgAmt5
			reqValueList.add((requestDto.getSndrChgCcy6() == null ? "" : requestDto.getSndrChgCcy6()).trim());						//sndrChgCcy6
			reqValueList.add((requestDto.getSndrChgAmt6() == null ? "" : requestDto.getSndrChgAmt6()).trim());						//sndrChgAmt6
			reqValueList.add((requestDto.getSndrToRcvrInfo1() == null ? "" : requestDto.getSndrToRcvrInfo1()).trim());				//sndrToRcvrInfo1
			
			reqValueList.add((requestDto.getFieldLabelRemarks() == null ? "" : requestDto.getFieldLabelRemarks()).trim());				//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldValueRemarks() == null ? "" : requestDto.getFieldValueRemarks()).trim());				//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldLabel15CAForm() == null ? "" : requestDto.getFieldLabel15CAForm()).trim());			//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldValue15CAForm() == null ? "" : requestDto.getFieldValue15CAForm()).trim());			//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldLabelUltimateService() == null ? "" : requestDto.getFieldLabelUltimateService()).trim());			//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldValueUltimateService() == null ? "" : requestDto.getFieldValueUltimateService()).trim());			//sndrToRcvrInfo1
			
			reqValueList.add((requestDto.getFieldLabel15CA() == null ? "" : requestDto.getFieldLabel15CA()).trim());			
			reqValueList.add((requestDto.getFieldValue15CA() == null ? "" : requestDto.getFieldValue15CA()).trim());			
			reqValueList.add((requestDto.getFieldLabelTRANSACTION_TYPE() == null ? "" : requestDto.getFieldLabelTRANSACTION_TYPE()).trim());
			reqValueList.add((requestDto.getFieldValueTRANSACTION_TYPE() == null ? "" : requestDto.getFieldValueTRANSACTION_TYPE()).trim());
			reqValueList.add((requestDto.getFieldLabel15CB() == null ? "" : requestDto.getFieldLabel15CB()).trim());
			reqValueList.add((requestDto.getFieldValue15CB() == null ? "" : requestDto.getFieldValue15CB()).trim());
			reqValueList.add((requestDto.getFieldLabelCUSTOMER_TYPE() == null ? "" : requestDto.getFieldLabelCUSTOMER_TYPE()).trim());
			reqValueList.add((requestDto.getFieldValueCUSTOMER_TYPE() == null ? "" : requestDto.getFieldValueCUSTOMER_TYPE()).trim());			
			
			reqValueList.add((requestDto.getRmtinfustrd1() == null ? "" : requestDto.getRmtinfustrd1()).trim());			//rmtinfustrd1
			reqValueList.add((requestDto.getRmtinfustrd2() == null ? "" : requestDto.getRmtinfustrd2()).trim());			//rmtinfustrd2
			reqValueList.add((requestDto.getRmtinfustrd3() == null ? "" : requestDto.getRmtinfustrd3()).trim());			//rmtinfustrd3
			reqValueList.add((requestDto.getRmtinfustrd4() == null ? "" : requestDto.getRmtinfustrd4()).trim());			//rmtinfustrd4
			
			reqValueList.add((requestDto.getCdtragtaccothrid() == null ? "" : requestDto.getCdtragtaccothrid()).trim());	//cdtragtaccothrid
			reqValueList.add((requestDto.getLrsTaxRule() == null ? "" : requestDto.getLrsTaxRule()).trim());				//lrsTaxRule
			reqValueList.add((requestDto.getLrsApplication() == null ? "" : requestDto.getLrsApplication()).trim());		//lrsApplication
			reqValueList.add((requestDto.getA2Amount() == null ? "" : requestDto.getA2Amount()).trim());		//A2Amount
			reqValueList.add((requestDto.getSourceofFunds() == null ? "" : requestDto.getSourceofFunds()).trim());		//SourceofFunds
			reqValueList.add((requestDto.getMccCode() == null ? "" : requestDto.getMccCode()).trim());		//MccCode
				
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for singlepayout api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling singlepayout  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(),"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "", txnDetail = "";
					
					if(tempRespMap != null)
					{
						String MSGSTATUS = (String)tempRespMap.get("MSGSTATUS") == null ? "" : (String)tempRespMap.get("MSGSTATUS");
						String txnrefno = (String)tempRespMap.get("txnrefno") == null ? "" : (String)tempRespMap.get("txnrefno");
						String sourceCode = (String)tempRespMap.get("sourceCode") == null ? "" : (String)tempRespMap.get("sourceCode");
						String endtoendid = (String)tempRespMap.get("endtoendid") == null ? "" : (String)tempRespMap.get("endtoendid");
						String instrid = (String)tempRespMap.get("instrid") == null ? "" : (String)tempRespMap.get("instrid");
						String TXNID = (String)tempRespMap.get("TXNID") == null ? "" : (String)tempRespMap.get("TXNID");
						String resp = (String)tempRespMap.get("resp") == null ? "" : (String)tempRespMap.get("resp");

						if("SUCCESS".equals(MSGSTATUS == null ? "" : MSGSTATUS))
						{
							status = "S";
						}
						
						respMap.put("txnrefno", txnrefno);						
						respMap.put("endtoendid", endtoendid);						
						respMap.put("sourceCode", sourceCode);						
						respMap.put("instrid", instrid);						
						respMap.put("TXNID", TXNID);						
						respMap.put("resp", resp);						
						respMap.put("MSGSTATUS", MSGSTATUS);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in		
					insData.add(requestDto.getCustomerNo());	//10 customerId	
					insData.add(requestDto.getTxnRefNo());		//11 txnRefno					
					
					try
					{
						updateResult = intgCntrl.updateEquitasApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					if("S".equalsIgnoreCase(status))
					{
						TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
					
						ArrayList txnData = new ArrayList();
						
						txnData.add(requestDto.getGroupId());	//0
						txnData.add(requestDto.getRgtn());		//1
						txnData.add("");	//2 partnerTransactionId
						txnData.add((String)respMap.get("txnrefno") == null ? "" : (String)respMap.get("txnrefno"));	//3 bankRefNo
						txnData.add((String)respMap.get("TXNID") == null ? "" : (String)respMap.get("TXNID"));			//4 partnerRefData
						txnData.add((String)respMap.get("sourceCode") == null ? "" : (String)respMap.get("sourceCode")); //5 refCode
						
						try
						{
							int updData = txnQueryCntrl.updateTransactionId(txnData);
						}
						catch(Throwable t)
						{	
							Logger.log("Error while calling updateTransactionId tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("singlepayout respResult :" + respMap,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public HashMap<String, String> getSendSmsIntegration(EquitasIntegrationRequestDTO requestDto) {
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "SEND_SMS";
		String status 			= "F";
		String userAgent = "";
		String groupId	= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String userIdd	= requestDto.getUserId() == null ? "" : requestDto.getUserId();
		String xForwardedFor = "";
		String phNb = "";

		if (requestDto.getMobileNo() != null) {
		    phNb = requestDto.getMobileNo().replaceAll("\\D", "");  // removes everything except digits
		}
		
		String logname	= apiName+"_EquitasIntegrations";
		
		Logger.log("Inside SEND_SMS custData :"+requestDto.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);

		APIHandler api = new APIHandler(groupId,apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();
			

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "",channelID="",transactionType ="",transactionSubType="", conversationID="", externalReferenceId="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4014 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut		  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				branchId		  = propMap.get("branchID") == null ? "" : propMap.get("branchID");
				user_Id 		  = propMap.get("userID") == null ? "" : propMap.get("userID");
				token 			  = propMap.get("token") == null ? "" : propMap.get("token");
				userAgent		  = propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				channelID		  = propMap.get("channelID") == null ? "" : propMap.get("channelID");
				transactionType		  = propMap.get("transactionType") == null ? "" : propMap.get("transactionType");
				transactionSubType	  = propMap.get("transactionSubType") == null ? "" : propMap.get("transactionSubType");
				conversationID		  = propMap.get("conversationID") == null ? "" : propMap.get("conversationID");
				externalReferenceId	  = propMap.get("externalReferenceId") == null ? "" : propMap.get("externalReferenceId");
				xForwardedFor 		= propMap.get("xForwardedFor") == null ? "" : propMap.get("xForwardedFor");

				
 			}
			else
			{
				Logger.log("Api SEND_SMS Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4004 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("X-Forwarded-For", xForwardedFor);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			
			
			reqValueList.add(branchId);//0
			reqValueList.add(user_Id);//1
			reqValueList.add(token);	//2		
			reqValueList.add(channelID);//3
			reqValueList.add(transactionType);//4
			reqValueList.add(transactionSubType);//5
			reqValueList.add(conversationID);		//6	
			reqValueList.add(externalReferenceId);//7
			reqValueList.add(phNb);//8
			reqValueList.add(requestDto.getRawMsg() == null ? "" : requestDto.getRawMsg());//8
			
			api.setReqValueList(reqValueList);			
			Logger.log("SEND SMS Integration reqValueList :" + reqValueList+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);

			Logger.log("SEND SMS Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table 
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
					
			Logger.log("Before  insert SendSmsData :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSendSmsData", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After insertSendSmsData  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("SNED SMS Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);				 
				
				resultHM = trjsonp.readJSONRequestData(reqData);

				try 
				{
				    Logger.log("Send SMS Raw Response : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG, groupId);

				    String sendSMSResponseStr = resultHM.get("sendSMSResponse");

				    if (sendSMSResponseStr != null && !"".equals(sendSMSResponseStr))
				    {
				        reqData = new ArrayList<String>();
				        reqData.add(sendSMSResponseStr);

				        Map<String,String> sendSMSMap = trjsonp.readJSONRequestData(reqData);

				        String msgHdrStr = sendSMSMap.get("msgHdr");
				        String msgBdyStr = sendSMSMap.get("msgBdy");

				        if (msgHdrStr != null && !"".equals(msgHdrStr))
				        {
				            reqData = new ArrayList<String>();
				            reqData.add(msgHdrStr);
				            resultHM.putAll(trjsonp.readJSONRequestData(reqData));
				        }

				        if (msgBdyStr != null && !"".equals(msgBdyStr))
				        {
				            reqData = new ArrayList<String>();
				            reqData.add(msgBdyStr);
				            resultHM.putAll(trjsonp.readJSONRequestData(reqData));
				        }
				    }
				    else
				    {
				        Logger.log("sendSMSResponseStr NULL / EMPTY", "EquitasIntegrations.java", logname, null, Logger.DEBUG, groupId);
				    }

				}
				catch (Exception e) 
				{
				    Logger.log("Error while parsing SEND_SMS response : " + e.getMessage() + " , res : " + res , "EquitasIntegrations.java", logname, e, Logger.ERROR, groupId);	
				}

				
				Logger.log("Send SMS Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("sts",resultHM.get("sts") == null ? "" : resultHM.get("sts"));
				respResult.put("rfId",resultHM.get("rfId") == null ? "" : resultHM.get("rfId"));
				
				
				String apiStatus="F";
				if (respResult != null && !respResult.isEmpty())
				{
					try 
					{
						if("OK".equals(result)) {
							status = "OK";
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing send SMS Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				respResult.put("apiStatus", apiStatus);   
				// update SEND SMS Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				Logger.log("Send SMS Integration Before updatesendSMS customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				int updateResult = -1;
				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData); 
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling update SendSmsData : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("Send SMS Integration updateSendSmsData updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				
			}
			else
			{
				Logger.log("Error in updateSendSmsData  : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("updateSendSmsData Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log("updateSendSmsData Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	
	public HashMap<String, String> getNewCustomer360InqIntegration(EquitasIntegrationRequestDTO requestDto) 
	{ 	
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "NEW_CUSTOMER_FETCH360";
		apiName = apiName.toUpperCase();
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String customerId  		= requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId();
		
		String logname		 	= apiName+"_EquitasIntegrations";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(),apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4015 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "", bankCode = "",channel = "", serviceCode = "", transactionBranch = "", userId = "", valueDateText = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log("4015 Error in getApiPropDetails()", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				bankCode = propMap.get("bankCode") == null ? "" : propMap.get("bankCode");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				serviceCode = propMap.get("serviceCode") == null ? "" : propMap.get("serviceCode");
				transactionBranch = propMap.get("transactionBranch") == null ? "" : propMap.get("transactionBranch");
				userId = propMap.get("userId") == null ? "" : propMap.get("userId");
			}
			else
			{
				Logger.log("NewCustomer360InqIntegration Integration properties not found", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//set api url
			//api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			try
			{
				LocalDateTime currentDateValue = LocalDateTime.now();  
			    DateTimeFormatter currentDateFormat = DateTimeFormatter.ofPattern("yyyyMMdd");  
			    
			    valueDateText = currentDateFormat.format(currentDateValue);  
			}
			catch (Exception e) {
				// TODO: handle exception
				Logger.log("Exception in date format for NewCustomerFetch360 Api", "EquitasIntegrations.java",logname, e, Logger.CRITICAL,groupId);
			}
			
			
			reqValueList.add(bankCode); //bankCode
			reqValueList.add(channel); //channel
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //getExternalReferenceId
			reqValueList.add(serviceCode); //serviceCode
			reqValueList.add(valueDateText); //valueDateText
			reqValueList.add(transactionBranch); //transactionBranch
			reqValueList.add(userId); //userId
			reqValueList.add(customerId); //customerId
		
			api.setReqValueList(reqValueList);
			
			String res = "";
			
			api.setRequestBodyData();
	
			Logger.log(" NewCustomer360Inq Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			//insert in to Audit table 
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration api data 
			ArrayList<String> customerData = new ArrayList<String>();
			int insertResult = 0;
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
				
				Logger.log( "NewCustomer360InqIntegration insert Result : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{
				Logger.log(" Error while calling insertNewCustomer360InqDetails insertResult : " + insertResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( "After NewCustomerFetch360 insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("NewCustomer360InqDetails Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" NewCustomer360InqDetails Integration parse Response resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				try
				{
					if(!"".equals(resultHM.get("customerId")))
					{
						respResult.put("apiStatus","S");
						respResult.put("itrCompliant",resultHM.get("itrCompliant") == null ? "" : resultHM.get("itrCompliant"));
						respResult.put("customerId",resultHM.get("customerId") == null ? "" : resultHM.get("customerId"));
					}
					else
					{
						respResult.put("apiStatus","F");
					}
				}
				catch (Exception e) {
					// TODO: handle exception
					respResult.put("apiStatus","F");
				}
				
				// update newCustomer360Inq Integration data
				
				int updateResult = 0;
				
				customerData.add(""+insertResult);					//5
				customerData.add(res.trim());						//6 apiResponse
				customerData.add(respResult.get("apiStatus"));		//7 apiStatus
				customerData.add("");								//8 access_token			
				customerData.add("");								//9 expires_in
				customerData.add(resultHM.get("customerId"));		//10 customerId		
				customerData.add("");
				customerData.add("");

				try
				{
					updateResult = integContrl.updateEquitasApiDetails(customerData);
					
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				try
				{
					ArrayList<String> custReqData = new ArrayList<String>();
					custReqData.add(requestDto.getGroupId());		//0		
					custReqData.add(resultHM.get("itrCompliant") != null ? resultHM.get("itrCompliant") : "");//1
					custReqData.add(resultHM.get("customerId") != null ? resultHM.get("customerId") : "");//2
					custReqData.add("");//3 IsVintageCustomer
					updateResult = integContrl.updateEquitasCustDetails(custReqData);
					
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEquitasApiDetails tfData : " + updateResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" NewCustomer360InqIntegration Integration updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			else
			{
				Logger.log(" Error in NewCustomer360InqIntegration : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log(" NewCustomer360InqIntegration Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log(" NewCustomer360InqIntegration Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	//@JK Changes
	
	public HashMap<String, String> getCustomerSearchIntegration(EquitasIntegrationRequestDTO requestDto) {
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "CUSTOMER_SEARCH";
		String status 			= "F";
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String logname		 	= apiName+"_EquitasIntegrations";
		String userAgent = "";
		
		Logger.log("Inside getCustomerSearchIntegration custData :"+requestDto.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);

		APIHandler api = new APIHandler(groupId,apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4012 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",user_Id= "",token = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
				Logger.log("Api getCustomerSearchIntegration Integration properties not propMap  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("4016 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				branchId = propMap.get("branchID") == null ? "" : propMap.get("branchID");
				user_Id = propMap.get("userID") == null ? "" : propMap.get("userID");
				token = propMap.get("token") == null ? "" : propMap.get("token");
				userAgent = propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api CustomerSearchDetails Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(branchId); //0
			reqValueList.add(user_Id);  //1
			reqValueList.add(token); //2
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId()); //3
			reqValueList.add(requestDto.getPanNo() == null ? "" : requestDto.getPanNo()); //4
			reqValueList.add(requestDto.getMobileNo() == null ? "" : requestDto.getMobileNo()); //5
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //6 converId
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //7
			
			api.setReqValueList(reqValueList);			
			
			Logger.log("getCustomerSearchIntegration Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table  
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			Logger.log("Before  getCustomerSearchIntegration:" + api.getRequestBody()+": ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
				
				Logger.log("After getCustomerSearchIntegration insertResult :" + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert getCustomerSearchIntegration", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After getCustomerSearchIntegration  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("After Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("searchCustomerResponse"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgHdr"));
					Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew1);
					
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("msgBdy"));
					Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew2);
					
					
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("customerSearchAPI Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				String result = resultHM.get("result") == null ? "" : resultHM.get("result");
				respResult.put("result",resultHM.get("result") == null ? "" : resultHM.get("result"));
				respResult.put("msg",resultHM.get("msg") == null ? "" : resultHM.get("msg"));
				respResult.put("customerDetails",resultHM.get("customerDetails") == null ? "" : resultHM.get("customerDetails"));
				
				Logger.log("customerSearchIntegrationDetails parseIMPSResponse  resultHM : " + resultHM.get("customerDetails") , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				try 
				{
					
				JSONArray ary = new JSONArray(resultHM.get("customerDetails"));
				
				Logger.log("ary customerDetails Data : " + ary.length(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				JSONObject jsonobject = null;
				
					for(int i=0; i < ary.length(); i++) 
					{
						jsonobject = ary.getJSONObject(i);
						
						Logger.log("CustomerDetails jsonobject Data : " + jsonobject, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
						String aadhaarNo  = String.valueOf(jsonobject.get("aadhaarNo")) == null ? "" : String.valueOf(jsonobject.get("aadhaarNo"));
						String address  = String.valueOf(jsonobject.get("address")) == null ? "" : String.valueOf(jsonobject.get("address"));
						String birthDateOrDateOfIncorporation  = String.valueOf(jsonobject.get("birthDateOrDateOfIncorporation")) == null ? "" : String.valueOf(jsonobject.get("birthDateOrDateOfIncorporation"));
						String combWithdrawlBal  = String.valueOf(jsonobject.get("combWithdrawlBal")) == null ? "" : String.valueOf(jsonobject.get("combWithdrawlBal"));
						String createdOn  = String.valueOf(jsonobject.get("createdOn")) == null ? "" : String.valueOf(jsonobject.get("createdOn"));
						String customSearchResult9  = String.valueOf(jsonobject.get("customSearchResult9")) == null ? "" : String.valueOf(jsonobject.get("customSearchResult9"));
						String customerStatus  = String.valueOf(jsonobject.get("customerStatus")) == null ? "" : String.valueOf(jsonobject.get("customerStatus"));
						String customerType  = String.valueOf(jsonobject.get("customerType")) == null ? "" : String.valueOf(jsonobject.get("customerType"));
						String customerTypeDescription  = String.valueOf(jsonobject.get("customerTypeDescription")) == null ? "" : String.valueOf(jsonobject.get("customerTypeDescription"));
						String emailId  = String.valueOf(jsonobject.get("emailId")) == null ? "" : String.valueOf(jsonobject.get("emailId"));
						String empId  = String.valueOf(jsonobject.get("empId")) == null ? "" : String.valueOf(jsonobject.get("empId"));
						String fullName  = String.valueOf(jsonobject.get("fullName")) == null ? "" : String.valueOf(jsonobject.get("fullName"));
						String homeBranch  = String.valueOf(jsonobject.get("homeBranch")) == null ? "" : String.valueOf(jsonobject.get("homeBranch"));
						String homePhoneNumber  = String.valueOf(jsonobject.get("homePhoneNumber")) == null ? "" : String.valueOf(jsonobject.get("homePhoneNumber"));
						String iban  = String.valueOf(jsonobject.get("iban")) == null ? "" : String.valueOf(jsonobject.get("iban"));
						String icType  = String.valueOf(jsonobject.get("icType")) == null ? "" : String.valueOf(jsonobject.get("icType"));
						String customerId  = String.valueOf(jsonobject.get("customerId")) == null ? "" : String.valueOf(jsonobject.get("customerId"));
						String mfIcustFlg  = String.valueOf(jsonobject.get("mfIcustFlg")) == null ? "" : String.valueOf(jsonobject.get("mfIcustFlg"));
						String migCustId  = String.valueOf(jsonobject.get("migCustId")) == null ? "" : String.valueOf(jsonobject.get("migCustId"));
						String mobileNumber  = String.valueOf(jsonobject.get("mobileNumber")) == null ? "" : String.valueOf(jsonobject.get("mobileNumber"));
						String motherName  = String.valueOf(jsonobject.get("motherName")) == null ? "" : String.valueOf(jsonobject.get("motherName"));
						String mobileNoExist  = String.valueOf(jsonobject.get("mobileNoExist")) == null ? "" : String.valueOf(jsonobject.get("mobileNoExist"));
						String mobileNoExistForNoOfCustomer  = String.valueOf(jsonobject.get("mobileNoExistForNoOfCustomer")) == null ? "" : String.valueOf(jsonobject.get("mobileNoExistForNoOfCustomer"));
						String emailIdExist  = String.valueOf(jsonobject.get("emailIdExist")) == null ? "" : String.valueOf(jsonobject.get("emailIdExist"));
						String emailIdExistForNoOfCustomer  = String.valueOf(jsonobject.get("emailIdExistForNoOfCustomer")) == null ? "" : String.valueOf(jsonobject.get("emailIdExistForNoOfCustomer"));
						String nationalIdentificationCode  = String.valueOf(jsonobject.get("nationalIdentificationCode")) == null ? "" : String.valueOf(jsonobject.get("nationalIdentificationCode"));
						String lastName  = String.valueOf(jsonobject.get("lastName")) == null ? "" : String.valueOf(jsonobject.get("lastName"));
						String panNo  = String.valueOf(jsonobject.get("panNo")) == null ? "" : String.valueOf(jsonobject.get("panNo"));
						String riskCate  = String.valueOf(jsonobject.get("riskCate")) == null ? "" : String.valueOf(jsonobject.get("riskCate"));
						String shortName  = String.valueOf(jsonobject.get("shortName")) == null ? "" : String.valueOf(jsonobject.get("shortName"));
						String drivingLicense  = String.valueOf(jsonobject.get("drivingLicense")) == null ? "" : String.valueOf(jsonobject.get("drivingLicense"));
						String voterId  = String.valueOf(jsonobject.get("voterId")) == null ? "" : String.valueOf(jsonobject.get("voterId"));
						String passportNo  = String.valueOf(jsonobject.get("passportNo")) == null ? "" : String.valueOf(jsonobject.get("passportNo"));
						String entityFlag  = String.valueOf(jsonobject.get("entityFlag")) == null ? "" : String.valueOf(jsonobject.get("entityFlag"));
						String program  = String.valueOf(jsonobject.get("program")) == null ? "" : String.valueOf(jsonobject.get("program"));
						String currentStatus  = String.valueOf(jsonobject.get("currentStatus")) == null ? "" : String.valueOf(jsonobject.get("currentStatus"));
						String currentStatusDescription  = String.valueOf(jsonobject.get("currentStatusDescription")) == null ? "" : String.valueOf(jsonobject.get("currentStatusDescription"));
						String productCategory  = String.valueOf(jsonobject.get("productCategory")) == null ? "" : String.valueOf(jsonobject.get("productCategory"));
						String productCode  = String.valueOf(jsonobject.get("productCode")) == null ? "" : String.valueOf(jsonobject.get("productCode"));
						String accountId  = String.valueOf(jsonobject.get("accountId")) == null ? "" : String.valueOf(jsonobject.get("accountId"));
						String ckycrefNo  = String.valueOf(jsonobject.get("ckycrefNo")) == null ? "" : String.valueOf(jsonobject.get("ckycrefNo"));
						
							respResult.put("aadhaarNo",aadhaarNo); //0
							respResult.put("address",address); //1
							respResult.put("birthDateOrDateOfIncorporation",birthDateOrDateOfIncorporation); //2
							respResult.put("combWithdrawlBal",combWithdrawlBal); //3
							respResult.put("createdOn",createdOn); //4
							respResult.put("customSearchResult9",customSearchResult9); //5
							respResult.put("customerStatus",customerStatus); //6
							respResult.put("customerType",customerType); //7
							respResult.put("customerTypeDescription",customerTypeDescription); //8
							respResult.put("emailId",emailId); //9
							respResult.put("empId",empId); //10
							respResult.put("fullName",fullName); //11
							respResult.put("homeBranch",homeBranch); //12
							respResult.put("homePhoneNumber",homePhoneNumber); //13
							respResult.put("iban",iban); //14
							respResult.put("icType",icType); //15
							respResult.put("customerId",customerId); //16
							respResult.put("mfIcustFlg",mfIcustFlg); //17
							respResult.put("migCustId",migCustId); //18
							respResult.put("mobileNumber",mobileNumber); //19
							respResult.put("motherName",motherName); //20
							respResult.put("mobileNoExist",mobileNoExist); //21
							respResult.put("mobileNoExistForNoOfCustomer",mobileNoExistForNoOfCustomer); //22
							respResult.put("emailIdExist",emailIdExist); //23
							respResult.put("emailIdExistForNoOfCustomer",emailIdExistForNoOfCustomer); //24
							respResult.put("nationalIdentificationCode",nationalIdentificationCode); //25
							respResult.put("lastName",lastName); //26
							respResult.put("panNo",panNo); //27
							respResult.put("riskCate",riskCate); //28
							respResult.put("shortName",shortName); //29
							respResult.put("drivingLicense",drivingLicense); //30
							respResult.put("voterId",voterId); //31
							respResult.put("passportNo",passportNo); //32
							respResult.put("entityFlag",entityFlag); //33
							respResult.put("program",program); //34
							respResult.put("currentStatus",currentStatus); //35
							respResult.put("currentStatusDescription",currentStatusDescription); //36
							respResult.put("productCategory",productCategory); //37
							respResult.put("productCode",productCode); //38
							respResult.put("accountId",accountId); //39
							respResult.put("ckycrefNo",ckycrefNo); //40
							
						Logger.log("ckycrefNo  :: " + ckycrefNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						Logger.log("panNo  :: " + panNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
						if("OK".equals(result)) 
						{
							try
							{
								ArrayList<String> custCheckReq = new ArrayList<String>();
								ArrayList<String> custCheckRes = new ArrayList<String>();
								boolean checkUserRegistration = false;
								
								try
								{	
									EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
									emailId = encDec.encryptString(emailId.toUpperCase());
								}
								catch(Throwable t)
								{
									emailId = "";
									Logger.log("Error while emailId data", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
								}
								
								try
								{	
									EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
									mobileNumber = encDec.encryptString(mobileNumber);
								}
								catch(Throwable t)
								{
									mobileNumber = "";
									Logger.log("Error while mobileNumber data", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
								}
								
								custCheckReq.add(requestDto.getGroupId());	//0 groupId
								custCheckReq.add(customerId);				//1 cutomerId
								
								custCheckRes = integContrl.checkEquitasCustomerRegistration(custCheckReq);
								if(custCheckRes != null && custCheckRes.size()>0)
								{
									respResult.put("userRegStatus","Y"); //41
								}
								else
								{
									respResult.put("userRegStatus","N"); //41
								}
								
								Logger.log("After checkEquitasCustomerRegistration insertResult :" + custCheckRes.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling insert getCustomerSearchIntegration", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
							}
						}
						
						
					}
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("OK".equals(result)) {
							status = "OK";
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing customerSearchAPI Integration response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				
				
				respResult.put("apiStatus", apiStatus.trim());
				
				// update  Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				Logger.log(" Integration Before updateCustomerSearchDetails customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				int updateResult = -1;
				try
				{
						updateResult = integContrl.updateEquitasApiDetails(customerData);
						
						Logger.log("  Integration after updateCustomerSearchDetails customerData : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCustomerSearchDetails : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" Integration updateCustomerSearchDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				// update updateCustomerSearchDetails Integration data end
			}
			else
			{
				Logger.log("Error in updateCustomerSearchDetails : "  + customerData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("updateCustomerSearchDetails Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log(" updateCustomerSearchDetails Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	
	public Map<String, String> amlNewPaymentScreeningIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "",apiStatus="F";
		
		String apiname	= "PAYMENT_SCREENING_API";
		String userAgent = "";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		
		ArrayList<String> selAlmData = new ArrayList<String>();
		ArrayList<String> amlRecords = new ArrayList<String>();

		
		ArrayList selAlmDataResult = new ArrayList();
		
		selAlmData.add(requestDto.getGroupId());
		selAlmData.add(requestDto.getRgtn());	//1 transactionID
		try
		{
			
			amlRecords = intgCntrl.getStatusRecordHoldAML(selAlmData);
			
			Logger.log("amlRecords ::" + amlRecords.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling amlRecords", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		int rejectCount = amlRecords.size();
		String rejectFlag = (rejectCount > 0) ? "Y" : "N";

		requestDto.setAdditional_field1(rejectFlag);
		requestDto.setAdditional_field2(String.valueOf(rejectCount));
		requestDto.setAdditional_field3("EQ" + requestDto.getRgtn());

	
		try
		{
			
			selAlmDataResult = intgCntrl.getAmlDetails(selAlmData);
			
			Logger.log("getAmlDetails ::" + selAlmDataResult.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getAmlDetails", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		String senderName = "", receiverName ="", senderCountryAddress = "", recvCountryAddress = "";
		String recvCountryAddressLine1="",recvCountryAddressLine2="",receiverCountryCity="";
		String intermediateSwiftCode="",intermediateBankName="",intermediateBankAddress="",intermediateBankCountyCode="";

		if(selAlmDataResult != null )
		{
			String [] tempAlmData = (String []) selAlmDataResult.get(0);
			
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			
			String senderFirstName = tempAlmData[3] == null ? "" : tempAlmData[3];
			String senderMiddleName = tempAlmData[4] == null ? "" : tempAlmData[4];
			String senderLastName = tempAlmData[5] == null ? "" : tempAlmData[5];
			String recvFirstName = tempAlmData[9] == null ? "" : tempAlmData[9];
			String recvMiddleName = tempAlmData[10] == null ? "" : tempAlmData[10];
			String recvLastName = tempAlmData[11] == null ? "" : tempAlmData[11];
			senderCountryAddress = tempAlmData[8] == null ? "" : tempAlmData[8];
			recvCountryAddressLine1=tempAlmData[14] == null ? "" : tempAlmData[14];
			recvCountryAddressLine2=tempAlmData[20] == null ? "" : tempAlmData[20];
			receiverCountryCity=tempAlmData[21] == null ? "" : tempAlmData[21];
			
			String state =	tempAlmData[28] == null ? "" : tempAlmData[28];
			String bankBranch =	tempAlmData[29] == null ? "" : tempAlmData[29];
			String sortCode = tempAlmData[30] == null ? "" : tempAlmData[30];
			String zipCode  = tempAlmData[31] == null ? "" : tempAlmData[31];
			requestDto.setAdditional_field8(state+","+bankBranch);
			requestDto.setAdditional_field9(sortCode);
			requestDto.setAdditional_field10(zipCode);



			requestDto.setReceiverCorrBankBIC(tempAlmData[22]); 
			requestDto.setReceiverCorrBankName(tempAlmData[23]);
			requestDto.setReceiverCorrBankAddress(tempAlmData[24]); 
			requestDto.setReceiverCorrBankCountryCode(tempAlmData[25]); 
			requestDto.setReceiverCorrBankCountry(tempAlmData[26]); 

			 if(!"".equals(recvCountryAddressLine1))
				 recvCountryAddressLine1 = encDec.decryptString(recvCountryAddressLine1);
			 if(!"".equals(recvCountryAddressLine2))
				 recvCountryAddressLine2 = encDec.decryptString(recvCountryAddressLine2);			 
			recvCountryAddress = recvCountryAddressLine1+", "+recvCountryAddressLine2;
			
			if(!"".equals(senderFirstName))
				senderFirstName = encDec.decryptString(senderFirstName);
			
			if(!"".equals(senderMiddleName))
				senderMiddleName = encDec.decryptString(senderMiddleName);
			
			if(!"".equals(senderLastName))
				senderLastName = encDec.decryptString(senderLastName);
			
			if(!"".equals(recvFirstName))
				recvFirstName = encDec.decryptString(recvFirstName);
			
			if(!"".equals(recvMiddleName))
				recvMiddleName = encDec.decryptString(recvMiddleName);
			
			if(!"".equals(recvLastName))
				recvLastName = encDec.decryptString(recvLastName);
			
			if(!"".equals(senderCountryAddress))
				 senderCountryAddress = encDec.decryptString(senderCountryAddress);
			 

			
			senderName = (senderFirstName) +" " + (senderMiddleName) +" "+ (senderLastName);
			senderName = senderName.replaceAll("\\s+", " ").trim();
			
			receiverName = (recvFirstName) +" " + (recvMiddleName) +" "+ (recvLastName);
			receiverName = receiverName.replaceAll("\\s+", " ").trim();

			 requestDto.setTxnAmntFCY(tempAlmData[18] == null ? "" : tempAlmData[18]); // 0 txnAmntFCY
			 requestDto.setTxnCurr(tempAlmData[19] == null ? "" : tempAlmData[19]); // 1 txnCurr
			 requestDto.setTxnDate(tempAlmData[2] == null ? "" : tempAlmData[2]); // 2 txnDate
			 requestDto.setSenderName(senderName); // 3 4 5  senderName
			 requestDto.setSenderCountryCode(tempAlmData[6] == null ? "" : tempAlmData[6]); // 6 senderCountryCode
			 requestDto.setSenderCountryName(tempAlmData[7] == null ? "" : tempAlmData[7]); // 7 senderCountryName
			 requestDto.setSenderCountryAddress(senderCountryAddress); // 8 senderCountryAddress
			 requestDto.setReceivingCountryCity(receiverCountryCity);
			 
			 
			 requestDto.setReceiverName(receiverName); // 9 10 11 receiverName
			 
			 requestDto.setReceivingCountryCode(tempAlmData[12] == null ? "" : tempAlmData[12]); // 12 receivingCountryCode
			 requestDto.setReceivingCountryName(tempAlmData[13] == null ? "" : tempAlmData[13]); // 13 receivingCountryName
			 requestDto.setReceivingCountryAddress(recvCountryAddress); // 14 receivingCountryAddress
			 requestDto.setBeneBankBIC(tempAlmData[15] == null ? "" : tempAlmData[15]); // 15 beneBankBIC
			 requestDto.setBeneBankName(tempAlmData[16] == null ? "" : tempAlmData[16]); // 16 beneBankName
			 requestDto.setUserId(tempAlmData[17] == null ? "" : tempAlmData[17]); // 17 sendUserID
			 
			 requestDto.setBeneBankCountryCode(tempAlmData[12] == null ? "" : tempAlmData[12]); // 12 receivingCountryCode OR beneBankCountryCode
			requestDto.setBeneBankCountry(tempAlmData[13] == null ? "" : tempAlmData[13]); // 13
																								// receivingCountryName
																								// OR beneBankCountry

				Logger.log(" senderName :: " + senderName, "EquitasIntegrations.java", logname, null, Logger.INFO,
						requestDto.getGroupId());
			}

			// Fetch transaction details
			
			ArrayList<String[]> txnDtlData = new ArrayList<>();
			try {
				TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
				txnDtlData = txnQueryCntrl.getTransactionDtl(requestDto.getGroupId(), requestDto.getUserId(),
						requestDto.getRgtn());
			} catch (Exception e) {
				Logger.log("ERROR: Could not get records by getTransactionDtl() for rgtn: " + requestDto.getRgtn(),
						"API_Transactions.java", logname, e, Logger.CRITICAL, requestDto.getGroupId());
			}

			String senderUserId = "";
			String sendAccId = "";

			if (txnDtlData != null && !txnDtlData.isEmpty()) {
				RGUtil.decryptRowData(txnDtlData, 11, 12, 13, 14, 15, 18, 45);
				String[] txn = txnDtlData.get(0);

				senderUserId = Optional.ofNullable(txn[53]).orElse("");
				sendAccId = Optional.ofNullable(txn[74]).orElse("");
				requestDto.setTxnAmntINRequiv(txn[7]);
				requestDto.setReceiver_acct_num(txn[18]);
				requestDto.setSender_To_Reciever_Info(txn[51]); 
				requestDto.setRemittance_Info(txn[169]); 
				requestDto.setBeneBankAddress(txn[210]);
				
				String remittanceInfo = requestDto.getRemittance_Info();
				if (remittanceInfo != null && !remittanceInfo.trim().isEmpty()) {
				   
				    remittanceInfo = remittanceInfo.replaceAll("\\s+", "/");
				    requestDto.setRemittance_Info(remittanceInfo);
				}	
				String senderToReceiverInfo = requestDto.getSender_To_Reciever_Info();
				if (senderToReceiverInfo != null && !senderToReceiverInfo.trim().isEmpty()) {
				   
				    senderToReceiverInfo = senderToReceiverInfo.replaceAll("\\s+", "/");
				    requestDto.setSender_To_Reciever_Info(senderToReceiverInfo);
				}
			}

			// Fetch sender account details
			List<String[]> senderAccDtl = Collections.emptyList();
			try {
				if (!senderUserId.isEmpty() && !sendAccId.isEmpty()) {
					AccountController accCntrl = new AccountController();
					senderAccDtl = accCntrl.getSenderAccountData(requestDto.getGroupId(), senderUserId, sendAccId);
				}
			} catch (Exception e) {
				Logger.log("Error while calling getSenderAccountData in " + logname, "API_Transactions.java", logname,
						e, Logger.CRITICAL, requestDto.getGroupId());
			}

			
			if (senderAccDtl != null && !senderAccDtl.isEmpty()) {
				String[] accData = senderAccDtl.get(0);
				
				requestDto.setSender_acct_num(Optional.ofNullable(accData[11]).orElse(""));
				requestDto.setSender_bank_branch(Optional.ofNullable(accData[24]).orElse(""));
				requestDto.setSenderBankName(Optional.ofNullable(accData[10]).orElse(""));
			}

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					requestDto.setRawMsg(propMap.get("rawMsg") == null ? "" : propMap.get("rawMsg"));
					requestDto.setMsgType(propMap.get("msgType") == null ? "" : propMap.get("msgType"));
					//requestDto.setTxnAmntINRequiv(propMap.get("txnAmntINRequiv") == null ? "" : propMap.get("txnAmntINRequiv"));
					requestDto.setCmd(propMap.get("cmd") == null ? "" : propMap.get("cmd"));
					requestDto.setUser(propMap.get("user") == null ? "" : propMap.get("user"));
					userAgent 		= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", "Basic MTY4NTcwNDU0NzY2MToxNjkxMjE5NjQ0MjUy");
			
			api.setReqPropertyMap(reqPropertyMap);
			
			
			DateTimeFormatter formatterHHMMSS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
	        LocalDateTime now = LocalDateTime.now();
	        
	        String yyyymmddthhmmss = now.format(formatterHHMMSS);
	        
			Logger.log("reqDateTime ::" + yyyymmddthhmmss, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			requestDto.setReqDateTime(yyyymmddthhmmss);
			
			LocalDate currentdate = LocalDate.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			
			String yyyymmdd = currentdate.format(formatter);
			
			Logger.log("txnDate ::" + yyyymmdd, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			requestDto.setTxnDate(yyyymmdd);
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
					            	
			reqValueList.add((requestDto.getTranRefId() == null ? "" : requestDto.getTranRefId()).trim());			//0
			reqValueList.add((requestDto.getReqRefNo() == null ? "" : requestDto.getReqRefNo()).trim());			//1
			reqValueList.add((requestDto.getReqDateTime() == null ? "" : requestDto.getReqDateTime()).trim());		//2
			reqValueList.add((requestDto.getRawMsg() == null ? "" : requestDto.getRawMsg()).trim());				//3
			reqValueList.add((requestDto.getMsgType() == null ? "" : requestDto.getMsgType()).trim());				//4
			reqValueList.add((requestDto.getTxnAmntFCY() == null ? "" : requestDto.getTxnAmntFCY()).trim());		//5
			reqValueList.add((requestDto.getTxnCurr() == null ? "" : requestDto.getTxnCurr()).trim());				//6
			
			reqValueList.add((requestDto.getTxnAmntINRequiv() == null ? "" : requestDto.getTxnAmntINRequiv()).trim());	//7
			reqValueList.add((requestDto.getTxnDate() == null ? "" : requestDto.getTxnDate()).trim());					//8
			reqValueList.add((requestDto.getSenderName() == null ? "" : requestDto.getSenderName()).trim());			//9
			reqValueList.add((requestDto.getSenderCountryName() == null ? "" : requestDto.getSenderCountryName()).trim());			//10
			reqValueList.add((requestDto.getSenderCountryCode() == null ? "" : requestDto.getSenderCountryCode()).trim());			//11
			reqValueList.add((requestDto.getSenderCountryAddress() == null ? "" : requestDto.getSenderCountryAddress()).trim());	//12
			reqValueList.add((requestDto.getSenderCountryCity() == null ? "" : requestDto.getSenderCountryCity()).trim());			//13
			
			reqValueList.add((requestDto.getReceiverName() == null ? "" : requestDto.getReceiverName()).trim());					//14
			reqValueList.add((requestDto.getReceivingCountryName() == null ? "" : requestDto.getReceivingCountryName()).trim());	//15
			reqValueList.add((requestDto.getReceivingCountryCode() == null ? "" : requestDto.getReceivingCountryCode()).trim());	//16
			reqValueList.add((requestDto.getReceivingCountryAddress() == null ? "" : requestDto.getReceivingCountryAddress()).trim());		//17
			reqValueList.add((requestDto.getReceivingCountryCity() == null ? "" : requestDto.getReceivingCountryCity()).trim());			//18
			
			reqValueList.add((requestDto.getSenderBankBIC() == null ? "" : requestDto.getSenderBankBIC()).trim());			//19
			reqValueList.add((requestDto.getSenderBankName() == null ? "" : requestDto.getSenderBankName()).trim());		//20
			reqValueList.add((requestDto.getSenderBankAddress() == null ? "" : requestDto.getSenderBankAddress()).trim());	//21
			reqValueList.add((requestDto.getSenderBankCountry() == null ? "" : requestDto.getSenderBankCountry()).trim());	//22	
			reqValueList.add((requestDto.getSenderBankCountryCode() == null ? "" : requestDto.getSenderBankCountryCode()).trim()); //23
			
			reqValueList.add((requestDto.getBeneBankBIC() == null ? "" : requestDto.getBeneBankBIC()).trim()); 			//24
			reqValueList.add((requestDto.getBeneBankName() == null ? "" : requestDto.getBeneBankName()).trim()); 		//25
			reqValueList.add((requestDto.getBeneBankAddress() == null ? "" : requestDto.getBeneBankAddress()).trim()); 	//26
			reqValueList.add((requestDto.getBeneBankCountry() == null ? "" : requestDto.getBeneBankCountry()).trim()); 	//27
			reqValueList.add((requestDto.getBeneBankCountryCode() == null ? "" : requestDto.getBeneBankCountryCode()).trim()); 		//28
			reqValueList.add((requestDto.getSenderCorrBankInvolved() == null ? "" : requestDto.getSenderCorrBankInvolved()).trim()); //29
			reqValueList.add((requestDto.getReceiverCorrBankInvolved() == null ? "" : requestDto.getReceiverCorrBankInvolved()).trim()); //30
			reqValueList.add((requestDto.getSenderCorrBankBIC() == null ? "" : requestDto.getSenderCorrBankBIC()).trim());				//31
			
			reqValueList.add((requestDto.getSenderCorrBankName() == null ? "" : requestDto.getSenderCorrBankName()).trim());			//32
			reqValueList.add((requestDto.getSenderCorrBankAddress() == null ? "" : requestDto.getSenderCorrBankAddress()).trim());		//33
			reqValueList.add((requestDto.getSenderCorrBankCountry() == null ? "" : requestDto.getSenderCorrBankCountry()).trim());		//34
			reqValueList.add((requestDto.getSenderCorrBankCountryCode() == null ? "" : requestDto.getSenderCorrBankCountryCode()).trim()); //35
			reqValueList.add((requestDto.getReceiverCorrBankBIC() == null ? "" : requestDto.getReceiverCorrBankBIC()).trim()); //36
			reqValueList.add((requestDto.getReceiverCorrBankName() == null ? "" : requestDto.getReceiverCorrBankName()).trim()); //37
			reqValueList.add((requestDto.getReceiverCorrBankAddress() == null ? "" : requestDto.getReceiverCorrBankAddress()).trim()); //38
			reqValueList.add((requestDto.getReceiverCorrBankCountry() == null ? "" : requestDto.getReceiverCorrBankCountry()).trim()); //39
			reqValueList.add((requestDto.getReceiverCorrBankCountryCode() == null ? "" : requestDto.getReceiverCorrBankCountryCode()).trim()); //40
			reqValueList.add((requestDto.getRemittance_Info() == null ? "" : requestDto.getRemittance_Info()).trim()); //41
			reqValueList.add((requestDto.getSender_To_Reciever_Info() == null ? "" : requestDto.getSender_To_Reciever_Info()).trim()); //42
			reqValueList.add((requestDto.getSender_acct_num() == null ? "" : requestDto.getSender_acct_num()).trim()); 		//43
			reqValueList.add((requestDto.getReceiver_acct_num() == null ? "" : requestDto.getReceiver_acct_num()).trim()); 	//44
			
			reqValueList.add((requestDto.getAdditional_field1() == null ? "" : requestDto.getAdditional_field1()).trim());	//45
			reqValueList.add((requestDto.getAdditional_field2() == null ? "" : requestDto.getAdditional_field2()).trim());	//46	
			reqValueList.add((requestDto.getAdditional_field3() == null ? "" : requestDto.getAdditional_field3()).trim());	//47
			reqValueList.add((requestDto.getAdditional_field4() == null ? "" : requestDto.getAdditional_field4()).trim());	//48
			reqValueList.add((requestDto.getAdditional_field5() == null ? "" : requestDto.getAdditional_field5()).trim());  //49
			reqValueList.add((requestDto.getAdditional_field6() == null ? "" : requestDto.getAdditional_field6()).trim());	//50
			reqValueList.add((requestDto.getAdditional_field7() == null ? "" : requestDto.getAdditional_field7()).trim());  //51
			reqValueList.add((requestDto.getAdditional_field8() == null ? "" : requestDto.getAdditional_field8()).trim());  //52
			reqValueList.add((requestDto.getAdditional_field9() == null ? "" : requestDto.getAdditional_field9()).trim());  //53
			reqValueList.add((requestDto.getAdditional_field10() == null ? "" : requestDto.getAdditional_field10()).trim()); //54
			
			reqValueList.add((requestDto.getCmd() == null ? "" : requestDto.getCmd()).trim()); //55
			reqValueList.add((requestDto.getUser() == null ? "" : requestDto.getUser()).trim()); //56
			reqValueList.add((requestDto.getRgtn() == null ? "" : requestDto.getRgtn()).trim()); //56
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for amlNewPaymentScreeningIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			
			
			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling amlNewPaymentScreeningIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" amlNewPaymentScreeningIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" amlNewPaymentScreeningIntegration Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("tranRefId",resultHM.get("tranRefId") == null ? "" : resultHM.get("tranRefId"));
				respResult.put("reqRefNo",resultHM.get("reqRefNo") == null ? "" : resultHM.get("reqRefNo"));
				respResult.put("decision",resultHM.get("decision") == null ? "" : resultHM.get("decision"));
				respResult.put("resDateTime",resultHM.get("resDateTime") == null ? "" : resultHM.get("resDateTime"));
				
				String reqRefNoOne = resultHM.get("reqRefNo") == null ? "" : resultHM.get("reqRefNo");
				
				Logger.log(" reqRefNoOne :: " + reqRefNoOne , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				String amlDecisionResp=resultHM.get("decision") == null ? "" : resultHM.get("decision");
				
				if ("HOLD".equalsIgnoreCase(amlDecisionResp) || "REJECT".equalsIgnoreCase(amlDecisionResp)|| "Allow".equalsIgnoreCase(amlDecisionResp)) {

					ArrayList<String> updateAmlData = new ArrayList<String>();
					updateAmlData.add(requestDto.getGroupId()); // 0 groupId
					updateAmlData.add(requestDto.getRgtn()); // 1 rgtn
					updateAmlData.add(resultHM.get("decision") == null ? "" : resultHM.get("decision"));// 2 decision
					updateAmlData.add("SYSTEM"); // 3 updatedBy

					try {
						int updateResult = intgCntrl.updateAlmStatusDetails(updateAmlData);
						apiStatus = "S";
						Logger.log("updateAlmStatusDetails Success :: " + updateResult, "EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
					} catch (Throwable t) {
						Logger.log("ERROR: Could Not Update AML Status", "EquitasIntegrations.java", logname, t,Logger.CRITICAL, requestDto.getGroupId());
					}

				}

				ArrayList amlStatusRecord = new ArrayList();
				ArrayList<String> amlSearchData = new ArrayList<String>();
				amlSearchData.add(requestDto.getGroupId());
				amlSearchData.add(requestDto.getRgtn());

				try {
				    amlStatusRecord = intgCntrl.getAmlDetailsByRgtn(amlSearchData);
				    Logger.log("getAmlDetailsByRgtn Result :: " + amlStatusRecord.size(), "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
				} catch (Throwable t) {
				    Logger.log("ERROR: Could Not Get AML Records", "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}

				String amlDecision = "";

				if (amlStatusRecord != null && amlStatusRecord.size() > 0) {

				    String[] temp = (String[]) amlStatusRecord.get(0);
				    amlDecision = temp[4] == null ? "" : temp[4];
				    Logger.log("AML record exists decision :: " + amlDecision, "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());

				        ArrayList<String> updateAmlData = new ArrayList<String>();
				        updateAmlData.add(resultHM.get("decision") == null ? "" : resultHM.get("decision"));//0 decision
				        updateAmlData.add("SYSTEM");                    //1 updatedBy
				        updateAmlData.add(requestDto.getGroupId());     //2 groupId
				        updateAmlData.add(requestDto.getRgtn());        //3 rgtn
				        try {
				            int updateResult = intgCntrl.updateAlmDetails(updateAmlData);
				            apiStatus = "S";
				            Logger.log("updateAlmStatusDetails Success :: " + updateResult, "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
				        } catch (Throwable t) {
				            Logger.log("ERROR: Could Not Update AML Status", "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				        }				    

				} else {

				    Logger.log("No AML record found for RGTN inserting new record", "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());

				    ArrayList<String> insertAlmData = new ArrayList<String>();
				    insertAlmData.add(requestDto.getGroupId());     //0 groupId
				    insertAlmData.add(requestDto.getUserId());      //1 userId
				    insertAlmData.add(requestDto.getRgtn());        //2 rgtn
				    insertAlmData.add(resultHM.get("reqRefNo") == null ? "" : resultHM.get("reqRefNo")); //3 refNo
				    insertAlmData.add(resultHM.get("decision") == null ? "" : resultHM.get("decision")); //4 decision
				    insertAlmData.add(resultHM.get("resDateTime") == null ? "" : resultHM.get("resDateTime")); //5 resDateTime
				    insertAlmData.add("SYSTEM");                    //6 createdBy

				    try {
				        int insertResult2 = intgCntrl.insertAmlDetails(insertAlmData);
				        apiStatus = "S";
				        Logger.log("insertAmlDetails Success :: " + insertResult2, "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
				    } catch (Throwable t) {
				        Logger.log("ERROR: Could Not Insert AML Record", "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				    }
				}
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("amlNewPaymentScreeningIntegration Integration Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling amlNewPaymentScreeningIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("amlNewPaymentScreeningIntegration Integration updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in amlNewPaymentScreeningIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("amlNewPaymentScreeningIntegration respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	// Status 
	
	public Map<String, String> amlStatusIntegration(EquitasIntegrationRequestDTO requestDto)
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "";
		
		String apiname	= "STATUS_API";
		String targetToken = "", userAgent = "";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					requestDto.setCmd(propMap.get("cmd") == null ? "" : propMap.get("cmd"));
					requestDto.setUser(propMap.get("user") == null ? "" : propMap.get("user"));
					userAgent 			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken 		= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			//might be select Query 
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
					            	
			reqValueList.add((requestDto.getTranRefId() == null ? "" : requestDto.getTranRefId()).trim());					//0
			reqValueList.add((requestDto.getReqRefNo() == null ? "" : requestDto.getReqRefNo()).trim());					//1
			reqValueList.add((requestDto.getReqDateTime() == null ? "" : requestDto.getReqDateTime()).trim());				//2
			reqValueList.add((requestDto.getAdditional_field1() == null ? "" : requestDto.getAdditional_field1()).trim());	//3
			reqValueList.add((requestDto.getAdditional_field2() == null ? "" : requestDto.getAdditional_field2()).trim());	//4	
			reqValueList.add((requestDto.getAdditional_field3() == null ? "" : requestDto.getAdditional_field3()).trim());	//5
			reqValueList.add((requestDto.getAdditional_field4() == null ? "" : requestDto.getAdditional_field4()).trim());	//6
			reqValueList.add((requestDto.getAdditional_field5() == null ? "" : requestDto.getAdditional_field5()).trim());  //7
			reqValueList.add((requestDto.getAdditional_field6() == null ? "" : requestDto.getAdditional_field6()).trim());	//8
			reqValueList.add((requestDto.getAdditional_field7() == null ? "" : requestDto.getAdditional_field7()).trim());  //9
			reqValueList.add((requestDto.getAdditional_field8() == null ? "" : requestDto.getAdditional_field8()).trim());  //10
			reqValueList.add((requestDto.getAdditional_field9() == null ? "" : requestDto.getAdditional_field9()).trim());  //11
			reqValueList.add((requestDto.getAdditional_field10() == null ? "" : requestDto.getAdditional_field10()).trim()); //12
			
			reqValueList.add((requestDto.getCmd() == null ? "" : requestDto.getCmd()).trim()); //13
			reqValueList.add((requestDto.getUser() == null ? "" : requestDto.getUser()).trim()); //14
			
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for amlStatusIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertEquitasStatusApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling amlStatusIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" amlStatusIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" amlStatusIntegration Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("tranRefId",resultHM.get("tranRefId") == null ? "" : resultHM.get("tranRefId"));
				respResult.put("reqRefNo",resultHM.get("reqRefNo") == null ? "" : resultHM.get("reqRefNo"));
				respResult.put("txnStatus",resultHM.get("txnStatus") == null ? "" : resultHM.get("txnStatus"));
				respResult.put("resDateTime",resultHM.get("resDateTime") == null ? "" : resultHM.get("resDateTime"));
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);			//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("amlStatusIntegration Integration Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasStatusApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling amlStatusIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("amlStatusIntegration Integration updateEquitasStatusApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in amlStatusIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("amlStatusIntegration respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	// Clousre
	
	public Map<String, String> amlClosureIntegration(EquitasIntegrationRequestDTO requestDto)
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "";
		
		String apiname	= "CLOSURE_API";
		
		String targetToken = "", userAgent = "";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					userAgent 			= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken 		= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			//might be select Query  CLOSURE_API
			DateTimeFormatter formatterHHMMSS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
			LocalDateTime now = LocalDateTime.now();
				        
			String yyyymmddthhmmss = now.format(formatterHHMMSS);
				        
			Logger.log("reqDateTime ::" + yyyymmddthhmmss, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			requestDto.setReqDateTime(yyyymmddthhmmss); //reqDateTime
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
					            	
			reqValueList.add((requestDto.getTranRefId() == null ? "" : requestDto.getTranRefId()).trim());					//0
			reqValueList.add((requestDto.getReqRefNo() == null ? "" : requestDto.getReqRefNo()).trim());					//1
			reqValueList.add((requestDto.getReqDateTime() == null ? "" : requestDto.getReqDateTime()).trim());				//2
			reqValueList.add((requestDto.getComment() == null ? "" : requestDto.getComment()).trim());	//3
			reqValueList.add((requestDto.getDecision() == null ? "" : requestDto.getDecision()).trim());	//3
			
			reqValueList.add((requestDto.getAdditional_field1() == null ? "" : requestDto.getAdditional_field1()).trim());	//3
			reqValueList.add((requestDto.getAdditional_field2() == null ? "" : requestDto.getAdditional_field2()).trim());	//4	
			reqValueList.add((requestDto.getAdditional_field3() == null ? "" : requestDto.getAdditional_field3()).trim());	//5
			reqValueList.add((requestDto.getAdditional_field4() == null ? "" : requestDto.getAdditional_field4()).trim());	//6
			reqValueList.add((requestDto.getAdditional_field5() == null ? "" : requestDto.getAdditional_field5()).trim());  //7
			reqValueList.add((requestDto.getAdditional_field6() == null ? "" : requestDto.getAdditional_field6()).trim());	//8
			reqValueList.add((requestDto.getAdditional_field7() == null ? "" : requestDto.getAdditional_field7()).trim());  //9
			reqValueList.add((requestDto.getAdditional_field8() == null ? "" : requestDto.getAdditional_field8()).trim());  //10
			reqValueList.add((requestDto.getAdditional_field9() == null ? "" : requestDto.getAdditional_field9()).trim());  //11
			reqValueList.add((requestDto.getAdditional_field10() == null ? "" : requestDto.getAdditional_field10()).trim()); //12
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for amlClosureIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			
			
			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling amlClosureIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" amlClosureIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", "paymentScreeningAPI", null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" amlStatusIntegration Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("tranRefId",resultHM.get("tranRefId") == null ? "" : resultHM.get("tranRefId"));
				respResult.put("reqRefNo",resultHM.get("reqRefNo") == null ? "" : resultHM.get("reqRefNo"));
				respResult.put("closureStatus",resultHM.get("closureStatus") == null ? "" : resultHM.get("closureStatus"));
				respResult.put("errorDesc",resultHM.get("errorDesc") == null ? "" : resultHM.get("errorDesc"));
				respResult.put("resDateTime",resultHM.get("resDateTime") == null ? "" : resultHM.get("resDateTime"));
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);			//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("amlClosureIntegration Integration Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling amlClosureIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("amlClosureIntegration Integration updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in amlClosureIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("amlClosureIntegration respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	
	//FRM Reg Rem 1st
	
	public Map<String, String> frmMonitoringNftFableRemRegIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="",  error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", change_any_of_filed ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace ="", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String registrationDate = "",  vintageRecord ="",createdDateOne ="",updatedDateOne ="",passwordReset ="",updateAnyFiled ="",passwordResetStatus ="";
		String userAgent = "", targetToken = "";
		String apiname	= "FRM_MONITORING_NFT_REG";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		//select Query for frmUserData
		
		ArrayList<String> userData = new ArrayList<String>();
		ArrayList userDetails = new ArrayList();
		
		userData.add(requestDto.getGroupId());  // 0 groupId
		userData.add(requestDto.getUser_id());	// 1 login UCIC
		
		try
		{
			userDetails = intgCntrl.getUserRecord(userData);
			
			Logger.log("getUserRecord :" + userDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(userDetails != null && userDetails.size() > 0)
		{
			String [] temp = (String []) userDetails.get(0);
			
			createdDateOne 		= temp[20] == null ? "" : temp[20];
			updatedDateOne 		= temp[21] == null ? "" : temp[21];
			passwordReset 	= temp[22] == null ? "" : temp[22];
		}
		
		if (createdDateOne.equalsIgnoreCase(updatedDateOne)) {
			updateAnyFiled = "NO";
		} else {
			updateAnyFiled = "YES";
		}
		
		
		if(passwordReset.equalsIgnoreCase("Y")) {
        	 passwordResetStatus = "Success";
		}else{
        	 passwordResetStatus = "Fail";
         }
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id"); 
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					reg_type				= propMap.get("Reg_type") == null ? "" : propMap.get("Reg_type");
					is_Post_transaction		= propMap.get("Is_Post_transaction") == null ? "" : propMap.get("Is_Post_transaction");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					error_Desc	    	    = propMap.get("Error_Desc") == null ? "" : propMap.get("Error_Desc");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					dob_mismatch			= propMap.get("DOB_mismatch") == null ? "" : propMap.get("DOB_mismatch");
					cin_mismatch			= propMap.get("CIN_mismatch") == null ? "" : propMap.get("CIN_mismatch");
					error_code	    		= propMap.get("Error_code") == null ? "" : propMap.get("Error_code");
					change_any_of_filed  	= propMap.get("updated_any_of_filed") == null ? "" : propMap.get("updated_any_of_filed");
					otp_delivery_status  	= propMap.get("otp_delivery_status") == null ? "" : propMap.get("otp_delivery_status");
					otp_validation_status   = propMap.get("otp_validation_status") == null ? "" : propMap.get("otp_validation_status");
					password_set  			= propMap.get("password_set") == null ? "" : propMap.get("password_set");
					password_mismatch 		= propMap.get("password_mismatch") == null ? "" : propMap.get("password_mismatch");
					//otherbank_vintage 		= propMap.get("otherbank_vintage") == null ? "" : propMap.get("otherbank_vintage");
					cust_type 				= propMap.get("cust_type") == null ? "" : propMap.get("cust_type");
					account_type 			= propMap.get("account_type") == null ? "" : propMap.get("account_type");
					userAgent 				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken 			= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
					
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			//set 
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmMonitoringNftFableRemRegIntegration randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		        
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 EquitasIntegrationsController integContrl = new EquitasIntegrationsController();

		     ArrayList custReqData = new ArrayList();
		     ArrayList custFetchData = new ArrayList();

		     custReqData.add(requestDto.getGroupId()); // 0 groupId
		     custReqData.add(requestDto.getCustomerId()); // 1 customerId / rgtn

		     try
		     {
		         custFetchData = integContrl.getCustomerFetchStatus(custReqData);

		         Logger.log("getCustomerFetchStatus | resultSize=" + custFetchData.size(), "EquitasIntegrationService.java", logname, null, Logger.INFO, requestDto.getGroupId());
		     }
		     catch (Throwable t)
		     {
		         Logger.log("getCustomerFetchStatus | ERROR", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
		     }
		     if (custFetchData != null && custFetchData.size() > 0)
		     {
		         String[] row = (String[]) custFetchData.get(0);

		         otherbank_vintage = row[0]; // Y / N
		         String itrCompliant      = row[1];

		         Logger.log("CustomerFetchStatus | IsVintageCustomer=" + otherbank_vintage + ", itrCompliant=" + itrCompliant, "EquitasIntegrationService.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
		     }

		     requestDto.setEventType(eventType);  //0
		     requestDto.setEventSubType(eventSubType); //1
		     requestDto.setEventName(eventName); // 2
		     requestDto.setHost_id(host_Id);  // 3
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); //4
		     requestDto.setSource_system(source_system); // 5
		     requestDto.setIs_Post_transaction(is_Post_transaction); // 7
		     requestDto.setReg_type(reg_type); //10
		     requestDto.setSource(source_system); //11
		    // requestDto.setSucc_fail_Flg(succ_fail_Flg); //13
		     //requestDto.setError_Desc(""); //14
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS); // 15
		     requestDto.setDevice_Id(""); //16
		     //requestDto.setError_code(""); //19
		     requestDto.setRcre_time(""); //20
			 requestDto.setLongitude(""); //21
			 requestDto.setLatitude(""); //22
		    // requestDto.setDOB_mismatch(dob_mismatch); //24
		     //requestDto.setCIN_mismatch(cin_mismatch); //25
		    if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
		    	 requestDto.setOtp("Mobile"); //26  				 
				 requestDto.setOtp_delivery_status("Delivered"); // 
			     requestDto.setOtp_validation_status("success"); //
			     requestDto.setPassword_set(passwordResetStatus); //
			     requestDto.setPassword_mismatch("NO");
		    	 
			}else {
				  requestDto.setOtp(""); //26
				  requestDto.setOtp_delivery_status(""); //29
				  requestDto.setOtp_validation_status(""); //30
				  requestDto.setPassword_set(""); //31
				  requestDto.setPassword_mismatch("");
				}
		   
		     requestDto.setChange_any_of_filed(updateAnyFiled); //34
		     requestDto.setIp_City(""); //36
			 requestDto.setIp_State(""); //37
			 requestDto.setIp_Country(""); //38
			 requestDto.setAdd_entity1(""); //39
			 requestDto.setAdd_entity2(""); //40
			 requestDto.setAdd_entity3(""); //41
			 requestDto.setAdd_entity4(""); //42
			 requestDto.setAdd_entity5(""); //43
			 requestDto.setAdd_entity6(""); //44
			 requestDto.setAdd_entity7(""); //45
			 requestDto.setAdd_entity8(""); //46
			 requestDto.setAdd_entity9(""); //47
			 requestDto.setAdd_entity10(""); //48
			 requestDto.setGroupId("OEQ"); //49
			 requestDto.setOtherbank_vintage(otherbank_vintage); //51
			 requestDto.setITR_filed(""); //56
			 requestDto.setAccount_clear_balance(""); //70
			 requestDto.setAccount_type("Saving"); //71
			 requestDto.setCust_type("Retail"); //73
			 
			 requestDto.setCustomer_program(""); //74
			 requestDto.setKYC_status(""); //75
			 
			 Logger.log("6497 requestDto ::" + requestDto, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();  
					            	
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); //0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); //1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); //2
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); //3
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); //4
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); //5
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); //6
			reqValueList.add(requestDto.getIs_Post_transaction() == null ? "" : requestDto.getIs_Post_transaction()); //7
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //8
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //8
			}
			
			reqValueList.add(requestDto.getMobileNo() == null ? "" : requestDto.getMobileNo()); //9
			reqValueList.add(requestDto.getReg_type() == null ? "" : requestDto.getReg_type()); //10
			reqValueList.add(requestDto.getSource() == null ? "" : requestDto.getSource()); //11
			reqValueList.add(requestDto.getAccount_number() == null ? "" : requestDto.getAccount_number()); //12
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); //13
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); //14
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); //15
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); //16
			reqValueList.add(requestDto.getCountry_Code() == null ? "" : requestDto.getCountry_Code()); //17
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); //18
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); //19
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); //20
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); //21
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); //22
			reqValueList.add(requestDto.getZip_code() == null ? "" : requestDto.getZip_code()); //23
			reqValueList.add(requestDto.getDOB_mismatch() == null ? "" : requestDto.getDOB_mismatch()); //24
			reqValueList.add(requestDto.getCIN_mismatch() == null ? "" : requestDto.getCIN_mismatch()); //25
			reqValueList.add(requestDto.getOtp() == null ? "" : requestDto.getOtp()); //26
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add(requestDto.getOtp_sent_mobile_number() == null ? "" : requestDto.getOtp_sent_mobile_number()); //27
				reqValueList.add(requestDto.getOtp_sent_email_address() == null ? "" : requestDto.getOtp_sent_email_address()); //28
			}else {
				reqValueList.add(""); //27
				reqValueList.add(""); //28
				
			}
			reqValueList.add(requestDto.getOtp_delivery_status() == null ? "" : requestDto.getOtp_delivery_status()); //29
			reqValueList.add(requestDto.getOtp_validation_status() == null ? "" : requestDto.getOtp_validation_status()); //30
			reqValueList.add(requestDto.getPassword_set() == null ? "" : requestDto.getPassword_set()); //31
			reqValueList.add(requestDto.getPassword_mismatch() == null ? "" : requestDto.getPassword_mismatch()); //32
			reqValueList.add(requestDto.getAuthentication_method() == null ? "" : requestDto.getAuthentication_method()); //33
			reqValueList.add(requestDto.getChange_any_of_filed() == null ? "" : requestDto.getChange_any_of_filed()); //34
			reqValueList.add(requestDto.getNet_add_place() == null ? "" : requestDto.getNet_add_place()); //35
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); //36
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); //37
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); //38
			
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); //39
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); //40
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); //41
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); //42
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); //43
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); //44
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); //45
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); //46
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); //47
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); //48
			reqValueList.add(requestDto.getGroupId() == null ? "" : requestDto.getGroupId()); //49
			reqValueList.add(requestDto.getVintage() == null ? "" : requestDto.getVintage()); //50
			reqValueList.add(requestDto.getOtherbank_vintage() == null ? "" : requestDto.getOtherbank_vintage()); //51
			reqValueList.add(requestDto.getBranch_ID() == null ? "" : requestDto.getBranch_ID()); //52 
			reqValueList.add(requestDto.getAccount_number() == null ? "" : requestDto.getAccount_number()); //53
			reqValueList.add(requestDto.getCountry() == null ? "" : requestDto.getCountry()); //54
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan()); //55
			reqValueList.add(requestDto.getITR_filed() == null ? "" : requestDto.getITR_filed()); //56
			reqValueList.add(requestDto.getFirst_name() == null ? "" : requestDto.getFirst_name()); //57
			reqValueList.add(requestDto.getMiddle_name() == null ? "" : requestDto.getMiddle_name()); //58
			reqValueList.add(requestDto.getLast_name() == null ? "" : requestDto.getLast_name()); //59
			reqValueList.add(requestDto.getMobile_Number() == null ? "" : requestDto.getMobile_Number()); //60
			reqValueList.add(requestDto.getEmail_ID() == null ? "" : requestDto.getEmail_ID()); //61
			reqValueList.add(requestDto.getGender() == null ? "" : requestDto.getGender()); //62
			reqValueList.add(requestDto.getAddress() == null ? "" : requestDto.getAddress()); //63
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity()); //64
			reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState()); //65
			reqValueList.add(requestDto.getZip_code() == null ? "" : requestDto.getZip_code()); //66
			reqValueList.add(requestDto.getNationality() == null ? "" : requestDto.getNationality()); //67
			reqValueList.add(requestDto.getPermissible_account_number() == null ? "" : requestDto.getPermissible_account_number()); //68
			reqValueList.add(requestDto.getAccount_status() == null ? "" : requestDto.getAccount_status()); //69
			reqValueList.add(requestDto.getAccount_clear_balance() == null ? "" : requestDto.getAccount_clear_balance()); //70
			reqValueList.add(requestDto.getAccount_type() == null ? "" : requestDto.getAccount_type()); //71
			reqValueList.add(requestDto.getCust_ID() == null ? "" : requestDto.getCust_ID()); //72
			reqValueList.add(requestDto.getCust_type() == null ? "" : requestDto.getCust_type()); //73
			reqValueList.add(requestDto.getCustomer_program() == null ? "" : requestDto.getCustomer_program()); //74
			reqValueList.add(requestDto.getKYC_status() == null ? "" : requestDto.getKYC_status()); //75
			
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for frmMonitoringNftFableRemRegIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmMonitoringNftFableRemRegIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" frmMonitoringNftFableRemRegIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" frmMonitoringNftFableRemRegIntegration  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("monitor_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmMonitoringNftFableRemRegIntegration  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmMonitoringNftFableRemRegIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmMonitoringNftFableRemRegIntegration  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in frmMonitoringNftFableRemRegIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmMonitoringNftFableRemRegIntegration  respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	
	//FRM Monitoring Nft Fable Login  2nd
	
	public Map<String, String> frmMonitoringNftFableLoginIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="", error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", change_any_field ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace = "", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String createdDateOne ="", updatedDateOne = "", passwordReset ="", updateAnyFiled ="", passwordResetStatus ="";
		String targetToken = "", userAgent = "";
		String apiname	= "FRM_MONITORING_NFL";
		
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		Logger.log("Channel ID IN Login util 1 ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		Logger.log("Channel ID IN Login util 2 ::" + requestDto.getChannel(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		//RGUserController rgUserCntrl = new RGUserController();

		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		//select Query for frmUserData
		
		ArrayList<String> userData = new ArrayList<String>();
		ArrayList userDetails = new ArrayList();
		
		userData.add(requestDto.getGroupId());  // 0 groupId
		userData.add(requestDto.getUser_id());	// 1 login UCIC
		
		try
		{
			userDetails = intgCntrl.getUserRecord(userData);
			
			Logger.log("getUserRecord :" + userDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(userDetails != null && userDetails.size() > 0)
		{
			String [] temp = (String []) userDetails.get(0);
			
			 ucicId     		= temp[0] == null ? "" : temp[0];
			 firstName  		= temp[1] == null ? "" : temp[1];
			 middleName 		= temp[2] == null ? "" : temp[2];
			 lastName   		= temp[3] == null ? "" : temp[3];
			 mobile     		= temp[4] == null ? "" : temp[4];
			 emailId  			= temp[5] == null ? "" : temp[5];
			 gender 			= temp[6] == null ? "" : temp[6];
			 zip				= temp[7] == null ? "" : temp[7];
			 address1 			= temp[8] == null ? "" : temp[8];
			 city 				= temp[9] == null ? "" : temp[9];
			 state 				= temp[10] == null ? "" : temp[10];
			 nationality 		= temp[11] == null ? "" : temp[11];
			 kycStatus   		= temp[12] == null ? "" : temp[12];
			 countryCode 		= temp[13] == null ? "" : temp[13];
			 uniqueIdentifierValue  = temp[14] == null ? "" : temp[14];
			 netAddPlace 			= temp[15] == null ? "" : temp[15];
			 accountNo 				= temp[16] == null ? "" : temp[16];
			 account_clear_balance  = temp[17] == null ? "" : temp[17];
			 account_status 	    = temp[18] == null ? "" : temp[18];
			 createdDateOne 		= temp[20] == null ? "" : temp[20];
			 updatedDateOne 		= temp[21] == null ? "" : temp[21];
			 passwordReset 			= temp[22] == null ? "" : temp[22];
			 
		}	
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Logger.log("Channel ID IN Login util 11 ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				Logger.log("Channel ID IN Login util 22 ::" + requestDto.getChannel(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id"); 
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					otp_delivery_status  	= propMap.get("otp_delivery_status") == null ? "" : propMap.get("otp_delivery_status");
					otp_validation_status   = propMap.get("otp_validation_status") == null ? "" : propMap.get("otp_validation_status");
					//password_mismatch 		= propMap.get("password_mismatch") == null ? "" : propMap.get("password_mismatch");
					change_any_field		= propMap.get("updated_any_field") == null ? "" : propMap.get("updated_any_field");
					userAgent				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken				= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
					
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			Logger.log("Channel ID IN Login util 111 ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			Logger.log("Channel ID IN Login util 222 ::" + requestDto.getChannel(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			//set 
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmMonitoringNftFableLoginIntegration  randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("Channel ID IN Login util 33 ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			Logger.log("Channel ID IN Login util 44 ::" + requestDto.getChannel(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS  ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
		     Logger.log("Before Mobile ::" + mobile, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
		     
		     EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); 
				
				if(!"".equals(mobile))
					mobile = encDec.decryptString(mobile);
				
				if(!"".equals(emailId))
					emailId = encDec.decryptString(emailId);
				
				if(!"".equals(accountNo))
					accountNo = encDec.decryptString(accountNo);
				
				if(!"".equals(firstName))
					firstName = encDec.decryptString(firstName);
				
				if(!"".equals(middleName))
					middleName = encDec.decryptString(middleName);
				
				if(!"".equals(lastName))
					lastName = encDec.decryptString(lastName);
				
				if(!"".equals(address1))
					address1 = encDec.decryptString(address1);
					
		     
				Logger.log("After decryption Mobile ::" + mobile, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				Logger.log("Channel ID IN Login util ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
			Logger.log(" createdDateOne ::" + createdDateOne + " \n updatedDateOne :: " + updatedDateOne,"EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());	
						
			if (createdDateOne.equalsIgnoreCase(updatedDateOne)) {
				updateAnyFiled = "NO";
			} else {
				updateAnyFiled = "YES";
			}
			
		     // for password FailCount			
			try
			{
				password_mismatch = rgUserCntrl.checkFailInLast5Min(requestDto.getGroupId(),requestDto.getUserId(),"P");
				
				Logger.log("loginDetails :" + password_mismatch, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling checkFailInLast5Min", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
					
			
			
		     requestDto.setEventType(eventType);  //0
		     requestDto.setEventSubType(eventSubType); //1
		     requestDto.setEventName(eventName); // 2
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); //3
		     requestDto.setSource_system(source_system); //4
		     requestDto.setTran_date(ddMMyyyyHHmmssSSS); //5
		     requestDto.setDevice_Id(""); //6
		     //requestDto.setChannel(""); //7
		     requestDto.setHost_id(host_Id);  //  9
		     requestDto.setMac_id(""); //10
		     requestDto.setCountry_Code(countryCode); // 11
		     									// 12 (Event ID)
		     requestDto.setUser_type("Retail"); //13
		     requestDto.setAccount_id(accountNo); //14
		     //requestDto.setSucc_fail_Flg(succ_fail_Flg); //15
		     requestDto.setUser_id(ucicId); //16
		    // requestDto.setError_Desc(""); //17
		     requestDto.setLast_login_ip(netAddPlace);  //18
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS); //19
		     requestDto.setCust_name(firstName +" "+ lastName); //20
		     //requestDto.setError_code(""); //21
		     requestDto.setApp_id(""); //22
		     requestDto.setRcre_time(""); //23
		     requestDto.setLongitude(""); //24
		     requestDto.setLatitude(""); //25
		     requestDto.setPostal_code(zip); //26
		     requestDto.setCust_id(ucicId); //27
		     requestDto.setCin_error(""); //28
		    if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
			 requestDto.setPassword_reset(passwordReset); //29

		     requestDto.setOtp("Mobile"); //30
		     requestDto.setOtp_sent_mobile_number(mobile); //31
		     requestDto.setOtp_sent_email_address(emailId); //32
		     requestDto.setOtp_delivery_status(
		         (requestDto.getOtp_delivery_status() != null && !requestDto.getOtp_delivery_status().trim().isEmpty())
		             ? requestDto.getOtp_delivery_status() : "Delivered"
		     );
		     requestDto.setOtp_validation_status(
		         (requestDto.getOtp_validation_status() != null && !requestDto.getOtp_validation_status().trim().isEmpty())
		             ? requestDto.getOtp_validation_status() : "Success"
		     );

			}else {
				 requestDto.setPassword_reset(""); //29
				 requestDto.setOtp(""); //30
				 requestDto.setOtp_sent_mobile_number(""); //31
				 requestDto.setOtp_sent_email_address(""); //32
				 requestDto.setOtp_delivery_status(""); //33
				 requestDto.setOtp_validation_status(""); //34
			}
 		   
		     requestDto.setReset_authentication_method(ucicId); //36
		     requestDto.setChange_any_field(updateAnyFiled); //37
		     requestDto.setNet_add_place(netAddPlace); //38
		     requestDto.setIp_City(""); //39
			 requestDto.setIp_State(""); //40
			 requestDto.setIp_Country(""); //41
			 requestDto.setAdd_entity1(""); //42
			 requestDto.setAdd_entity2(""); //43
			 requestDto.setAdd_entity3(""); //44
			 requestDto.setAdd_entity4(""); //45
			 requestDto.setAdd_entity5(""); //46
			 requestDto.setAdd_entity6(""); //47
			 requestDto.setAdd_entity7(""); //48
			 requestDto.setAdd_entity8(""); //49
			 requestDto.setAdd_entity9(""); //50
			 requestDto.setAdd_entity10(""); //51			 
			 
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();  
			Logger.log("Channel ID IN Login util 55 ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			Logger.log("Channel ID IN Login util 66 ::" + requestDto.getChannel(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());

					            	
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); //0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); //1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); //2
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); //3
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); //4
			reqValueList.add(requestDto.getTran_date() == null ? "" : requestDto.getTran_date()); //5
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); //6
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //7
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //7
			}
			
			reqValueList.add(requestDto.getLast_login_ts() == null ? "" : requestDto.getLast_login_ts()); //8
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); //9
			reqValueList.add(requestDto.getMac_id() == null ? "" : requestDto.getMac_id()); //10
			reqValueList.add(requestDto.getCountry_Code() == null ? "" : requestDto.getCountry_Code()); //11
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); //12
			reqValueList.add(requestDto.getUser_type() == null ? "" : requestDto.getUser_type()); //13
			reqValueList.add(requestDto.getAccount_id() == null ? "" : requestDto.getAccount_id()); //14
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); //15
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); //16
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); //17
			reqValueList.add(requestDto.getLast_login_ip() == null ? "" : requestDto.getLast_login_ip()); //18
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); //19
			reqValueList.add(requestDto.getCust_name() == null ? "" : requestDto.getCust_name()); //20
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); //21
			reqValueList.add(requestDto.getApp_id() == null ? "" : requestDto.getApp_id()); //22
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); //23
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); //24
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); //25
			reqValueList.add(requestDto.getPostal_code() == null ? "" : requestDto.getPostal_code()); //26
			reqValueList.add(requestDto.getCust_id() == null ? "" : requestDto.getCust_id()); //27
			reqValueList.add(requestDto.getCin_error() == null ? "" : requestDto.getCin_error()); //28
			reqValueList.add(requestDto.getPassword_reset() == null ? "" : requestDto.getPassword_reset()); //29
			reqValueList.add(requestDto.getOtp() == null ? "" : requestDto.getOtp()); //30
			reqValueList.add(requestDto.getOtp_sent_mobile_number() == null ? "" : requestDto.getOtp_sent_mobile_number()); //31
			reqValueList.add(requestDto.getOtp_sent_email_address() == null ? "" : requestDto.getOtp_sent_email_address()); //32
			reqValueList.add(requestDto.getOtp_delivery_status() == null ? "" : requestDto.getOtp_delivery_status()); //33
			reqValueList.add(requestDto.getOtp_validation_status() == null ? "" : requestDto.getOtp_validation_status()); //34
			reqValueList.add(password_mismatch); 		//35
			reqValueList.add(requestDto.getReset_authentication_method() == null ? "" : requestDto.getReset_authentication_method()); //36
			reqValueList.add(requestDto.getChange_any_field() == null ? "" : requestDto.getChange_any_field()); //37
			reqValueList.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress()); //38
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); //39
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); //40
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); //41
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); //42
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); //43
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); //44
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); //45
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); //46
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); //47
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); //48
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); //49
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); //50
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); //51
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for frmMonitoringNftFableLoginIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmMonitoringNftFableLoginIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log("frmMonitoringNftFableLoginIntegration  Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log("frmMonitoringNftFableLoginIntegration  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("monitor_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmMonitoringNftFableLoginIntegration  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmMonitoringNftFableLoginIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmMonitoringNftFableLoginIntegration  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in frmMonitoringNftFableLoginIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmMonitoringNftFableLoginIntegration respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	
	//FRM Monitoring Ben Reg 3rd 
	
	public Map<String, String> frmMonitoringNftFableBeneRegIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="",  error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace ="", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String bene_bank_address ="", bene_nick="", bene_releationship ="", bene_firstName ="", bene_middleName ="", bene_lastName ="", recev_countryCode ="", recev_currenecy ="", micr_swift="", bene_bank_name ="", bene_bank_branch="";
		String corrBankSwift ="", corrBank ="", corrBankAddress ="", corrBankCountry ="", corrBankAccount ="", bene_ucicId ="", bene_mobile ="", bene_accNumber ="", bene_address1 ="", bene_state ="", bene_city ="", bene_pincode ="";
		String bene_swiftCode ="",bene_address2 ="";
		String targetToken = "", userAgent = "";
		
		String apiname	= "FRM_MONITORING_NFBR";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		//com.api.remitGuru.web.controller.ReceiverController receiverCntrl = new com.api.remitGuru.web.controller.ReceiverController();
		ReceiverController receiverCntrl = new ReceiverController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		//select Query for frmUserData
		
		ArrayList<String> userData = new ArrayList<String>();
		ArrayList userDetails = new ArrayList();
		
		userData.add(requestDto.getGroupId());  // 0 groupId
		userData.add(requestDto.getUser_id());	// 1 login UCIC
		
		try
		{
			userDetails = intgCntrl.getUserRecord(userData);
			
			Logger.log("getUserRecord :" + userDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(userDetails != null && userDetails.size() > 0)
		{
			String [] temp = (String []) userDetails.get(0);
			
			 netAddPlace 	= temp[15] == null ? "" : temp[15];
		}
		
		Logger.log("netAddPlace bene ::" + netAddPlace, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		
		//second
		
		ArrayList<String> userDataBene = new ArrayList<String>();
		ArrayList userDetailsBene = new ArrayList();
		
		userDataBene.add(requestDto.getGroupId());  // 0 groupId
		userDataBene.add(requestDto.getUserId());	// 1 login UCIC
		
		try
		{
			userDetailsBene = intgCntrl.getUserDetailsBene(userDataBene);
			
			Logger.log("userDetailsBene Size :" + userDetailsBene.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(userDetailsBene != null && userDetailsBene.size() > 0)
		{
			String [] tempBene = (String []) userDetailsBene.get(0);
			
			 bene_ucicId 			= tempBene[0] == null ? "" : tempBene[0];
			 
			 Logger.log("bene_ucicId :" + bene_ucicId , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}	
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id");
					userAgent				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmMonitoringNftFableBeneReg randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		        
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
			 requestDto.setEventType(eventType);  //0
		     requestDto.setEventSubType(eventSubType); //1
		     requestDto.setEventName(eventName); // 2
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); //3
		     requestDto.setSource_system(source_system); // 4
		     requestDto.setDelivery_option("DC"); //9
		     requestDto.setOtp_authentication(bene_ucicId);
		     requestDto.setCust_id(bene_ucicId);
		     requestDto.setUser_id(bene_ucicId);
		     requestDto.setExchange_rate(""); //33
		     requestDto.setIp_City(""); //36
		     requestDto.setIp_State(""); //37
		     requestDto.setIp_Country(""); //38
		     requestDto.setUser_type("Retail"); //39
		  //   requestDto.setSucc_fail_Flg(succ_fail_Flg); //40
		    // requestDto.setError_Desc(""); //41
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS); //42
		     requestDto.setTran_date(ddMMyyyyHHmmssSSS); //44
		     requestDto.setDevice_Id(""); //45
		     requestDto.setPayee_accounttype("Saving"); //46
		     requestDto.setHost_id(host_Id); //47
		     //requestDto.setError_code(""); //50
		     requestDto.setRcre_time(""); // 52
		     requestDto.setLongitude(""); //54
		     requestDto.setLatitude(""); //55
		     requestDto.setAdd_entity1(""); //57
			 requestDto.setAdd_entity2(""); //58
			 requestDto.setAdd_entity3(""); //59
			 requestDto.setAdd_entity4(""); //60
			 requestDto.setAdd_entity5(""); //61
			 requestDto.setAdd_entity6(""); //62
			 requestDto.setAdd_entity7(""); //63
			 requestDto.setAdd_entity8(""); //64
			 requestDto.setAdd_entity9(""); //65
			 requestDto.setAdd_entity10(""); //66
			 
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();  
					            	
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); //0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); //1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); //2
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); //3
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); //4
			reqValueList.add(requestDto.getOtp_authentication() == null ? "" : requestDto.getOtp_authentication()); //5
			reqValueList.add(requestDto.getBeneficiary() == null ? "" : requestDto.getBeneficiary()); //6
			reqValueList.add(requestDto.getReceiver_country() == null ? "" : requestDto.getReceiver_country()); //7
			reqValueList.add(requestDto.getCountry_currency() == null ? "" : requestDto.getCountry_currency()); //8
			reqValueList.add(requestDto.getDelivery_option() == null ? "" : requestDto.getDelivery_option()); //9
			reqValueList.add(requestDto.getSwift_code() == null ? "" : requestDto.getSwift_code()); //10
			reqValueList.add(requestDto.getBank_name() == null ? "" : requestDto.getBank_name()); //11
			reqValueList.add(requestDto.getBank_branch() == null ? "" : requestDto.getBank_branch()); //12
			reqValueList.add(requestDto.getBank_address() == null ? "" : requestDto.getBank_address()); //13
			reqValueList.add(requestDto.getRouting_number() == null ? "" : requestDto.getRouting_number()); //14
			reqValueList.add(requestDto.getReceiver_account_number() == null ? "" : requestDto.getReceiver_account_number()); //15
			reqValueList.add(requestDto.getFirst_name() == null ? "" : requestDto.getFirst_name()); //16
			reqValueList.add(requestDto.getMiddle_name() == null ? "" : requestDto.getMiddle_name()); //17
			reqValueList.add(requestDto.getLast_name() == null ? "" : requestDto.getLast_name()); //18
			reqValueList.add(requestDto.getNick_name() == null ? "" : requestDto.getNick_name()); //19
			reqValueList.add(requestDto.getAddress_1() == null ? "" : requestDto.getAddress_1()); //20
			reqValueList.add(requestDto.getAddress_2() == null ? "" : requestDto.getAddress_2()); //21
			reqValueList.add(requestDto.getRelationship() == null ? "" : requestDto.getRelationship()); //22
			reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState()); //23
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity()); //24
			reqValueList.add(requestDto.getZippcode() == null ? "" : requestDto.getZippcode()); //25
			reqValueList.add(requestDto.getIsd_code() == null ? "" : requestDto.getIsd_code()); //26
			reqValueList.add(requestDto.getMobile_Number() == null ? "" : requestDto.getMobile_Number()); //27
			reqValueList.add(requestDto.getIntermediary_bank_swift_code() == null ? "" : requestDto.getIntermediary_bank_swift_code()); //28
			reqValueList.add(requestDto.getIntermediary_bank_name() == null ? "" : requestDto.getIntermediary_bank_name()); //29
			reqValueList.add(requestDto.getIntermediary_bank_address() == null ? "" : requestDto.getIntermediary_bank_address()); //30
			reqValueList.add(requestDto.getIntermediary_bank_country_name() == null ? "" : requestDto.getIntermediary_bank_country_name()); //31
			reqValueList.add(requestDto.getIntermediary_account_no() == null ? "" : requestDto.getIntermediary_account_no()); //32
			reqValueList.add(requestDto.getExchange_rate() == null ? "" : requestDto.getExchange_rate()); //33
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //34
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //34
			}
			
			reqValueList.add(requestDto.getNet_add_place() == null ? "" : requestDto.getNet_add_place()); //35
			
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); //36
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); //37
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); //38
			reqValueList.add(requestDto.getUser_type() == null ? "" : requestDto.getUser_type()); //39
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); //40
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); //41
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); //42
			reqValueList.add(requestDto.getCust_name() == null ? "" : requestDto.getCust_name()); //43
			reqValueList.add(requestDto.getTran_date() == null ? "" : requestDto.getTran_date()); //44
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); //45
			reqValueList.add(requestDto.getPayee_accounttype() == null ? "" : requestDto.getPayee_accounttype()); //46
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); //47
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); //48
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); //49
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); //50
			reqValueList.add(requestDto.getCust_id() == null ? "" : requestDto.getCust_id()); //51
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); //52
			reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState()); //53
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); //54
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); //55
			reqValueList.add(requestDto.getPostal_code() == null ? "" : requestDto.getPostal_code()); //56
			
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); //57
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); //58
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); //59
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); //60
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); //61
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); //62
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); //63
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); //64
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); //65
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); //66
			
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for frmMonitoringNftFableBeneReg api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmMonitoringNftFableBeneReg  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" frmMonitoringNftFableBeneReg Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" frmMonitoringNftFableBeneReg  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("monitor_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmMonitoringNftFableBeneReg  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmMonitoringNftFableBeneReg : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmMonitoringNftFableBeneReg  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in frmMonitoringNftFableBeneReg : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmMonitoringNftFableBeneReg  respResult ::" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}	
	
	
	//FRM Preventive Reg
	
	public Map<String, String> frmPreventiveNftFableRemRegIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="",  error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", change_any_of_filed ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace ="", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String registrationDate ="", vintageRecord ="",createdDateOne="",updatedDateOne ="", passwordReset ="",passwordResetStatus ="",updateAnyFiled ="";
		String userAgent = "", targetToken = "";
		String apiname	= "FRM_PREVENTIVE_NFRR";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		//select Query for frmUserData
		
		ArrayList<String> userData = new ArrayList<String>();
		ArrayList userDetails = new ArrayList();
		
		userData.add(requestDto.getGroupId());  // 0 groupId
		userData.add(requestDto.getUser_id());	// 1 login UCIC
		
		try
		{
			userDetails = intgCntrl.getUserRecord(userData);
			
			Logger.log("getUserRecord :" + userDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(userDetails != null && userDetails.size() > 0)
		{
			 String [] temp = (String []) userDetails.get(0);
			
			 createdDateOne 		= temp[20] == null ? "" : temp[20];
			 updatedDateOne 		= temp[21] == null ? "" : temp[21];
			 passwordReset 			= temp[22] == null ? "" : temp[22];
		}
		
		if (createdDateOne.equalsIgnoreCase(updatedDateOne)) {
			updateAnyFiled = "NO";
		} else {
			updateAnyFiled = "YES";
		}
		
		
		if(passwordReset.equalsIgnoreCase("Y")) {
        	 passwordResetStatus = "Success";
		}else{
        	 passwordResetStatus = "Fail";
         }
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id"); 
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					reg_type				= propMap.get("Reg_type") == null ? "" : propMap.get("Reg_type");
					is_Post_transaction		= propMap.get("Is_Post_transaction") == null ? "" : propMap.get("Is_Post_transaction");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					error_Desc	    	    = propMap.get("Error_Desc") == null ? "" : propMap.get("Error_Desc");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					//dob_mismatch			= propMap.get("DOB_mismatch") == null ? "" : propMap.get("DOB_mismatch");
				//	cin_mismatch			= propMap.get("CIN_mismatch") == null ? "" : propMap.get("CIN_mismatch");
					error_code	    		= propMap.get("Error_code") == null ? "" : propMap.get("Error_code");
					change_any_of_filed  	= propMap.get("updated_any_of_filed") == null ? "" : propMap.get("updated_any_of_filed");
					otp_delivery_status  	= propMap.get("otp_delivery_status") == null ? "" : propMap.get("otp_delivery_status");
					otp_validation_status   = propMap.get("otp_validation_status") == null ? "" : propMap.get("otp_validation_status");
					password_set  			= propMap.get("password_set") == null ? "" : propMap.get("password_set");
					password_mismatch 		= propMap.get("password_mismatch") == null ? "" : propMap.get("password_mismatch");
					//otherbank_vintage 		= propMap.get("otherbank_vintage") == null ? "" : propMap.get("otherbank_vintage");
					cust_type 				= propMap.get("cust_type") == null ? "" : propMap.get("cust_type");
					account_type 			= propMap.get("account_type") == null ? "" : propMap.get("account_type");
					userAgent 				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken 			= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
					
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();

			//set 
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmPreventiveNftFableRemRegIntegration randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		        
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
		     Logger.log("Before Mobile ::" + mobile, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				
		     ArrayList custReqData = new ArrayList();
		     ArrayList custFetchData = new ArrayList();

		     custReqData.add(requestDto.getGroupId()); // 0 groupId
		     custReqData.add(requestDto.getCustomerId()); // 1 customerId / rgtn

		     try
		     {
		         custFetchData = integContrl.getCustomerFetchStatus(custReqData);

		         Logger.log("getCustomerFetchStatus | resultSize=" + custFetchData.size(), "EquitasIntegrationService.java", logname, null, Logger.INFO, requestDto.getGroupId());
		     }
		     catch (Throwable t)
		     {
		         Logger.log("getCustomerFetchStatus | ERROR", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
		     }
		     if (custFetchData != null && custFetchData.size() > 0)
		     {
		         String[] row = (String[]) custFetchData.get(0);

		         otherbank_vintage = row[0]; // Y / N
		         String itrCompliant      = row[1];

		         Logger.log("CustomerFetchStatus | IsVintageCustomer=" + otherbank_vintage + ", itrCompliant=" + itrCompliant, "EquitasIntegrationService.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
		     }


			 requestDto.setEventType(eventType);  //0
		     requestDto.setEventSubType(eventSubType); //1
		     requestDto.setEventName(eventName); // 2
		     requestDto.setHost_id(host_Id);  // 3
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); //4
		     requestDto.setSource_system(source_system); // 5
		     requestDto.setIs_Post_transaction(is_Post_transaction); // 7
		     requestDto.setReg_type(reg_type); //10
		     requestDto.setSource(source_system); //11
		     //requestDto.setSucc_fail_Flg(succ_fail_Flg); //13
		    // requestDto.setError_Desc(""); //14
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS); // 15
		     requestDto.setDevice_Id(""); //16
		    // requestDto.setError_code(""); //19
		     requestDto.setRcre_time(""); //20
			 requestDto.setLongitude(""); //21
			 requestDto.setLatitude(""); //22
			 // requestDto.setDOB_mismatch(dob_mismatch); //24
		     //requestDto.setCIN_mismatch(requestDto.getCIN_mismatch()); //25
		     //OTP delivery status will be passed as success or fail

		     if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
			     requestDto.setOtp("Mobile"); //26
			     requestDto.setOtp_delivery_status("Delivered"); //29
			     requestDto.setOtp_validation_status("success"); //30
			     requestDto.setPassword_set(passwordResetStatus); //31
			     requestDto.setPassword_mismatch("NO");
			}else {
				 requestDto.setOtp(""); //26
				 requestDto.setOtp_delivery_status(""); //29
			     requestDto.setOtp_validation_status(""); //30
			     requestDto.setPassword_set(""); //31
			     requestDto.setPassword_mismatch("");
			}
		     
		     requestDto.setChange_any_of_filed(updateAnyFiled); //34
		     requestDto.setIp_City(""); //36
			 requestDto.setIp_State(""); //37
			 requestDto.setIp_Country(""); //38
			 requestDto.setAdd_entity1(""); //39
			 requestDto.setAdd_entity2(""); //40
			 requestDto.setAdd_entity3(""); //41
			 requestDto.setAdd_entity4(""); //42
			 requestDto.setAdd_entity5(""); //43
			 requestDto.setAdd_entity6(""); //44
			 requestDto.setAdd_entity7(""); //45
			 requestDto.setAdd_entity8(""); //46
			 requestDto.setAdd_entity9(""); //47
			 requestDto.setAdd_entity10(""); //48
			 requestDto.setGroupId("OEQ"); //49
			 requestDto.setOtherbank_vintage(otherbank_vintage); //51
			 requestDto.setITR_filed(""); //56
			 requestDto.setAccount_clear_balance(""); //70
			 requestDto.setAccount_type("Saving"); //71
			 requestDto.setCust_type("Retail"); //73
			 requestDto.setCustomer_program(""); //74
			 requestDto.setKYC_status(""); //75
			 
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();  
					            	
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); //0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); //1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); //2
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); //3
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); //4
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); //5
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); //6
			reqValueList.add(requestDto.getIs_Post_transaction() == null ? "" : requestDto.getIs_Post_transaction()); //7
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //8
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //8
			}
			
			reqValueList.add(requestDto.getMobileNo() == null ? "" : requestDto.getMobileNo()); //9
			reqValueList.add(requestDto.getReg_type() == null ? "" : requestDto.getReg_type()); //10
			reqValueList.add(requestDto.getSource() == null ? "" : requestDto.getSource()); //11
			reqValueList.add(requestDto.getAccount_No() == null ? "" : requestDto.getAccount_No()); //12
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); //13
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); //14
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); //15
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); //16
			reqValueList.add(requestDto.getCountry_Code() == null ? "" : requestDto.getCountry_Code()); //17
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); //18
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); //19
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); //20
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); //21
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); //22
			reqValueList.add(requestDto.getZip_code() == null ? "" : requestDto.getZip_code()); //23
			reqValueList.add(requestDto.getDOB_mismatch() == null ? "" : requestDto.getDOB_mismatch()); //24
			reqValueList.add(requestDto.getCIN_mismatch() == null ? "" : requestDto.getCIN_mismatch()); //25
			reqValueList.add(requestDto.getOtp() == null ? "" : requestDto.getOtp()); //26
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add(requestDto.getOtp_sent_mobile_number() == null ? "" : requestDto.getOtp_sent_mobile_number()); //27
				reqValueList.add(requestDto.getOtp_sent_email_address() == null ? "" : requestDto.getOtp_sent_email_address()); //28
			}else {
				reqValueList.add("");//27
				reqValueList.add("");//28
			}
			reqValueList.add(requestDto.getOtp_delivery_status() == null ? "" : requestDto.getOtp_delivery_status()); //29
			reqValueList.add(requestDto.getOtp_validation_status() == null ? "" : requestDto.getOtp_validation_status()); //30
			reqValueList.add(requestDto.getPassword_set() == null ? "" : requestDto.getPassword_set()); //31
			reqValueList.add(requestDto.getPassword_mismatch() == null ? "" : requestDto.getPassword_mismatch()); //32
			reqValueList.add(requestDto.getAuthentication_method() == null ? "" : requestDto.getAuthentication_method()); //33
			reqValueList.add(requestDto.getChange_any_of_filed() == null ? "" : requestDto.getChange_any_of_filed()); //34
			reqValueList.add(requestDto.getNet_add_place() == null ? "" : requestDto.getNet_add_place()); //35
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); //36
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); //37
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); //38
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); //39
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); //40
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); //41
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); //42
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); //43
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); //44
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); //45
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); //46
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); //47
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); //48
			reqValueList.add(requestDto.getGroupId() == null ? "" : requestDto.getGroupId()); //49
			reqValueList.add(requestDto.getVintage() == null ? "" : requestDto.getVintage()); //50
			reqValueList.add(requestDto.getOtherbank_vintage() == null ? "" : requestDto.getOtherbank_vintage()); //51
			reqValueList.add(requestDto.getBranch_ID() == null ? "" : requestDto.getBranch_ID()); //52
			reqValueList.add(requestDto.getAccount_number() == null ? "" : requestDto.getAccount_number()); //53
			reqValueList.add(requestDto.getCountry() == null ? "" : requestDto.getCountry()); //54
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan()); //55
			reqValueList.add(requestDto.getITR_filed() == null ? "" : requestDto.getITR_filed()); //56
			reqValueList.add(requestDto.getFirst_name() == null ? "" : requestDto.getFirst_name()); //57
			reqValueList.add(requestDto.getMiddle_name() == null ? "" : requestDto.getMiddle_name()); //58
			reqValueList.add(requestDto.getLast_name() == null ? "" : requestDto.getLast_name()); //59
			reqValueList.add(requestDto.getMobile_Number() == null ? "" : requestDto.getMobile_Number()); //60
			reqValueList.add(requestDto.getEmail_ID() == null ? "" : requestDto.getEmail_ID()); //61
			reqValueList.add(requestDto.getGender() == null ? "" : requestDto.getGender()); //62
			reqValueList.add(requestDto.getAddress() == null ? "" : requestDto.getAddress()); //63
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity()); //64
			reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState()); //65
			reqValueList.add(requestDto.getZip_code() == null ? "" : requestDto.getZip_code()); //66
			reqValueList.add(requestDto.getNationality() == null ? "" : requestDto.getNationality()); //67
			reqValueList.add(requestDto.getPermissible_account_number() == null ? "" : requestDto.getPermissible_account_number()); //68
			reqValueList.add(requestDto.getAccount_status() == null ? "" : requestDto.getAccount_status()); //69
			reqValueList.add(requestDto.getAccount_clear_balance() == null ? "" : requestDto.getAccount_clear_balance()); //70
			reqValueList.add(requestDto.getAccount_type() == null ? "" : requestDto.getAccount_type()); //71
			reqValueList.add(requestDto.getCust_ID() == null ? "" : requestDto.getCust_ID()); //72
			reqValueList.add(requestDto.getCust_type() == null ? "" : requestDto.getCust_type()); //73
			reqValueList.add(requestDto.getCustomer_program() == null ? "" : requestDto.getCustomer_program()); //74
			reqValueList.add(requestDto.getKYC_status() == null ? "" : requestDto.getKYC_status()); //75
			
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for frmPreventiveNftFableRemRegIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmPreventiveNftFableRemRegIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" frmPreventiveNftFableRemRegIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" frmPreventiveNftFableRemRegIntegration  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("preventive_status",res.trim());
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmPreventiveNftFableRemRegIntegration  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmPreventiveNftFableRemRegIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmPreventiveNftFableRemRegIntegration  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in frmPreventiveNftFableRemRegIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmPreventiveNftFableRemRegIntegration  respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	//FRM Preventive Login
	
	public Map<String, String> frmPreventiveNftFableLoginIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="", error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", change_any_field ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace = "", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String createdDateOne ="",updatedDateOne ="", passwordReset ="", updateAnyFiled ="",passwordResetStatus ="";
		String targetToken = "", userAgent = "";
		String apiname	= "FRM_PREVENTIVE_NFL";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		Logger.log("Channel ID IN LOGIN ::" + requestDto.getChannelId(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		
		//select Query for frmUserData
		
		ArrayList<String> userData = new ArrayList<String>();
		ArrayList userDetails = new ArrayList();
		
		userData.add(requestDto.getGroupId());  // 0 groupId
		userData.add(requestDto.getUser_id());	// 1 login UCIC
		
		try
		{
			userDetails = intgCntrl.getUserRecord(userData);
			
			Logger.log("getUserRecord :" + userDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(userDetails != null && userDetails.size() > 0)
		{
			String [] temp = (String []) userDetails.get(0);
			
			 ucicId     		= temp[0] == null ? "" : temp[0];
			 firstName  		= temp[1] == null ? "" : temp[1];
			 middleName 		= temp[2] == null ? "" : temp[2];
			 lastName   		= temp[3] == null ? "" : temp[3];
			 mobile     		= temp[4] == null ? "" : temp[4];
			 emailId  			= temp[5] == null ? "" : temp[5];
			 gender 			= temp[6] == null ? "" : temp[6];
			 zip				= temp[7] == null ? "" : temp[7];
			 address1 			= temp[8] == null ? "" : temp[8];
			 city 				= temp[9] == null ? "" : temp[9];
			 state 				= temp[10] == null ? "" : temp[10];
			 nationality 		= temp[11] == null ? "" : temp[11];
			 kycStatus   		= temp[12] == null ? "" : temp[12];
			 countryCode 		= temp[13] == null ? "" : temp[13];
			 uniqueIdentifierValue = temp[14] == null ? "" : temp[14];
			 netAddPlace 			= temp[15] == null ? "" : temp[15];
			 accountNo 			= temp[16] == null ? "" : temp[16];
			 account_clear_balance = temp[17] == null ? "" : temp[17];
			 account_status 		= temp[18] == null ? "" : temp[18];
			 createdDateOne 		= temp[20] == null ? "" : temp[20];
			 updatedDateOne 		= temp[21] == null ? "" : temp[21];
			 passwordReset 	= temp[22] == null ? "" : temp[22];
			 
		}	
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id"); 
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					otp_delivery_status  	= propMap.get("otp_delivery_status") == null ? "" : propMap.get("otp_delivery_status");
					otp_validation_status   = propMap.get("otp_validation_status") == null ? "" : propMap.get("otp_validation_status");
					//password_mismatch 		= propMap.get("password_mismatch") == null ? "" : propMap.get("password_mismatch");
					change_any_field		= propMap.get("updated_any_field") == null ? "" : propMap.get("updated_any_field");
					userAgent				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken				= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
					
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			//set 
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			} catch (Throwable t) {
				Logger.log("4001 Error in calling frmPreventiveNftFableLoginIntegration  randomAlphanumeric ",
						"EquitasIntegrationService.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}

			Date currentDateOnee = new Date();

			SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
			String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);

			Logger.log("ddMMyyyyHHmmssSSS  ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null,
					Logger.DEBUG, requestDto.getGroupId());

			Logger.log("Before Mobile ::" + mobile, "EquitasIntegrations.java", logname, null, Logger.DEBUG,
					requestDto.getGroupId());

			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

			if (!"".equals(mobile))
				mobile = encDec.decryptString(mobile);

			if (!"".equals(emailId))
				emailId = encDec.decryptString(emailId);

			if (!"".equals(accountNo))
				accountNo = encDec.decryptString(accountNo);

			if (!"".equals(firstName))
				firstName = encDec.decryptString(firstName);

			if (!"".equals(middleName))
				middleName = encDec.decryptString(middleName);

			if (!"".equals(lastName))
				lastName = encDec.decryptString(lastName);

			if (!"".equals(address1))
				address1 = encDec.decryptString(address1);

			Logger.log("After decryption Mobile ::" + mobile, "EquitasIntegrations.java", logname, null, Logger.DEBUG,
					requestDto.getGroupId());

			Logger.log(" createdDateOne ::" + createdDateOne + " \n updatedDateOne :: " + updatedDateOne,
					"EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

			if (createdDateOne.equalsIgnoreCase(updatedDateOne)) {
				updateAnyFiled = "NO";
			} else {
				updateAnyFiled = "YES";
			}
			
			
			 // for password FailCount			
			try
			{
				password_mismatch = rgUserCntrl.checkFailInLast5Min(requestDto.getGroupId(),requestDto.getUserId(),"P");
				
				Logger.log("loginDetails :" + password_mismatch, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling checkFailInLast5Min", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}

			 requestDto.setEventType(eventType); // 0
		     requestDto.setEventSubType(eventSubType); //1
		     requestDto.setEventName(eventName); // 2
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); //3
		     requestDto.setSource_system(source_system); //4
		     requestDto.setTran_date(ddMMyyyyHHmmssSSS); //5
		     requestDto.setDevice_Id(""); //6
		     //requestDto.setChannel(""); //7
		     //requestDto.setLast_login_ts("20-01-2025 11:59:52.346"); //8
		     requestDto.setHost_id(host_Id);  //  9
		     requestDto.setMac_id(""); //10
		     requestDto.setCountry_Code(countryCode); // 11
		     									// 12 (Event ID)
		     requestDto.setUser_type("Retail"); //13
		     requestDto.setAccount_id(accountNo); //14
		    // requestDto.setSucc_fail_Flg(succ_fail_Flg); //15
		     requestDto.setUser_id(ucicId); //16
		     //requestDto.setError_Desc(""); //17
		     requestDto.setLast_login_ip(netAddPlace);  //18
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS); //19
		     requestDto.setCust_name(firstName +" "+ lastName); //20
		     //requestDto.setError_code(""); //21
		     requestDto.setApp_id(""); //22
		     requestDto.setRcre_time(""); //23
		     requestDto.setLongitude(""); //24
		     requestDto.setLatitude(""); //25
		     requestDto.setPostal_code(zip); //26
		     requestDto.setCust_id(ucicId); //27
		     requestDto.setCin_error(""); //28
		     if("web".equalsIgnoreCase(requestDto.getChannel())) 
		     {
		    	 requestDto.setPassword_mismatch(password_mismatch);
			     requestDto.setPassword_reset(passwordReset); //29
		    	 requestDto.setOtp("mobile"); //30
			     requestDto.setOtp_sent_mobile_number(mobile); //31
			     requestDto.setOtp_sent_email_address(emailId); //32
			     requestDto.setOtp_delivery_status("Delivered"); //33
			     requestDto.setOtp_validation_status("Success"); //34

		     }else {
		    	 requestDto.setPassword_mismatch("");
			     requestDto.setPassword_reset(""); //29
		    	 requestDto.setOtp(""); //30 
			     requestDto.setOtp_sent_mobile_number(""); //31
			     requestDto.setOtp_sent_email_address(""); //32
			     requestDto.setOtp_delivery_status(""); //33
			     requestDto.setOtp_validation_status(""); //34

		     }
 		   
		     requestDto.setReset_authentication_method(ucicId); //36
		     requestDto.setChange_any_field(updateAnyFiled); //37
		     requestDto.setNet_add_place(netAddPlace); //38
		     requestDto.setIp_City(""); //39
			 requestDto.setIp_State(""); //40
			 requestDto.setIp_Country(""); //41
			 requestDto.setAdd_entity1(""); //42
			 requestDto.setAdd_entity2(""); //43
			 requestDto.setAdd_entity3(""); //44
			 requestDto.setAdd_entity4(""); //45
			 requestDto.setAdd_entity5(""); //46
			 requestDto.setAdd_entity6(""); //47
			 requestDto.setAdd_entity7(""); //48
			 requestDto.setAdd_entity8(""); //49
			 requestDto.setAdd_entity9(""); //50
			 requestDto.setAdd_entity10(""); //51			 
			 
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();  
					            	
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); //0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); //1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); //2
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); //3
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); //4
			reqValueList.add(requestDto.getTran_date() == null ? "" : requestDto.getTran_date()); //5
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); //6
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //7
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //7
			}
			
			reqValueList.add(requestDto.getLast_login_ts() == null ? "" : requestDto.getLast_login_ts()); //8
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); //9
			reqValueList.add(requestDto.getMac_id() == null ? "" : requestDto.getMac_id()); //10
			reqValueList.add(requestDto.getCountry_Code() == null ? "" : requestDto.getCountry_Code()); //11
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); //12
			reqValueList.add(requestDto.getUser_type() == null ? "" : requestDto.getUser_type()); //13
			reqValueList.add(requestDto.getAccount_id() == null ? "" : requestDto.getAccount_id()); //14
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); //15
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); //16
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); //17
			reqValueList.add(requestDto.getLast_login_ip() == null ? "" : requestDto.getLast_login_ip()); //18
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); //19
			reqValueList.add(requestDto.getCust_name() == null ? "" : requestDto.getCust_name()); //20
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); //21
			reqValueList.add(requestDto.getApp_id() == null ? "" : requestDto.getApp_id()); //22
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); //23
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); //24
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); //25
			reqValueList.add(requestDto.getPostal_code() == null ? "" : requestDto.getPostal_code()); //26
			reqValueList.add(requestDto.getCust_id() == null ? "" : requestDto.getCust_id()); //27
			reqValueList.add(requestDto.getCin_error() == null ? "" : requestDto.getCin_error()); //28
			reqValueList.add(requestDto.getPassword_reset() == null ? "" : requestDto.getPassword_reset()); //29
			reqValueList.add(requestDto.getOtp() == null ? "" : requestDto.getOtp()); //30
			reqValueList.add(requestDto.getOtp_sent_mobile_number() == null ? "" : requestDto.getOtp_sent_mobile_number()); //31
			reqValueList.add(requestDto.getOtp_sent_email_address() == null ? "" : requestDto.getOtp_sent_email_address()); //32
			reqValueList.add(requestDto.getOtp_delivery_status() == null ? "" : requestDto.getOtp_delivery_status()); //33
			reqValueList.add(requestDto.getOtp_validation_status() == null ? "" : requestDto.getOtp_validation_status()); //34
			reqValueList.add(requestDto.getPassword_mismatch() == null ? "" : requestDto.getPassword_mismatch()); //35
			reqValueList.add(requestDto.getReset_authentication_method() == null ? "" : requestDto.getReset_authentication_method()); //36
			reqValueList.add(requestDto.getChange_any_field() == null ? "" : requestDto.getChange_any_field()); //37
			reqValueList.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress()); //38
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); //39
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); //40
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); //41
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); //42
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); //43
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); //44
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); //45
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); //46
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); //47
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); //48
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); //49
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); //50
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); //51
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for frmPreventiveNftFableLoginIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmPreventiveNftFableLoginIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log("frmPreventiveNftFableLoginIntegration  Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log("frmPreventiveNftFableLoginIntegration  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("preventive_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmPreventiveNftFableLoginIntegration  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmPreventiveNftFableLoginIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmPreventiveNftFableLoginIntegration  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in frmPreventiveNftFableLoginIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmPreventiveNftFableLoginIntegration respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	//FRM Preventive Bene Reg
	
	public Map<String, String> frmPreventiveNftFableBeneRegIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="",  error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace ="", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String bene_bank_address ="", bene_nick="", bene_releationship ="", bene_firstName ="", bene_middleName ="", bene_lastName ="", recev_countryCode ="", recev_currenecy ="", micr_swift="", bene_bank_name ="", bene_bank_branch="";
		String corrBankSwift ="", corrBank ="", corrBankAddress ="", corrBankCountry ="", corrBankAccount ="", bene_ucicId ="", bene_mobile ="", bene_accNumber ="", bene_address1 ="", bene_state ="", bene_city ="", bene_pincode ="";
		String bene_swiftCode ="", bene_address2 ="";
		String targetToken = "", userAgent = "";
		String apiname	= "FRM_PREVENTIVE_NFBR";
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		//com.api.remitGuru.web.controller.ReceiverController receiverCntrl = new com.api.remitGuru.web.controller.ReceiverController();
		ReceiverController receiverCntrl = new ReceiverController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		//select Query for frmUserData
		
		ArrayList<String> userData = new ArrayList<String>();
		ArrayList userDetails = new ArrayList();
		
		userData.add(requestDto.getGroupId());  // 0 groupId
		userData.add(requestDto.getUser_id());	// 1 login UCIC
		
		try
		{
			userDetails = intgCntrl.getUserRecord(userData);
			
			Logger.log("getUserRecord :" + userDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		if(userDetails != null && userDetails.size() > 0)
		{
			String [] temp = (String []) userDetails.get(0);
			
			 netAddPlace 	= temp[15] == null ? "" : temp[15];
		}
		
		Logger.log("netAddPlace bene ::" + netAddPlace, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		
		//second
		
		ArrayList<String> userDataBene = new ArrayList<String>();
		ArrayList userDetailsBene = new ArrayList();
		
		userDataBene.add(requestDto.getGroupId());  // 0 groupId
		userDataBene.add(requestDto.getUserId());	// 1 login UCIC
		
		try
		{
			userDetailsBene = intgCntrl.getUserDetailsBene(userDataBene);
			
			Logger.log("userDetailsBene Size :" + userDetailsBene.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getUserRecord", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(userDetailsBene != null && userDetailsBene.size() > 0)
		{
			String [] tempBene = (String []) userDetailsBene.get(0);
			
			 bene_ucicId 			= tempBene[0] == null ? "" : tempBene[0];

			 Logger.log("bene_ucicId :" + bene_ucicId , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}	
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id");
					userAgent				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken				= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmPreventiveNftFableBeneReg randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		        
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
			 requestDto.setEventType(eventType);  //0
		     requestDto.setEventSubType(eventSubType); //1
		     requestDto.setEventName(eventName); // 2
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); //3
		     requestDto.setSource_system(source_system); // 4
		     requestDto.setDelivery_option("DC"); //9
		     requestDto.setOtp_authentication(bene_ucicId);
		     requestDto.setCust_id(bene_ucicId);
		     requestDto.setUser_id(bene_ucicId);
		     requestDto.setExchange_rate(""); //33
		     requestDto.setIp_City(""); //36
		     requestDto.setIp_State(""); //37
		     requestDto.setIp_Country(""); //38
		     requestDto.setUser_type("Retail"); //39
		     //requestDto.setSucc_fail_Flg("S"); //40
		     //requestDto.setError_Desc(""); //41
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS); //42
		     requestDto.setTran_date(ddMMyyyyHHmmssSSS); //44
		     requestDto.setDevice_Id(""); //45
		     requestDto.setPayee_accounttype("Saving"); //46
		     requestDto.setHost_id(host_Id); //47
		    // requestDto.setError_code(""); //50
		     requestDto.setRcre_time(""); // 52
		     requestDto.setLongitude(""); //54
		     requestDto.setLatitude(""); //55
		     requestDto.setAdd_entity1(""); //57
			 requestDto.setAdd_entity2(""); //58
			 requestDto.setAdd_entity3(""); //59
			 requestDto.setAdd_entity4(""); //60
			 requestDto.setAdd_entity5(""); //61
			 requestDto.setAdd_entity6(""); //62
			 requestDto.setAdd_entity7(""); //63
			 requestDto.setAdd_entity8(""); //64
			 requestDto.setAdd_entity9(""); //65
			 requestDto.setAdd_entity10(""); //66
			 
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();  
					            	
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); //0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); //1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); //2
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); //3
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); //4
			reqValueList.add(requestDto.getOtp_authentication() == null ? "" : requestDto.getOtp_authentication()); //5
			reqValueList.add(requestDto.getBeneficiary() == null ? "" : requestDto.getBeneficiary()); //6
			reqValueList.add(requestDto.getReceiver_country() == null ? "" : requestDto.getReceiver_country()); //7
			reqValueList.add(requestDto.getCountry_currency() == null ? "" : requestDto.getCountry_currency()); //8
			reqValueList.add(requestDto.getDelivery_option() == null ? "" : requestDto.getDelivery_option()); //9
			reqValueList.add(requestDto.getSwift_code() == null ? "" : requestDto.getSwift_code()); //10
			reqValueList.add(requestDto.getBank_name() == null ? "" : requestDto.getBank_name()); //11
			reqValueList.add(requestDto.getBank_branch() == null ? "" : requestDto.getBank_branch()); //12
			reqValueList.add(requestDto.getBank_address() == null ? "" : requestDto.getBank_address()); //13
			reqValueList.add(requestDto.getRouting_number() == null ? "" : requestDto.getRouting_number()); //14
			reqValueList.add(requestDto.getReceiver_account_number() == null ? "" : requestDto.getReceiver_account_number()); //15
			reqValueList.add(requestDto.getFirst_name() == null ? "" : requestDto.getFirst_name()); //16
			reqValueList.add(requestDto.getMiddle_name() == null ? "" : requestDto.getMiddle_name()); //17
			reqValueList.add(requestDto.getLast_name() == null ? "" : requestDto.getLast_name()); //18
			reqValueList.add(requestDto.getNick_name() == null ? "" : requestDto.getNick_name()); //19
			reqValueList.add(requestDto.getAddress_1() == null ? "" : requestDto.getAddress_1()); //20
			reqValueList.add(requestDto.getAddress_2() == null ? "" : requestDto.getAddress_2()); //21
			reqValueList.add(requestDto.getRelationship() == null ? "" : requestDto.getRelationship()); //22
			reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState()); //23
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity()); //24
			reqValueList.add(requestDto.getZippcode() == null ? "" : requestDto.getZippcode()); //25
			reqValueList.add(requestDto.getIsd_code() == null ? "" : requestDto.getIsd_code()); //26
			reqValueList.add(requestDto.getMobile_Number() == null ? "" : requestDto.getMobile_Number()); //27
			reqValueList.add(requestDto.getIntermediary_bank_swift_code() == null ? "" : requestDto.getIntermediary_bank_swift_code()); //28
			reqValueList.add(requestDto.getIntermediary_bank_name() == null ? "" : requestDto.getIntermediary_bank_name()); //29
			reqValueList.add(requestDto.getIntermediary_bank_address() == null ? "" : requestDto.getIntermediary_bank_address()); //30
			reqValueList.add(requestDto.getIntermediary_bank_country_name() == null ? "" : requestDto.getIntermediary_bank_country_name()); //31
			reqValueList.add(requestDto.getIntermediary_account_no() == null ? "" : requestDto.getIntermediary_account_no()); //32
			reqValueList.add(requestDto.getExchange_rate() == null ? "" : requestDto.getExchange_rate()); //33
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //34
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //34
			}
			
			reqValueList.add(requestDto.getNet_add_place() == null ? "" : requestDto.getNet_add_place()); //35
			
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); //36
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); //37
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); //38
			reqValueList.add(requestDto.getUser_type() == null ? "" : requestDto.getUser_type()); //39
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); //40
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); //41
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); //42
			reqValueList.add(requestDto.getCust_name() == null ? "" : requestDto.getCust_name()); //43
			reqValueList.add(requestDto.getTran_date() == null ? "" : requestDto.getTran_date()); //44
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); //45
			reqValueList.add(requestDto.getPayee_accounttype() == null ? "" : requestDto.getPayee_accounttype()); //46
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); //47
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); //48
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); //49
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); //50
			reqValueList.add(requestDto.getCust_id() == null ? "" : requestDto.getCust_id()); //51
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); //52
			reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState()); //53
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); //54
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); //55
			reqValueList.add(requestDto.getPostal_code() == null ? "" : requestDto.getPostal_code()); //56
			
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); //57
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); //58
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); //59
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); //60
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); //61
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); //62
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); //63
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); //64
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); //65
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); //66
			
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for frmPreventiveNftFableBeneReg api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmPreventiveNftFableBeneReg  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" frmPreventiveNftFableBeneReg Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" frmPreventiveNftFableBeneReg  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("preventive_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmPreventiveNftFableBeneReg  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmPreventiveNftFableBeneReg : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmPreventiveNftFableBeneReg  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end
			}
			else
			{
				Logger.log("Error in frmPreventiveNftFableBeneReg : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmPreventiveNftFableBeneReg  respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	
	}
	
	//FRM Monitoring Outrem
	
	public Map<String, String> frmMonitoringNftFableOutRemIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="",  error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", change_any_of_filed ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace ="", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String senderName="",receiver_nick_name ="", receiver_first_name ="", receiver_middle_name ="", receiver_last_name ="", receiver_bank_name ="", receiver_bank_account_number ="" ;
		String receiver_bank_address = "", receiver_address1 ="", receiver_address2 ="", receiver_city ="", receiver_state ="", receiver_zip_code ="", receiver_bank_branch ="", receiver_micr = "", receiver_loginid = "";
		String sender_name = "", sender_address1 ="", sender_address2 ="", sender_city = "", sender_state ="", sender_zip ="", sender_mobile ="", receiver_swiftcode ="", receiver_currencyCode ="", receiver_countryCode ="";
		String sender_countryCode = "", receiver_corrBank ="", sender_lastName="",sender_MiddleName="",receiver_corrBankCountry ="",recvRegisterDateStr="",payee_reg_flag="";    	
		String targetToken = "", userAgent = "";
		    		 
		String apiname	= "FRM_MONITORING_FFO"; 
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		Integrations countryCorr = new Integrations();

		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		
		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		//select Query for frmUserData  || getSenderRecords
		
		ArrayList<String> senderUserData = new ArrayList<String>();
		
		ArrayList senderDetails = new ArrayList();
		
		senderUserData.add(requestDto.getGroupId());  // 0 groupId
		senderUserData.add(requestDto.getCust_ID());	// 1 userid 
		Logger.log("getCust_id : from txn " + requestDto.getCust_id()+"\n"+
				requestDto, "EquitasIntegrationService.java", logname, null, Logger.INFO,requestDto.getGroupId());
		
		
		try
		{
			senderDetails = intgCntrl.getSenderRecords(senderUserData);
			
			Logger.log("senderDetails Size :" + senderDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getReceiverRecords", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(senderDetails != null && senderDetails.size() > 0)
		{
			String [] tempSender = (String []) senderDetails.get(0);
			
			sender_name 			 = tempSender[0] == null ? "" : tempSender[0];
			sender_lastName 		 = tempSender[8] == null ? "" : tempSender[8];
			sender_MiddleName		 = tempSender[9] == null ? "" : tempSender[9];			
			sender_address1 		 = tempSender[1] == null ? "" : tempSender[1];
			sender_address2 		 = tempSender[2] == null ? "" : tempSender[2];
			sender_city 			 = tempSender[3] == null ? "" : tempSender[3];
			sender_state 			 = tempSender[4] == null ? "" : tempSender[4];
			sender_zip			     = tempSender[5] == null ? "" : tempSender[5];
			sender_mobile 			 = tempSender[6] == null ? "" : tempSender[6];
			sender_countryCode 		 = tempSender[7] == null ? "" : tempSender[7];
			sender_lastName 		 = tempSender[8] == null ? "" : tempSender[8];
			
			 Logger.log("sender_name :" + sender_name , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 
		}
		
		//Div
		
		ArrayList<String> userDataBene = new ArrayList<String>();
		ArrayList userDetailsBene = new ArrayList();
		
		userDataBene.add(requestDto.getGroupId());  // 0 groupId
		userDataBene.add(requestDto.getCust_ID());	// 1 login UCIC
		userDataBene.add(requestDto.getNick_name()); //2 Nick Name
		
		try
		{
			userDetailsBene = intgCntrl.getReceiverRecords(userDataBene);
			
			Logger.log("getReceiverRecords Size :" + userDetailsBene.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getReceiverRecords", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(userDetailsBene != null && userDetailsBene.size() > 0)
		{
			String [] tempBene = (String []) userDetailsBene.get(0);
			
			receiver_nick_name 			 = tempBene[0] == null ? "" : tempBene[0];
			receiver_first_name 	     = tempBene[1] == null ? "" : tempBene[1];
			receiver_middle_name 		 = tempBene[2] == null ? "" : tempBene[2];
			receiver_last_name 			 = tempBene[3] == null ? "" : tempBene[3];
			receiver_bank_name   		 = tempBene[4] == null ? "" : tempBene[4];
			receiver_bank_account_number = tempBene[5] == null ? "" : tempBene[5];
			receiver_bank_address     	 = tempBene[6] == null ? "" : tempBene[6];
			receiver_address1     	     = tempBene[7] == null ? "" : tempBene[7];
			receiver_address2     	     = tempBene[8] == null ? "" : tempBene[8];
			receiver_city     			 = tempBene[9] == null ? "" : tempBene[9];
			receiver_state     			 = tempBene[10] == null ? "" : tempBene[10];
			receiver_zip_code     		 = tempBene[11] == null ? "" : tempBene[11];
			receiver_bank_branch     	 = tempBene[12] == null ? "" : tempBene[12];
			receiver_micr     	 		 = tempBene[13] == null ? "" : tempBene[13];
			receiver_loginid    	 	 = tempBene[14] == null ? "" : tempBene[14];
			receiver_swiftcode    	 	 = tempBene[15] == null ? "" : tempBene[15];
			receiver_currencyCode    	 = tempBene[16] == null ? "" : tempBene[16];
			receiver_countryCode    	 = tempBene[17] == null ? "" : tempBene[17];
			receiver_corrBank    		 = tempBene[18] == null ? "" : tempBene[18];
			receiver_corrBankCountry     = tempBene[19] == null ? "" : tempBene[19];
			recvRegisterDateStr 				 = tempBene[20] == null ? "" : tempBene[20];
			
			 Logger.log("receiver_nick_name :" + receiver_nick_name , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 
			 
		}	 
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id"); 
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					reg_type				= propMap.get("Reg_type") == null ? "" : propMap.get("Reg_type");
					is_Post_transaction		= propMap.get("Is_Post_transaction") == null ? "" : propMap.get("Is_Post_transaction");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					error_Desc	    	    = propMap.get("Error_Desc") == null ? "" : propMap.get("Error_Desc");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					dob_mismatch			= propMap.get("DOB_mismatch") == null ? "" : propMap.get("DOB_mismatch");
					cin_mismatch			= propMap.get("CIN_mismatch") == null ? "" : propMap.get("CIN_mismatch");
					error_code	    		= propMap.get("Error_code") == null ? "" : propMap.get("Error_code");
					change_any_of_filed  	= propMap.get("updated_any_of_filed") == null ? "" : propMap.get("updated_any_of_filed");
					otp_delivery_status  	= propMap.get("otp_delivery_status") == null ? "" : propMap.get("otp_delivery_status");
					otp_validation_status   = propMap.get("otp_validation_status") == null ? "" : propMap.get("otp_validation_status");
					password_set  			= propMap.get("password_set") == null ? "" : propMap.get("password_set");
					password_mismatch 		= propMap.get("password_mismatch") == null ? "" : propMap.get("password_mismatch");
					otherbank_vintage 		= propMap.get("otherbank_vintage") == null ? "" : propMap.get("otherbank_vintage");
					cust_type 				= propMap.get("cust_type") == null ? "" : propMap.get("cust_type");
					account_type 			= propMap.get("account_type") == null ? "" : propMap.get("account_type");
					userAgent 				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken 			= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
					
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			//set 
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);
				
				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmMonitoringNftFableOutRemIntegration randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			 
			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		        
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
		     EncryptionDecryption2 encDec =  EncryptionDecryption2.getEncryptionDecryption();
		     
		     if(!"".equals(receiver_first_name))
				  receiver_first_name = encDec.decryptString(receiver_first_name);
			  
			  if(!"".equals(receiver_middle_name)) 
				  receiver_middle_name = encDec.decryptString(receiver_middle_name);
			  
			  if(!"".equals(receiver_last_name)) 
				  receiver_last_name = encDec.decryptString(receiver_last_name);
			  
			  if(!"".equals(receiver_address1)) 
				  receiver_address1 = encDec.decryptString(receiver_address1);
			  
			  if(!"".equals(receiver_address2)) 
				  receiver_address2 = encDec.decryptString(receiver_address2);
			  
			  if(!"".equals(sender_address1)) 
				  sender_address1 = encDec.decryptString(sender_address1);
			
			  if(!"".equals(sender_address2)) 
				  sender_address2 = encDec.decryptString(sender_address2);
				
			  if(!"".equals(sender_mobile)) 
				  sender_mobile = encDec.decryptString(sender_mobile);
			  
			  if(!"".equals(sender_name)) 
				  sender_name = encDec.decryptString(sender_name);
			  if(!"".equals(sender_lastName)) 
				  sender_lastName = encDec.decryptString(sender_lastName);
			  if(!"".equals(sender_MiddleName)) 
				  sender_MiddleName = encDec.decryptString(sender_MiddleName);
			  
			  if(!"".equals(receiver_bank_account_number)) 
				  receiver_bank_account_number = encDec.decryptString(receiver_bank_account_number);
			  
			  if(!"".equals(sender_lastName)) 
				  sender_lastName = encDec.decryptString(sender_lastName);	
				CountryController cntCntrl = new CountryController();

			  ArrayList txnState = new ArrayList<String[]>();
				String stateDesc = "";

				try 
				{
					txnState = cntCntrl.getStateCodeDetailsFRM(receiver_countryCode, receiver_state,requestDto.getGroupId());
							
				} catch (Throwable t) 
				{
					Logger.log("4003 Error in getStateCodeDetails method ", "API_Receiver.java", "API_Receiver", t,Logger.CRITICAL, requestDto.getGroupId());
				}

				if (txnState != null && txnState.size() > 0) 
				{
					String[] temp1 = (String[]) txnState.get(0);
					stateDesc = temp1[1] == null ? "" : temp1[1];
				}
			  
			  
			  Logger.log(" After receiver_bank_account_number  ::" + receiver_bank_account_number, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 
		  	 
		  	 requestDto.setEventType(eventType); 
		  	 requestDto.setEventSubType(eventSubType); 
		     requestDto.setEventName(eventName); 
		     requestDto.setHost_id(host_Id); 
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); 
		     requestDto.setSource_system(source_system);
		     requestDto.setSwift_code(receiver_swiftcode); 
		     requestDto.setReceiver_nick_name(receiver_nick_name);
		     requestDto.setReceiver_first_name(receiver_first_name);
		     requestDto.setReceiver_middle_name(receiver_middle_name);
		     requestDto.setReceiver_last_name(receiver_last_name);
		     requestDto.setReceiver_bank_name(receiver_bank_name);
		     requestDto.setReceiver_bank_account_number(receiver_bank_account_number);
		     requestDto.setReceiver_bank_address(receiver_bank_address);
		     requestDto.setReceiver_currency(receiver_currencyCode);
		     requestDto.setReceiver_address1(receiver_address1);
		     requestDto.setReceiver_address2(receiver_address2);
		     requestDto.setReceiver_city(receiver_city);
		     requestDto.setReceiver_state(stateDesc);
		     requestDto.setReceiver_country(receiver_countryCode);
		    // requestDto.setReceiver_country( countryCorr.getCountryName(receiver_countryCode,requestDto.getGroupId()));
 		     requestDto.setReceiver_zip_code(receiver_zip_code);
		     requestDto.setReceiver_bank_branch(receiver_bank_branch);
		     requestDto.setSender_name(getFullName(sender_name,sender_MiddleName,sender_lastName));
		     requestDto.setSender_currency("INR");
		     //requestDto.setSender_address1(sender_address1);
		    // requestDto.setSender_address2(sender_address2);
		     requestDto.setSender_city(sender_city);
		     requestDto.setSender_state(sender_state);
		     requestDto.setSender_country(sender_countryCode); 
		    // requestDto.setSender_country( countryCorr.getCountryName(sender_countryCode,requestDto.getGroupId()));
		     requestDto.setSender_zip_code(sender_zip);
		     requestDto.setCust_mobile_no(sender_mobile);
		     requestDto.setDevice_Id("");
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS);
		     //requestDto.setSucc_fail_Flg(succ_fail_Flg);
		     requestDto.setSender_bank("Equitas Small Finance Bank Ltd");
		     requestDto.setSender_bank_name("Equitas Small Finance Bank Ltd");
		     requestDto.setTxn_type("Swift Outward Fund transfer");
		     requestDto.setPart_tran_type("D");
		     requestDto.setUser_type("Retail");
		     requestDto.setIntermediary_bank_name(receiver_corrBank);
		     requestDto.setIntermediary_bank_address(receiver_bank_address);
		     requestDto.setIntermediary_bank_city("");
		     requestDto.setIntermediary_bank_state("");
		     requestDto.setIntermediary_bank_country( countryCorr.getCountryName(receiver_corrBankCountry,requestDto.getGroupId()));
		     requestDto.setIntermediary_bank_zip_code("");
		     requestDto.setAdd_entity1(""); 
			 requestDto.setAdd_entity2(""); 
			 requestDto.setAdd_entity3(""); 
			 requestDto.setAdd_entity4(""); 
			 requestDto.setAdd_entity5(""); 
			 requestDto.setAdd_entity6(""); 
			 requestDto.setAdd_entity7(""); 
			 requestDto.setAdd_entity8(""); 
			 requestDto.setAdd_entity9(""); 
			 requestDto.setAdd_entity10("");
			 requestDto.setTransactional_limit_flag_exceed_flag("NO");
			  
			 Logger.log("requestDto in frmPreventiveNftFableOutRemIntegration call :2: " 
					 + requestDto , "API_Transactions.java", logname, null, Logger.INFO,requestDto.getGroupId());
					
					Logger.log("requestDto in getBooking_conversion_rate :: " 
							 + requestDto.getBooking_conversion_rate() 
							 +"\n getBooking_rate_applied ::"+requestDto.getBooking_rate_applied()
							 +"\n getConversion_rate"+requestDto.getConversion_rate()
							 +"\n getConversion_rate_applied :: "+requestDto.getConversion_rate_applied(), "API_Transactions.java", logname, null, Logger.INFO,requestDto.getGroupId());
					DecimalFormat df = new DecimalFormat("#.##");

					String booking_conversion_rate = "";
					String booking_rate_applied = "";
					String conversion_rate = "0.00";
					String conversion_rate_applied = "0.00";

					try {
					    if (requestDto.getBooking_conversion_rate() != null && !requestDto.getBooking_conversion_rate().trim().isEmpty()) {
					        booking_conversion_rate = df.format(Double.parseDouble(requestDto.getBooking_conversion_rate().trim()));
					    }
					} catch (Exception e) {
					    Logger.log("Error formatting booking_conversion_rate: " + requestDto.getBooking_conversion_rate(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
					    booking_conversion_rate = "";
					}

					try { 
					    if (requestDto.getBooking_rate_applied() != null && !requestDto.getBooking_rate_applied().trim().isEmpty()) {
					        booking_rate_applied = df.format(Double.parseDouble(requestDto.getBooking_rate_applied().trim()));
					    }
					} catch (Exception e) {
					    Logger.log("Error formatting booking_rate_applied: " + requestDto.getBooking_rate_applied(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
					    booking_rate_applied = "";
					}

					try {
					    if (requestDto.getConversion_rate() != null && !requestDto.getConversion_rate().trim().isEmpty()) {
					        conversion_rate = df.format(Double.parseDouble(requestDto.getConversion_rate().trim()));
					    }
					} catch (Exception e) {
					    Logger.log("Error formatting conversion_rate: " + requestDto.getConversion_rate(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
					    conversion_rate = "0.00";
					}

					try {
					    if (requestDto.getConversion_rate_applied() != null && !requestDto.getConversion_rate_applied().trim().isEmpty()) {
					        conversion_rate_applied = df.format(Double.parseDouble(requestDto.getConversion_rate_applied().trim()));
					    }
					} catch (Exception e) {
					    Logger.log("Error formatting conversion_rate_applied: " + requestDto.getConversion_rate_applied(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
					    conversion_rate_applied = "0.00";
					} 
					
					 Logger.log("requestDto end in frmPreventiveNftFableOutRemIntegration call :2: " 
							 + requestDto , "API_Transactions.java", logname, null, Logger.INFO,requestDto.getGroupId());
			 ArrayList<String> reqValueList = new ArrayList<String>(); 
		    
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); // 0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); // 1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); // 2
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); // 3
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); // 4
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); // 5
			reqValueList.add(requestDto.getTransaction_reference_number() == null ? "" : requestDto.getTransaction_reference_number()); // 6 transaction_reference_number
			reqValueList.add(requestDto.getSwift_code() == null ? "" : requestDto.getSwift_code()); // 7 swift
			reqValueList.add(requestDto.getPurpose_of_transfer() == null ? "" : requestDto.getPurpose_of_transfer()); // 8 purpose_of_transfer
 			reqValueList.add(formatToTwoDecimalPlaces(requestDto.getTotal_fee(),logname,requestDto.getGroupId(),apiname)); // 9 total_fee

			reqValueList.add(conversion_rate);// 10 conversion_rate
			reqValueList.add(conversion_rate_applied);// 11 conversion_rate_applied

			reqValueList.add(requestDto.getSend_mode_code() == null ? "" : requestDto.getSend_mode_code()); // 12 send_mode_code
			reqValueList.add(requestDto.getProgram_code() == null ? "" : requestDto.getProgram_code()); // 13 program_code
			
			reqValueList.add(booking_conversion_rate);// 14 booking_conversion_rate
			reqValueList.add(booking_rate_applied);//15
			
			reqValueList.add(requestDto.getSource_of_fund() == null ? "" : requestDto.getSource_of_fund()); // 16 source_of_fund
			reqValueList.add(requestDto.getSwift_charge_type() == null ? "" : requestDto.getSwift_charge_type()); // 17 swift_charge_type
			reqValueList.add(requestDto.getDocument_details() == null ? "" : requestDto.getDocument_details()); // 18 document_detailsl
			reqValueList.add(requestDto.getPromo_details() == null ? "" : requestDto.getPromo_details()); // 19 promo_details
			reqValueList.add(requestDto.getReceiver_nick_name() == null ? "" : requestDto.getReceiver_nick_name()); // 20 receiver_nick_name
			reqValueList.add(requestDto.getReceiver_first_name() == null ? "" : requestDto.getReceiver_first_name()); // 21 receiver_first_name
			reqValueList.add(requestDto.getReceiver_middle_name() == null ? "" : requestDto.getReceiver_middle_name()); // 22 receiver_middle_name
			reqValueList.add(requestDto.getReceiver_last_name() == null ? "" : requestDto.getReceiver_last_name()); // 23 receiver_last_name
			reqValueList.add(requestDto.getReceiver_bank_name() == null ? "" : requestDto.getReceiver_bank_name()); // 24 receiver_bank_name
			reqValueList.add(requestDto.getReceiver_bank_account_number() == null ? "" : requestDto.getReceiver_bank_account_number()); // 25 receiver_bank_account_number
			reqValueList.add(requestDto.getReceiver_bank_address() == null ? "" : requestDto.getReceiver_bank_address()); // 26 receiver_bank_address
			reqValueList.add(formatToTwoDecimalPlaces(requestDto.getReceiving_amount(),logname,requestDto.getGroupId(),apiname)); // 27 receiving_amount
			reqValueList.add(requestDto.getReceiver_currency() == null ? "" : requestDto.getReceiver_currency()); // 28 receiver_currency
			reqValueList.add(requestDto.getReceiver_address1() == null ? "" : requestDto.getReceiver_address1()); // 29 receiver_address1
			reqValueList.add(requestDto.getReceiver_address2() == null ? "" : requestDto.getReceiver_address2()); // 30 receiver_address2
			reqValueList.add(requestDto.getReceiver_city() == null ? "" : requestDto.getReceiver_city()); // 31 receiver_city
			reqValueList.add(requestDto.getReceiver_state() == null ? "" : requestDto.getReceiver_state()); // 32 receiver_state
			reqValueList.add(requestDto.getReceiver_country() == null ? "" : requestDto.getReceiver_country()); // 33 receiver_country
			reqValueList.add(requestDto.getReceiver_zip_code() == null ? "" : requestDto.getReceiver_zip_code()); // 34 receiver_zip_code
			reqValueList.add(requestDto.getReceiver_bank_branch() == null ? "" : requestDto.getReceiver_bank_branch()); // 35 receiver_bank_branch
			reqValueList.add(requestDto.getSender_name() == null ? "" : requestDto.getSender_name()); // 36  senderName
			reqValueList.add(requestDto.getSender_bank() == null ? "" : requestDto.getSender_bank()); // 37 SENDER BANK NAME  
			reqValueList.add(requestDto.getSender_currency() == null ? "" : requestDto.getSender_currency()); // 38 sender_currency
			reqValueList.add(requestDto.getSender_bank_name() == null ? "" : requestDto.getSender_bank_name()); // 39 sender_bank_name
			reqValueList.add(requestDto.getSender_bank_account_number() == null ? "" : requestDto.getSender_bank_account_number()); // 40 sender_bank_account_number
			reqValueList.add("Equitas bank"); // 41 sender_bank_address
 			reqValueList.add(formatToTwoDecimalPlaces(requestDto.getSender_amount(),logname,requestDto.getGroupId(),apiname)); // 42 sender_amount
			reqValueList.add(requestDto.getSender_address1() == null ? "" : requestDto.getSender_address1()); // 43 sender_address1
			reqValueList.add(requestDto.getSender_address2() == null ? "" : requestDto.getSender_address2()); // 44
			reqValueList.add(requestDto.getSender_city() == null ? "" : requestDto.getSender_city()); // 45 sender_city
			reqValueList.add(requestDto.getSender_state() == null ? "" : requestDto.getSender_state()); // 46 sender_state
			reqValueList.add(requestDto.getSender_country() == null ? "" : requestDto.getSender_country()); // 47 sender_country
			reqValueList.add(requestDto.getSender_zip_code() == null ? "" : requestDto.getSender_zip_code()); // 48 sender_zip_code
			reqValueList.add("Equitas bank"); // 49 sender_bank_branch
			reqValueList.add(requestDto.getLrs_limit_exceed() == null ? "" : requestDto.getLrs_limit_exceed()); // 50 lrs_limit_exceed hardcoded as of now
			reqValueList.add(requestDto.getIntermediary_bank_name() == null ? "" : requestDto.getIntermediary_bank_name()); // 51 intermediary_bank_name
			reqValueList.add(requestDto.getIntermediary_bank_address() == null ? "" : requestDto.getIntermediary_bank_address()); // 52 intermediary_bank_address
			reqValueList.add(requestDto.getIntermediary_bank_city() == null ? "" : requestDto.getIntermediary_bank_city()); // 53 intermediary_bank_city
			reqValueList.add(requestDto.getIntermediary_bank_state() == null ? "" : requestDto.getIntermediary_bank_state()); // 54 intermediary_bank_state
			reqValueList.add(requestDto.getIntermediary_bank_country() == null ? "" : requestDto.getIntermediary_bank_country()); // 55 intermediary_bank_country
			reqValueList.add(requestDto.getIntermediary_bank_zip_code() == null ? "" : requestDto.getIntermediary_bank_zip_code()); // 56 intermediary_bank_zip_code
 			reqValueList.add(formatToTwoDecimalPlaces(requestDto.getTransfer_fee(),logname,requestDto.getGroupId(),apiname)); // 57 transfer_fee
			reqValueList.add(requestDto.getEstimate_delivery_date() == null ? "" : requestDto.getEstimate_delivery_date()); // 58 estimate_delivery_date
			reqValueList.add(requestDto.getTransaction_initiation_date() == null ? "" : requestDto.getTransaction_initiation_date()); // 59 transaction_initiation_date
			reqValueList.add(requestDto.getCountry_providing_the_service() == null ? "" : requestDto.getCountry_providing_the_service()); // 60 country_providing_the_service
			reqValueList.add(requestDto.getLien_mark() == null ? "" : requestDto.getLien_mark()); // 61 lien_mark
			reqValueList.add(requestDto.getMaker() == null ? "" : requestDto.getMaker()); // 62 maker
			reqValueList.add(requestDto.getChecker() == null ? "" : requestDto.getChecker()); // 63 checker
			reqValueList.add(requestDto.getDeal_id() == null ? "" : requestDto.getDeal_id()); // 64 deal_id
			reqValueList.add(requestDto.getAml() == null ? "" : requestDto.getAml()); // 65 aml
			reqValueList.add(requestDto.getTransactional_limit_flag_exceed_flag() == null ? "" : requestDto.getTransactional_limit_flag_exceed_flag()); // 66 transactional_limit_flag_exceed_flag
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //67
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //67
			}
			
			reqValueList.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress()); // 68 ip_address
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); // 69 ip_City
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); // 70 ip_state
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); // 71 ip_country
			reqValueList.add(requestDto.getCust_mobile_no() == null ? "" : requestDto.getCust_mobile_no()); // 72 cust_mobile_no
			reqValueList.add(requestDto.getUser_type() == null ? "" : requestDto.getUser_type()); // 73 user_type 
			reqValueList.add(requestDto.getAvl_bal() == null ? "" : requestDto.getAvl_bal()); // 74 avl_bal
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); // 75 succ_fail_flg 
			reqValueList.add(requestDto.getPart_tran_type() == null ? "" : requestDto.getPart_tran_type()); // 76   
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); // 77P
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); // 78 event_date 
			reqValueList.add(requestDto.getDaily_limit() == null ? "" : requestDto.getDaily_limit()); // 79
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); // 80 device_id 
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); // 81 event_id	
			reqValueList.add(requestDto.getTxn_type() == null ? "" : requestDto.getTxn_type()); // 82 
			//reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); // 83 USER_ID requestDto.getUserId()
			reqValueList.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); // 83 USER_ID requestDto.getUserId()
			reqValueList.add(requestDto.getAcct_open_date() == null ? "" : requestDto.getAcct_open_date()); // 84 ACCT_OPEN_DATE *
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); // 85 ERROR_CODE
			reqValueList.add(requestDto.getCust_id() == null ? "" : requestDto.getCust_id()); // 86
			reqValueList.add(getRegFlagForTxn(recvRegisterDateStr,logname,requestDto.getGroupId(),apiname)); // 87 PAYEE_REG_FLAG ***

			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); // 88 rcre_time
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); // 89 longitude 
			reqValueList.add(requestDto.getDistance() == null ? "" : requestDto.getDistance()); // 90 distance
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); // 91 latitude
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); // 92 add_entity1
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); // 93 add_entity2
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); // 94 add_entity3
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); // 95 add_entity4
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); // 96 add_entity5
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); // 97 add_entity6
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); // 98 add_entity7
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); // 99 add_entity8
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); // 100 add_entity9
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); // 101 add_entity10
			
			Logger.log(" reqValueList check null value ::" + reqValueList, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
		 
			Logger.log("\n getIntegrationDetails for frmMonitoringNftFableOutRemIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmMonitoringNftFableOutRemIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" frmMonitoringNftFableOutRemIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" frmMonitoringNftFableOutRemIntegration  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("monitor_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund  TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmMonitoringNftFableOutRemIntegration  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmMonitoringNftFableOutRemIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmMonitoringNftFableOutRemIntegration  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end 
			}
			else
			{
				Logger.log("Error in frmMonitoringNftFableRemRegIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
	
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmMonitoringNftFableOutRemIntegration  respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	 
	}
	
	//FRM Preventive Outrem
	
	//FRM Monitoring Outrem
	public Map<String, String> afterTxnFrmMonitoringNftFableOutRemIntegration(
	        EquitasIntegrationRequestDTO requestDto, String apiType, String senderUserId) throws Throwable {

 	    String res = "", status = "F", readTimeOut = "", connectionTimeOut = "";
	    String recvMicr = "", Rmtinfustrd1 = "", eventType = "", eventSubType = "", eventName = "";
	    String host_Id = "", source_system = "";
	    String succ_fail_Flg = "", is_Post_transaction = "", error_code = "", dob_mismatch = "";
	    String cin_mismatch = "", reg_type = "", device_id = "";
	    String ucicId = "", firstName = "", middleName = "", lastName = "", mobile = "";
	    String gender = "", emailId = "", zip = "", address1 = "", city = "", state = "";
	    String nationality = "", kycStatus = "", countryCode = "", uniqueIdentifierValue = "";
	    String otp_delivery_status = "", change_any_of_filed = "", otp_validation_status = "";
	    String password_set = "", password_mismatch = "", netAddPlace = "", cust_type = "";
	    String account_type = "", accountNo = "", account_clear_balance = "", account_status = "";
	    String error_Desc = "", otherbank_vintage = "";
	    String senderName = "", receiver_nick_name = "", receiver_first_name = "";
	    String receiver_middle_name = "", receiver_last_name = "", receiver_bank_name = "";
	    String receiver_bank_account_number = "";
	    String receiver_bank_address = "", receiver_address1 = "", receiver_address2 = "";
	    String receiver_city = "", receiver_state = "", receiver_zip_code = "";
	    String receiver_bank_branch = "", receiver_micr = "", receiver_loginid = "";
	    String sender_name = "", sender_address1 = "", sender_address2 = "";
	    String sender_city = "", sender_state = "", sender_zip = "", sender_mobile = "";
	    String receiver_swiftcode = "", receiver_currencyCode = "", receiver_countryCode = "";
	    String sender_countryCode = "", receiver_corrBank = "", receiver_corrBankCountry = "";
	    String recvRegisterDateStr = "", payee_reg_flag = "";
	    String txnRefNo = "", txnPurpose = "", totalFee = "", conversionRate = "";
	    String sendModeCode = "", programCode = "", sourceOfFunds = "", swiftChargeType = "";
	    String senderAmount = "", estimatedDeliverydate = "", txnDate = "";
	    String countryProvidingService = "";
	    String apiId = "", channel = "", sender_lastName = "", sender_MiddleName = "", sendUserid = "";
	    String userAgent = "", targetToken = "";

	    String apiname = "FRM_MONITORING_FFO".toUpperCase();
	    String logname = apiname + "_EquitasIntegrations";

	    HashMap<String, String> respResult = new HashMap<>();
	    HashMap<String, String> resultHM = new HashMap<>();
	    Map<String, String> respMap = new HashMap<>();

	    Integrations countryCorr = new Integrations();
	    EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
	    CountryController cntCntrl = new CountryController();
	    IntegrationsController intCntrl = new IntegrationsController();

	    APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
	    api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	    Logger.log("\n api handler :: " + api.toString()
	                    + "\n apiname : " + apiname
	                    + "\n senderUserId : " + senderUserId,
	            "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());

	    // Sender records
	    ArrayList<String> senderUserData = new ArrayList<>();
	    senderUserData.add(requestDto.getGroupId()); 	// 0 groupId
	    senderUserData.add(senderUserId);              // 1 login UCIC

	    ArrayList senderDetails = new ArrayList();
	    try {
	        senderDetails = intgCntrl.getSenderRecords(senderUserData);
	        Logger.log("senderDetails Size :" + senderDetails.size(),
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	    } catch (Throwable t) {
	        Logger.log("Error while calling getSenderRecords",
	                "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	    }

	    if (senderDetails != null && !senderDetails.isEmpty()) {
	        String[] tempSender = (String[]) senderDetails.get(0);
	        sender_name       = tempSender[0] == null ? "" : tempSender[0];
	        sender_lastName   = tempSender[8] == null ? "" : tempSender[8];
	        sender_MiddleName = tempSender[9] == null ? "" : tempSender[9];
	        sender_address1   = tempSender[1] == null ? "" : tempSender[1];
	        sender_address2   = tempSender[2] == null ? "" : tempSender[2];
	        sender_city       = tempSender[3] == null ? "" : tempSender[3];
	        sender_state      = tempSender[4] == null ? "" : tempSender[4];
	        sender_zip        = tempSender[5] == null ? "" : tempSender[5];
	        sender_mobile     = tempSender[6] == null ? "" : tempSender[6];
	        sender_countryCode = tempSender[7] == null ? "" : tempSender[7];

	        Logger.log("sender_name :" + sender_name,
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	    }

	    // Receiver / beneficiary records
	    ArrayList<String> userDataBene = new ArrayList<>();
	    userDataBene.add(requestDto.getGroupId());    // 0 groupId
	    userDataBene.add(senderUserId);               // 1 login UCIC
	    userDataBene.add(requestDto.getNick_name());  // 2 Nick Name

	    ArrayList userDetailsBene = new ArrayList();
	    try {
	        userDetailsBene = intgCntrl.getReceiverRecords(userDataBene);
	        Logger.log("getReceiverRecords Size :" + userDetailsBene.size(),
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	    } catch (Throwable t) {
	        Logger.log("Error while calling getReceiverRecords",
	                "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	    }

	    if (userDetailsBene != null && !userDetailsBene.isEmpty()) {
	        String[] tempBene = (String[]) userDetailsBene.get(0);
	        receiver_nick_name            = tempBene[0]  == null ? "" : tempBene[0];
	        receiver_first_name           = tempBene[1]  == null ? "" : tempBene[1];
	        receiver_middle_name          = tempBene[2]  == null ? "" : tempBene[2];
	        receiver_last_name            = tempBene[3]  == null ? "" : tempBene[3];
	        receiver_bank_name            = tempBene[4]  == null ? "" : tempBene[4];
	        receiver_bank_account_number  = tempBene[5]  == null ? "" : tempBene[5];
	        receiver_bank_address         = tempBene[6]  == null ? "" : tempBene[6];
	        receiver_address1             = tempBene[7]  == null ? "" : tempBene[7];
	        receiver_address2             = tempBene[8]  == null ? "" : tempBene[8];
	        receiver_city                 = tempBene[9]  == null ? "" : tempBene[9];
	        receiver_state                = tempBene[10] == null ? "" : tempBene[10];
	        receiver_zip_code             = tempBene[11] == null ? "" : tempBene[11];
	        receiver_bank_branch          = tempBene[12] == null ? "" : tempBene[12];
	        receiver_micr                 = tempBene[13] == null ? "" : tempBene[13];
	        receiver_loginid              = tempBene[14] == null ? "" : tempBene[14];
	        receiver_swiftcode            = tempBene[15] == null ? "" : tempBene[15];
	        receiver_currencyCode         = tempBene[16] == null ? "" : tempBene[16];
	        receiver_countryCode          = tempBene[17] == null ? "" : tempBene[17];
	        receiver_corrBank             = tempBene[18] == null ? "" : tempBene[18];
	        receiver_corrBankCountry      = tempBene[19] == null ? "" : tempBene[19];
	        recvRegisterDateStr           = tempBene[20] == null ? "" : tempBene[20];

	        Logger.log("receiver_nick_name :" + receiver_nick_name,
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	    }

	    // Transaction data
	    ArrayList<String> userDataTxn = new ArrayList<>();
	    userDataTxn.add(requestDto.getGroupId());    // 0 groupId
	    userDataTxn.add(requestDto.getRgtn());       // 1 rgtn
	    userDataTxn.add(senderUserId);               // 2 login UCIC
	    userDataTxn.add(requestDto.getNick_name());  // 3 Nick Name
	    userDataTxn.add(requestDto.getTxnRefNo());   // 4 txnrefno

	    ArrayList userDetailsTxn = new ArrayList();
	    try {
	        userDetailsTxn = intgCntrl.getFrmTransactionRecords(userDataTxn);
	        Logger.log("getFrmTransactionRecords Size :" + userDetailsTxn.size(),
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	    } catch (Throwable t) {
	        Logger.log("Error while calling getFrmTransactionRecords",
	                "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	    }

	    if (userDetailsTxn != null && !userDetailsTxn.isEmpty()) {
	        String[] tempTxn = (String[]) userDetailsTxn.get(0);
	        txnRefNo                = tempTxn[0]  == null ? "" : tempTxn[0];
	        txnPurpose              = tempTxn[2]  == null ? "" : tempTxn[2];
	        totalFee                = tempTxn[3]  == null ? "" : tempTxn[3];
	        conversionRate          = tempTxn[4]  == null ? "" : tempTxn[4];
	        sendModeCode            = tempTxn[5]  == null ? "" : tempTxn[5];
	        programCode             = tempTxn[6]  == null ? "" : tempTxn[6];
	        sourceOfFunds           = tempTxn[7]  == null ? "" : tempTxn[7];
	        swiftChargeType         = tempTxn[8]  == null ? "" : tempTxn[8];
	        senderAmount            = tempTxn[13] == null ? "" : tempTxn[13];
	        countryProvidingService = tempTxn[11] == null ? "" : tempTxn[11];
	        channel                 = tempTxn[12] == null ? "" : tempTxn[12];
	        sendUserid              = tempTxn[14] == null ? "" : tempTxn[14];
	    }

	    // API / client data
	    ArrayList<String> userApiData = new ArrayList<>();
	    userApiData.add(requestDto.getGroupId()); // 0 groupId
	    userApiData.add(requestDto.getRgtn());    // 1 rgtn
	    userApiData.add(apiType);

	    ArrayList userApiDetails = new ArrayList();
	    try {
	        userApiDetails = intgCntrl.getClientApiData(userApiData);
	        Logger.log("getClientApiData Size :" + userApiDetails.size(),
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	    } catch (Throwable t) {
	        Logger.log("Error while calling getClientApiData",
	                "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	    }

	    if (userApiDetails != null && !userApiDetails.isEmpty()) {
	        String[] tempApiTxn = (String[]) userApiDetails.get(0);
	        apiId = tempApiTxn[0] == null ? "" : tempApiTxn[0];
	    }
	    
	    if ("Y".equals(api.getIntgCallFlag())) {

	        api.setReqMethod("POST");

	        
	        try {
	            EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
	            requestDto1.setGroupId(requestDto.getGroupId());
	            requestDto1.setUserId(requestDto.getUserId());

	            HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1, logname);
	            if (tokenMap != null && !tokenMap.isEmpty()) {
	                String accessToken = tokenMap.containsKey("access_token")
	                        ? (tokenMap.get("access_token") == null ? "" : tokenMap.get("access_token"))
	                        : "";
	                requestDto.setAccessToken(accessToken);
	            }
	        } catch (Throwable t) {
	            Logger.log("4013 Error in calling method getAccessToken",
	                    "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	        }

	        // API properties
	        try {
	            HashMap<String, String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
	            if (propMap != null && !propMap.isEmpty()) {
	                readTimeOut           = propMap.getOrDefault("readTimeOut", "");
	                connectionTimeOut     = propMap.getOrDefault("connectionTimeOut", "");
	                eventType             = propMap.getOrDefault("eventType", "");
	                eventSubType          = propMap.getOrDefault("eventSubType", "");
	                eventName             = propMap.getOrDefault("eventName", "");
	                host_Id               = propMap.getOrDefault("Host_Id", "");
	                source_system         = propMap.getOrDefault("source_system", "");
	                reg_type              = propMap.getOrDefault("Reg_type", "");
	                is_Post_transaction   = propMap.getOrDefault("Is_Post_transaction", "");
	                succ_fail_Flg         = propMap.getOrDefault("Succ_fail_Flg", "");
	                error_Desc            = propMap.getOrDefault("Error_Desc", "");
	                device_id             = propMap.getOrDefault("DEVICE_ID", "");
	                dob_mismatch          = propMap.getOrDefault("DOB_mismatch", "");
	                cin_mismatch          = propMap.getOrDefault("CIN_mismatch", "");
	                error_code            = propMap.getOrDefault("Error_code", "");
	                change_any_of_filed   = propMap.getOrDefault("updated_any_of_filed", "");
	                otp_delivery_status   = propMap.getOrDefault("otp_delivery_status", "");
	                otp_validation_status = propMap.getOrDefault("otp_validation_status", "");
	                password_set          = propMap.getOrDefault("password_set", "");
	                password_mismatch     = propMap.getOrDefault("password_mismatch", "");
	                otherbank_vintage     = propMap.getOrDefault("otherbank_vintage", "");
	                cust_type             = propMap.getOrDefault("cust_type", "");
	                account_type          = propMap.getOrDefault("account_type", "");
	                userAgent             = propMap.getOrDefault("userAgent", "");
	                targetToken           = propMap.getOrDefault("targetToken", "");
	            }
	        } catch (Throwable t) {
	            Logger.log("4013 Error in getApiPropDetails for getting propName",
	                    "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	        }

	        Logger.log("\n readTimeOut : " + readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,
	                "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());

	        api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
	        api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

	        // Request headers
	        HashMap<String, String> reqPropertyMap = new HashMap<>();
	        reqPropertyMap.put("Content-Language", "en-US");
	        reqPropertyMap.put("Charset", "UTF-8");
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("Accept", "application/json");
	        reqPropertyMap.put("User-Agent", userAgent);
	        reqPropertyMap.put("Authorization", "Bearer " + requestDto.getAccessToken());
	        reqPropertyMap.put("target-token", targetToken);
	        api.setReqPropertyMap(reqPropertyMap);

	        // Reference / event ID
	        try {
	            String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());
	            String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
	            String referenceNo = timeStamp + uuid;
	            requestDto.setEvent_id(referenceNo);
	            Logger.log("referenceNo ::" + referenceNo,
	                    "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	        } catch (Throwable t) {
	            Logger.log("4001 Error in frmMonitoringNftFableOutRemIntegration randomAlphanumeric",
	                    "EquitasIntegrationService.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	        }

	        // Current timestamp
	        Date currentDateOnee = new Date();
	        SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
	        String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
	        Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS,
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	        // Decrypt sensitive fields
	        EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

	        if (!"".equals(receiver_first_name))        receiver_first_name        = encDec.decryptString(receiver_first_name);
	        if (!"".equals(receiver_middle_name))       receiver_middle_name       = encDec.decryptString(receiver_middle_name);
	        if (!"".equals(receiver_last_name))         receiver_last_name         = encDec.decryptString(receiver_last_name);
	        if (!"".equals(receiver_address1))          receiver_address1          = encDec.decryptString(receiver_address1);
	        if (!"".equals(receiver_address2))          receiver_address2          = encDec.decryptString(receiver_address2);
	        if (!"".equals(sender_mobile))              sender_mobile              = encDec.decryptString(sender_mobile);
	        if (!"".equals(sender_name))                sender_name                = encDec.decryptString(sender_name);
	        if (!"".equals(sender_lastName))            sender_lastName            = encDec.decryptString(sender_lastName);
	        if (!"".equals(sender_MiddleName))          sender_MiddleName          = encDec.decryptString(sender_MiddleName);
	        if (!"".equals(receiver_bank_account_number)) receiver_bank_account_number = encDec.decryptString(receiver_bank_account_number);

	        // State code lookup
	        ArrayList txnState = new ArrayList();
	        String stateDesc = "";
	        try {
	            txnState = cntCntrl.getStateCodeDetailsFRM(receiver_countryCode, receiver_state, requestDto.getGroupId());
	        } catch (Throwable t) {
	            Logger.log("4003 Error in getStateCodeDetails method",
	                    "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL, requestDto.getGroupId());
	        }
	        if (txnState != null && !txnState.isEmpty()) {
	            String[] temp1 = (String[]) txnState.get(0);
	            stateDesc = temp1[1] == null ? "" : temp1[1];
	        }

	        Logger.log("After receiver_bank_account_number ::" + receiver_bank_account_number,
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	        // Estimate delivery date (next business day)
	        LocalDate currentDate = LocalDate.now();
	        LocalDate nextDay = currentDate.plusDays(1);

	        if (currentDate.getDayOfWeek() == DayOfWeek.FRIDAY) {
	            nextDay = currentDate.plusDays(3);
	        } else if (currentDate.getDayOfWeek() == DayOfWeek.SATURDAY) {
	            nextDay = currentDate.plusDays(2);
	        }

	        while (nextDay.getDayOfWeek() == DayOfWeek.SATURDAY
	                || nextDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
	            nextDay = nextDay.plusDays(1);
	        }

	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	        String estimate_delivery_date    = nextDay.format(formatter);
	        String transaction_initiation_date = currentDate.format(formatter);

	        // AML details
	        ArrayList amlStatusRecord = new ArrayList();
	        ArrayList<String> amlSearchData = new ArrayList<>();
	        amlSearchData.add(requestDto.getGroupId());
	        amlSearchData.add(requestDto.getRgtn());

	        try {
	            amlStatusRecord = intgCntrl.getAmlDetailsByRgtn(amlSearchData);
	            Logger.log("getAmlDetailsByRgtn Result :: " + amlStatusRecord.size(),
	                    "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
	        } catch (Throwable t) {
	            Logger.log("ERROR: Could Not Get AML Records",
	                    "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	        }

	        String amlDecision = "";
	        if (amlStatusRecord != null && !amlStatusRecord.isEmpty()) {
	            String[] temp = (String[]) amlStatusRecord.get(0);
	            amlDecision = temp[4] == null ? "" : temp[4];
	        }
	        requestDto.setAml(amlDecision);

	        // Populate requestDto
	        requestDto.setUser_id(sendUserid);
	        requestDto.setEventType(eventType);
	        requestDto.setEventSubType(eventSubType);
	        requestDto.setEventName(eventName);
	        requestDto.setHost_id(host_Id);
	        requestDto.setSys_time(ddMMyyyyHHmmssSSS);
	        requestDto.setSource_system(source_system);
	        requestDto.setSwift_code(receiver_swiftcode);
	        requestDto.setReceiver_nick_name(receiver_nick_name);
	        requestDto.setReceiver_first_name(receiver_first_name);
	        requestDto.setReceiver_middle_name(receiver_middle_name);
	        requestDto.setReceiver_last_name(receiver_last_name);
	        requestDto.setReceiver_bank_name(receiver_bank_name);
	        requestDto.setReceiver_bank_account_number(receiver_bank_account_number);
	        requestDto.setReceiver_bank_address(receiver_bank_address);
	        requestDto.setReceiver_currency(receiver_currencyCode);
	        requestDto.setReceiver_address1(receiver_address1);
	        requestDto.setReceiver_address2(receiver_address2);
	        requestDto.setReceiver_city(receiver_city);
	        requestDto.setReceiver_state(stateDesc);
	        requestDto.setReceiver_country(receiver_countryCode);
	        requestDto.setReceiver_zip_code(receiver_zip_code);
	        requestDto.setReceiver_bank_branch(receiver_bank_branch);
	        requestDto.setSender_name(getFullName(sender_name, sender_MiddleName, sender_lastName));
	        requestDto.setSender_currency("INR");
	        requestDto.setSender_address1(requestDto.getSender_address1());
	        requestDto.setSender_address2(requestDto.getSender_address2());
	        requestDto.setSender_city(sender_city);
	        requestDto.setSender_state(sender_state);
	        requestDto.setSender_country(sender_countryCode);
	        requestDto.setSender_zip_code(sender_zip);
	        requestDto.setCust_mobile_no(sender_mobile);
	        requestDto.setDevice_Id("");
	        requestDto.setEvent_date(ddMMyyyyHHmmssSSS);
	        requestDto.setSender_bank("Equitas Small Finance Bank Ltd");
	        requestDto.setSender_bank_name("Equitas Small Finance Bank Ltd");
	        requestDto.setTxn_type("Swift Outward Fund transfer");
	        requestDto.setPart_tran_type("D");
	        requestDto.setUser_type("Retail");
	        requestDto.setIntermediary_bank_name(receiver_corrBank);
	        requestDto.setIntermediary_bank_address(receiver_bank_address);
	        requestDto.setIntermediary_bank_city("");
	        requestDto.setIntermediary_bank_state("");
	        requestDto.setIntermediary_bank_country(countryCorr.getCountryName(receiver_corrBankCountry, requestDto.getGroupId()));
	        requestDto.setIntermediary_bank_zip_code("");
	        requestDto.setAdd_entity1("");
	        requestDto.setAdd_entity2("");
	        requestDto.setAdd_entity3("");
	        requestDto.setAdd_entity4("");
	        requestDto.setAdd_entity5("");
	        requestDto.setAdd_entity6("");
	        requestDto.setAdd_entity7("");
	        requestDto.setAdd_entity8("");
	        requestDto.setAdd_entity9("");
	        requestDto.setAdd_entity10("");
	        requestDto.setTransaction_reference_number(txnRefNo);
	        requestDto.setPurpose_of_transfer(txnPurpose);
	        requestDto.setTotal_fee(formatToTwoDecimalPlaces(totalFee, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setConversion_rate(formatToTwoDecimalPlaces(conversionRate, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setConversion_rate_applied(formatToTwoDecimalPlaces(conversionRate, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setSend_mode_code(sendModeCode);
	        requestDto.setProgram_code(programCode);
	        requestDto.setBooking_conversion_rate(formatToTwoDecimalPlaces(conversionRate, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setBooking_rate_applied(formatToTwoDecimalPlaces(conversionRate, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setSource_of_fund(sourceOfFunds);
	        requestDto.setSwift_charge_type(swiftChargeType);
	        requestDto.setTransfer_fee(formatToTwoDecimalPlaces(totalFee, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setCountry_providing_the_service(countryProvidingService);
	        requestDto.setChannel(channel);
	        requestDto.setEstimate_delivery_date(estimate_delivery_date);
	        requestDto.setTransaction_initiation_date(transaction_initiation_date);
	        requestDto.setDocument_details("Y");
	        requestDto.setSender_amount(formatToTwoDecimalPlaces(senderAmount, logname, requestDto.getGroupId(), apiname + "_" + apiType));
	        requestDto.setLrs_limit_exceed("N");

	        if ("DEAL".equalsIgnoreCase(apiType)) {
	            requestDto.setDeal_id(apiId);
	        }

	        requestDto.setTransactional_limit_flag_exceed_flag("NO");

	        // Build request value list
	        ArrayList<String> reqValueList = new ArrayList<>();
	        reqValueList.add(requestDto.getEventType()                     == null ? "" : requestDto.getEventType());                     // 0
	        reqValueList.add(requestDto.getEventSubType()                  == null ? "" : requestDto.getEventSubType());                  // 1
	        reqValueList.add(requestDto.getEventName()                     == null ? "" : requestDto.getEventName());                     // 2
	        reqValueList.add(requestDto.getHost_id()                       == null ? "" : requestDto.getHost_id());                       // 3
	        reqValueList.add(requestDto.getSys_time()                      == null ? "" : requestDto.getSys_time());                      // 4
	        reqValueList.add(requestDto.getSource_system()                 == null ? "" : requestDto.getSource_system());                 // 5
	        reqValueList.add(requestDto.getTransaction_reference_number()  == null ? "" : requestDto.getTransaction_reference_number()); // 6
	        reqValueList.add(requestDto.getSwift_code()                    == null ? "" : requestDto.getSwift_code());                    // 7
	        reqValueList.add(requestDto.getPurpose_of_transfer()           == null ? "" : requestDto.getPurpose_of_transfer());           // 8
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getTotal_fee(),              logname, requestDto.getGroupId(), apiname)); // 9
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getConversion_rate(),        logname, requestDto.getGroupId(), apiname)); // 10
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getConversion_rate_applied(),logname, requestDto.getGroupId(), apiname)); // 11
	        reqValueList.add(requestDto.getSend_mode_code()                == null ? "" : requestDto.getSend_mode_code());                // 12
	        reqValueList.add(requestDto.getProgram_code()                  == null ? "" : requestDto.getProgram_code());                  // 13
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getBooking_conversion_rate(),logname, requestDto.getGroupId(), apiname)); // 14
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getBooking_rate_applied(),   logname, requestDto.getGroupId(), apiname)); // 15
	        reqValueList.add(requestDto.getSource_of_fund()                == null ? "" : requestDto.getSource_of_fund());                // 16
	        reqValueList.add(requestDto.getSwift_charge_type()             == null ? "" : requestDto.getSwift_charge_type());             // 17
	        reqValueList.add(requestDto.getDocument_details()              == null ? "" : requestDto.getDocument_details());              // 18
	        reqValueList.add(requestDto.getPromo_details()                 == null ? "" : requestDto.getPromo_details());                 // 19
	        reqValueList.add(requestDto.getReceiver_nick_name()            == null ? "" : requestDto.getReceiver_nick_name());            // 20
	        reqValueList.add(requestDto.getReceiver_first_name()           == null ? "" : requestDto.getReceiver_first_name());           // 21
	        reqValueList.add(requestDto.getReceiver_middle_name()          == null ? "" : requestDto.getReceiver_middle_name());          // 22
	        reqValueList.add(requestDto.getReceiver_last_name()            == null ? "" : requestDto.getReceiver_last_name());            // 23
	        reqValueList.add(requestDto.getReceiver_bank_name()            == null ? "" : requestDto.getReceiver_bank_name());            // 24
	        reqValueList.add(requestDto.getReceiver_bank_account_number()  == null ? "" : requestDto.getReceiver_bank_account_number());  // 25
	        reqValueList.add(requestDto.getReceiver_bank_address()         == null ? "" : requestDto.getReceiver_bank_address());         // 26
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getReceiving_amount(),       logname, requestDto.getGroupId(), apiname)); // 27
	        reqValueList.add(requestDto.getReceiver_currency()             == null ? "" : requestDto.getReceiver_currency());             // 28
	        reqValueList.add(requestDto.getReceiver_address1()             == null ? "" : requestDto.getReceiver_address1());             // 29
	        reqValueList.add(requestDto.getReceiver_address2()             == null ? "" : requestDto.getReceiver_address2());             // 30
	        reqValueList.add(requestDto.getReceiver_city()                 == null ? "" : requestDto.getReceiver_city());                 // 31
	        reqValueList.add(requestDto.getReceiver_state()                == null ? "" : requestDto.getReceiver_state());                // 32
	        reqValueList.add(requestDto.getReceiver_country()              == null ? "" : requestDto.getReceiver_country());              // 33
	        reqValueList.add(requestDto.getReceiver_zip_code()             == null ? "" : requestDto.getReceiver_zip_code());             // 34
	        reqValueList.add(requestDto.getReceiver_bank_branch()          == null ? "" : requestDto.getReceiver_bank_branch());          // 35
	        reqValueList.add(requestDto.getSender_name()                   == null ? "" : requestDto.getSender_name());                   // 36
	        reqValueList.add(requestDto.getSender_bank()                   == null ? "" : requestDto.getSender_bank());                   // 37
	        reqValueList.add(requestDto.getSender_currency()               == null ? "" : requestDto.getSender_currency());               // 38
	        reqValueList.add(requestDto.getSender_bank_name()              == null ? "" : requestDto.getSender_bank_name());              // 39
	        reqValueList.add(requestDto.getSender_bank_account_number()    == null ? "" : requestDto.getSender_bank_account_number());    // 40
	        reqValueList.add(requestDto.getSender_bank_address()           == null ? "" : requestDto.getSender_bank_address());           // 41
	        reqValueList.add(requestDto.getSender_amount()                 == null ? "" : requestDto.getSender_amount());                 // 42
	        reqValueList.add(requestDto.getSender_address1()               == null ? "" : requestDto.getSender_address1());               // 43
	        reqValueList.add(requestDto.getSender_address2()               == null ? "" : requestDto.getSender_address2());               // 44
	        reqValueList.add(requestDto.getSender_city()                   == null ? "" : requestDto.getSender_city());                   // 45
	        reqValueList.add(requestDto.getSender_state()                  == null ? "" : requestDto.getSender_state());                  // 46
	        reqValueList.add(requestDto.getSender_country()                == null ? "" : requestDto.getSender_country());                // 47
	        reqValueList.add(requestDto.getSender_zip_code()               == null ? "" : requestDto.getSender_zip_code());               // 48
	        reqValueList.add(requestDto.getSender_bank_branch()            == null ? "" : requestDto.getSender_bank_branch());            // 49
	        reqValueList.add(requestDto.getLrs_limit_exceed()              == null ? "" : requestDto.getLrs_limit_exceed());              // 50
	        reqValueList.add(requestDto.getIntermediary_bank_name()        == null ? "" : requestDto.getIntermediary_bank_name());        // 51
	        reqValueList.add(requestDto.getIntermediary_bank_address()     == null ? "" : requestDto.getIntermediary_bank_address());     // 52
	        reqValueList.add(requestDto.getIntermediary_bank_city()        == null ? "" : requestDto.getIntermediary_bank_city());        // 53
	        reqValueList.add(requestDto.getIntermediary_bank_state()       == null ? "" : requestDto.getIntermediary_bank_state());       // 54
	        reqValueList.add(requestDto.getIntermediary_bank_country()     == null ? "" : requestDto.getIntermediary_bank_country());     // 55
	        reqValueList.add(requestDto.getIntermediary_bank_zip_code()    == null ? "" : requestDto.getIntermediary_bank_zip_code());    // 56
	        reqValueList.add(formatToTwoDecimalPlaces(requestDto.getTransfer_fee(),           logname, requestDto.getGroupId(), apiname)); // 57
	        reqValueList.add(requestDto.getEstimate_delivery_date()        == null ? "" : requestDto.getEstimate_delivery_date());        // 58
	        reqValueList.add(requestDto.getTransaction_initiation_date()   == null ? "" : requestDto.getTransaction_initiation_date());   // 59
	        reqValueList.add(requestDto.getCountry_providing_the_service() == null ? "" : requestDto.getCountry_providing_the_service()); // 60
	        reqValueList.add(requestDto.getLien_mark()                     == null ? "" : requestDto.getLien_mark());                     // 61
	        reqValueList.add(requestDto.getMaker()                         == null ? "" : requestDto.getMaker());                         // 62
	        reqValueList.add(requestDto.getChecker()                       == null ? "" : requestDto.getChecker());                       // 63
	        reqValueList.add(requestDto.getDeal_id()                       == null ? "" : requestDto.getDeal_id());                       // 64
	        reqValueList.add(requestDto.getAml()                           == null ? "" : requestDto.getAml());                           // 65
	        reqValueList.add(requestDto.getTransactional_limit_flag_exceed_flag() == null ? "" : requestDto.getTransactional_limit_flag_exceed_flag()); // 66

	        if ("web".equalsIgnoreCase(requestDto.getChannel())) {
	            reqValueList.add("Online"); // 67
	        } else {
	            reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); // 67
	        }

	        reqValueList.add(requestDto.getIpAddress()     == null ? "" : requestDto.getIpAddress());     // 68
	        reqValueList.add(requestDto.getIp_City()       == null ? "" : requestDto.getIp_City());       // 69
	        reqValueList.add(requestDto.getIp_State()      == null ? "" : requestDto.getIp_State());      // 70
	        reqValueList.add(requestDto.getIp_Country()    == null ? "" : requestDto.getIp_Country());    // 71
	        reqValueList.add(requestDto.getCust_mobile_no()== null ? "" : requestDto.getCust_mobile_no()); // 72
	        reqValueList.add(requestDto.getUser_type()     == null ? "" : requestDto.getUser_type());     // 73
	        reqValueList.add(requestDto.getAvl_bal()       == null ? "" : requestDto.getAvl_bal());       // 74
	        reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); // 75
	        reqValueList.add(requestDto.getPart_tran_type()== null ? "" : requestDto.getPart_tran_type()); // 76
	        reqValueList.add(requestDto.getError_Desc()    == null ? "" : requestDto.getError_Desc());    // 77
	        reqValueList.add(requestDto.getEvent_date()    == null ? "" : requestDto.getEvent_date());    // 78
	        reqValueList.add(requestDto.getDaily_limit()   == null ? "" : requestDto.getDaily_limit());   // 79
	        reqValueList.add(requestDto.getDevice_Id()     == null ? "" : requestDto.getDevice_Id());     // 80
	        reqValueList.add(requestDto.getEvent_id()      == null ? "" : requestDto.getEvent_id());      // 81
	        reqValueList.add(requestDto.getTxn_type()      == null ? "" : requestDto.getTxn_type());      // 82
	        reqValueList.add(requestDto.getUser_id()       == null ? "" : requestDto.getUser_id());       // 83
	        reqValueList.add(requestDto.getAcct_open_date()== null ? "" : requestDto.getAcct_open_date()); // 84
	        reqValueList.add(requestDto.getError_code()    == null ? "" : requestDto.getError_code());    // 85
	        reqValueList.add(requestDto.getCust_id()       == null ? "" : requestDto.getCust_id());       // 86
	        reqValueList.add(getRegFlagForTxn(recvRegisterDateStr, logname, requestDto.getGroupId(), apiname)); // 87
	        reqValueList.add(requestDto.getRcre_time()     == null ? "" : requestDto.getRcre_time());     // 88
	        reqValueList.add(requestDto.getLongitude()     == null ? "" : requestDto.getLongitude());     // 89
	        reqValueList.add(requestDto.getDistance()      == null ? "" : requestDto.getDistance());      // 90
	        reqValueList.add(requestDto.getLatitude()      == null ? "" : requestDto.getLatitude());      // 91
	        reqValueList.add(requestDto.getAdd_entity1()   == null ? "" : requestDto.getAdd_entity1());   // 92
	        reqValueList.add(requestDto.getAdd_entity2()   == null ? "" : requestDto.getAdd_entity2());   // 93
	        reqValueList.add(requestDto.getAdd_entity3()   == null ? "" : requestDto.getAdd_entity3());   // 94
	        reqValueList.add(requestDto.getAdd_entity4()   == null ? "" : requestDto.getAdd_entity4());   // 95
	        reqValueList.add(requestDto.getAdd_entity5()   == null ? "" : requestDto.getAdd_entity5());   // 96
	        reqValueList.add(requestDto.getAdd_entity6()   == null ? "" : requestDto.getAdd_entity6());   // 97
	        reqValueList.add(requestDto.getAdd_entity7()   == null ? "" : requestDto.getAdd_entity7());   // 98
	        reqValueList.add(requestDto.getAdd_entity8()   == null ? "" : requestDto.getAdd_entity8());   // 99
	        reqValueList.add(requestDto.getAdd_entity9()   == null ? "" : requestDto.getAdd_entity9());   // 100
	        reqValueList.add(requestDto.getAdd_entity10()  == null ? "" : requestDto.getAdd_entity10());  // 101

	        Logger.log("reqValueList check null value ::" + reqValueList,
	                "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	        api.setReqValueList(reqValueList);
	        api.setRequestBodyData();

	        Logger.log("\n getIntegrationDetails for frmMonitoringNftFableOutRemIntegration api "
	                        + apiname + " : " + api.toString(),
	                "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());

	        // Insert API request details 
	        ArrayList<String> insData = new ArrayList<>();
	        insData.add(requestDto.getGroupId());  // 0 groupId
	        insData.add(requestDto.getUserId());   // 1 userId
	        insData.add(apiname);                  // 2 apiName
	        insData.add(api.getRequestBody());     // 3 request
	        insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4 createdUlId

	        int insertResult = -1;
	        try {
	            insertResult = intgCntrl.insertEquitasApiDetails(insData);
	        } catch (Throwable t) {
	            Logger.log("Error while calling frmMonitoringNftFableOutRemIntegration insData : " + insData,
	                    "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	        }

	        // Execute API call
	        if (insertResult > 0) {
	            if ("N".equals(api.getStopFlag())) {
	                Logger.log("Inside getStopFlag : " + api.getStopFlag(),
	                        "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	                res = api.executeApi();
	            } else {
	                Logger.log("Daemon is stopped : " + api.toString(),
	                        "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	            }

	            Logger.log("frmMonitoringNftFableOutRemIntegration executeApi response() : " + res,
	                    "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	            com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp =
	                    new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

	            ArrayList<String> reqData = new ArrayList<>();
	            reqData.add(res.trim());
	            resultHM = trjsonp.readJSONRequestData(reqData);

	            Logger.log("frmMonitoringNftFableOutRemIntegration parseIMPSResponse resultHM : " + resultHM,
	                    "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	            respResult.put("apiCallFlag", api.getIntgCallFlag());
	            respResult.put("monitor_status", res.trim());

	            // Update API details with response
	            insData.add("" + insertResult);  // 5
	            insData.add(res.trim());          // 6
	            insData.add("S");                 // 7 apiStatus
	            insData.add("");                  // 8 access_token
	            insData.add("");                  // 9 expires_in
	            insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId()); // 10
	            insData.add("");                  // 11
	            insData.add("");                  // 12

	            Logger.log("frmMonitoringNftFableOutRemIntegration Before updateEquitasApiDetails insData : " + insData,
	                    "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	            int updateResult = -1;
	            try {
	                updateResult = intgCntrl.updateEquitasApiDetails(insData);
	            } catch (Throwable t) {
	                Logger.log("Error while calling frmMonitoringNftFableOutRemIntegration update : " + insData,
	                        "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
	            }

	            Logger.log("frmMonitoringNftFableOutRemIntegration updateEquitasApiDetails updateResult : " + updateResult,
	                    "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());

	        } else {
	            Logger.log("Error in frmMonitoringNftFableRemRegIntegration : " + insData,
	                    "EquitasIntegrations.java", logname, null, Logger.DEBUG, requestDto.getGroupId());
	        }

	    } else {
	        Logger.log("Integration is stopped for api " + apiname + " due to issues " + api.toString(),
	                "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());
	    }

	    Logger.log("frmMonitoringNftFableOutRemIntegration respResult :" + respResult,
	            "EquitasIntegrations.java", logname, null, Logger.INFO, requestDto.getGroupId());

	    return respResult;
	}
	
	//FRM Preventive Outrem
	
	public Map<String, String> frmPreventiveNftFableOutRemIntegration(EquitasIntegrationRequestDTO requestDto) throws Throwable
	{
		String  res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", eventType ="", eventSubType ="", eventName = "", host_Id ="", source_system = "";
		String succ_fail_Flg ="", is_Post_transaction ="",  error_code ="", dob_mismatch ="", cin_mismatch ="", reg_type ="", device_id ="";
		String  ucicId ="", firstName ="", middleName ="", lastName ="", mobile ="",gender ="",  emailId ="", zip ="", address1 ="", city = "", state ="", nationality ="", kycStatus ="", countryCode ="", uniqueIdentifierValue ="";
		String otp_delivery_status ="", change_any_of_filed ="", otp_validation_status ="", password_set ="", password_mismatch ="", netAddPlace ="", cust_type ="", account_type ="", accountNo ="", account_clear_balance ="", account_status ="", error_Desc ="", otherbank_vintage ="";
		String senderName="",receiver_nick_name ="", receiver_first_name ="", receiver_middle_name ="", receiver_last_name ="", receiver_bank_name ="", receiver_bank_account_number ="" ;
		String receiver_bank_address = "", receiver_address1 ="", receiver_address2 ="", receiver_city ="", receiver_state ="", receiver_zip_code ="", receiver_bank_branch ="", receiver_micr = "", receiver_loginid = "";
		String sender_name = "", sender_address1 ="",sender_MiddleName="", sender_address2 ="", sender_city = "", sender_state ="", sender_zip ="", sender_mobile ="", receiver_swiftcode ="", receiver_currencyCode ="", receiver_countryCode ="";
		String sender_countryCode = "", receiver_corrBank ="", receiver_corrBankCountry ="",recvRegisterDateStr="",payee_reg_flag="",sender_lastName="";    	
		
		String targetToken = "", userAgent = "";
		String apiname	= "FRM_PREVENTIVE_FFO"; 
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		apiname = apiname.toUpperCase();
		String logname = apiname+"_EquitasIntegrations";
		
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		CountryController cntCntrl = new CountryController();
		Integrations countryCorr = new Integrations();

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler :: " + api.toString() + "\n apiname : " + apiname, "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		ArrayList<String> senderUserData = new ArrayList<String>();
		
		ArrayList senderDetails = new ArrayList();
		
		senderUserData.add(requestDto.getGroupId());  // 0 groupId
		senderUserData.add(requestDto.getCust_ID());	// 1 login UCIC
		
		
		try
		{
			senderDetails = intgCntrl.getSenderRecords(senderUserData);
			
			Logger.log("senderDetails Size :" + senderDetails.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getReceiverRecords", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(senderDetails != null && senderDetails.size() > 0)
		{
			String [] tempSender = (String []) senderDetails.get(0);
			
 			sender_name 			 = tempSender[0] == null ? "" : tempSender[0];
			sender_lastName 		 = tempSender[8] == null ? "" : tempSender[8];
			sender_MiddleName		 = tempSender[9] == null ? "" : tempSender[9];	
			
			sender_address1 		 = tempSender[1] == null ? "" : tempSender[1];
			sender_address2 		 = tempSender[2] == null ? "" : tempSender[2];
			sender_city 			 = tempSender[3] == null ? "" : tempSender[3];
			sender_state 			 = tempSender[4] == null ? "" : tempSender[4];
			sender_zip			     = tempSender[5] == null ? "" : tempSender[5];
			sender_mobile 			 = tempSender[6] == null ? "" : tempSender[6];
			sender_countryCode 		 = tempSender[7] == null ? "" : tempSender[7];	
			sender_lastName 		 = tempSender[8] == null ? "" : tempSender[8];	
			
			
			 Logger.log("sender_name :" + sender_name , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 
		}
		
		//Div
		
		ArrayList<String> userDataBene = new ArrayList<String>();
		ArrayList userDetailsBene = new ArrayList();
		
		userDataBene.add(requestDto.getGroupId());  // 0 groupId
		userDataBene.add(requestDto.getCust_ID());	// 1 login UCIC
		userDataBene.add(requestDto.getNick_name()); //2 Nick Name
		
		try
		{
			userDetailsBene = intgCntrl.getReceiverRecords(userDataBene);
			
			Logger.log("getReceiverRecords Size :" + userDetailsBene.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getReceiverRecords", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		
		if(userDetailsBene != null && userDetailsBene.size() > 0)
		{
			String [] tempBene = (String []) userDetailsBene.get(0);
			
			receiver_nick_name 			 = tempBene[0] == null ? "" : tempBene[0];
			receiver_first_name 	     = tempBene[1] == null ? "" : tempBene[1];
			receiver_middle_name 		 = tempBene[2] == null ? "" : tempBene[2];
			receiver_last_name 			 = tempBene[3] == null ? "" : tempBene[3];
			receiver_bank_name   		 = tempBene[4] == null ? "" : tempBene[4];
			receiver_bank_account_number = tempBene[5] == null ? "" : tempBene[5];
			receiver_bank_address     	 = tempBene[6] == null ? "" : tempBene[6];
			receiver_address1     	     = tempBene[7] == null ? "" : tempBene[7];
			receiver_address2     	     = tempBene[8] == null ? "" : tempBene[8];
			receiver_city     			 = tempBene[9] == null ? "" : tempBene[9];
			receiver_state     			 = tempBene[10] == null ? "" : tempBene[10];
			receiver_zip_code     		 = tempBene[11] == null ? "" : tempBene[11];
			receiver_bank_branch     	 = tempBene[12] == null ? "" : tempBene[12];
			receiver_micr     	 		 = tempBene[13] == null ? "" : tempBene[13];
			receiver_loginid    	 	 = tempBene[14] == null ? "" : tempBene[14];
			receiver_swiftcode    	 	 = tempBene[15] == null ? "" : tempBene[15];
			receiver_currencyCode    	 = tempBene[16] == null ? "" : tempBene[16];
			receiver_countryCode    	 = tempBene[17] == null ? "" : tempBene[17];
			receiver_corrBank    		 = tempBene[18] == null ? "" : tempBene[18];
			receiver_corrBankCountry     = tempBene[19] == null ? "" : tempBene[19];
			recvRegisterDateStr 				 = tempBene[20] == null ? "" : tempBene[20];
			
			 Logger.log("receiver_nick_name :" + receiver_nick_name , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			 
			 
		}	
		 
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				EquitasIntegrationRequestDTO requestDto1 = new EquitasIntegrationRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto1,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4013 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
					eventType				= propMap.get("eventType") == null ? "" : propMap.get("eventType");
					eventSubType			= propMap.get("eventSubType") == null ? "" : propMap.get("eventSubType");
					eventName				= propMap.get("eventName") == null ? "" : propMap.get("eventName");
					host_Id					= propMap.get("Host_Id") == null ? "" : propMap.get("Host_Id"); 
					source_system			= propMap.get("source_system") == null ? "" : propMap.get("source_system");
					reg_type				= propMap.get("Reg_type") == null ? "" : propMap.get("Reg_type");
					is_Post_transaction		= propMap.get("Is_Post_transaction") == null ? "" : propMap.get("Is_Post_transaction");
					succ_fail_Flg	    	= propMap.get("Succ_fail_Flg") == null ? "" : propMap.get("Succ_fail_Flg");
					error_Desc	    	    = propMap.get("Error_Desc") == null ? "" : propMap.get("Error_Desc");
					device_id 				= propMap.get("DEVICE_ID") == null ? "" : propMap.get("DEVICE_ID");
					dob_mismatch			= propMap.get("DOB_mismatch") == null ? "" : propMap.get("DOB_mismatch");
					cin_mismatch			= propMap.get("CIN_mismatch") == null ? "" : propMap.get("CIN_mismatch");
					error_code	    		= propMap.get("Error_code") == null ? "" : propMap.get("Error_code");
					change_any_of_filed  	= propMap.get("updated_any_of_filed") == null ? "" : propMap.get("updated_any_of_filed");
					otp_delivery_status  	= propMap.get("otp_delivery_status") == null ? "" : propMap.get("otp_delivery_status");
					otp_validation_status   = propMap.get("otp_validation_status") == null ? "" : propMap.get("otp_validation_status");
					password_set  			= propMap.get("password_set") == null ? "" : propMap.get("password_set");
					password_mismatch 		= propMap.get("password_mismatch") == null ? "" : propMap.get("password_mismatch");
					otherbank_vintage 		= propMap.get("otherbank_vintage") == null ? "" : propMap.get("otherbank_vintage");
					cust_type 				= propMap.get("cust_type") == null ? "" : propMap.get("cust_type");
					account_type 			= propMap.get("account_type") == null ? "" : propMap.get("account_type");
					userAgent 				= propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
					targetToken 			= propMap.get("targetToken") == null ? "" : propMap.get("targetToken");
					
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4013 Error in getApiPropDetails for getting propName :" ,"EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"EquitasIntegrations.java",logname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			reqPropertyMap.put("target-token", targetToken);
											
			api.setReqPropertyMap(reqPropertyMap);
			
			//set 
			
			try
			{
				String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
				String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
				
				String referenceNo = timeStamp+uuid;
				
				requestDto.setEvent_id(referenceNo);

				Logger.log("referenceNo ::" + referenceNo, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("4001 Error in calling frmPreventiveNftFableOutRemIntegration randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			 
			 Date currentDateOnee = new Date();
		        
		     SimpleDateFormat formatterT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");
		        
		     String ddMMyyyyHHmmssSSS = formatterT.format(currentDateOnee);
		     
		     Logger.log("ddMMyyyyHHmmssSSS ::" + ddMMyyyyHHmmssSSS, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
		     
		     EncryptionDecryption2 encDec =  EncryptionDecryption2.getEncryptionDecryption();
		     
		     if(!"".equals(receiver_first_name))
				  receiver_first_name = encDec.decryptString(receiver_first_name);
			  
			  if(!"".equals(receiver_middle_name)) 
				  receiver_middle_name = encDec.decryptString(receiver_middle_name);
			  
			  if(!"".equals(receiver_last_name)) 
				  receiver_last_name = encDec.decryptString(receiver_last_name);
			  
			  if(!"".equals(receiver_address1)) 
				  receiver_address1 = encDec.decryptString(receiver_address1);
			  
			  if(!"".equals(receiver_address2)) 
				  receiver_address2 = encDec.decryptString(receiver_address2);
			  
			  if(!"".equals(sender_address1)) 
				  sender_address1 = encDec.decryptString(sender_address1);
			
			  if(!"".equals(sender_address2)) 
				  sender_address2 = encDec.decryptString(sender_address2);
				
			  if(!"".equals(sender_mobile)) 
				  sender_mobile = encDec.decryptString(sender_mobile);
			  
			  if(!"".equals(sender_name)) 
				  sender_name = encDec.decryptString(sender_name);
			  
			  if(!"".equals(sender_lastName)) 
				  sender_lastName = encDec.decryptString(sender_lastName);
			  if(!"".equals(sender_MiddleName)) 
				  sender_MiddleName = encDec.decryptString(sender_MiddleName);
				  
			  
			  if(!"".equals(receiver_bank_account_number)) 
				  receiver_bank_account_number = encDec.decryptString(receiver_bank_account_number);
				  
			  if(!"".equals(sender_lastName)) 
				  sender_lastName = encDec.decryptString(sender_lastName);	  
			  
			  	ArrayList txnState = new ArrayList<String[]>();
				String stateDesc = "";

				try 
				{
					txnState = cntCntrl.getStateCodeDetailsFRM(receiver_countryCode, receiver_state,requestDto.getGroupId());
							
				} catch (Throwable t) 
				{
					Logger.log("4003 Error in getStateCodeDetails method ", "API_Receiver.java", "API_Receiver", t,Logger.CRITICAL, requestDto.getGroupId());
				}

				if (txnState != null && txnState.size() > 0) 
				{
					String[] temp1 = (String[]) txnState.get(0);
					stateDesc = temp1[1] == null ? "" : temp1[1];
				}
			  
			  
			  Logger.log(" After receiver_bank_account_number  ::" + receiver_bank_account_number, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			  
			 
		  	 requestDto.setEventType(eventType);  
		     requestDto.setEventSubType(eventSubType); 
		     requestDto.setEventName(eventName); 
		     requestDto.setHost_id(host_Id); 
		     requestDto.setSys_time(ddMMyyyyHHmmssSSS); 
		     requestDto.setSource_system(source_system);
		     requestDto.setSwift_code(receiver_swiftcode); 
		     requestDto.setReceiver_nick_name(receiver_nick_name);
		     requestDto.setReceiver_first_name(receiver_first_name);
		     requestDto.setReceiver_middle_name(receiver_middle_name);
		     requestDto.setReceiver_last_name(receiver_last_name);
		     requestDto.setReceiver_bank_name(receiver_bank_name);
		     requestDto.setReceiver_bank_account_number(receiver_bank_account_number);
		     requestDto.setReceiver_bank_address(receiver_bank_address);
		     requestDto.setReceiver_currency(receiver_currencyCode);
		     requestDto.setReceiver_address1(receiver_address1);
		     requestDto.setReceiver_address2(receiver_address2);
		     requestDto.setReceiver_city(receiver_city);
		     requestDto.setReceiver_state(stateDesc);
		     requestDto.setReceiver_country(receiver_countryCode);
		    // requestDto.setReceiver_country( countryCorr.getCountryName(receiver_countryCode,requestDto.getGroupId()));
		     requestDto.setReceiver_zip_code(receiver_zip_code);
		     requestDto.setReceiver_bank_branch(receiver_bank_branch);
  		     requestDto.setSender_name(getFullName(sender_name,sender_MiddleName,sender_lastName));
 		     requestDto.setSender_currency("INR");
		    // requestDto.setSender_address1(sender_address1);
		    // requestDto.setSender_address2(sender_address2);
		     requestDto.setSender_city(sender_city);
		     requestDto.setSender_state(sender_state);
		     requestDto.setSender_country(sender_countryCode);
		   //  requestDto.setSender_country( countryCorr.getCountryName(sender_countryCode,requestDto.getGroupId()));

		     requestDto.setSender_zip_code(sender_zip);
		     requestDto.setCust_mobile_no(sender_mobile);
		     requestDto.setDevice_Id("");
		     requestDto.setEvent_date(ddMMyyyyHHmmssSSS);
		    // requestDto.setSucc_fail_Flg(succ_fail_Flg);
		     requestDto.setSender_bank("Equitas Small Finance Bank Ltd");
		     requestDto.setSender_bank_name("Equitas Small Finance Bank Ltd");
		     requestDto.setTxn_type("Swift Outward Fund transfer");
		     requestDto.setPart_tran_type("D");
		     requestDto.setUser_type("Retail");
		     requestDto.setIntermediary_bank_name(receiver_corrBank);
		     requestDto.setIntermediary_bank_address(receiver_bank_address);
		     requestDto.setIntermediary_bank_city("");
		     requestDto.setIntermediary_bank_state("");
		     requestDto.setIntermediary_bank_country( countryCorr.getCountryName(receiver_corrBankCountry,requestDto.getGroupId()));

 		     requestDto.setIntermediary_bank_zip_code("");
		     requestDto.setAdd_entity1(""); 
			 requestDto.setAdd_entity2(""); 
			 requestDto.setAdd_entity3(""); 
			 requestDto.setAdd_entity4(""); 
			 requestDto.setAdd_entity5(""); 
			 requestDto.setAdd_entity6(""); 
			 requestDto.setAdd_entity7(""); 
			 requestDto.setAdd_entity8(""); 
			 requestDto.setAdd_entity9(""); 
			 requestDto.setAdd_entity10("");
			 requestDto.setTransactional_limit_flag_exceed_flag("NO");
			Logger.log("requestDto in frmPreventiveNftFableOutRemIntegration call :2: " 
			 + requestDto , "API_Transactions.java", logname, null, Logger.INFO,requestDto.getGroupId());
			
			Logger.log("requestDto in getBooking_conversion_rate :: " 
					 + requestDto.getBooking_conversion_rate() 
					 +"\n getBooking_rate_applied ::"+requestDto.getBooking_rate_applied()
					 +"\n getConversion_rate"+requestDto.getConversion_rate()
					 +"\n getConversion_rate_applied :: "+requestDto.getConversion_rate_applied(), "API_Transactions.java", logname, null, Logger.INFO,requestDto.getGroupId());
			DecimalFormat df = new DecimalFormat("#.##");

			String booking_conversion_rate = "";
			String booking_rate_applied = "";
			String conversion_rate = "0.00";
			String conversion_rate_applied = "0.00";

			try {
			    if (requestDto.getBooking_conversion_rate() != null && !requestDto.getBooking_conversion_rate().trim().isEmpty()) {
			        booking_conversion_rate = df.format(Double.parseDouble(requestDto.getBooking_conversion_rate().trim()));
			    }
			} catch (Exception e) {
			    Logger.log("Error formatting booking_conversion_rate: " + requestDto.getBooking_conversion_rate(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
			    booking_conversion_rate = "";
			}

			try { 
			    if (requestDto.getBooking_rate_applied() != null && !requestDto.getBooking_rate_applied().trim().isEmpty()) {
			        booking_rate_applied = df.format(Double.parseDouble(requestDto.getBooking_rate_applied().trim()));
			    }
			} catch (Exception e) {
			    Logger.log("Error formatting booking_rate_applied: " + requestDto.getBooking_rate_applied(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
			    booking_rate_applied = "";
			}

			try {
			    if (requestDto.getConversion_rate() != null && !requestDto.getConversion_rate().trim().isEmpty()) {
			        conversion_rate = df.format(Double.parseDouble(requestDto.getConversion_rate().trim()));
			    }
			} catch (Exception e) {
			    Logger.log("Error formatting conversion_rate: " + requestDto.getConversion_rate(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
			    conversion_rate = "0.00";
			}

			try {
			    if (requestDto.getConversion_rate_applied() != null && !requestDto.getConversion_rate_applied().trim().isEmpty()) {
			        conversion_rate_applied = df.format(Double.parseDouble(requestDto.getConversion_rate_applied().trim()));
			    }
			} catch (Exception e) {
			    Logger.log("Error formatting conversion_rate_applied: " + requestDto.getConversion_rate_applied(), "API_Transactions.java", logname, e, Logger.INFO, "groupId");
			    conversion_rate_applied = "0.00";
			}
 
			 
			 ArrayList<String> reqValueList = new ArrayList<String>();  
		    
			reqValueList.add(requestDto.getEventType() == null ? "" : requestDto.getEventType()); // 0
			reqValueList.add(requestDto.getEventSubType() == null ? "" : requestDto.getEventSubType()); // 1
			reqValueList.add(requestDto.getEventName() == null ? "" : requestDto.getEventName()); // 2
			reqValueList.add(requestDto.getHost_id() == null ? "" : requestDto.getHost_id()); // 3
			reqValueList.add(requestDto.getSys_time() == null ? "" : requestDto.getSys_time()); // 4
			reqValueList.add(requestDto.getSource_system() == null ? "" : requestDto.getSource_system()); // 5
			reqValueList.add(requestDto.getTransaction_reference_number() == null ? "" : requestDto.getTransaction_reference_number()); // 6 transaction_reference_number
			reqValueList.add(requestDto.getSwift_code() == null ? "" : requestDto.getSwift_code()); // 7 swift
			reqValueList.add(requestDto.getPurpose_of_transfer() == null ? "" : requestDto.getPurpose_of_transfer()); // 8 purpose_of_transfer
     		reqValueList.add(formatToTwoDecimalPlaces(requestDto.getTotal_fee(),logname,requestDto.getGroupId(),apiname)); // 9 total_fee

 			reqValueList.add(conversion_rate);// 10 conversion_rate
			reqValueList.add(conversion_rate);// 11 conversion_rate_applied
 			reqValueList.add(requestDto.getSend_mode_code() == null ? "" : requestDto.getSend_mode_code()); // 12 send_mode_code
			reqValueList.add(requestDto.getProgram_code() == null ? "" : requestDto.getProgram_code()); // 13 program_code
 			reqValueList.add(booking_conversion_rate);// 14 booking_conversion_rate
			reqValueList.add(booking_rate_applied);//15
			reqValueList.add(requestDto.getSource_of_fund() == null ? "" : requestDto.getSource_of_fund()); // 16 source_of_fund
			reqValueList.add(requestDto.getSwift_charge_type() == null ? "" : requestDto.getSwift_charge_type()); // 17 swift_charge_type
			reqValueList.add(requestDto.getDocument_details() == null ? "" : requestDto.getDocument_details()); // 18 document_detailsl
			reqValueList.add(requestDto.getPromo_details() == null ? "" : requestDto.getPromo_details()); // 19 promo_details
			reqValueList.add(requestDto.getReceiver_nick_name() == null ? "" : requestDto.getReceiver_nick_name()); // 20 receiver_nick_name
			reqValueList.add(requestDto.getReceiver_first_name() == null ? "" : requestDto.getReceiver_first_name()); // 21 receiver_first_name
			reqValueList.add(requestDto.getReceiver_middle_name() == null ? "" : requestDto.getReceiver_middle_name()); // 22 receiver_middle_name
			reqValueList.add(requestDto.getReceiver_last_name() == null ? "" : requestDto.getReceiver_last_name()); // 23 receiver_last_name
			reqValueList.add(requestDto.getReceiver_bank_name() == null ? "" : requestDto.getReceiver_bank_name()); // 24 receiver_bank_name
			reqValueList.add(requestDto.getReceiver_bank_account_number() == null ? "" : requestDto.getReceiver_bank_account_number()); // 25 receiver_bank_account_number
			reqValueList.add(requestDto.getReceiver_bank_address() == null ? "" : requestDto.getReceiver_bank_address()); // 26 receiver_bank_address
     		reqValueList.add(formatToTwoDecimalPlaces(requestDto.getReceiving_amount(),logname,requestDto.getGroupId(),apiname));  // 27 receiving_amount
			reqValueList.add(requestDto.getReceiver_currency() == null ? "" : requestDto.getReceiver_currency()); // 28 receiver_currency
			reqValueList.add(requestDto.getReceiver_address1() == null ? "" : requestDto.getReceiver_address1()); // 29 receiver_address1
			reqValueList.add(requestDto.getReceiver_address2() == null ? "" : requestDto.getReceiver_address2()); // 30 receiver_address2
			reqValueList.add(requestDto.getReceiver_city() == null ? "" : requestDto.getReceiver_city()); // 31 receiver_city
			reqValueList.add(requestDto.getReceiver_state() == null ? "" : requestDto.getReceiver_state()); // 32 receiver_state
			reqValueList.add(requestDto.getReceiver_country() == null ? "" : requestDto.getReceiver_country()); // 33 receiver_country
			reqValueList.add(requestDto.getReceiver_zip_code() == null ? "" : requestDto.getReceiver_zip_code()); // 34 receiver_zip_code
			reqValueList.add(requestDto.getReceiver_bank_branch() == null ? "" : requestDto.getReceiver_bank_branch()); // 35 receiver_bank_branch
			reqValueList.add(requestDto.getSender_name() == null ? "" : requestDto.getSender_name()); // 36  senderName
			reqValueList.add(requestDto.getSender_bank() == null ? "" : requestDto.getSender_bank()); // 37 SENDER BANK NAME  
			reqValueList.add(requestDto.getSender_currency() == null ? "" : requestDto.getSender_currency()); // 38 sender_currency
			reqValueList.add(requestDto.getSender_bank_name() == null ? "" : requestDto.getSender_bank_name()); // 39 sender_bank_name
			reqValueList.add(requestDto.getSender_bank_account_number() == null ? "" : requestDto.getSender_bank_account_number()); // 40 sender_bank_account_number
			reqValueList.add("Equitas bank"); // 41 sender_bank_address
     		reqValueList.add(formatToTwoDecimalPlaces(requestDto.getSender_amount(),logname,requestDto.getGroupId(),apiname)); // 42 sender_amount
			reqValueList.add(requestDto.getSender_address1() == null ? "" : requestDto.getSender_address1()); // 43 sender_address1
			reqValueList.add(requestDto.getSender_address2() == null ? "" : requestDto.getSender_address2()); // 44
			reqValueList.add(requestDto.getSender_city() == null ? "" : requestDto.getSender_city()); // 45 sender_city
			reqValueList.add(requestDto.getSender_state() == null ? "" : requestDto.getSender_state()); // 46 sender_state
			reqValueList.add(requestDto.getSender_country() == null ? "" : requestDto.getSender_country()); // 47 sender_country
			reqValueList.add(requestDto.getSender_zip_code() == null ? "" : requestDto.getSender_zip_code()); // 48 sender_zip_code
			reqValueList.add("Equitas bank"); // 49 sender_bank_branch
			reqValueList.add(requestDto.getLrs_limit_exceed() == null ? "" : requestDto.getLrs_limit_exceed()); // 50 lrs_limit_exceed hardcoded as of now
			reqValueList.add(requestDto.getIntermediary_bank_name() == null ? "" : requestDto.getIntermediary_bank_name()); // 51 intermediary_bank_name
			reqValueList.add(requestDto.getIntermediary_bank_address() == null ? "" : requestDto.getIntermediary_bank_address()); // 52 intermediary_bank_address
			reqValueList.add(requestDto.getIntermediary_bank_city() == null ? "" : requestDto.getIntermediary_bank_city()); // 53 intermediary_bank_city
			reqValueList.add(requestDto.getIntermediary_bank_state() == null ? "" : requestDto.getIntermediary_bank_state()); // 54 intermediary_bank_state
			reqValueList.add(requestDto.getIntermediary_bank_country() == null ? "" : requestDto.getIntermediary_bank_country()); // 55 intermediary_bank_country
			reqValueList.add(requestDto.getIntermediary_bank_zip_code() == null ? "" : requestDto.getIntermediary_bank_zip_code()); // 56 intermediary_bank_zip_code
     		reqValueList.add(formatToTwoDecimalPlaces(requestDto.getTransfer_fee(),logname,requestDto.getGroupId(),apiname)); //57 getTransfer_fee
			reqValueList.add(requestDto.getEstimate_delivery_date() == null ? "" : requestDto.getEstimate_delivery_date()); // 58 estimate_delivery_date
			reqValueList.add(requestDto.getTransaction_initiation_date() == null ? "" : requestDto.getTransaction_initiation_date()); // 59 transaction_initiation_date
			reqValueList.add(requestDto.getCountry_providing_the_service() == null ? "" : requestDto.getCountry_providing_the_service()); // 60 country_providing_the_service
			reqValueList.add(requestDto.getLien_mark() == null ? "" : requestDto.getLien_mark()); // 61 lien_mark
			reqValueList.add(requestDto.getMaker() == null ? "" : requestDto.getMaker()); // 62 maker
			reqValueList.add(requestDto.getChecker() == null ? "" : requestDto.getChecker()); // 63 checker
			reqValueList.add(requestDto.getDeal_id() == null ? "" : requestDto.getDeal_id()); // 64 deal_id
			reqValueList.add(requestDto.getAml() == null ? "" : requestDto.getAml()); // 65 aml
			reqValueList.add(requestDto.getTransactional_limit_flag_exceed_flag() == null ? "" : requestDto.getTransactional_limit_flag_exceed_flag()); // 66 transactional_limit_flag_exceed_flag
			if("web".equalsIgnoreCase(requestDto.getChannel())) 
			{
				reqValueList.add("Online"); //67
			}
			else
			{
				reqValueList.add(requestDto.getChannel() == null ? "" : requestDto.getChannel()); //67
			}
			
			reqValueList.add(requestDto.getIpAddress() == null ? "" : requestDto.getIpAddress()); // 68 ip_address
			reqValueList.add(requestDto.getIp_City() == null ? "" : requestDto.getIp_City()); // 69 ip_City
			reqValueList.add(requestDto.getIp_State() == null ? "" : requestDto.getIp_State()); // 70 ip_state
			reqValueList.add(requestDto.getIp_Country() == null ? "" : requestDto.getIp_Country()); // 71 ip_country
			reqValueList.add(requestDto.getCust_mobile_no() == null ? "" : requestDto.getCust_mobile_no()); // 72 cust_mobile_no
			reqValueList.add(requestDto.getUser_type() == null ? "" : requestDto.getUser_type()); // 73 user_type 
     		reqValueList.add(formatToTwoDecimalPlaces(requestDto.getAvl_bal(),logname,requestDto.getGroupId(),apiname)); //74 avl_bal
			reqValueList.add(requestDto.getSucc_fail_Flg() == null ? "" : requestDto.getSucc_fail_Flg()); // 75 succ_fail_flg 
			reqValueList.add(requestDto.getPart_tran_type() == null ? "" : requestDto.getPart_tran_type()); // 76   
			reqValueList.add(requestDto.getError_Desc() == null ? "" : requestDto.getError_Desc()); // 77P
			reqValueList.add(requestDto.getEvent_date() == null ? "" : requestDto.getEvent_date()); // 78 event_date 
			reqValueList.add(requestDto.getDaily_limit() == null ? "" : requestDto.getDaily_limit()); // 79
			reqValueList.add(requestDto.getDevice_Id() == null ? "" : requestDto.getDevice_Id()); // 80 device_id 
			reqValueList.add(requestDto.getEvent_id() == null ? "" : requestDto.getEvent_id()); // 81 event_id	
			reqValueList.add(requestDto.getTxn_type() == null ? "" : requestDto.getTxn_type()); // 82 
			reqValueList.add(requestDto.getUser_id() == null ? "" : requestDto.getUser_id()); // 83 USER_ID
			reqValueList.add(requestDto.getAcct_open_date() == null ? "" : requestDto.getAcct_open_date()); // 84 ACCT_OPEN_DATE *
			reqValueList.add(requestDto.getError_code() == null ? "" : requestDto.getError_code()); // 85 ERROR_CODE
			reqValueList.add(requestDto.getCust_id() == null ? "" : requestDto.getCust_id()); // 86
			reqValueList.add(getRegFlagForTxn(recvRegisterDateStr,logname,requestDto.getGroupId(),apiname)); // 87 PAYEE_REG_FLAG ***
			reqValueList.add(requestDto.getRcre_time() == null ? "" : requestDto.getRcre_time()); // 88 rcre_time
			reqValueList.add(requestDto.getLongitude() == null ? "" : requestDto.getLongitude()); // 89 longitude 
			reqValueList.add(requestDto.getDistance() == null ? "" : requestDto.getDistance()); // 90 distance
			reqValueList.add(requestDto.getLatitude() == null ? "" : requestDto.getLatitude()); // 91 latitude
			reqValueList.add(requestDto.getAdd_entity1() == null ? "" : requestDto.getAdd_entity1()); // 92 add_entity1
			reqValueList.add(requestDto.getAdd_entity2() == null ? "" : requestDto.getAdd_entity2()); // 93 add_entity2
			reqValueList.add(requestDto.getAdd_entity3() == null ? "" : requestDto.getAdd_entity3()); // 94 add_entity3
			reqValueList.add(requestDto.getAdd_entity4() == null ? "" : requestDto.getAdd_entity4()); // 95 add_entity4
			reqValueList.add(requestDto.getAdd_entity5() == null ? "" : requestDto.getAdd_entity5()); // 96 add_entity5
			reqValueList.add(requestDto.getAdd_entity6() == null ? "" : requestDto.getAdd_entity6()); // 97 add_entity6
			reqValueList.add(requestDto.getAdd_entity7() == null ? "" : requestDto.getAdd_entity7()); // 98 add_entity7
			reqValueList.add(requestDto.getAdd_entity8() == null ? "" : requestDto.getAdd_entity8()); // 99 add_entity8
			reqValueList.add(requestDto.getAdd_entity9() == null ? "" : requestDto.getAdd_entity9()); // 100 add_entity9
			reqValueList.add(requestDto.getAdd_entity10() == null ? "" : requestDto.getAdd_entity10()); // 101 add_entity10
			
			Logger.log(" reqValueList check null value ::" + reqValueList, "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
		 
			Logger.log("\n getIntegrationDetails for frmPreventiveNftFableOutRemIntegration api " + apiname + " : " + api.toString(), "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			try
			{
				insertResult = intgCntrl.insertEquitasApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling frmPreventiveNftFableOutRemIntegration  tfData : " + insData, "EquitasIntegrations.java",logname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());	
				}
				
				Logger.log(" frmPreventiveNftFableOutRemIntegration Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res.trim());
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				
				Logger.log(" frmPreventiveNftFableOutRemIntegration  parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				respResult.put("preventive_status",res.trim());	
				
				String apiStatus = "S";
				
				// Update Account Fund  TransferData Integration data
				
				insData.add(""+insertResult);		//5
				insData.add(res.trim());			//6
				insData.add(apiStatus);				//7
				insData.add("");					//8 access_token			
				insData.add("");					//9 expires_in
				insData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				insData.add("");
				insData.add("");
				
				Logger.log("frmPreventiveNftFableOutRemIntegration  Before updateEquitasApiDetails insData : " + insData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				int updateResult = -1;
				try
				{
					updateResult = intgCntrl.updateEquitasApiDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling frmPreventiveNftFableOutRemIntegration : " + insData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				Logger.log("frmPreventiveNftFableOutRemIntegration  updateEquitasApiDetails updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
				
				// Update Account FundT ransferData end 
			}
			else
			{
				Logger.log("Error in frmPreventiveNftFableOutRemIntegration : "  + insData , "EquitasIntegrations.java", logname, null, Logger.DEBUG,requestDto.getGroupId());
			}
			
		}
	
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("frmPreventiveNftFableOutRemIntegration  respResult :" + respResult,"EquitasIntegrations.java",logname, null, Logger.INFO,requestDto.getGroupId());
		
		return respResult;	 
	}
	
	//LRS TCS 
	
	public HashMap<String, String> getLrsTcsIntegration(EquitasIntegrationRequestDTO requestDto) 
	{
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		String apiName			= "LRS_TCS_API";
		String groupId			= requestDto.getGroupId() == null ? "" : requestDto.getGroupId();
		String logname		 	= apiName+"_EquitasIntegrations";
		String userAgent = "";
		
		
		LocalDate currentDateformate = LocalDate.now();

		DateTimeFormatter formatter_yyyymmdd = DateTimeFormatter.ofPattern("yyyyMMdd");
        String yyyymmdd = currentDateformate.format(formatter_yyyymmdd);
        
        DateTimeFormatter formatter_ddMMyyyy = DateTimeFormatter.ofPattern("ddMMyyyy");
        String ddMMyyyy = currentDateformate.format(formatter_ddMMyyyy);

        Logger.log("yyyymmdd  ::"+yyyymmdd, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
        Logger.log("ddMMyyyy  ::"+ddMMyyyy, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		 
		Logger.log("Inside getLrsTcsIntegration custData :"+requestDto.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);

		APIHandler api = new APIHandler(groupId,apiName);

		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");			
			api.setPostQueryParamFlag(false);
			
			try
			{
				HashMap<String,String> tokenMap = (HashMap<String, String>) getAccessToken(requestDto,logname);
				
				if(null != tokenMap && tokenMap.size() > 0)
					requestDto.setAccessToken(tokenMap.containsKey("access_token") ? ((String)tokenMap.get("access_token") == null ? "" : (String)tokenMap.get("access_token")) : "");
			}
			catch(Throwable t)
			{	
				Logger.log("4012 Error in calling method getAccessToken", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
		
			IntegrationsController intgCntrl = new IntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "",connectionTimeOut = "",branchId="",token = "", channel ="", serviceCode ="", user_Id ="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
				Logger.log("Api getLrsTcsIntegration Integration properties not propMap  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("4016 Error in  getApiPropDetails()  ", "EquitasIntegrations.java",logname, t, Logger.CRITICAL,groupId);
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			 = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	 = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				channel 			 = propMap.get("channel") == null ? "" : propMap.get("channel");
				serviceCode 		 = propMap.get("serviceCode") == null ? "" : propMap.get("serviceCode");
				user_Id 			 = propMap.get("userId") == null ? "" : propMap.get("userId");
				userAgent 			 = propMap.get("userAgent") == null ? "" : propMap.get("userAgent");
			}
			else
			{
				Logger.log("Api getLrsTcsIntegration Integration properties not found  ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			
			Logger.log("\n  propMap "+ propMap, "EquitasIntegrations.java", logname, null, Logger.INFO,groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("Charset", "UTF-8");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();			
			
			reqValueList.add(""); //0
			reqValueList.add(""); //1
			reqValueList.add(""); //2
			reqValueList.add(""); //3
			reqValueList.add(yyyymmdd); //Local Date 4
			reqValueList.add(requestDto.getExternalReferenceId() == null ? "" : requestDto.getExternalReferenceId()); //5
			reqValueList.add(""); //6
			reqValueList.add(""); //7
			reqValueList.add(yyyymmdd); //Posting Date 8
			reqValueList.add(yyyymmdd); //Value Date 9
			reqValueList.add(""); //10
			reqValueList.add(""); //11
			reqValueList.add(channel); //12
			reqValueList.add(user_Id);  //13
			reqValueList.add(serviceCode); //14
			reqValueList.add(""); //15
			reqValueList.add(""); //16
			reqValueList.add(""); //17
			reqValueList.add(""); //18
			reqValueList.add(""); //19
			reqValueList.add(""); //20
			reqValueList.add(""); //21
			reqValueList.add(""); //22
			reqValueList.add(""); //23
			reqValueList.add(""); //24
			reqValueList.add(""); //25
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId()); //26
			reqValueList.add(requestDto.getRefCustItNum() == null ? "" : requestDto.getRefCustItNum()); //27
			reqValueList.add(requestDto.getTxnAmount() == null ? "" : requestDto.getTxnAmount()); //28
			reqValueList.add(requestDto.getTcnCcy() == null ? "" : requestDto.getTcnCcy()); //29
			reqValueList.add(ddMMyyyy); //30
			reqValueList.add(requestDto.getCustDeclaredAmtINR() == null ? "" : requestDto.getCustDeclaredAmtINR()); //31
			reqValueList.add(requestDto.getCodPurpose() == null ? "" : requestDto.getCodPurpose()); //32
			reqValueList.add(requestDto.getSource_of_fund() == null ? "" : requestDto.getSource_of_fund()); //33
			reqValueList.add(requestDto.getMccCode() == null ? "" : requestDto.getMccCode()); //34
			reqValueList.add(requestDto.getTxnAmountINR() == null ? "" : requestDto.getTxnAmountINR()); //35

			Logger.log("Check reqValueList :" + reqValueList, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			api.setReqValueList(reqValueList);			
			
			Logger.log("getLrsTcsIntegration Integration getIntegrationDetails() :" + api.toString()+":", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table  
			
			EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
			
			// insert integration Experian data 
			ArrayList<String> customerData = new ArrayList<String>();
			
			customerData.add(requestDto.getGroupId());	//0 groupId
			customerData.add(requestDto.getUserId());	//1 userId
			customerData.add(apiName);					//2 apiName
			customerData.add(api.getRequestBody());		//3 request
			customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
			
			Logger.log("Before  getLrsTcsIntegration ::" + api.getRequestBody()+": ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertEquitasApiDetails(customerData);
				
				Logger.log("After getLrsTcsIntegration insertResult :" + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insert getLrsTcsIntegration", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("After getLrsTcsIntegration  insertResult : " + insertResult, "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag  : " + api.getStopFlag(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("After Integration executeApi response() : " + res , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				resultHM = trjsonp.readJSONRequestData(reqData);
				try 
				{
					reqData = new ArrayList<String>();
					reqData.add(resultHM.get("transactionStatus"));
					Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
					resultHM.putAll(responseHmNew);
					
				} 
				catch (Exception e) 
				{
					Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);	
				}
				
				Logger.log("getLrsTcsIntegration Integration parseIMPSResponse resultHM : " + resultHM , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				
				String status = resultHM.get("status") == null ? "" : resultHM.get("status");
				
				respResult.put("isOverriden",resultHM.get("isOverriden") == null ? "" : resultHM.get("isOverriden"));
				respResult.put("spReturnValue",resultHM.get("spReturnValue") == null ? "" : resultHM.get("spReturnValue"));
				respResult.put("externalReferenceNo",resultHM.get("externalReferenceNo") == null ? "" : resultHM.get("externalReferenceNo"));
				respResult.put("isServiceChargeApplied",resultHM.get("isServiceChargeApplied") == null ? "" : resultHM.get("isServiceChargeApplied"));
				respResult.put("status",resultHM.get("status") == null ? "" : resultHM.get("status"));
				respResult.put("FCYHangeHandlingApplied",resultHM.get("FCYHangeHandlingApplied") == null ? "" : resultHM.get("FCYHangeHandlingApplied"));
				respResult.put("replyCode",resultHM.get("replyCode") == null ? "" : resultHM.get("replyCode"));
				respResult.put("postingDate",resultHM.get("postingDate") == null ? "" : resultHM.get("postingDate"));
				respResult.put("custID",resultHM.get("custID") == null ? "" : resultHM.get("custID"));
				respResult.put("refCustItNum",resultHM.get("refCustItNum") == null ? "" : resultHM.get("refCustItNum"));
				respResult.put("datRequest",resultHM.get("datRequest") == null ? "" : resultHM.get("datRequest"));
				respResult.put("txnAmount",resultHM.get("txnAmount") == null ? "" : resultHM.get("txnAmount"));
				respResult.put("tcnCcy",resultHM.get("tcnCcy") == null ? "" : resultHM.get("tcnCcy"));
				respResult.put("tcsApplicability",resultHM.get("tcsApplicability") == null ? "" : resultHM.get("tcsApplicability"));
				//respResult.put("tcsAmountINR",resultHM.get("tcsAmountINR") == null ? "" : resultHM.get("tcsAmountINR"));
				respResult.put("tcsAmountINR", resultHM.get("tcsAmountINR") == null ? "" : customRound(resultHM.get("tcsAmountINR").toString()));
				respResult.put("tcsRate",resultHM.get("tcsRate") == null ? "" : resultHM.get("tcsRate"));
				respResult.put("tcsUtilisedAmountINR",resultHM.get("tcsUtilisedAmountINR") == null ? "" : resultHM.get("tcsUtilisedAmountINR"));
				respResult.put("tcsUtilisedAmountUSD",resultHM.get("tcsUtilisedAmountUSD") == null ? "" : resultHM.get("tcsUtilisedAmountUSD"));
				respResult.put("lrsUtilisedAmountUSD",resultHM.get("lrsUtilisedAmountUSD") == null ? "" : resultHM.get("lrsUtilisedAmountUSD"));
				respResult.put("lrsThreshold",resultHM.get("lrsThreshold") == null ? "" : resultHM.get("lrsThreshold"));
				respResult.put("lrstxnStatus",resultHM.get("lrstxnStatus") == null ? "" : resultHM.get("lrstxnStatus"));
				
				Logger.log("getLrsTcsIntegration parseIMPSResponse  resultHM :: " + resultHM.get("customerDetails") , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				
				String apiStatus="F";
				if(null != respResult && !"".equals(respResult))
				{
					try 
					{
						if("Success".equals(status)) {
							apiStatus = "S";
						} else {
							apiStatus = "F";
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing getLrsTcsIntegration  response", "EquitasIntegrations.java", logname, t, Logger.CRITICAL,groupId);
					}
				} else {
					apiStatus = "F";
				}
				
				
				respResult.put("apiStatus", apiStatus.trim());
				
				// update  Integration data
				
				customerData.add(""+insertResult);		//5
				customerData.add(res.trim());			//6
				customerData.add(apiStatus);			//7
				customerData.add("");					//8 access_token			
				customerData.add("");					//9 expires_in
				customerData.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());					//10 customerId		
				customerData.add("");
				customerData.add("");
				
				Logger.log(" Integration Before updategetLrsTcs customerData : " + customerData.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				int updateResult = -1;
				try
				{
						updateResult = integContrl.updateEquitasApiDetails(customerData);
						
						Logger.log("  Integration after updateCustomerSearchDetails customerData : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCustomerSearchDetails : " + customerData, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" Integration getLrsTcsIntegration updateResult : " + updateResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
				
				// update updateCustomerSearchDetails Integration data end
			}
			else
			{
				Logger.log("Error in getLrsTcsIntegration : "  + customerData , "EquitasIntegrations.java", "Customer_360_Integrations", null, Logger.DEBUG,groupId);
			}
		}
		else
		{
			Logger.log("getLrsTcsIntegration Integration is stopped due to issues " + api.toString() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		}	
		
		Logger.log(" getLrsTcsIntegration Integration respResult : " + respResult , "EquitasIntegrations.java", logname, null, Logger.DEBUG,groupId);
		
		return respResult;
	}
	
	public static String customRound(String num) {

	    if (!num.contains(".")) {

	        return String.format("%.2f", Double.parseDouble(num));

	    }
	 
	    String[] parts = num.split("\\.");

	    if (parts[1].length() <= 2) {

	        return String.format("%.2f", Double.parseDouble(num));

	    }
	 
	    double no = Double.parseDouble(num);

	    int third = (int)(no * 1000) % 10;   // third decimal digit
	 
	    double result;
	 
	    if (third <= 5) {

	        // Lower limit .01 down

	        result = Math.floor(no * 100) / 100;

	    } else {

	        // Upper limit .02 up

	        result = Math.ceil(no * 100) / 100;

	    }
	 
	    return String.format("%.2f", result);

	}

	 
 
	 public static String getRegFlagForTxn(String dateStr, String logname, String groupId, String frmType) {
	        try {
	            DateTimeFormatter formatter = new DateTimeFormatterBuilder()
	                .appendPattern("yyyy-MM-dd HH:mm:ss")
	                .optionalStart()
	                .appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true)
	                .optionalEnd()
	                .toFormatter();

	            LocalDateTime parsedDate = LocalDateTime.parse(dateStr, formatter);
	            return Duration.between(parsedDate, LocalDateTime.now()).toHours() > 24 ? "OLD" : "NEW";
	        } catch (Exception e) {
                Logger.log("Error while calling recvRegisterDateStr from :: "+ frmType, "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
	            return "INVALID";
	        }
	    }
	  
	    public static String getFullName(String firstName, String middleName, String lastName) {
	        StringBuilder fullName = new StringBuilder();

	        if (firstName != null && !firstName.trim().isEmpty()) {
	            fullName.append(firstName.trim()).append(" ");
	        }
	        if (middleName != null && !middleName.trim().isEmpty()) {
	            fullName.append(middleName.trim()).append(" ");
	        }
	        if (lastName != null && !lastName.trim().isEmpty()) {
	            fullName.append(lastName.trim());
	        }

	        return fullName.toString().trim();
	    }
	    public static String formatToTwoDecimalPlaces(
	            String value, String logname, String groupId, String frmType) {

	        if (value == null || value.trim().isEmpty()) {
	            return "0.00";  
	        }

	        try {
	            BigDecimal bigDecimal = new BigDecimal(value);
	            return bigDecimal.setScale(2, RoundingMode.DOWN).toString();
	        } catch (Exception e) {
	            Logger.log("Invalid numeric value: " + value + " Source: " + frmType,
	                       "EquitasIntegrations.java", logname, e, Logger.CRITICAL, groupId);
	            return "0.00";
	        }
	    }

	   
	    private static final DateTimeFormatter FLEXIBLE_FORMATTER =
	            new DateTimeFormatterBuilder()
	                    .appendPattern("yyyy-MM-dd")
	                    .optionalStart().appendLiteral('T').optionalEnd()
	                    .optionalStart().appendLiteral(' ').optionalEnd()
	                    .appendPattern("HH:mm:ss")
	                    .optionalStart()
	                    .appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true)
	                    .optionalEnd()
	                    .toFormatter();

	
}
