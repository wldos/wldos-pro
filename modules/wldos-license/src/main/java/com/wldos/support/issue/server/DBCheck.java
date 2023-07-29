/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the Apache License Version 2.0 or a commercial license.
 * For Apache License Version 2.0 see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos.support.issue.server;

import java.util.List;
import java.util.Map;

import com.wldos.base.NoRepoService;
import com.wldos.common.utils.ObjectUtils;
import de.schlichtherle.license.LicenseContentException;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 通过数据库检查临界点, 用于生成license后的验证。
 *
 * @author 树悉猿
 * @date 2022/1/27
 * @version 1.0
 */
@Component
public class DBCheck extends NoRepoService {

	private final JdbcTemplate jdbcTemplate;

	public DBCheck(NamedParameterJdbcTemplate namedParamJdbcTemplate) {
		this.jdbcTemplate = namedParamJdbcTemplate.getJdbcTemplate();
	}

	public int queryOnlineUserNum() {
		return this.jwtTool.takTokenRec().size();
	}

	public int queryUserSum() throws LicenseContentException {
		try {
			String sql = "select count(1) as total from wo_user";
			List<Map<String, Object>> sum = this.jdbcTemplate.queryForList(sql);

			return Integer.parseInt(ObjectUtils.string(sum.get(0).get("total")));
		}
		catch (Exception e) {
			throw new LicenseContentException("用户许可检查无效！");
		}
	}

	public int queryDomainSum() throws LicenseContentException {
		try {
			String sql = "select count(1) from wo_domain d where d.is_valid='1'";
			List<Map<String, Object>> sum = this.jdbcTemplate.queryForList(sql);

			return Integer.parseInt(ObjectUtils.string(sum.get(0).get("total")));
		}
		catch (Exception e) {
			throw new LicenseContentException("域许可检查无效！");
		}
	}

	public int queryComSum() throws LicenseContentException {
		try {
			String sql = "select count(1) from wo_company c where c.is_valid='1'";
			List<Map<String, Object>> sum = this.jdbcTemplate.queryForList(sql);

			return Integer.parseInt(ObjectUtils.string(sum.get(0).get("total")));
		}
		catch (Exception e) {
			throw new LicenseContentException("租户许可检查无效！");
		}
	}
}