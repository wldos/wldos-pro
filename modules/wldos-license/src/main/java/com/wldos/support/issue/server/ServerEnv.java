/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the AGPL or a commercial license.
 * For AGPL see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos.support.issue.server;

import com.wldos.support.issue.IssueConstants;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;

/**
 * license环境变量。
 *
 * @author 树悉猿
 * @date 2022/1/24
 * @version 1.0
 */
@RefreshScope
public class ServerEnv {
	/* 以下信息应该封装在发行版jar中和license中，保证实际产品与部署的license一致 */

	/** 许可主域名 */
	@Value("${wldos_platform_domain:wldos.com}")
	String domain;

	/** 组织单位名 */
	@Value("${license.orgName:wldos.com}")
	String orgName;

	/** 产品名称 */
	@Value("${license.prodName:WLDOS平台}")
	String prodName;

	/** 产品版本 */
	@Value("${wldos.edition:" + IssueConstants.DEFAULT_VERSION + "}")
	String edition;

	/** 产品版本号 */
	@Value("${wldos.version:v1.0.0}")
	String version;

	@Value("${license.publicAlias:publicCert}")
	String publicAlias;

	/** 公钥库密码，为了方便客户端部署，私钥密码keypass也是这个 */
	@Value("${license.storePass:wldos2046!ygvbnh}")
	String storePass;

	@Value("${license.licensePath:/wldos.lic}")
	String licensePath;

	@Value("${license.publicKeysStorePath:/publicCerts.keystore}")
	String publicKeysStorePath;

	// 以下私钥参数，应该独立到server端
	@Value("${license.privateAlias:privateKey}")
	String privateAlias;

	@Value("${license.privateKeysStorePath:/privateKeys.keystore}")
	String privateKeysStorePath;
}