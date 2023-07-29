/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the AGPL or a commercial license.
 * For AGPL see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos.support.issue.server;

import java.util.Date;

import de.schlichtherle.license.LicenseContent;
import de.schlichtherle.license.LicenseContentException;
import de.schlichtherle.license.LicenseManager;
import de.schlichtherle.license.LicenseNotary;
import de.schlichtherle.license.LicenseParam;
import de.schlichtherle.xml.GenericCertificate;
import lombok.extern.slf4j.Slf4j;

/**
 * license管理工具类。
 *
 * @author 树悉猿
 * @date 2022/1/24
 * @version 1.0
 */
@Slf4j
public class LicenseTool extends LicenseManager {
	/**
	 * XML编码
	 */
	private static final String XML_CHARSET = "UTF-8";

	/**
	 * 默认BUF SIZE
	 */
	private static final int DEFAULT_BUF_SIZE = 8 * 1024;

	/**
	 * 初始化license生成输入参数和实际软硬件信息，作为生成license后的校验。
	 *
	 * @param param license生成时的输入参数
	 */
	public LicenseTool(LicenseParam param) {
		super(param);
	}

	@Override
	protected synchronized byte[] create(
			LicenseContent content,
			LicenseNotary notary)
			throws Exception {
		initialize(content);
		this.validateCreate(content);
		final GenericCertificate certificate = notary.sign(content);
		return getPrivacyGuard().cert2key(certificate);
	}

	/**
	 * 校验生成证书的必要参数信息
	 *
	 * @param content 证书正文
	 */
	protected synchronized void validateCreate(final LicenseContent content)
			throws LicenseContentException {

		final Date now = new Date();
		final Date notBefore = content.getNotBefore();
		final Date notAfter = content.getNotAfter();
		if (null != notAfter && now.after(notAfter)) {
			throw new LicenseContentException("证书失效时间不能早于当前时间");
		}
		if (null != notBefore && null != notAfter && notAfter.before(notBefore)) {
			throw new LicenseContentException("证书生效时间不能晚于证书失效时间");
		}
		final String consumerType = content.getConsumerType();
		if (null == consumerType) {
			throw new LicenseContentException("用户类型不能为空");
		}
	}

	/**
	 * 覆写validate方法，增加IP地址、Mac地址等其他信息校验
	 *
	 * @param content LicenseContent
	 */
	protected synchronized void validate(final LicenseContent content)
			throws LicenseContentException {
		// 生产license时，不需要执行验证操作，真正的验证在被授权客户端
	}
}