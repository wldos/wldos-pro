/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the AGPL or a commercial license.
 * For AGPL see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos.support.issue.server;

import java.util.HashMap;
import java.util.Map;

import com.wldos.support.issue.config.IssueConfig;
import com.wldos.support.issue.vo.VerifyInfo;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * WLDOS官方生产系统license管理controller。
 *
 * @author 树悉猿
 * @date 2022/1/24
 * @version 1.0
 */
@RestController
@RequestMapping("license")
public class LicenseController {

	private final LicenseGen licenseCreator;

	public LicenseController(LicenseGen licenseCreator) {
		this.licenseCreator = licenseCreator;
	}

	/*
		"keyPass": "wldos2046!ygvbnh", // 私钥密码，必须手动输入
		"licensePath": "C:/ideaspace/wldos/modules/license/src/main/resources/free/wldos.lic", // 应配置固定的绝对路径
		"privateAlias": "privateKey", // 使用本地参数
		"privateKeysStorePath": "C:/ideaspace/wldos/modules/license/src/main/resources/privateKeys.keystore", // 使用本地参数
		"storePass": "wldosyyds2046!`", // 私钥密钥库口令，必须手动输入
	"subject": "wldos-user", // 必须是这个主题，如果其他主题，需要重写父类的校验逻辑（或者去掉super.invalidate）
    "licenseVerifyInfo": { // 该信息由用户server发送 用户服务器硬件信息 + 产品采购合同信息
	免费版
	{
		"consumerAmount": 1,
		"consumerType": "user",
		"description": "wldos license for user",
		"expiryTime": "2122-01-29 12:59:59",
		"issuedTime": "2021-03-26 00:00:00",
		"keyPass": "wldos2046!ygvbnh",
		"licensePath": "C:/ideaspace/wldos/modules/license/src/main/resources/free/wldos.lic",
		"privateAlias": "privateKey",
		"privateKeysStorePath": "C:/ideaspace/wldos/modules/license/src/main/resources/privateKeys.keystore",
		"storePass": "wldosyyds2046!`",
		"subject": "wldos-user",
		"licenseVerifyInfo": {
			"cpuSerial": "BFEBFBFF000206A7",
			"ipAddress": [
				"192.168.1.23",
				"192.168.52.1",
				"192.168.203.1"
			],
			"macAddress": [
				"60-67-20-E8-0F-DC",
				"00-50-56-C0-00-08",
				"00-50-56-C0-00-01"
			],
			"mainBoardSerial": "1ZKBX27S2FM",
			"domain": "wldos.com",
			"orgName": "开源用户",
			"prodName": "WLDOS云应用支撑平台",
			"edition": "Free",
			"version": "v1.5.0"
		}
	}

	生产环境旗舰版：
	{
    "consumerAmount": 1,
    "consumerType": "user",
    "description": "wldos license for user",
    "expiryTime": "2123-03-01 23:28:59",
    "issuedTime": "2021-03-26 00:00:00",
    "keyPass": "wldos2046!ygvbnh",
    "licensePath": "C:/ideaspace/wldos/modules/license/src/main/resources/self/wldos.lic",
    "privateAlias": "privateKey",
    "privateKeysStorePath": "C:/ideaspace/wldos/modules/license/src/main/resources/privateKeys.keystore",
    "storePass": "wldosyyds2046!`",
    "subject": "wldos-user",
    "licenseVerifyInfo": {
        "cpuSerial": " A9060300FFFBEBBF",
        "ipAddress": [
            "192.168.1.14"
        ],
        "macAddress": [
            "3c-a8-2a-a0-d8-90"
        ],
        "mainBoardSerial": "6CU541X2FP",
        "domain": "wldos.com",
        "orgName": "山东元悉智能科技有限公司",
        "prodName": "WLDOS云应用支撑平台",
        "edition": "Ultimate",
        "version": "v1.5.0"
    }
}
	 */

	/**
	 * 根据完整json生成证书，用于自由填写信息在线生成license(必须是超级管理员权限)
	 * 先用上面的方法获取json格式的请求参数，再用用户的信息更新json作为请求参数请求该方法获取license，给用户license.lic和publicCerts.keystore部署
	 *
	 * @return java.util.Map<java.lang.String, java.lang.Object>
	 */
	@PostMapping(value = "/gen")
	public Map<String, Object> genLicense(@RequestBody() IssueConfig param) {
		Map<String, Object> resultMap = new HashMap<>(2);
		// 调用生成证书
		boolean result = licenseCreator.generateLicense(param);
		if (result) {
			resultMap.put("result", "ok");
			resultMap.put("msg", param);
		}
		else {
			resultMap.put("result", "error");
			resultMap.put("msg", "证书文件生成失败！");
		}

		return resultMap;
	}

	/**
	 * 在线申请许可证
	 * 1.用户通过授权注册页面申请许可证（默认社区版），提交其server硬件信息（系统抓取）和商业授权信息（产品、组织、版本等信息）；
	 * 2.wldos生产sever部署本api响应提交，把用户提交的信息作为license验证信息连同约定信息在生产端存储到license信息表，返回传输成功；
	 * 3.系统管理员在许可证申请管理页面审核通过后，系统使用上述信息创建许可证，并关联许可证文件相对地址到license信息表；
	 * 4.用户在注册申请页面查看申请状态为成功，安装许可证，下载许可证到本地server替换社区版license，许可证升级完成。
	 *
	 * 其中，1、4在系统管理侧实现（在用户系统管理侧链接菜单），2在本api实现，3在本生产系统管理实现。
	 *
	 * @param verifyInfo 申请许可证的server硬件信息 和 配置的商业信息（必须与使用一致）
	 * @return 申请结果
	 */
	@PostMapping(value = "/apply")
	public Map<String, Object> genLicenseForUser(@RequestBody() VerifyInfo verifyInfo) {
		// todo 拼装license完整配置参数
		IssueConfig param = new IssueConfig();
		param.setLicenseVerifyInfo(verifyInfo);
		Map<String, Object> resultMap = new HashMap<>(2);
		// 调用生成证书
		boolean result = licenseCreator.generateLicense(param);
		if (result) {
			resultMap.put("result", "ok");
			resultMap.put("msg", param);
		}
		else {
			resultMap.put("result", "error");
			resultMap.put("msg", "证书文件生成失败！");
		}

		return resultMap;
	}

	// todo 3.系统管理员在许可证申请管理页面审核通过后，系统使用上述信息创建许可证，并关联许可证文件相对地址到license信息表；
}