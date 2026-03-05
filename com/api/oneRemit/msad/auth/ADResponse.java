package com.api.oneRemit.msad.auth;

/**
 * Generic AD Response. Can be cast to either SuccessResponse or ErrorResponse depending upon code()
 * @author arfat.chaus
 *
 */
public interface ADResponse {
	/**
	 * @return 200 or 400 as success or failure respectively
	 */
	public int code();
}
