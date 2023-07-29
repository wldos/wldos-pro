/*
 * Copyright (c) 2020 - 2023 wldos.com. All rights reserved.
 * Licensed under the Apache License Version 2.0 or a commercial license.
 * For Apache License Version 2.0 see License in the project root for license information.
 * For commercial licenses see term.md or https://www.wldos.com
 *
 */

package com.wldos;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

import com.wldos.common.utils.ShellUtils;
import com.wldos.common.utils.ZipUtils;
import com.wldos.support.issue.utils.ByteCodeSign;

/**
 * wldos平台量产发行工厂，用于创建符合发行的分发包，加密核心模块、闭源发布jar、开源包创建，以及其他需要处理的环节。
 * 涉及商业授权的release包是经过混淆加密的输出包，是由build配置+allatori配置决定的。
 * wldos-agent模块无修改时，不需要再次运行本程序，框架中已经包含上次打包好的agent底层库, 直接执行mvn clean install -pl com.wldos:wldos-web -am -DskipTests 即可
 *
 * 重要说明：
 * 1.版本号的更新，涉及到allatori配置文件中写死的版本号，这些版本号是由maven打包策略声明产生的jar直接关联的，需要同步更新版本号文本。
 * 2.在IDE中执行此程序时，IDE会检查整个项目依赖的jar，如果因为版本号更改或删除了所依赖的模块jar会导致报找不到包或类的错误。
 * 解决办法是：手动执行mvn clean install -pl com.wldos:wldos-parent -DskipTests , 然后从ide中导入maven项目，具体可按照本程序的执行过程，无须考虑加密，执行完后再运行本类即可。
 * 3.只要agent中涉及加密key的类没有更新，就无需更新license文件，否则需要同步更新所有license，所以加密key类不允许修改，只能通过扩展的方式解决！！！
 *
 * @author 树悉猿
 * @date 2022/2/11
 * @version 1.0
 */
public class ReleaseBatchProduction {
	// 当前发行版，需要同步更新allatori配置中的版本号 private static final String release_version = "1.9";

	// 需要确定要构建发行wldos生产版，还是用户版，参数配置、打包配置需要与发行环境一致。todo 建议增加构建时询问选项，若输入生产发行，则自动检查更改配置为生产版，否则用户版。
	// 这需要根据询问选项，动态修改properties和pom配置中的依赖，涉及xml文件修改，比如生产版需要打包license模块，用户版不能打包license模块
	// 如果打包license时报错，考虑抽取本类到独立模块中作为构建、升级存在，用于作为wldos业务系统外的外挂，此外挂用于解决运维问题和自驱进化问题。todo
	public static void main(String[] args) throws IOException {
		PrintStream out = System.out;
		// 5.执行框架模块打包和代码混淆命令,先创建target编译jar用于混淆前关联各模块classpath，防止存在依赖混淆模块的正常模块找不到类
		ShellUtils.execShell("mvn clean install -pl com.wldos:wldos-parent,com.wldos:wldos-common,com.wldos:wldos-framework -DskipTests", true);
		out.println("安装parent到mvn仓库……………………");
		ShellUtils.execShell("mvn clean", true);
		String userDir = System.getProperty("user.dir");

		out.println("[INFO] 项目根目录：" + userDir);
		if (userDir.equals(""))
			return;
		String resPath = userDir + "/wldos-framework/src/main/resources/";
		out.println(resPath);
		File licFile = new File(resPath + "issue.key");
		if (licFile.exists())
			licFile.delete();
		licFile = new File(resPath + "issue.property");
		if (licFile.exists())
			licFile.delete();
		licFile = new File(resPath + "issue.store");
		if (licFile.exists())
			licFile.delete();
		out.println("[INFO] 删除加密类完成…………");

		ShellUtils.execShell("mvn clean package -pl com.wldos:wldos-common,com.wldos:wldos-framework,com.wldos:wldos-agent -amd -DskipTests", true);

		String obShell = "java -Xms128m -Xmx768m -jar C:/ideaspace/wldos/modules/wldos-license/allatori/allatori.jar ";
		ShellUtils.execShell(obShell + userDir + "/modules/wldos-license/allatori/allatori.xml", true); // 影子系统混淆
		out.println("[INFO] 影子系统打包、混淆完成…………");

		String classesFrame = userDir + File.separator + "agent" + File.separator + "target" + File.separator + "classes" + File.separator;
		ZipUtils.delDir(classesFrame + "com/wldos/base");
		ZipUtils.delDir(classesFrame + "com/wldos/support");
		out.println("[INFO] 删除classes下存在于wldos-agent-out.jar中的类和资源: base、support……");

		// 6.解压混淆过的impl-out.jar（三个基础实现类）、release-out.jar到本项目classes下
		String destRoot = userDir + "/wldos-agent/target/classes";

		ZipUtils.unZip(userDir + "/wldos-agent/target/wldos-agent-impl-out.jar", destRoot, null);
		ZipUtils.unZip(userDir + "/wldos-agent/target/wldos-agent-release-out.jar", destRoot, null);
		out.println("[INFO] 解压agent-impl-out.jar agent-release-out.jar到classes下");
		// 1.执行核心类加密，并部署到准确位置：wldos-wldos-framework resource下
		boolean isSuccess = ReleaseBatchProduction.encrypt(destRoot, userDir + "/wldos-framework/target/classes");

		// 执行目标模块打包，完成发行版部署
		if (isSuccess) {

			ShellUtils.execShell("mvn install -pl com.wldos:wldos-common,com.wldos:wldos-framework,com.wldos:wldos-agent -DskipTests", true);
			out.println("[INFO] 框架、影子系统加载加密文件和混淆类再次打包、安装完成…………");
			// 闭源的agent-jar包以框架扩展包分发到framework/include目录下
			String xCopy = "copy /y ";
			String target = userDir + File.separator + "wldos-framework" + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "include" ;
			ShellUtils.execShell(xCopy + userDir + File.separator + "wldos-agent" + File.separator + "target" + File.separator + "wldos-agent-release.jar " +
					target
					+ " && cd " + target + " && del /F /S /Q jvm.dll && rename wldos-agent-release.jar jvm.dll", true);

			out.println("[INFO] 框架发行包安装完成…………");
			// 重新安装带扩展包的框架
			ShellUtils.execShell("mvn clean install -pl com.wldos:wldos-framework -DskipTests", true);
			out.println("[INFO] 重新安装带加密扩展包的框架完成");

			// 1.所有依赖链路都需要重新打包、安装
			ShellUtils.execShell("mvn clean package -pl com.wldos:wldos-platform-base,com.wldos:wldos-platform,com.wldos:wldos-oauth2,com.wldos:wldos-kpaycms -DskipTests", true);
			out.println("[INFO] 平台base、core、oauth2、kpaycms打包完成…………");

			// 删除base包等混淆过程，具体见git历史版本，只混淆上面的影子系统

			// 6.安装最终包和加密包到maven仓库
			ShellUtils.execShell("mvn install -pl com.wldos:wldos-platform-base,com.wldos:wldos-platform,com.wldos:wldos-oauth2,com.wldos:wldos-kpaycms -DskipTests", true);
			out.println("[INFO] 支撑平台base、平台、oauth2、cms等包安装maven仓库完成…………");

			// 7.最后安装入口模块到maven仓库
			ShellUtils.execShell("mvn clean install -pl com.wldos:wldos-web -DskipTests", true);
		}
		// 3.前端拆成两个产品：wldos支撑平台、kpaycms内容付费，分成两个发行版项目

		// 2./4.切换到发行版分支，同步发行版代码，发行到社区

		// 7.自动生成发版日记

		// 8.继续功能梳理，完成后发表平台总规划

		// 9.完善文档 和 官网文档

		// 10.实现邮件功能、登录验证邮件、手机登录验证功能、第三方登录oath2.0、第三方分享等社会化基础能力

		// 11.实现服务集成能力：插件、小程序和api接入等集成、开放支撑管理能力

		// 12.实现service Mesh、Adhoc漫游架构，实现自由的伸缩管理和强大的网格化链接张量能力

		// 13.实现app，考虑实现server端、客户端接入物联网的方案和能力，对云物互联提供强大支撑和解决方案

		// 14.对接ros系统/鸿蒙等，实现机器人增强版操作系统，应用场景向硬件终端布局，充分靠近人类社会的边边角角、方方面面

		// 15.考虑实现智能软件工厂，软件开发标准化、自定义流水线，实现闭环自洽的训练、升级能力，成为行业领先解决方案
	}

	// 加密对象与对应class文件
	private static String[][] encryptSrc = { { "issue.property", "VerifierImpl.class" }, { "issue.key", "FreeJdbcTemplateImpl.class" }, { "issue.store", "CommonOperationImpl.class" } };

	// 驱动加载类同时是签名者，以自身字节码作为签名防止运行时篡改输出信息（即使输出也是混淆代码）
	private static String driveByteCodePath = "/com/wldos/support/issue/WLDOSUtilities.class";

	/**
	 * 实现类加密
	 */
	private static boolean encrypt(String srcRoot, String destRoot) throws IOException {
		// 加密类文件 license.property、license.key、license.store
		String verifier = srcRoot + "/" + encryptSrc[0][1]; // 验证器class名称
		String firstOrderImpl = srcRoot + "/" + encryptSrc[1][1]; // 一阶实现类
		String secondOrderImpl = srcRoot + "/" + encryptSrc[2][1]; // 二阶实现类,继承一阶实现类，并且通过一阶实现类实例化
		String[][] byteCodePaths = { { encryptSrc[0][0], verifier }, { encryptSrc[1][0], firstOrderImpl }, { encryptSrc[2][0], secondOrderImpl } };

		InputStream byteCodeIn = null;

		OutputStream out = null;
		PrintStream ps = System.out;
		try {
			byte[] loaderSign = genSecretKeySign(srcRoot + driveByteCodePath);

			assert loaderSign != null;
			SecretKeySpec sks = new SecretKeySpec(loaderSign, "AES");

			String projectBaseDir = destRoot.substring(0, destRoot.indexOf("wldos"));
			String destLocation = projectBaseDir + "/wldos/wldos-framework/src/main/resources";

			for (String[] codePaths : byteCodePaths) {

				File src = new File(codePaths[1]); // 取出待加密类字节码
				ps.println("[INFO] 取出待加密类字节码: " + codePaths[1]);

				byteCodeIn = new FileInputStream(src);
				byte[] byteCodeData = new byte[(int) src.length()];
				byteCodeIn.read(byteCodeData);
				byteCodeIn.close();
				src = null;

				ps.println("[INFO] 待加密类字节码读取完成: " + codePaths[1]);

				if (byteCodeData.length > 0) {
					// 创建密钥
					ps.println("[INFO] 当前密文：" + codePaths[1] + " 加密密钥: " + loaderSign);

					byte[] encrypt = encrypt2Byte(sks, byteCodeData); // 加密

					ps.println("[INFO] 加密类字节码完成，开始写出密文：" + File.separator + codePaths[0]);

					File dest = new File(destLocation + File.separator + codePaths[0]);
					out = new FileOutputStream(dest);
					out.write(encrypt);
					out.flush();

					ps.println("[INFO] 密文写出完毕，请把allatori的增量混淆配置打开(如已打开，请忽略)，再次打包以使签名类与加密时编译同步，并发布含密文的发行包");
				}
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		finally {
			if (byteCodeIn != null)
				byteCodeIn.close();
			if (out != null)
				out.close();
		}
		return true;
	}

	private static byte[] genSecretKeySign(String driveByteCodePath) throws IOException {
		InputStream loaderIn = null;

		File loaderFile = new File(driveByteCodePath);

		try {
			loaderIn = new FileInputStream(loaderFile);

			byte[] loaderByte = new byte[(int) loaderFile.length()];
			loaderIn.read(loaderByte);
			loaderIn.close();

			return ByteCodeSign.md5128(loaderByte);
		}
		catch (IOException | NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
		finally {
			if (loaderIn != null)
				loaderIn.close();
		}
		return null;
	}

	private static byte[] encrypt2Byte(SecretKeySpec sks, byte[] byteCodeData)
			throws NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException, IllegalBlockSizeException, InvalidKeyException {
		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");

		cipher.init(Cipher.ENCRYPT_MODE, sks); // 加密模式初始化

		return cipher.doFinal(byteCodeData); // 加密
	}

}