/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the AGPL or a commercial license.
 * For AGPL see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos.support.issue.server;

import java.io.File;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.prefs.Preferences;

import javax.security.auth.x500.X500Principal;

import com.wldos.common.res.ResultJson;
import com.wldos.support.issue.config.IssueConfig;
import com.wldos.support.issue.config.KeyStoreConfig;
import com.wldos.support.issue.vo.VerifyInfo;
import de.schlichtherle.license.CipherParam;
import de.schlichtherle.license.DefaultCipherParam;
import de.schlichtherle.license.DefaultLicenseParam;
import de.schlichtherle.license.KeyStoreParam;
import de.schlichtherle.license.LicenseContent;
import de.schlichtherle.license.LicenseCreator;
import de.schlichtherle.license.LicenseManager;
import de.schlichtherle.license.LicenseParam;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * license生成器。
 *
 * @author 树悉猿
 * @date 2022/1/24
 * @version 1.0
 */
@RefreshScope
@Slf4j
@Component
public class LicenseGen {

	/**
	 * RFC 2253:
	 * CN      commonName	公用名：被授权的站点、组织或个人
	 * L       localityName 城市名
	 * ST      stateOrProvinceName 州或省名
	 * O       organizationName 被授权的组织名
	 * OU      organizationalUnitName 被授权的单位名
	 * C       countryName 国家名
	 * STREET  streetAddress 街道
	 * DC      domainComponent 域组件
	 * UID     userid 用户id
	 */
	private final static X500Principal ISSUER = new X500Principal("CN=wldos.com, OU=wldos.com, O=元悉科技, L=JN, ST=SD, C=CN");

	// 以下私钥参数，应该独立到server端
	@Value("${license.privateAlias:privateKey}")
	String privateAlias;

	@Value("${license.privateKeysStorePath:/privateKeys.keystore}")
	String privateKeysStorePath;

	/**
	 * 生成License证书
	 * 1.生成license同时，也把3个加密类执行AES加密，密钥为license文件，输出目录同lic，名称定义见自定义classLoader注释,4个文件紧密联系，同时验证器中固化aop启动类和自定义classLoader的字节码签名
	 * @return boolean
	 */
	public boolean generateLicense(IssueConfig param) {
		try {
			LicenseManager licenseManager = new LicenseTool(initLicenseParam(param));

			LicenseContent licenseContent = initLicenseContent(param);

			licenseManager.store(licenseContent, new File(param.getLicensePath()));

			return true;
		}
		catch (Exception e) {
			log.error(MessageFormat.format("证书生成失败：{0}", param), e);
			return false;
		}
	}

	public boolean genLicense(IssueConfig param) {
		try {
			LicenseManager licenseManager = new LicenseTool(initLicenseParam(param));

			LicenseContent licenseContent = initLicenseContent(param);

			licenseManager.store(licenseContent, new File(param.getLicensePath()));

			return true;
		}
		catch (Exception e) {
			log.error(MessageFormat.format("证书生成失败：{0}", param), e);
			return false;
		}
	}

	/**
	 * 初始化证书生成参数
	 *
	 * @return de.schlichtherle.license.LicenseParam
	 */
	private LicenseParam initLicenseParam(IssueConfig param) {
		Preferences preferences = Preferences.userNodeForPackage(LicenseCreator.class);

		// 为用户创建许可证时，对证书内容加密的密码（暗号）
		CipherParam cipherParam = new DefaultCipherParam(param.getKeyPass());

		KeyStoreParam privateStoreParam = new KeyStoreConfig(LicenseCreator.class
				, this.privateKeysStorePath // 使用本地配置的相对资源路径
				, this.privateAlias
				, param.getStorePass()
				, param.getKeyPass());

		return new DefaultLicenseParam(param.getSubject()
				, preferences
				, privateStoreParam
				, cipherParam);
	}


	/**
	 * 设置证书生成正文信息
	 *
	 * @return de.schlichtherle.license.LicenseContent
	 */
	private LicenseContent initLicenseContent(IssueConfig param) {
		LicenseContent licenseContent = new LicenseContent();
		VerifyInfo softInfo = param.getLicenseVerifyInfo(); // 取出被授权系统和服务器的待授权信息
		X500Principal holder = new X500Principal("CN=" + softInfo.getProdName() + ", OU=" + softInfo.getOrgName() + ", O=" + softInfo.getOrgName() + ", C=CN");
		licenseContent.setHolder(holder);
		licenseContent.setIssuer(ISSUER);

		licenseContent.setSubject(param.getSubject());
		licenseContent.setIssued(param.getIssuedTime());
		licenseContent.setNotBefore(param.getIssuedTime());
		licenseContent.setNotAfter(param.getExpiryTime());
		licenseContent.setConsumerType(param.getConsumerType());
		licenseContent.setConsumerAmount(param.getConsumerAmount());
		licenseContent.setInfo(param.getDescription());

		//扩展校验服务器硬件信息、授权信息（用户组织、产品名称、产品版本等）
		licenseContent.setExtra(softInfo);

		return licenseContent;
	}

	/*
		 "keyPass": "wldos2046!ygvbnh", // 私钥密码，必须手动输入
		"licensePath": "C:/ideaspace/wldos/wldos-kpaycms/src/main/resources/wldos.lic", // 应配置固定的绝对路径
		"privateAlias": "privateKey", // 使用本地参数
		"privateKeysStorePath": "C:/ideaspace/wldos/wldos-framework/src/main/resources/privateKeys.keystore", // 使用本地参数
		"storePass": "wldosyyds2046!`", // 私钥密钥库口令，必须手动输入
	 */
	public static void main(String[] args) {
		LicenseGen gen = new LicenseGen();
		ResultJson resJson = new ResultJson();
		// 私钥密码，必须手动输入
		String keyPass = "wldos2046!ygvbnh";
		// 应配置固定的绝对路径
		String licensePath = "C:/ideaspace/wldos/modules/license/src/main/resources/free/test.lic";
		// 使用本地参数
		String privateAlias = "privateKey";
		// 使用本地参数
		String privateKeysStorePath = "C:/ideaspace/wldos/license/src/main/resources/privateKeys.keystore";
		String storePass = "wldosyyds2046!`"; // 私钥密钥库口令，必须手动输入
		String expiryTime = "2123-03-01 23:28:59";

		// 用户服务器硬件信息 + 产品采购合同信息
		String[] ipAddress = { "192.168.1.23", "192.168.52.1", "192.168.203.1" };
		String[] macAddress = { "60-67-20-E8-0F-DC" };
		String cpuSerial = "BFEBFBFF000206A7";
		String mainBoardSerial = "1ZKBX27S2FM";
		String domain = "wldos.com";
		String orgName = "山东元悉智能科技有限公司";
		String prodName = "WLDOS云应用支撑平台";
		String edition = "Ultimate";
		String version = "v1.9.0";

		VerifyInfo verifyInfo = VerifyInfo.of(Arrays.asList(ipAddress), Arrays.asList(macAddress), cpuSerial, mainBoardSerial, domain, orgName, prodName, edition, version);

		IssueConfig config = IssueConfig.of(expiryTime, licensePath, privateAlias, privateKeysStorePath,
				keyPass, storePass, verifyInfo);

		String json = resJson.toJson(config, false);
		System.out.println("param==" + json);
		boolean suc = gen.genLicense(config);
		if (suc)
			System.out.println("生成license成功");
	}
}