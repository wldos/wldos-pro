/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the AGPL or a commercial license.
 * For AGPL see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos.support.issue.config;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.wldos.common.utils.DateUtils;
import com.wldos.support.issue.IssueConstants;
import com.wldos.support.issue.vo.VerifyInfo;

/**
 * 生成license的相关配置。
 *
 * @author 树悉猿
 * @date 2022/1/24
 * @version 1.0
 */
public class IssueConfig implements Serializable {
	/** 证书subject */
	private String subject = IssueConstants.SUBJECT_WLDOS;

	/** 密钥别称 */
	private String privateAlias;

	/** 密钥密码（需要妥善保管，不能让使用者知道） */
	private String keyPass;

	/** 访问秘钥库的密码 */
	private String storePass;

	/** 证书生成路径 */
	private String licensePath;

	/** 密钥库存储路径 */
	private String privateKeysStorePath;

	/** 证书生效时间 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date issuedTime = new Date();

	/** 证书失效时间 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date expiryTime;

	/** 用户类型 */
	private String consumerType = "user";

	/** 用户数量 */
	private Integer consumerAmount = 1;

	/** 描述信息 */
	private String description = "";

	/** 额外的服务器硬件校验信息以及授权信息（用户组织名称、产品名称、版本信息） */
	private VerifyInfo licenseVerifyInfo;

	public IssueConfig() {
		// ignore
	}

	private IssueConfig(Date expiryTime, String licensePath, String privateAlias, String privateKeysStorePath,
			String keyPass, String storePass, VerifyInfo licenseVerifyInfo) {
		this.expiryTime = expiryTime;
		this.licensePath = licensePath;
		this.privateAlias = privateAlias;
		this.privateKeysStorePath = privateKeysStorePath;
		this.keyPass = keyPass;
		this.storePass = storePass;
		this.licenseVerifyInfo = licenseVerifyInfo;
	}

	/**
	 * 通过必选参数创建license配置实例
	 *
	 * @param expiryTime 到期时间，格式如：2123-03-01 23:28:59
	 * @param licensePath 证书文件完整路径名，应统一设置本地托管的路径目录
	 * @param privateAlias 私钥别名，使用本地参数，本地托管
	 * @param privateKeysStorePath 私钥文件存储完整路径名，使用本地参数，本地托管
	 * @param keyPass 密钥密码（绝密），必须手动输入
	 * @param storePass 密钥库密码，必须手动输入
	 * @param licenseVerifyInfo 证书验证信息
	 * @return 证书配置实例
	 */
	public static IssueConfig of(String expiryTime, String licensePath, String privateAlias, String privateKeysStorePath,
			String keyPass, String storePass, VerifyInfo licenseVerifyInfo) {
		return new IssueConfig(DateUtils.parse(expiryTime), licensePath, privateAlias, privateKeysStorePath, keyPass, storePass, licenseVerifyInfo);
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getPrivateAlias() {
		return privateAlias;
	}

	public void setPrivateAlias(String privateAlias) {
		this.privateAlias = privateAlias;
	}

	public String getKeyPass() {
		return keyPass;
	}

	public void setKeyPass(String keyPass) {
		this.keyPass = keyPass;
	}

	public String getStorePass() {
		return storePass;
	}

	public void setStorePass(String storePass) {
		this.storePass = storePass;
	}

	public String getLicensePath() {
		return licensePath;
	}

	public void setLicensePath(String licensePath) {
		this.licensePath = licensePath;
	}

	public String getPrivateKeysStorePath() {
		return privateKeysStorePath;
	}

	public void setPrivateKeysStorePath(String privateKeysStorePath) {
		this.privateKeysStorePath = privateKeysStorePath;
	}

	public Date getIssuedTime() {
		return issuedTime;
	}

	public void setIssuedTime(Date issuedTime) {
		this.issuedTime = issuedTime;
	}

	public Date getExpiryTime() {
		return expiryTime;
	}

	public void setExpiryTime(Date expiryTime) {
		this.expiryTime = expiryTime;
	}

	public String getConsumerType() {
		return consumerType;
	}

	public void setConsumerType(String consumerType) {
		this.consumerType = consumerType;
	}

	public Integer getConsumerAmount() {
		return consumerAmount;
	}

	public void setConsumerAmount(Integer consumerAmount) {
		this.consumerAmount = consumerAmount;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public VerifyInfo getLicenseVerifyInfo() {
		return licenseVerifyInfo;
	}

	public void setLicenseVerifyInfo(VerifyInfo licenseVerifyInfo) {
		this.licenseVerifyInfo = licenseVerifyInfo;
	}
}
